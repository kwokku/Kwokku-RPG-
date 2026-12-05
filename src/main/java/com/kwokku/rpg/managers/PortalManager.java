package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.ItemRarity;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class PortalManager {

    public enum PortalState {
        NONE,
        WAITING_FOR_PLAYER,
        WAVE_COMBAT,
        AWAITING_BOSS_TRIGGER,
        BOSS_COMBAT,
        FLOOR_TRANSITION,
        CLEARED_COUNTDOWN
    }

    private final KwokkuRPG plugin;
    private PortalState state = PortalState.NONE;
    private Location activeGateLocation;
    private PortalTier currentTier = PortalTier.TIER_1;
    private long nextGateSpawnEpochSeconds;
    private long stateRemainingSeconds = 0L;
    private int floorsClearedThisRun = 0;

    private UUID gateHologramUuid;
    private UUID ascensionHologramUuid;
    private boolean ascentTriggered = false;

    private final Set<UUID> activeWaveMobs = ConcurrentHashMap.newKeySet();
    private UUID activeBossId;
    private final Set<UUID> activeCrystalPillars = ConcurrentHashMap.newKeySet();
    private final Set<UUID> participants = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Double> bossDamageContribution = new ConcurrentHashMap<>();

    private BossBar bossBar;
    private BukkitTask mainTickTask;
    private BukkitTask visualTask;
    private BukkitTask ascentConfirmTask;
    private BukkitTask victoryReturnTask;
    private int specialTickCounter = 0;

    public PortalManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        int interval = plugin.getConfig().getInt("portal.interval-seconds", 3600);
        this.nextGateSpawnEpochSeconds = (System.currentTimeMillis() / 1000L) + interval;
    }

    public void startScheduler() {
        if (mainTickTask != null && !mainTickTask.isCancelled()) {
            mainTickTask.cancel();
        }
        mainTickTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tickOneSecond, 20L, 20L);
    }

    private void tickOneSecond() {
        long now = System.currentTimeMillis() / 1000L;
        if (state == PortalState.NONE) {
            if (now >= nextGateSpawnEpochSeconds) {
                spawnGate(null, PortalTier.TIER_1);
                int interval = plugin.getConfig().getInt("portal.interval-seconds", 3600);
                nextGateSpawnEpochSeconds = now + interval;
            }
            return;
        }

        if (stateRemainingSeconds > 0) {
            stateRemainingSeconds--;
        }

        if (state == PortalState.WAITING_FOR_PLAYER) {
            updateGateHologram();
            if (stateRemainingSeconds <= 0) {
                broadcast(
                        "&c⏰ Cánh Cổng Tầng " + currentTier.getTierNumber() + " đã hết thời gian chờ và tự đóng lại.",
                        "&c⏰ Floor " + currentTier.getTierNumber() + " Gate timed out and closed."
                );
                closeGate();
            }
            return;
        }

        if (state == PortalState.WAVE_COMBAT || state == PortalState.AWAITING_BOSS_TRIGGER || state == PortalState.BOSS_COMBAT) {
            sendDungeonTimerActionBar();
            if (state == PortalState.WAVE_COMBAT) {
                validateWaveMobs();
            } else if (state == PortalState.BOSS_COMBAT) {
                tickBossSpecialMechanics();
                updateBossBar();
            }
            if (stateRemainingSeconds <= 0) {
                broadcastDungeon(
                        "&c&l⏰ HẾT 15 PHÚT PHÓ BẢN! &eCánh Cổng đã đóng, toàn bộ người chơi được đưa về vị trí cũ.",
                        "&c&l⏰ TIME'S UP (15:00)! &eThe dungeon has closed and everyone is returned safely."
                );
                closeGate();
            }
        } else if (state == PortalState.FLOOR_TRANSITION) {
            sendDungeonTimerActionBar();
            if (stateRemainingSeconds <= 0 && !ascentTriggered) {
                PortalTier next = currentTier.next();
                if (next != null) {
                    executeAscendToNextFloor(next);
                } else {
                    closeGate();
                }
            }
        }
    }

    public PortalState getState() {
        return state;
    }

    public boolean hasActiveGate() {
        return activeGateLocation != null && activeGateLocation.getWorld() != null && state != PortalState.NONE;
    }

    public Location getActiveGateLocation() {
        return activeGateLocation;
    }

    public PortalTier getActiveGateTier() {
        return currentTier;
    }

    public long getSecondsUntilNextGate() {
        long diff = nextGateSpawnEpochSeconds - (System.currentTimeMillis() / 1000L);
        return Math.max(0L, diff);
    }

    public boolean isRoadWallActive() {
        return state == PortalState.WAVE_COMBAT && !activeWaveMobs.isEmpty();
    }

    public boolean isAwaitingBossTrigger() {
        return state == PortalState.AWAITING_BOSS_TRIGGER;
    }

    public int getRemainingWaveMobCount() {
        return activeWaveMobs.size();
    }

    public boolean hasActiveCrystalPillars() {
        return !activeCrystalPillars.isEmpty();
    }

    public boolean shouldReduceBossDamage(LivingEntity boss) {
        return boss != null && boss.getUniqueId().equals(activeBossId) && !activeCrystalPillars.isEmpty();
    }

    public boolean isCrystalPillar(Entity entity) {
        return entity != null && activeCrystalPillars.contains(entity.getUniqueId());
    }

    public void spawnGate(Player adminCaller, PortalTier tier) {
        World world = resolvePortalWorld(adminCaller);
        if (world == null) {
            return;
        }
        closeGate();

        Location anchor = resolveAnchorLocation(world, adminCaller);
        int minR = plugin.getConfig().getInt("portal.min-radius", 50);
        int maxR = plugin.getConfig().getInt("portal.max-radius", 150);
        if (adminCaller != null) {
            minR = 6;
            maxR = 14;
        }

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        double angle = rng.nextDouble(0, Math.PI * 2.0);
        double dist = rng.nextDouble(minR, Math.max(minR + 1, maxR));
        int gx = (int) Math.round(anchor.getX() + Math.cos(angle) * dist);
        int gz = (int) Math.round(anchor.getZ() + Math.sin(angle) * dist);
        int gy = world.getHighestBlockYAt(gx, gz) + 1;

        this.activeGateLocation = new Location(world, gx + 0.5, gy, gz + 0.5);
        this.currentTier = tier == null ? PortalTier.TIER_1 : tier;
        this.state = PortalState.WAITING_FOR_PLAYER;
        this.floorsClearedThisRun = 0;
        this.ascentTriggered = false;
        this.stateRemainingSeconds = plugin.getConfig().getInt("portal.idle-duration-seconds", 300);

        spawnGateHologram();
        startVisualTask();
        broadcastGateSpawn(adminCaller, currentTier, activeGateLocation);
    }

    private void spawnGateHologram() {
        removeGateHologram();
        if (activeGateLocation == null || activeGateLocation.getWorld() == null) {
            return;
        }
        Location holoLoc = activeGateLocation.clone().add(0, 3.2, 0);
        ArmorStand stand = (ArmorStand) activeGateLocation.getWorld().spawnEntity(holoLoc, EntityType.ARMOR_STAND);
        stand.setVisible(false);
        stand.setGravity(false);
        stand.setMarker(true);
        stand.setCustomNameVisible(true);
        stand.setRemoveWhenFarAway(false);
        gateHologramUuid = stand.getUniqueId();
        updateGateHologram();
    }

    private void updateGateHologram() {
        if (gateHologramUuid == null) {
            return;
        }
        Entity e = Bukkit.getEntity(gateHologramUuid);
        if (e instanceof ArmorStand stand && stand.isValid()) {
            stand.customName(ColorUtil.toComponent(
                    "&5&l✦ CÁNH CỔNG TẦNG " + currentTier.getTierNumber()
                            + " &7[Lv." + currentTier.getDifficultyLevel() + "] &5&l✦ &c("
                            + formatMMSS(stateRemainingSeconds) + ")"));
        }
    }

    private void removeGateHologram() {
        if (gateHologramUuid != null) {
            Entity e = Bukkit.getEntity(gateHologramUuid);
            if (e != null) {
                e.remove();
            }
            gateHologramUuid = null;
        }
    }

    private void startVisualTask() {
        stopVisualTask();
        visualTask = new BukkitRunnable() {
            private double phase = 0.0;

            @Override
            public void run() {
                if (state == PortalState.NONE) {
                    cancel();
                    return;
                }
                phase += 0.25;

                if (activeGateLocation != null && activeGateLocation.getWorld() != null
                        && (state == PortalState.WAITING_FOR_PLAYER || state == PortalState.WAVE_COMBAT || state == PortalState.AWAITING_BOSS_TRIGGER)) {
                    World world = activeGateLocation.getWorld();
                    double triggerRadius = plugin.getConfig().getDouble("portal.trigger-radius", 4.5);
                    for (int i = 0; i < 16; i++) {
                        double theta = phase + (2.0 * Math.PI * i / 16.0);
                        double r = 2.2;
                        double px = activeGateLocation.getX() + Math.cos(theta) * r;
                        double py = activeGateLocation.getY() + 1.8 + Math.sin(theta) * 2.2;
                        double pz = activeGateLocation.getZ() + Math.sin(theta * 0.5) * 0.4;
                        world.spawnParticle(Particle.WITCH, px, py, pz, 1, 0, 0, 0, 0);
                    }
                    world.spawnParticle(Particle.PORTAL, activeGateLocation.getX(), activeGateLocation.getY() + 1.6, activeGateLocation.getZ(), 10, 0.8, 1.3, 0.8, 0.1);

                    for (Player p : world.getPlayers()) {
                        if (!plugin.getDungeonArenaManager().isInDungeon(p.getUniqueId())
                                && !plugin.getDungeonArenaManager().isOnTeleportCooldown(p.getUniqueId())
                                && p.getLocation().distanceSquared(activeGateLocation) <= triggerRadius * triggerRadius) {
                            handlePlayerEnterOverworldGate(p);
                        }
                    }
                }

                if (state == PortalState.FLOOR_TRANSITION) {
                    Location ascendLoc = plugin.getDungeonArenaManager().getAscensionPortalLocation();
                    if (ascendLoc != null && ascendLoc.getWorld() != null) {
                        World dw = ascendLoc.getWorld();
                        for (int i = 0; i < 14; i++) {
                            double theta = phase * 1.4 + (2.0 * Math.PI * i / 14.0);
                            double px = ascendLoc.getX() + Math.cos(theta) * 1.8;
                            double py = ascendLoc.getY() + 1.5 + Math.sin(theta) * 1.6;
                            double pz = ascendLoc.getZ() + Math.sin(theta) * 1.8;
                            dw.spawnParticle(Particle.END_ROD, px, py, pz, 1, 0, 0, 0, 0);
                        }
                        dw.spawnParticle(Particle.PORTAL, ascendLoc.clone().add(0, 1.3, 0), 12, 0.6, 1.0, 0.6, 0.1);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 4L);
    }

    private void handlePlayerEnterOverworldGate(Player player) {
        participants.add(player.getUniqueId());
        if (state == PortalState.WAITING_FOR_PLAYER) {
            plugin.getDungeonArenaManager().prepareForTier(currentTier);
            plugin.getDungeonArenaManager().enterDungeon(player, currentTier);
            startRoadWaveCombat(player);
        } else {
            plugin.getDungeonArenaManager().enterDungeon(player, currentTier);
        }
    }

    private void startRoadWaveCombat(Player starter) {
        state = PortalState.WAVE_COMBAT;
        stateRemainingSeconds = plugin.getConfig().getInt("portal.combat-timeout-seconds", 900);
        activeWaveMobs.clear();
        activeCrystalPillars.clear();
        bossDamageContribution.clear();
        activeBossId = null;

        World dw = plugin.getDungeonArenaManager().getDungeonWorld();
        if (dw == null) {
            return;
        }
        int eliteCount = plugin.getConfig().getInt("portal.elite-mob-count", 6);
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int i = 0; i < eliteCount; i++) {
            double rx = rng.nextDouble(13.0, 27.5);
            double rz = rng.nextDouble(-5.5, 5.5);
            Location loc = new Location(dw, rx, DungeonArenaManager.FLOOR_Y + 1.2, rz);
            LivingEntity mob = spawnThemedRoadMob(loc, currentTier);
            activeWaveMobs.add(mob.getUniqueId());
        }

        if (starter != null) {
            broadcast(
                    "&d&l" + starter.getName() + " &fđã tiến vào Phó Bản Cánh Cổng &eTầng " + currentTier.getTierNumber()
                            + " (" + currentTier.getBiomeName(false) + ") &c[Lv." + currentTier.getDifficultyLevel() + "]&f! Quái dọn đường đang chờ ở Khu Đường Vào!",
                    "&d&l" + starter.getName() + " &fentered Gate Dungeon &eFloor " + currentTier.getTierNumber()
                            + " (" + currentTier.getBiomeName(true) + ") &c[Lv." + currentTier.getDifficultyLevel() + "]&f! Road mobs await!"
            );
        }
    }

    private LivingEntity spawnThemedRoadMob(Location loc, PortalTier tier) {
        LivingEntity elite = plugin.getMobManager().spawnElite(loc, tier);
        String customLabel = switch (tier) {
            case TIER_1 -> ThreadLocalRandom.current().nextBoolean() ? "&aSlime Rừng Rậm" : "&8Nhện Rừng Hung Dữ";
            case TIER_2 -> ThreadLocalRandom.current().nextBoolean() ? "&7Bộ Xương Hầm Mộ" : "&2Xác Sống Hầm Mộ";
            case TIER_3 -> "&8Người Đá Núi Lửa";
            case TIER_4 -> "&bBăng Quỷ Đỉnh Tuyết";
            case TIER_5 -> "&5Vệ Binh Vực Thẳm";
        };
        elite.customName(ColorUtil.toComponent(customLabel + " &7[Lv." + tier.getDifficultyLevel() + "]"));
        elite.setCustomNameVisible(true);
        return elite;
    }

    private void validateWaveMobs() {
        activeWaveMobs.removeIf(id -> {
            Entity e = Bukkit.getEntity(id);
            return e == null || !e.isValid() || e.isDead();
        });
        if (state == PortalState.WAVE_COMBAT && activeWaveMobs.isEmpty()) {
            unlockBossArenaDoor();
        }
    }

    private void unlockBossArenaDoor() {
        state = PortalState.AWAITING_BOSS_TRIGGER;
        broadcastDungeon(
                "&a&lĐã tiêu diệt hết quái dọn đường! &eBức tường hạt tại X=30 đã biến mất — hãy bước qua X=34 vào Sàn Đấu Boss 50x50!",
                "&a&lAll road-clearing mobs defeated! &eThe Particle Wall at X=30 has vanished — step past X=34 into the 50x50 Boss Arena!"
        );
        for (UUID pid : plugin.getDungeonArenaManager().getInDungeonPlayers()) {
            Player p = Bukkit.getPlayer(pid);
            if (p != null && p.isOnline()) {
                p.playSound(p.getLocation(), Sound.BLOCK_END_PORTAL_SPAWN, 0.8f, 1.2f);
            }
        }
    }

    public void triggerBossFromArenaEntry() {
        if (state != PortalState.AWAITING_BOSS_TRIGGER) {
            return;
        }
        state = PortalState.BOSS_COMBAT;
        specialTickCounter = 0;
        bossDamageContribution.clear();
        activeCrystalPillars.clear();

        Location bossCenter = plugin.getDungeonArenaManager().getBossArenaCenter();
        if (bossCenter == null || bossCenter.getWorld() == null) {
            return;
        }

        plugin.getDungeonArenaManager().playBossSummonLightningEffect();
        Location spawnLoc = bossCenter.clone().add(6.0, 0.0, 0.0);
        LivingEntity boss = plugin.getMobManager().spawnBoss(spawnLoc, currentTier, bossCenter);
        activeBossId = boss.getUniqueId();

        broadcastDungeon(
                "&4&l⚠ ĐỢT QUÁI ĐÃ BỊ QUÉT SẠCH! " + currentTier.getBossDisplayName(false)
                        + " &7(Tầng " + currentTier.getTierNumber() + " - Lv." + currentTier.getDifficultyLevel() + ") &cĐÃ GIÁNG LÂM!",
                "&4&l⚠ ROAD CLEARED! " + currentTier.getBossDisplayName(true)
                        + " &7(Floor " + currentTier.getTierNumber() + " - Lv." + currentTier.getDifficultyLevel() + ") &cHAS DESCENDED!"
        );

        if (currentTier == PortalTier.TIER_3) {
            spawnObsidianCrystalPillars(bossCenter);
        }

        createBossBar();
        updateBossBar();
    }

    private void spawnObsidianCrystalPillars(Location center) {
        World dw = center.getWorld();
        if (dw == null) {
            return;
        }
        double[][] offsets = {{12.0, 0.0}, {-8.0, 12.0}, {-8.0, -12.0}};
        for (int i = 0; i < offsets.length; i++) {
            Location crystalLoc = center.clone().add(offsets[i][0], 1.5, offsets[i][1]);
            EnderCrystal crystal = (EnderCrystal) dw.spawnEntity(crystalLoc, EntityType.END_CRYSTAL);
            crystal.setShowingBottom(true);
            crystal.customName(ColorUtil.toComponent("&d&l✦ Trụ Tinh Thể #" + (i + 1)));
            crystal.setCustomNameVisible(true);
            crystal.getPersistentDataContainer().set(plugin.getKeys().crystalPillar, PersistentDataType.INTEGER, i + 1);
            activeCrystalPillars.add(crystal.getUniqueId());
        }
        broadcastDungeon(
                "&d💎 CƠ CHẾ ĐẶC BIỆT: &fObsidian Titan đang được bảo vệ bởi &d3 Trụ Tinh Thể &f(-90% sát thương)! Hãy đập vỡ hết 3 trụ quanh sân!",
                "&d💎 SPECIAL MECHANIC: &fObsidian Titan is shielded by &d3 Crystal Pillars &f(-90% damage taken)! Destroy all 3 crystals!"
        );
    }

    public void onCrystalPillarDestroyed(EnderCrystal crystal) {
        if (crystal == null || !activeCrystalPillars.remove(crystal.getUniqueId())) {
            return;
        }
        Location loc = crystal.getLocation();
        if (loc.getWorld() != null) {
            loc.getWorld().spawnParticle(Particle.EXPLOSION, loc, 3, 0.4, 0.4, 0.4, 0);
            loc.getWorld().playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 0.9f, 1.2f);
        }
        crystal.remove();
        int rem = activeCrystalPillars.size();
        if (rem > 0) {
            broadcastDungeon(
                    "&d✦ Đã phá hủy 1 Trụ Tinh Thể! Còn lại &e" + rem + "/3 &dtrụ!",
                    "&d✦ Destroyed 1 Crystal Pillar! &e" + rem + "/3 &dremaining!"
            );
        } else {
            broadcastDungeon(
                    "&a&l✦ TOÀN BỘ 3 TRỤ TINH THỂ ĐÃ VỠ! &eLá chắn giảm 90% sát thương của Obsidian Titan đã bị phá hủy!",
                    "&a&l✦ ALL 3 CRYSTAL PILLARS SHATTERED! &eObsidian Titan's 90% damage shield is broken!"
            );
        }
        updateBossBar();
    }

    private void tickBossSpecialMechanics() {
        specialTickCounter++;
        Entity bossEnt = activeBossId != null ? Bukkit.getEntity(activeBossId) : null;
        if (!(bossEnt instanceof LivingEntity boss) || !boss.isValid() || boss.isDead()) {
            return;
        }

        if (specialTickCounter % 4 == 0) {
            for (UUID pid : plugin.getDungeonArenaManager().getInDungeonPlayers()) {
                Player p = Bukkit.getPlayer(pid);
                if (p != null && p.isOnline() && plugin.getDungeonArenaManager().isDungeonWorld(p.getWorld())
                        && p.getLocation().getY() > DungeonArenaManager.FLOOR_Y + 4.5) {
                    Vector pull = boss.getLocation().toVector().subtract(p.getLocation().toVector()).normalize().multiply(0.9);
                    pull.setY(-0.85);
                    p.setVelocity(pull);
                    p.playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 0.9f, 0.7f);
                    boolean en = plugin.getPlayerDataManager().getProfile(p).isEnglish();
                    p.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                            ? "&c⛓ Boss spotted you on high ground and chained you down to the arena!"
                            : "&c⛓ Boss phát hiện bạn đứng trên cao và bắn xích kéo giật xuống mặt đất!")));
                }
            }
        }

        if (currentTier == PortalTier.TIER_4 && specialTickCounter % 10 == 0) {
            PotionEffectType slow = CompatUtil.resolvePotionEffect("slowness");
            World dw = boss.getWorld();
            Location center = plugin.getDungeonArenaManager().getBossArenaCenter();
            if (center != null) {
                dw.spawnParticle(Particle.SNOWFLAKE, center.clone().add(0, 4.0, 0), 90, 14.0, 3.0, 14.0, 0.04);
            }
            for (UUID pid : plugin.getDungeonArenaManager().getInDungeonPlayers()) {
                Player p = Bukkit.getPlayer(pid);
                if (p != null && p.isOnline() && slow != null) {
                    p.addPotionEffect(new PotionEffect(slow, 70, 1, true, true, true));
                }
            }
            broadcastDungeon(
                    "&b❄ Frost Wyrm triệu hồi &fBão Tuyết Đỉnh Tuyết &blàm chậm toàn sân đấu!",
                    "&b❄ Frost Wyrm summons a &fFrozen Peak Blizzard &bchilling the entire arena!"
            );
        }
    }

    public void recordBossDamage(Player attacker, LivingEntity boss, double damage) {
        if (attacker == null || boss == null || !boss.getUniqueId().equals(activeBossId) || damage <= 0) {
            return;
        }
        participants.add(attacker.getUniqueId());
        bossDamageContribution.merge(attacker.getUniqueId(), damage, Double::sum);
    }

    public void handleEntityDeath(LivingEntity entity, Player killer) {
        if (entity == null) {
            return;
        }
        UUID id = entity.getUniqueId();
        if (activeWaveMobs.remove(id)) {
            if (state == PortalState.WAVE_COMBAT && activeWaveMobs.isEmpty()) {
                unlockBossArenaDoor();
            }
            return;
        }

        if (id.equals(activeBossId)) {
            plugin.getMobManager().stopBossAi(id);
            plugin.getSkillEffectEngine().detachBossVisuals(id);
            activeBossId = null;
            clearCrystalPillars();
            removeBossBar();
            floorsClearedThisRun++;
            handleBossDefeated();
        }
    }

    private void handleBossDefeated() {
        List<Map.Entry<UUID, Double>> ranking = new ArrayList<>(bossDamageContribution.entrySet());
        ranking.sort(Map.Entry.<UUID, Double>comparingByValue(Comparator.reverseOrder()));
        if (!ranking.isEmpty()) {
            UUID mvpId = ranking.get(0).getKey();
            Player mvp = Bukkit.getPlayer(mvpId);
            String mvpName = mvp != null ? mvp.getName() : "MVP";
            int topDmg = (int) Math.round(ranking.get(0).getValue());
            broadcastDungeon(
                    "&6&l🏆 MVP SÁT THƯƠNG BOSS: &e" + mvpName + " &7(" + topDmg + " DMG) &6— Thưởng +1 Hạt Vàng!",
                    "&6&l🏆 MVP BONUS: &e" + mvpName + " &7(" + topDmg + " DMG) &6— +1 Gold Coin for #1 Boss Damage!"
            );
            if (mvp != null && mvp.isOnline()) {
                boolean en = plugin.getPlayerDataManager().getProfile(mvp).isEnglish();
                plugin.getCurrencyManager().giveCurrency(mvp, CurrencyManager.GOLD, 1, en);
            }
        }

        int spReward = plugin.getConfig().getInt("portal.boss-reward-skill-points", 2);
        int silverReward = 2 + currentTier.getTierNumber() * 2;
        for (UUID pid : plugin.getDungeonArenaManager().getInDungeonPlayers()) {
            Player p = Bukkit.getPlayer(pid);
            if (p == null || !p.isOnline()) {
                continue;
            }
            PlayerProfile profile = plugin.getPlayerDataManager().getProfile(p);
            boolean en = profile.isEnglish();
            profile.setSkillPoints(profile.getSkillPoints() + spReward);
            profile.setBossKillQuestProgress(profile.getBossKillQuestProgress() + 1);
            plugin.getPlayerDataManager().saveProfile(profile);

            plugin.getCurrencyManager().giveCurrency(p, CurrencyManager.SILVER, silverReward, en);
            ItemRarity rewardRarity = ThreadLocalRandom.current().nextBoolean() ? currentTier.getMaxRarity() : currentTier.getMinRarity();
            giveOrDrop(p, plugin.getLootManager().rollTierGear(currentTier, rewardRarity, en));
            giveOrDrop(p, plugin.getLootManager().rollSkillOrSpellBook(en));

            p.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&a&lFLOOR " + currentTier.getTierNumber() + " REWARDS CLAIMED: &b+" + spReward + " Stat Points&7, &f+" + silverReward + " Silver&7, &d1 Tier Gear & 1 Skill/Spell Book!"
                    : "&a&lĐÃ NHẬN THƯỞNG TẦNG " + currentTier.getTierNumber() + " AN TOÀN: &b+" + spReward + " Điểm Kỹ Năng&7, &f+" + silverReward + " Hạt Bạc&7, &d1 Trang Bị Tầng " + currentTier.getTierNumber() + " & 1 Sách Kỹ Năng/Phép!")));
        }

        PortalTier next = currentTier.next();
        if (next == null) {
            state = PortalState.CLEARED_COUNTDOWN;
            broadcast(
                    "&6&l★★★ KỲ TÍCH LEO THÁP 5/5! &eChúa Tể Vực Thẳm đã bị hạ gục — Toàn bộ 5 Tầng Phó Bản đã bị chinh phục! &6&l★★★",
                    "&6&l★★★ 5/5 TOWER CONQUERED! &eThe Abyssal Sovereign has fallen — All 5 Dungeon Floors cleared! &6&l★★★"
            );
            int bonusGold = Math.max(2, floorsClearedThisRun);
            int bonusSp = Math.max(2, floorsClearedThisRun);
            for (UUID pid : plugin.getDungeonArenaManager().getInDungeonPlayers()) {
                Player p = Bukkit.getPlayer(pid);
                if (p != null && p.isOnline()) {
                    PlayerProfile profile = plugin.getPlayerDataManager().getProfile(p);
                    boolean en = profile.isEnglish();
                    profile.setSkillPoints(profile.getSkillPoints() + bonusSp);
                    plugin.getPlayerDataManager().saveProfile(profile);
                    plugin.getCurrencyManager().giveCurrency(p, CurrencyManager.GOLD, bonusGold, en);
                    p.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                            ? "&d&l🏆 TOWER CONQUEROR BONUS (" + floorsClearedThisRun + " Floors): &e+" + bonusGold + " Gold &b+" + bonusSp + " Stat Points!"
                            : "&d&l🏆 THƯỞNG CHINH PHỤC THÁP (" + floorsClearedThisRun + " Tầng): &e+" + bonusGold + " Hạt Vàng &b+" + bonusSp + " Điểm Kỹ Năng!")));
                }
            }
            if (victoryReturnTask != null) {
                victoryReturnTask.cancel();
            }
            victoryReturnTask = Bukkit.getScheduler().runTaskLater(plugin, this::closeGate, 20L * 10);
            return;
        }

        state = PortalState.FLOOR_TRANSITION;
        ascentTriggered = false;
        stateRemainingSeconds = plugin.getConfig().getInt("portal.floor-transition-seconds", 20);
        spawnAscensionHologram(next);
        broadcastDungeon(
                "&d&l✦ CỔNG LÊN TẦNG ĐÃ MỞ! &fBước vào vòng xoáy ánh sáng ở cuối sân đấu (&eX=75, Z=0&f) để leo lên &eTầng "
                        + next.getTierNumber() + "/5 (" + next.getBiomeName(false) + " | Lv." + next.getDifficultyLevel()
                        + ")&f, hoặc gõ &e/k leave &fđể rút lui an toàn giữ toàn bộ chiến lợi phẩm!",
                "&d&l✦ ASCENSION PORTAL OPENED! &fWalk into the glowing vortex at the far end (&eX=75, Z=0&f) to climb to &eFloor "
                        + next.getTierNumber() + "/5 (" + next.getBiomeName(true) + " | Lv." + next.getDifficultyLevel()
                        + ")&f, or type &e/k leave &fto extract safely with all rewards!"
        );
    }

    private void spawnAscensionHologram(PortalTier nextTier) {
        removeAscensionHologram();
        Location loc = plugin.getDungeonArenaManager().getAscensionPortalLocation();
        if (loc == null || loc.getWorld() == null) {
            return;
        }
        ArmorStand stand = (ArmorStand) loc.getWorld().spawnEntity(loc.clone().add(0, 2.8, 0), EntityType.ARMOR_STAND);
        stand.setVisible(false);
        stand.setGravity(false);
        stand.setMarker(true);
        stand.setCustomNameVisible(true);
        stand.setRemoveWhenFarAway(false);
        stand.customName(ColorUtil.toComponent("&d&l✦ CỔNG LÊN TẦNG " + nextTier.getTierNumber() + "/5 ✦ &e(Bước vào)"));
        ascensionHologramUuid = stand.getUniqueId();
    }

    private void removeAscensionHologram() {
        if (ascensionHologramUuid != null) {
            Entity e = Bukkit.getEntity(ascensionHologramUuid);
            if (e != null) {
                e.remove();
            }
            ascensionHologramUuid = null;
        }
    }

    public void checkPlayerStepIntoAscensionPortal(Player player) {
        if (state != PortalState.FLOOR_TRANSITION || ascentTriggered || player == null) {
            return;
        }
        Location ascend = plugin.getDungeonArenaManager().getAscensionPortalLocation();
        if (ascend == null || !player.getWorld().equals(ascend.getWorld())) {
            return;
        }
        if (player.getLocation().distanceSquared(ascend) > 9.0) {
            return;
        }
        PortalTier next = currentTier.next();
        if (next == null) {
            return;
        }
        ascentTriggered = true;
        final PortalTier targetNext = next;
        broadcastDungeon(
                "&d⚡ " + player.getName() + " đã kích hoạt Cổng Lên &eTầng " + targetNext.getTierNumber() + "/5&d! Chuyển tầng sau &c3 giây &7(gõ /k leave nếu muốn rút lui ngay)!",
                "&d⚡ " + player.getName() + " activated the Ascension Portal to &eFloor " + targetNext.getTierNumber() + "/5&d! Ascending in &c3s &7(type /k leave to opt out)!"
        );
        if (ascentConfirmTask != null) {
            ascentConfirmTask.cancel();
        }
        ascentConfirmTask = Bukkit.getScheduler().runTaskLater(plugin, () -> executeAscendToNextFloor(targetNext), 60L);
    }

    private void executeAscendToNextFloor(PortalTier nextTier) {
        if (plugin.getDungeonArenaManager().getInDungeonPlayers().isEmpty()) {
            closeGate();
            return;
        }
        removeAscensionHologram();
        currentTier = nextTier;
        ascentTriggered = false;
        plugin.getDungeonArenaManager().transitionPlayersToNextFloor(nextTier);
        startRoadWaveCombat(null);
    }

    public void onDungeonPlayerRemoved(UUID uuid) {
        if (bossBar != null) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null) {
                bossBar.removePlayer(p);
            }
        }
        if (state != PortalState.NONE && state != PortalState.WAITING_FOR_PLAYER
                && plugin.getDungeonArenaManager().getInDungeonPlayers().isEmpty()) {
            closeGate();
        }
    }

    private void createBossBar() {
        removeBossBar();
        BarColor color = switch (currentTier) {
            case TIER_1 -> BarColor.GREEN;
            case TIER_2 -> BarColor.PURPLE;
            case TIER_3 -> BarColor.RED;
            case TIER_4 -> BarColor.BLUE;
            case TIER_5 -> BarColor.RED;
        };
        bossBar = Bukkit.createBossBar("Boss", color, BarStyle.SEGMENTED_10);
    }

    private void updateBossBar() {
        if (bossBar == null || activeBossId == null) {
            return;
        }
        Entity e = Bukkit.getEntity(activeBossId);
        if (!(e instanceof LivingEntity boss) || !boss.isValid() || boss.isDead()) {
            return;
        }
        double maxHp = Math.max(1.0, CompatUtil.getMaxHealth(boss));
        double hp = Math.max(0.0, boss.getHealth());
        bossBar.setProgress(Math.max(0.0, Math.min(1.0, hp / maxHp)));
        String crystalInfo = activeCrystalPillars.isEmpty() ? "" : " §d[💎 Trụ: " + activeCrystalPillars.size() + "/3]";
        bossBar.setTitle("§7[Tầng " + currentTier.getTierNumber() + "/5] §c" + currentTier.getBossCodeName()
                + crystalInfo + " §7(§c" + (int) hp + "/" + (int) maxHp + " HP§7) §8| §e⏱ " + formatMMSS(stateRemainingSeconds));

        for (UUID pid : plugin.getDungeonArenaManager().getInDungeonPlayers()) {
            Player p = Bukkit.getPlayer(pid);
            if (p != null && p.isOnline() && !bossBar.getPlayers().contains(p)) {
                bossBar.addPlayer(p);
            }
        }
    }

    private void removeBossBar() {
        if (bossBar != null) {
            bossBar.removeAll();
            bossBar = null;
        }
    }

    private void sendDungeonTimerActionBar() {
        String timer = formatMMSS(stateRemainingSeconds);
        for (UUID pid : plugin.getDungeonArenaManager().getInDungeonPlayers()) {
            Player p = Bukkit.getPlayer(pid);
            if (p == null || !p.isOnline()) {
                continue;
            }
            boolean en = plugin.getPlayerDataManager().getProfile(p).isEnglish();
            String status = switch (state) {
                case WAVE_COMBAT -> en ? " &8| &eRoad Mobs: &c" + activeWaveMobs.size() : " &8| &eQuái Đường Vào: &c" + activeWaveMobs.size();
                case AWAITING_BOSS_TRIGGER -> en ? " &8| &aEnter Boss Arena (X=34)!" : " &8| &aTiến vào Sàn Boss (X=34)!";
                case BOSS_COMBAT -> en ? " &8| &cBoss Fight!" : " &8| &cĐang đánh Boss!";
                case FLOOR_TRANSITION -> en
                        ? " &8| &dStep into Portal (X=75) or /k leave"
                        : " &8| &dBước vào Cổng (X=75) hoặc /k leave";
                default -> "";
            };
            p.sendActionBar(ColorUtil.toComponent("&d[" + (en ? "Floor " : "Tầng ") + currentTier.getTierNumber() + "/5] &6⏱ " + timer + status));
        }
    }

    public void teleportNearGate(Player player) {
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        if (!hasActiveGate()) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&cThere is currently no active Gate in the world!"
                    : "&cHiện tại chưa có Cánh Cổng nào đang mở ngoài thế giới!")));
            return;
        }
        if (plugin.getDungeonArenaManager().isInDungeon(player.getUniqueId())) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&cYou are already inside the Gate Dungeon! Use /k leave first."
                    : "&cBạn đang ở trong Phó Bản Cánh Cổng rồi! Hãy dùng /k leave trước.")));
            return;
        }

        double cdSeconds = plugin.getConfig().getDouble("portal.tpgate-cooldown-seconds", 10.0);
        if (plugin.getCooldownManager().isOnCooldown(player.getUniqueId(), "tpgate")) {
            double rem = plugin.getCooldownManager().getRemainingSeconds(player.getUniqueId(), "tpgate");
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + String.format(en
                    ? "&cPlease wait &e%.1fs &cbefore using /k tpgate again!"
                    : "&cVui lòng chờ &e%.1fs &ctrước khi dùng lại /k tpgate!", rem)));
            return;
        }

        Location safeSpot = findSafeGroundNearGate(activeGateLocation);
        plugin.getCooldownManager().setCooldown(player.getUniqueId(), "tpgate", cdSeconds);
        player.teleport(safeSpot);
        player.playSound(safeSpot, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.1f);
        if (safeSpot.getWorld() != null) {
            safeSpot.getWorld().spawnParticle(Particle.PORTAL, safeSpot.clone().add(0, 1.0, 0), 30, 0.5, 0.8, 0.5, 0.15);
        }

        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&a🌀 Teleported safely near the Gate! Walk into the purple vortex to enter."
                : "&a🌀 Đã dịch chuyển an toàn tới gần Cánh Cổng! Hãy bước vào vòng xoáy tím để vào Phó Bản.")));
    }

    private Location findSafeGroundNearGate(Location gateCenter) {
        World world = gateCenter.getWorld();
        int minDist = plugin.getConfig().getInt("portal.tpgate-min-distance", 10);
        int maxDist = plugin.getConfig().getInt("portal.tpgate-max-distance", 15);
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        for (int attempt = 0; attempt < 16; attempt++) {
            double angle = rng.nextDouble(0, Math.PI * 2.0);
            double dist = rng.nextDouble(minDist, maxDist + 0.001);
            int tx = (int) Math.round(gateCenter.getX() + Math.cos(angle) * dist);
            int tz = (int) Math.round(gateCenter.getZ() + Math.sin(angle) * dist);
            int highestY = world.getHighestBlockYAt(tx, tz);
            Block ground = world.getBlockAt(tx, highestY, tz);
            Material mat = ground.getType();
            if (mat != Material.LAVA && mat != Material.MAGMA_BLOCK && mat != Material.CACTUS && mat != Material.FIRE && mat != Material.CAMPFIRE) {
                Location candidate = new Location(world, tx + 0.5, highestY + 1.0, tz + 0.5);
                candidate.setDirection(gateCenter.toVector().subtract(candidate.toVector()));
                return candidate;
            }
        }
        int fallbackX = gateCenter.getBlockX() + minDist;
        int fallbackZ = gateCenter.getBlockZ();
        int fallbackY = world.getHighestBlockYAt(fallbackX, fallbackZ) + 1;
        Location fallback = new Location(world, fallbackX + 0.5, fallbackY, fallbackZ + 0.5);
        fallback.setDirection(gateCenter.toVector().subtract(fallback.toVector()));
        return fallback;
    }

    private World resolvePortalWorld(Player adminCaller) {
        if (adminCaller != null && !plugin.getDungeonArenaManager().isDungeonWorld(adminCaller.getWorld())) {
            return adminCaller.getWorld();
        }
        String cfgName = plugin.getConfig().getString("portal.world-name", "");
        if (cfgName != null && !cfgName.isBlank()) {
            World w = Bukkit.getWorld(cfgName);
            if (w != null && !plugin.getDungeonArenaManager().isDungeonWorld(w)) {
                return w;
            }
        }
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (!plugin.getDungeonArenaManager().isDungeonWorld(p.getWorld())) {
                return p.getWorld();
            }
        }
        return plugin.getDungeonArenaManager().getSafeMainWorldSpawn().getWorld();
    }

    private Location resolveAnchorLocation(World world, Player adminCaller) {
        if (adminCaller != null && adminCaller.getWorld().equals(world)) {
            return adminCaller.getLocation();
        }
        List<Player> inWorld = world.getPlayers();
        if (!inWorld.isEmpty()) {
            return inWorld.get(ThreadLocalRandom.current().nextInt(inWorld.size())).getLocation();
        }
        return world.getSpawnLocation();
    }

    private void broadcastGateSpawn(Player adminCaller, PortalTier tier, Location gateLoc) {
        int gx = gateLoc.getBlockX();
        int gy = gateLoc.getBlockY();
        int gz = gateLoc.getBlockZ();
        int idleMin = Math.max(1, plugin.getConfig().getInt("portal.idle-duration-seconds", 300) / 60);

        for (Player player : Bukkit.getOnlinePlayers()) {
            boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
            String header;
            if (adminCaller != null) {
                header = en
                        ? "&d&l✦ ADMIN " + adminCaller.getName().toUpperCase() + " SUMMONED FLOOR " + tier.getTierNumber() + " GATE (" + tier.getBiomeName(true) + ")! ✦ &7(Difficulty: Lv." + tier.getDifficultyLevel() + " | Drops: " + tier.getDropLabel() + ")"
                        : "&d&l✦ ADMIN " + adminCaller.getName().toUpperCase() + " ĐÃ TRIỆU HỒI CÁNH CỔNG TẦNG " + tier.getTierNumber() + " (" + tier.getBiomeName(false) + ")! ✦ &7(Độ khó: Lv." + tier.getDifficultyLevel() + " | Rơi: " + tier.getDropLabel() + ")";
            } else {
                header = en
                        ? "&d&l✦ A DIMENSIONAL GATE FLOOR " + tier.getTierNumber() + " (" + tier.getBiomeName(true) + ") HAS OPENED! ✦ &7(Difficulty: Lv." + tier.getDifficultyLevel() + " | Drops: " + tier.getDropLabel() + ")"
                        : "&d&l✦ CÁNH CỔNG TẦNG " + tier.getTierNumber() + " (" + tier.getBiomeName(false) + ") ĐÃ XUẤT HIỆN! ✦ &7(Độ khó: Lv." + tier.getDifficultyLevel() + " | Rơi: " + tier.getDropLabel() + ")";
            }
            String sub = en
                    ? "&dStep inside within " + idleMin + " minutes to begin climbing the 5-Floor Dungeon (use &e/k leave &dto retreat with rewards)!"
                    : "&dBước vào trong vòng " + idleMin + " phút để bắt đầu hành trình Leo 5 Tầng Phó Bản (có thể dùng &e/k leave &dđể rút lui giữ thưởng sau mỗi tầng)!";

            String compass = getCompassDirection(player.getLocation(), gateLoc, en);
            int dist = player.getWorld().equals(gateLoc.getWorld())
                    ? (int) Math.round(player.getLocation().distance(gateLoc))
                    : 0;
            String coordLine = en
                    ? "&e❂ Floor " + tier.getTierNumber() + " Gate appeared to the &c&l" + compass + " &e(" + dist + " blocks away) at &fX: " + gx + ", Y: " + gy + ", Z: " + gz + "!"
                    : "&e❂ Cánh Cổng Tầng " + tier.getTierNumber() + " xuất hiện ở hướng &c&l" + compass + " &e(cách bạn " + dist + " block) tại tọa độ &fX: " + gx + ", Y: " + gy + ", Z: " + gz + "!";

            Component clickButton = ColorUtil.clickableCommand(
                    en ? "&a&l[ 🌀 CLICK HERE TO TELEPORT NEAR THE GATE ]"
                            : "&a&l[ 🌀 BẤM VÀO ĐÂY ĐỂ DỊCH CHUYỂN TỚI GẦN CỔNG ]",
                    "/k tpgate",
                    en ? "&eClick to teleport 10-15 blocks near the active Gate (&7Cooldown: 10s&e)"
                            : "&eBấm để dịch chuyển tới mặt đất an toàn cách Cánh Cổng 10-15 block (&7Hồi chiêu: 10s&e)"
            );

            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + header));
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + sub));
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + coordLine));
            player.sendMessage(clickButton);
            player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.75f, 1.2f);
        }
    }

    private String getCompassDirection(Location from, Location to, boolean english) {
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        double angle = Math.toDegrees(Math.atan2(dz, dx));
        double normalized = (angle + 360.0) % 360.0;
        int index = (int) Math.round(normalized / 45.0) % 8;
        String[] dirsVi = {"ĐÔNG", "ĐÔNG NAM", "NAM", "TÂY NAM", "TÂY", "TÂY BẮC", "BẮC", "ĐÔNG BẮC"};
        String[] dirsEn = {"EAST", "SOUTHEAST", "SOUTH", "SOUTHWEST", "WEST", "NORTHWEST", "NORTH", "NORTHEAST"};
        return english ? dirsEn[index] : dirsVi[index];
    }

    private String formatMMSS(long sec) {
        long s = Math.max(0L, sec);
        return String.format("%02d:%02d", s / 60L, s % 60L);
    }

    private void broadcast(String vi, String en) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            boolean isEn = plugin.getPlayerDataManager().getProfile(p).isEnglish();
            p.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (isEn ? en : vi)));
        }
    }

    private void broadcastDungeon(String vi, String en) {
        for (UUID pid : plugin.getDungeonArenaManager().getInDungeonPlayers()) {
            Player p = Bukkit.getPlayer(pid);
            if (p != null && p.isOnline()) {
                boolean isEn = plugin.getPlayerDataManager().getProfile(p).isEnglish();
                p.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (isEn ? en : vi)));
            }
        }
    }

    private void giveOrDrop(Player player, ItemStack item) {
        var leftover = player.getInventory().addItem(item);
        for (ItemStack drop : leftover.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }
    }

    private void clearCrystalPillars() {
        for (UUID cid : new HashSet<>(activeCrystalPillars)) {
            Entity e = Bukkit.getEntity(cid);
            if (e != null) {
                e.remove();
            }
        }
        activeCrystalPillars.clear();
    }

    private void stopVisualTask() {
        if (visualTask != null && !visualTask.isCancelled()) {
            visualTask.cancel();
            visualTask = null;
        }
    }

    public void closeGate() {
        stopVisualTask();
        if (ascentConfirmTask != null) {
            ascentConfirmTask.cancel();
            ascentConfirmTask = null;
        }
        if (victoryReturnTask != null) {
            victoryReturnTask.cancel();
            victoryReturnTask = null;
        }
        removeGateHologram();
        removeAscensionHologram();
        removeBossBar();
        clearCrystalPillars();
        if (activeBossId != null) {
            plugin.getMobManager().stopBossAi(activeBossId);
            plugin.getSkillEffectEngine().detachBossVisuals(activeBossId);
            Entity boss = Bukkit.getEntity(activeBossId);
            if (boss != null) {
                boss.remove();
            }
            activeBossId = null;
        }
        for (UUID wid : new HashSet<>(activeWaveMobs)) {
            Entity e = Bukkit.getEntity(wid);
            if (e != null) {
                e.remove();
            }
        }
        activeWaveMobs.clear();
        participants.clear();
        bossDamageContribution.clear();
        plugin.getDungeonArenaManager().endDungeonRun();
        this.activeGateLocation = null;
        this.state = PortalState.NONE;
        this.ascentTriggered = false;
        this.stateRemainingSeconds = 0L;
    }

    public void shutdown() {
        if (mainTickTask != null && !mainTickTask.isCancelled()) {
            mainTickTask.cancel();
            mainTickTask = null;
        }
        closeGate();
    }
}
