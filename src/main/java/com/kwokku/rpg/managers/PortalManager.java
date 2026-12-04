package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.Blaze;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.MagmaCube;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.PiglinBrute;
import org.bukkit.entity.Player;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.Slime;
import org.bukkit.entity.Stray;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Vex;
import org.bukkit.entity.Vindicator;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.entity.WitherSkull;
import org.bukkit.entity.Wolf;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class PortalManager {

    private enum PortalState {
        NONE,
        WAITING_FOR_PLAYER,
        WAVE_COMBAT,
        BOSS_COMBAT
    }

    private final KwokkuRPG plugin;
    private final NamespacedKey bossProjectileKey;

    private BukkitTask countdownTask;
    private BukkitTask visualAndCheckTask;
    private final List<BukkitTask> activeSkillTasks = new ArrayList<>();

    private int secondsUntilNextPortal;
    private PortalState state = PortalState.NONE;
    private PortalTier currentTier = PortalTier.TIER_1;

    private Location portalLocation;
    private Chunk ticketedChunk;
    private UUID hologramUuid;
    private int portalRemainingSeconds;
    private int portalDifficultyLevel = 10;
    private double vortexAngle = 0.0;

    private final Set<UUID> activeWaveMobs = new HashSet<>();
    private final Set<UUID> activeBossIds = new HashSet<>();
    private final Set<UUID> activeMinionIds = new HashSet<>();
    private final Set<UUID> activeCrystalPillars = new HashSet<>();
    private final Set<UUID> participants = new HashSet<>();
    private final Map<UUID, Double> damageContribution = new HashMap<>();

    private BossBar bossBar;
    private final Set<UUID> bossBarViewers = new HashSet<>();
    private int bossAbilityTickCounter = 0;
    private boolean abyssalPhase2Triggered = false;
    private int deadMinionGraveCount = 0;

    public PortalManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        this.bossProjectileKey = new NamespacedKey(plugin, "kwokku_boss_projectile");
        this.secondsUntilNextPortal = Math.max(60, plugin.getConfig().getInt("portal.interval-seconds", 3600));
    }

    public void startScheduler() {
        this.countdownTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tickOneSecond, 20L, 20L);
    }

    private void tickOneSecond() {
        secondsUntilNextPortal--;
        if (secondsUntilNextPortal <= 0) {
            secondsUntilNextPortal = Math.max(60, plugin.getConfig().getInt("portal.interval-seconds", 3600));
            spawnRandomPortal();
        }

        if (state != PortalState.NONE) {
            portalRemainingSeconds--;
            if (state == PortalState.WAITING_FOR_PLAYER) {
                updateHologramText();
            }

            if (portalRemainingSeconds <= 0) {
                if (state == PortalState.WAITING_FOR_PLAYER) {
                    broadcast("&eCánh cổng hư không đã tự đóng lại sau 5 phút không có người tiến vào!");
                } else {
                    broadcast("&cThời gian chinh phục Cánh cổng đã hết! Quái vật và Boss đã rút lui.");
                }
                cleanupPortal();
            }
        }
    }

    public String getFormattedCountdown() {
        int clamped = Math.max(0, secondsUntilNextPortal);
        int minutes = clamped / 60;
        int seconds = clamped % 60;
        return String.format(Locale.US, "%02d:%02d", minutes, seconds);
    }

    public void resetCountdown() {
        this.secondsUntilNextPortal = Math.max(60, plugin.getConfig().getInt("portal.interval-seconds", 3600));
        for (Player online : Bukkit.getOnlinePlayers()) {
            plugin.getScoreboardManager().updatePlayer(online);
        }
    }

    public int getPortalDifficultyLevel() {
        return portalDifficultyLevel;
    }

    public PortalTier getCurrentTier() {
        return currentTier;
    }

    public void spawnGateImmediateForAdmin(Player admin) {
        spawnGateImmediateForAdmin(admin, null);
    }

    public void spawnGateImmediateForAdmin(Player admin, PortalTier forcedTier) {
        World world = admin.getWorld();
        Location eye = admin.getEyeLocation();
        Vector flatDir = eye.getDirection().setY(0);
        if (flatDir.lengthSquared() < 0.001) {
            flatDir = new Vector(0, 0, 1);
        } else {
            flatDir.normalize();
        }

        int targetX = admin.getLocation().getBlockX() + (int) Math.round(flatDir.getX() * 5.0);
        int targetZ = admin.getLocation().getBlockZ() + (int) Math.round(flatDir.getZ() * 5.0);
        world.getChunkAt(targetX >> 4, targetZ >> 4);
        int surfaceY = world.getHighestBlockYAt(targetX, targetZ) + 1;

        Location gateLoc = new Location(world, targetX + 0.5, surfaceY, targetZ + 0.5);

        if (state != PortalState.NONE) {
            cleanupPortal();
        }

        resetCountdown();
        PortalTier chosenTier = (forcedTier != null) ? forcedTier : resolveTierByPlayers(admin);
        initializePortalAt(gateLoc, chosenTier);
        announcePortalToAllPlayers(
                gateLoc,
                "&5&l✦ ADMIN " + admin.getName().toUpperCase(Locale.ROOT)
                        + " ĐÃ TRIỆU HỒI CÁNH CỔNG TẦNG " + chosenTier.getTierNumber()
                        + " (" + chosenTier.getColorCode() + chosenTier.getZoneName() + "&5&l)! ✦"
        );
        triggerPortalBattle(admin);
    }

    public void spawnRandomPortal() {
        World targetWorld = resolveMainWorld();
        if (targetWorld == null) {
            return;
        }

        List<Player> candidates = new ArrayList<>();
        for (Player player : targetWorld.getPlayers()) {
            if (player.isOnline() && !player.isDead()) {
                candidates.add(player);
            }
        }

        if (candidates.isEmpty()) {
            return;
        }

        if (state != PortalState.NONE) {
            cleanupPortal();
        }

        Player anchor = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
        int minRadius = plugin.getConfig().getInt("portal.min-radius", 50);
        int maxRadius = plugin.getConfig().getInt("portal.max-radius", 150);

        Location chosen = findSafeSurfaceLocation(targetWorld, anchor.getLocation(), minRadius, maxRadius);
        if (chosen == null) {
            return;
        }

        PortalTier chosenTier = resolveTierByPlayers(anchor);
        initializePortalAt(chosen, chosenTier);
        announcePortalToAllPlayers(
                chosen,
                "&5&l✦ SỰ KIỆN CÁNH CỔNG TẦNG " + chosenTier.getTierNumber()
                        + " (" + chosenTier.getColorCode() + chosenTier.getZoneName() + "&5&l) ĐÃ XUẤT HIỆN! ✦"
        );

        for (Player online : Bukkit.getOnlinePlayers()) {
            online.playSound(online.getLocation(), "block.end_portal.spawn", 0.8f, 1.0f);
        }
    }

    private PortalTier resolveTierByPlayers(Player anchor) {
        int avgLevel = 10;
        int count = 0;
        int sum = 0;
        for (Player p : Bukkit.getOnlinePlayers()) {
            sum += plugin.getPlayerDataManager().getProfile(p.getUniqueId()).getLevel();
            count++;
        }
        if (count > 0) {
            avgLevel = sum / count;
        } else if (anchor != null) {
            avgLevel = plugin.getPlayerDataManager().getProfile(anchor.getUniqueId()).getLevel();
        }
        int rolledLv = Math.max(1, Math.min(100, avgLevel + ThreadLocalRandom.current().nextInt(-8, 13)));
        return PortalTier.fromLevel(rolledLv);
    }

    private void announcePortalToAllPlayers(Location gateLoc, String headline) {
        World gateWorld = gateLoc.getWorld();
        String worldName = gateWorld != null ? gateWorld.getName() : "world";
        int gx = gateLoc.getBlockX();
        int gy = gateLoc.getBlockY();
        int gz = gateLoc.getBlockZ();

        broadcast(headline + " &7(Độ khó: &cLv." + portalDifficultyLevel + " &7| Rơi: &e" + currentTier.getDropRangeLabel() + "&7)");
        broadcast("&7Hãy di chuyển tới Cánh Cổng trong vòng &c5 phút &7để khiêu chiến tinh nhuệ và Boss " + currentTier.getBossDisplayName() + "&7!");

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (gateWorld != null && player.getWorld().equals(gateWorld)) {
                String compass = ColorUtil.getCompassDirection(player, gateLoc);
                int distance = (int) Math.round(player.getLocation().distance(gateLoc));

                String personalChat = plugin.getPrefix()
                        + "&e🧭 Cánh Cổng Tầng " + currentTier.getTierNumber() + " xuất hiện ở hướng &c&l" + compass
                        + " &e(cách bạn &a" + distance + " block&e) tại tọa độ &fX: "
                        + gx + ", Y: " + gy + ", Z: " + gz + "&e!";
                player.sendMessage(ColorUtil.toComponent(personalChat));

                Title title = Title.title(
                        ColorUtil.toComponent("&5&l✦ CÁNH CỔNG TẦNG " + currentTier.getTierNumber() + " ✦"),
                        ColorUtil.toComponent("&e🧭 Hướng &c&l" + compass + " &e- Cách &a" + distance + " block &7(" + currentTier.getZoneName() + " | Lv." + portalDifficultyLevel + ")"),
                        Title.Times.times(Duration.ofMillis(300), Duration.ofSeconds(4), Duration.ofMillis(500))
                );
                player.showTitle(title);
            } else {
                String otherWorldChat = plugin.getPrefix()
                        + "&e🧭 Cánh Cổng Tầng " + currentTier.getTierNumber() + " xuất hiện tại thế giới &b" + worldName
                        + " &etọa độ &fX: " + gx + ", Y: " + gy + ", Z: " + gz + "&e!";
                player.sendMessage(ColorUtil.toComponent(otherWorldChat));

                Title title = Title.title(
                        ColorUtil.toComponent("&5&l✦ CÁNH CỔNG TẦNG " + currentTier.getTierNumber() + " ✦"),
                        ColorUtil.toComponent("&eMở tại thế giới &b" + worldName + " &7(" + gx + ", " + gy + ", " + gz + ")"),
                        Title.Times.times(Duration.ofMillis(300), Duration.ofSeconds(4), Duration.ofMillis(500))
                );
                player.showTitle(title);
            }
        }
    }

    private void initializePortalAt(Location location, PortalTier tier) {
        this.portalLocation = location;
        this.currentTier = tier;
        this.portalDifficultyLevel = tier.rollLevelInRange();
        this.ticketedChunk = location.getChunk();
        this.ticketedChunk.addPluginChunkTicket(plugin);
        this.state = PortalState.WAITING_FOR_PLAYER;
        this.portalRemainingSeconds = plugin.getConfig().getInt("portal.idle-duration-seconds", 300);
        this.vortexAngle = 0.0;
        this.bossAbilityTickCounter = 0;
        this.abyssalPhase2Triggered = false;
        this.deadMinionGraveCount = 0;
        this.participants.clear();
        this.damageContribution.clear();
        this.activeWaveMobs.clear();
        this.activeBossIds.clear();
        this.activeMinionIds.clear();
        this.activeCrystalPillars.clear();

        spawnHologram(location);
        startPortalVisualAndCheckTask();
    }

    private Location findSafeSurfaceLocation(World world, Location center, int minRadius, int maxRadius) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Location fallback = null;

        for (int attempt = 0; attempt < 20; attempt++) {
            double angle = random.nextDouble(0.0, Math.PI * 2.0);
            double distance = random.nextDouble(minRadius, maxRadius + 0.001);

            int x = center.getBlockX() + (int) Math.round(Math.cos(angle) * distance);
            int z = center.getBlockZ() + (int) Math.round(Math.sin(angle) * distance);

            world.getChunkAt(x >> 4, z >> 4);

            int highestY = world.getHighestBlockYAt(x, z);
            int surfaceY = highestY + 1;

            Block ground = world.getBlockAt(x, highestY, z);
            Location loc = new Location(world, x + 0.5, surfaceY, z + 0.5);
            fallback = loc;

            Material groundType = ground.getType();
            if (!ground.isLiquid()
                    && groundType != Material.CACTUS
                    && groundType != Material.MAGMA_BLOCK
                    && groundType != Material.POWDER_SNOW) {
                return loc;
            }
        }

        return fallback;
    }

    private void spawnHologram(Location baseLoc) {
        Location textLoc = baseLoc.clone().add(0.0, 2.8, 0.0);
        TextDisplay display = baseLoc.getWorld().spawn(textLoc, TextDisplay.class);
        display.setBillboard(Display.Billboard.CENTER);
        display.setShadowed(true);
        display.setSeeThrough(false);
        display.setPersistent(false);
        display.setBackgroundColor(Color.fromARGB(140, 20, 0, 35));
        this.hologramUuid = display.getUniqueId();
        updateHologramText();
    }

    private void updateHologramText() {
        if (hologramUuid == null || portalLocation == null) {
            return;
        }
        Entity entity = Bukkit.getEntity(hologramUuid);
        if (!(entity instanceof TextDisplay display)) {
            return;
        }

        String tierTag = currentTier.getColorCode() + "Tầng " + currentTier.getTierNumber() + " - " + currentTier.getZoneName();
        String text;
        if (state == PortalState.WAITING_FOR_PLAYER) {
            int mins = Math.max(0, portalRemainingSeconds) / 60;
            int secs = Math.max(0, portalRemainingSeconds) % 60;
            String timeStr = String.format(Locale.US, "%02d:%02d", mins, secs);
            text = "&5&l✦ CÁNH CỔNG " + tierTag + " &7[Lv." + portalDifficultyLevel + "] &5&l✦\n"
                    + "&eBước vào để triệu hồi Quái & Boss!\n&7Tự đóng sau: &c" + timeStr;
        } else if (state == PortalState.WAVE_COMBAT) {
            text = "&5&l✦ CÁNH CỔNG " + tierTag + " &7[Lv." + portalDifficultyLevel + "] &5&l✦\n"
                    + "&cĐợt Quái còn lại: &e" + activeWaveMobs.size();
        } else {
            String extra = (currentTier == PortalTier.TIER_3 && !activeCrystalPillars.isEmpty())
                    ? "\n&d🛡 Trụ Tinh Thể còn lại: &e" + activeCrystalPillars.size() + "/3"
                    : "";
            text = currentTier.getBossDisplayName() + "\n&7[" + tierTag + " &7| Lv." + portalDifficultyLevel + "]" + extra;
        }
        display.text(ColorUtil.toComponent(text));
    }

    private void startPortalVisualAndCheckTask() {
        cancelVisualTask();
        this.visualAndCheckTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (state == PortalState.NONE || portalLocation == null || portalLocation.getWorld() == null) {
                cancelVisualTask();
                return;
            }

            renderPortalVortex();
            enforcePortalLeash();

            if (state == PortalState.WAITING_FOR_PLAYER) {
                checkPlayerEnterPortal();
            } else if (state == PortalState.WAVE_COMBAT) {
                validateWaveMobs();
            } else if (state == PortalState.BOSS_COMBAT) {
                validateBossesAndCastSkills();
            }
        }, 0L, 4L);
    }

    private void enforcePortalLeash() {
        double leashRadius = plugin.getConfig().getDouble("portal.leash-radius", 18.0);
        double leashSq = leashRadius * leashRadius;
        World world = portalLocation.getWorld();
        if (world == null) {
            return;
        }

        List<UUID> allEntities = new ArrayList<>(activeWaveMobs);
        allEntities.addAll(activeBossIds);
        allEntities.addAll(activeMinionIds);

        for (UUID id : allEntities) {
            Entity e = Bukkit.getEntity(id);
            if (!(e instanceof LivingEntity mob) || mob.isDead() || !mob.isValid()) {
                continue;
            }
            if (!mob.getWorld().equals(world) || mob.getLocation().distanceSquared(portalLocation) > leashSq) {
                world.spawnParticle(Particle.PORTAL, mob.getLocation().add(0, 1, 0), 15, 0.3, 0.5, 0.3, 0.1);
                double yOffset = (currentTier == PortalTier.TIER_4 && activeBossIds.contains(id)) ? 5.0 : 0.2;
                mob.teleport(portalLocation.clone().add(0.5, yOffset, 0.5));
                world.spawnParticle(Particle.PORTAL, portalLocation.clone().add(0, 1, 0), 20, 0.4, 0.6, 0.4, 0.15);
                world.playSound(portalLocation, "entity.enderman.teleport", 0.9f, 1.1f);
            }
        }
    }

    private void renderPortalVortex() {
        World world = portalLocation.getWorld();
        if (world == null) {
            return;
        }

        vortexAngle += 0.35;
        for (int arm = 0; arm < 2; arm++) {
            double baseAngle = vortexAngle + (arm * Math.PI);
            for (int step = 0; step < 6; step++) {
                double progress = step / 6.0;
                double radius = 1.6 * (1.0 - progress * 0.55);
                double angle = baseAngle + progress * 2.2;
                double x = Math.cos(angle) * radius;
                double z = Math.sin(angle) * radius;
                double y = 0.2 + progress * 2.2;

                Location pLoc = portalLocation.clone().add(x, y, z);
                world.spawnParticle(Particle.PORTAL, pLoc, 2, 0.05, 0.05, 0.05, 0.02);
                if (step % 2 == 0) {
                    world.spawnParticle(Particle.SOUL_FIRE_FLAME, pLoc, 1, 0.02, 0.02, 0.02, 0.005);
                }
            }
        }

        // Ve tia nang luong noi tu 3 Tru Tinh The ve Boss Obsidian Titan
        if (state == PortalState.BOSS_COMBAT && currentTier == PortalTier.TIER_3 && !activeCrystalPillars.isEmpty()) {
            LivingEntity boss = getFirstLivingBoss();
            if (boss != null) {
                Location bossMid = boss.getLocation().add(0, 1.4, 0);
                for (UUID pillarId : activeCrystalPillars) {
                    Entity pe = Bukkit.getEntity(pillarId);
                    if (pe instanceof LivingEntity pillar && !pillar.isDead() && pillar.isValid()) {
                        drawBeam(world, pillar.getLocation().add(0, 0.8, 0), bossMid, Particle.END_ROD, 10);
                    }
                }
            }
        }
    }

    private void drawBeam(World world, Location from, Location to, Particle particle, int steps) {
        Vector delta = to.toVector().subtract(from.toVector());
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            Location point = from.clone().add(delta.clone().multiply(t));
            world.spawnParticle(particle, point, 1, 0.02, 0.02, 0.02, 0.0);
        }
    }

    private void checkPlayerEnterPortal() {
        double triggerRadius = plugin.getConfig().getDouble("portal.trigger-radius", 4.5);
        double triggerRadiusSq = triggerRadius * triggerRadius;

        for (Player player : portalLocation.getWorld().getPlayers()) {
            if (player.isDead() || player.getGameMode().name().equals("SPECTATOR")) {
                continue;
            }
            if (player.getLocation().distanceSquared(portalLocation) <= triggerRadiusSq) {
                triggerPortalBattle(player);
                return;
            }
        }
    }

    private void triggerPortalBattle(Player triggerPlayer) {
        this.state = PortalState.WAVE_COMBAT;
        this.portalRemainingSeconds = plugin.getConfig().getInt("portal.combat-timeout-seconds", 600);
        this.participants.add(triggerPlayer.getUniqueId());

        for (Player nearby : portalLocation.getWorld().getPlayers()) {
            if (nearby.getLocation().distanceSquared(portalLocation) <= 900.0) {
                this.participants.add(nearby.getUniqueId());
            }
        }

        broadcast("&d&l" + triggerPlayer.getName() + " &fđã kích hoạt Cánh Cổng "
                + currentTier.getColorCode() + "Tầng " + currentTier.getTierNumber() + " (" + currentTier.getZoneName() + ")"
                + " &c[Lv." + portalDifficultyLevel + "]&f! Đợt quái đang tràn ra!");
        portalLocation.getWorld().playSound(portalLocation, "entity.wither.spawn", 1.0f, 1.2f);

        spawnTierWaveMobs(triggerPlayer);
        updateHologramText();
    }

    // ==================== TRIEU HOI QUAI WAVE THEO 5 TANG ====================

    private void spawnTierWaveMobs(Player initialTarget) {
        World world = portalLocation.getWorld();
        if (world == null) {
            return;
        }

        int count = Math.max(4, plugin.getConfig().getInt("portal.elite-mob-count", 6));
        double levelFactor = 1.0 + ((portalDifficultyLevel - currentTier.getMinLevel()) * 0.025);
        double hp = Math.round(currentTier.getBaseEliteHealth() * levelFactor);
        double dmg = currentTier.getBaseEliteDamage() * levelFactor;
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 / count) * i;
            double dist = rng.nextDouble(2.5, 5.5);
            int mx = portalLocation.getBlockX() + (int) Math.round(Math.cos(angle) * dist);
            int mz = portalLocation.getBlockZ() + (int) Math.round(Math.sin(angle) * dist);
            int my = world.getHighestBlockYAt(mx, mz) + 1;
            Location spawnLoc = new Location(world, mx + 0.5, my, mz + 0.5);

            LivingEntity mob = spawnSingleTierWaveMob(world, spawnLoc, i, hp, dmg, initialTarget);
            if (mob != null) {
                activeWaveMobs.add(mob.getUniqueId());
            }
        }
    }

    private LivingEntity spawnSingleTierWaveMob(World world, Location loc, int idx, double hp, double dmg, Player target) {
        LivingEntity mob;
        String title;

        switch (currentTier) {
            case TIER_1 -> {
                // Tang 1: Slime, Soi xam, Goblin linh, Goblin cung thu
                int typeIdx = idx % 4;
                if (typeIdx == 0) {
                    Slime slime = (Slime) world.spawnEntity(loc, EntityType.SLIME);
                    slime.setSize(2);
                    mob = slime;
                    title = "&aSlime Rừng Rậm";
                } else if (typeIdx == 1) {
                    Wolf wolf = (Wolf) world.spawnEntity(loc, EntityType.WOLF);
                    wolf.setAngry(true);
                    if (target != null) wolf.setTarget(target);
                    mob = wolf;
                    title = "&7Sói Xám Hung Dữ";
                } else if (typeIdx == 2) {
                    Zombie gob = (Zombie) world.spawnEntity(loc, EntityType.ZOMBIE);
                    gob.setBaby();
                    equipMob(gob, Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, null, null, Material.STONE_SWORD);
                    mob = gob;
                    title = "&2Goblin Lính";
                } else {
                    Skeleton arch = (Skeleton) world.spawnEntity(loc, EntityType.SKELETON);
                    equipMob(arch, Material.LEATHER_HELMET, Material.LEATHER_CHESTPLATE, null, null, Material.BOW);
                    mob = arch;
                    title = "&aGoblin Cung Thủ";
                }
            }
            case TIER_2 -> {
                // Tang 2: Skeleton, Zombie, Doi quy (Vex)
                int typeIdx = idx % 3;
                if (typeIdx == 0) {
                    Skeleton sk = (Skeleton) world.spawnEntity(loc, EntityType.SKELETON);
                    equipMob(sk, Material.CHAINMAIL_HELMET, Material.CHAINMAIL_CHESTPLATE, null, null, Material.BOW);
                    mob = sk;
                    title = "&7Bộ Xương Hầm Mộ";
                } else if (typeIdx == 1) {
                    Zombie zb = (Zombie) world.spawnEntity(loc, EntityType.ZOMBIE);
                    equipMob(zb, Material.CHAINMAIL_HELMET, Material.IRON_CHESTPLATE, null, null, Material.IRON_SWORD);
                    mob = zb;
                    title = "&2Xác Sống Hầm Mộ";
                } else {
                    Vex vex = (Vex) world.spawnEntity(loc.clone().add(0, 1.5, 0), EntityType.VEX);
                    mob = vex;
                    title = "&5Dơi Quỷ Hầm Mộ";
                }
            }
            case TIER_3 -> {
                // Tang 3: Nguoi da (Iron Golem), Quy lua (Blaze), Ky si giap sat
                int typeIdx = idx % 3;
                if (typeIdx == 0) {
                    IronGolem golem = (IronGolem) world.spawnEntity(loc, EntityType.IRON_GOLEM);
                    if (target != null) golem.setTarget(target);
                    mob = golem;
                    title = "&8Người Đá Núi Lửa";
                } else if (typeIdx == 1) {
                    Blaze blaze = (Blaze) world.spawnEntity(loc.clone().add(0, 1.0, 0), EntityType.BLAZE);
                    mob = blaze;
                    title = "&6Quỷ Lửa Địa Ngục";
                } else {
                    Zombie knight = (Zombie) world.spawnEntity(loc, EntityType.ZOMBIE);
                    equipMob(knight, Material.IRON_HELMET, Material.IRON_CHESTPLATE, Material.IRON_LEGGINGS, Material.IRON_BOOTS, Material.IRON_SWORD);
                    mob = knight;
                    title = "&7Kỵ Sĩ Giáp Sắt";
                }
            }
            case TIER_4 -> {
                // Tang 4: Rong con (Phantom), Tinh linh bang (Stray), Ho ve co dai (Vindicator)
                int typeIdx = idx % 3;
                if (typeIdx == 0) {
                    Phantom drake = (Phantom) world.spawnEntity(loc.clone().add(0, 3.5, 0), EntityType.PHANTOM);
                    drake.setSize(2);
                    mob = drake;
                    title = "&bRồng Băng Con";
                } else if (typeIdx == 1) {
                    Stray stray = (Stray) world.spawnEntity(loc, EntityType.STRAY);
                    equipMob(stray, Material.IRON_HELMET, Material.CHAINMAIL_CHESTPLATE, null, null, Material.BOW);
                    mob = stray;
                    title = "&fTinh Linh Băng";
                } else {
                    Vindicator guard = (Vindicator) world.spawnEntity(loc, EntityType.VINDICATOR);
                    equipMob(guard, Material.DIAMOND_HELMET, Material.IRON_CHESTPLATE, null, null, Material.DIAMOND_AXE);
                    mob = guard;
                    title = "&3Hộ Vệ Cổ Đại";
                }
            }
            default -> {
                // Tang 5: Ac ma Hu Khong (Piglin Brute) & Ky si Hu Khong (Wither Skeleton) giap Netherite
                if (idx % 2 == 0) {
                    PiglinBrute demon = (PiglinBrute) world.spawnEntity(loc, EntityType.PIGLIN_BRUTE);
                    demon.setImmuneToZombification(true);
                    equipMob(demon, Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE, Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS, Material.NETHERITE_AXE);
                    mob = demon;
                    title = "&4&lÁc Ma Hư Không";
                } else {
                    WitherSkeleton knight = (WitherSkeleton) world.spawnEntity(loc, EntityType.WITHER_SKELETON);
                    equipMob(knight, Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE, Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS, Material.NETHERITE_SWORD);
                    mob = knight;
                    title = "&5&lKỵ Sĩ Hư Không";
                }
            }
        }

        mob.setRemoveWhenFarAway(false);
        CompatUtil.setBaseAttribute(mob, CompatUtil.maxHealthAttribute(), hp);
        mob.setHealth(hp);
        CompatUtil.setBaseAttribute(mob, CompatUtil.attackDamageAttribute(), dmg);
        if (target != null && mob instanceof Mob m) {
            m.setTarget(target);
        }

        plugin.getMobManager().registerPortalMob(mob, portalDifficultyLevel, title, false);
        return mob;
    }

    private void equipMob(LivingEntity entity, Material helm, Material chest, Material legs, Material boots, Material weapon) {
        EntityEquipment eq = entity.getEquipment();
        if (eq == null) return;
        if (helm != null) { eq.setHelmet(new ItemStack(helm)); eq.setHelmetDropChance(0.0f); }
        if (chest != null) { eq.setChestplate(new ItemStack(chest)); eq.setChestplateDropChance(0.0f); }
        if (legs != null) { eq.setLeggings(new ItemStack(legs)); eq.setLeggingsDropChance(0.0f); }
        if (boots != null) { eq.setBoots(new ItemStack(boots)); eq.setBootsDropChance(0.0f); }
        if (weapon != null) { eq.setItemInMainHand(new ItemStack(weapon)); eq.setItemInMainHandDropChance(0.0f); }
    }

    private void validateWaveMobs() {
        activeWaveMobs.removeIf(uuid -> {
            Entity e = Bukkit.getEntity(uuid);
            return e == null || e.isDead() || !e.isValid();
        });

        if (activeWaveMobs.isEmpty() && state == PortalState.WAVE_COMBAT) {
            spawnTierBoss();
        }
    }

    // ==================== TRIEU HOI BOSS THEO 5 TANG ====================

    private void spawnTierBoss() {
        World world = portalLocation.getWorld();
        if (world == null) {
            return;
        }

        this.state = PortalState.BOSS_COMBAT;
        this.bossAbilityTickCounter = 0;
        this.abyssalPhase2Triggered = false;

        double levelFactor = 1.0 + ((portalDifficultyLevel - currentTier.getMinLevel()) * 0.03);
        double bossHp = Math.round(currentTier.getBaseBossHealth() * levelFactor);
        double bossDmg = currentTier.getBaseBossDamage() * levelFactor;

        Location bossLoc = portalLocation.clone().add(0.5, currentTier == PortalTier.TIER_4 ? 5.0 : 0.2, 0.5);
        LivingEntity boss;

        switch (currentTier) {
            case TIER_1 -> {
                Zombie chieftain = (Zombie) world.spawnEntity(bossLoc, EntityType.ZOMBIE);
                chieftain.setAdult();
                equipMob(chieftain, Material.GOLDEN_HELMET, Material.IRON_CHESTPLATE, Material.LEATHER_LEGGINGS, Material.LEATHER_BOOTS, Material.IRON_AXE);
                boss = chieftain;
            }
            case TIER_2 -> {
                WitherSkeleton necro = (WitherSkeleton) world.spawnEntity(bossLoc, EntityType.WITHER_SKELETON);
                equipMob(necro, Material.CHAINMAIL_HELMET, Material.DIAMOND_CHESTPLATE, Material.CHAINMAIL_LEGGINGS, Material.IRON_BOOTS, Material.NETHERITE_HOE);
                boss = necro;
            }
            case TIER_3 -> {
                WitherSkeleton titan = (WitherSkeleton) world.spawnEntity(bossLoc, EntityType.WITHER_SKELETON);
                equipMob(titan, Material.OBSIDIAN, Material.NETHERITE_CHESTPLATE, Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS, Material.NETHERITE_AXE);
                boss = titan;
                spawnObsidianCrystalPillars(world);
            }
            case TIER_4 -> {
                Phantom wyrm = (Phantom) world.spawnEntity(bossLoc, EntityType.PHANTOM);
                wyrm.setSize(6);
                boss = wyrm;
            }
            default -> {
                WitherSkeleton sovereign = (WitherSkeleton) world.spawnEntity(bossLoc, EntityType.WITHER_SKELETON);
                equipMob(sovereign, Material.NETHERITE_HELMET, Material.NETHERITE_CHESTPLATE, Material.NETHERITE_LEGGINGS, Material.NETHERITE_BOOTS, Material.NETHERITE_SWORD);
                boss = sovereign;
            }
        }

        boss.setRemoveWhenFarAway(false);
        CompatUtil.setBaseAttribute(boss, CompatUtil.maxHealthAttribute(), bossHp);
        boss.setHealth(bossHp);
        CompatUtil.setBaseAttribute(boss, CompatUtil.attackDamageAttribute(), bossDmg);
        if (currentTier != PortalTier.TIER_4) {
            CompatUtil.setBaseAttribute(boss, CompatUtil.movementSpeedAttribute(), 0.30 + (currentTier.getTierNumber() * 0.01));
        }

        plugin.getMobManager().registerPortalMob(boss, portalDifficultyLevel, currentTier.getBossDisplayName(), true);
        activeBossIds.add(boss.getUniqueId());

        BossBar.Color barColor = switch (currentTier) {
            case TIER_1 -> BossBar.Color.GREEN;
            case TIER_2 -> BossBar.Color.PURPLE;
            case TIER_3 -> BossBar.Color.YELLOW;
            case TIER_4 -> BossBar.Color.BLUE;
            case TIER_5 -> BossBar.Color.RED;
        };

        this.bossBar = BossBar.bossBar(
                ColorUtil.toComponent(currentTier.getBossDisplayName()),
                1.0f,
                barColor,
                BossBar.Overlay.NOTCHED_10
        );

        updateHologramText();
        updateBossBar();

        broadcast("&4&l⚠ ĐỢT QUÁI ĐÃ BỊ QUÉT SẠCH! " + currentTier.getBossDisplayName()
                + " &7(" + currentTier.getColorCode() + "Tầng " + currentTier.getTierNumber() + " - Lv." + portalDifficultyLevel + "&7) &cĐÃ GIÁNG LÂM!");
        if (currentTier == PortalTier.TIER_3) {
            broadcast("&d🛡 CƠ CHẾ ĐẶC BIỆT: &fObsidian Titan đang được bảo vệ bởi &d3 Trụ Tinh Thể &f(-90% sát thương)! Hãy đập vỡ hết 3 trụ quanh cổng!");
        }
        world.playSound(portalLocation, "entity.ender_dragon.growl", 1.5f, 0.85f);

        Particle explosionParticle = CompatUtil.resolveParticle(
                "EXPLOSION_EMITTER",
                CompatUtil.resolveParticle("EXPLOSION_HUGE", Particle.FLAME)
        );
        world.spawnParticle(explosionParticle, portalLocation.clone().add(0, 1, 0), 1);
    }

    private void spawnObsidianCrystalPillars(World world) {
        activeCrystalPillars.clear();
        double pillarHp = Math.round(90.0 + (portalDifficultyLevel * 2.0));

        for (int i = 0; i < 3; i++) {
            double angle = Math.toRadians(i * 120.0);
            int px = portalLocation.getBlockX() + (int) Math.round(Math.cos(angle) * 7.0);
            int pz = portalLocation.getBlockZ() + (int) Math.round(Math.sin(angle) * 7.0);
            int py = world.getHighestBlockYAt(px, pz) + 1;
            Location pLoc = new Location(world, px + 0.5, py, pz + 0.5);

            MagmaCube pillar = (MagmaCube) world.spawnEntity(pLoc, EntityType.MAGMA_CUBE);
            pillar.setSize(2);
            pillar.setAI(false);
            pillar.setRemoveWhenFarAway(false);
            CompatUtil.setBaseAttribute(pillar, CompatUtil.maxHealthAttribute(), pillarHp);
            pillar.setHealth(pillarHp);

            plugin.getMobManager().registerPortalMob(pillar, portalDifficultyLevel, "&d&l✦ Trụ Tinh Thể #" + (i + 1), true);
            activeCrystalPillars.add(pillar.getUniqueId());
        }
    }

    // ==================== KY NANG BOSS THEO 5 TANG ====================

    private void validateBossesAndCastSkills() {
        activeBossIds.removeIf(uuid -> {
            Entity e = Bukkit.getEntity(uuid);
            return e == null || e.isDead() || !e.isValid();
        });
        activeCrystalPillars.removeIf(uuid -> {
            Entity e = Bukkit.getEntity(uuid);
            return e == null || e.isDead() || !e.isValid();
        });
        activeMinionIds.removeIf(uuid -> {
            Entity e = Bukkit.getEntity(uuid);
            return e == null || e.isDead() || !e.isValid();
        });

        if (activeBossIds.isEmpty()) {
            rewardPortalCompletion();
            cleanupPortal();
            return;
        }

        // Giu Frost Wyrm bay lo lung tren cao de ne can chien
        if (currentTier == PortalTier.TIER_4) {
            keepFrostWyrmHovering();
        }

        updateBossBar();

        bossAbilityTickCounter++;
        int intervalTicks = (currentTier == PortalTier.TIER_5 && abyssalPhase2Triggered) ? 20 : 28; // 4s o Pha 2, ~5.6s binh thuong
        if (bossAbilityTickCounter >= intervalTicks) {
            bossAbilityTickCounter = 0;
            castTierBossSkill();
        }
    }

    private void keepFrostWyrmHovering() {
        LivingEntity wyrm = getFirstLivingBoss();
        if (wyrm == null || portalLocation == null) return;
        double targetY = portalLocation.getY() + 5.5;
        if (wyrm.getLocation().getY() < targetY - 1.0) {
            Vector vel = wyrm.getVelocity();
            vel.setY(0.32);
            wyrm.setVelocity(vel);
        }
    }

    private void castTierBossSkill() {
        LivingEntity boss = getFirstLivingBoss();
        if (boss == null || boss.getWorld() == null) {
            return;
        }
        List<Player> nearbyPlayers = getNearbyPlayers(boss.getLocation(), 20.0);
        if (nearbyPlayers.isEmpty()) {
            return;
        }

        switch (currentTier) {
            case TIER_1 -> castGoblinChieftainSkill(boss, nearbyPlayers);
            case TIER_2 -> castNecromancerLordSkill(boss, nearbyPlayers);
            case TIER_3 -> castObsidianTitanSkill(boss, nearbyPlayers);
            case TIER_4 -> castFrostWyrmSkill(boss, nearbyPlayers);
            case TIER_5 -> castAbyssalSovereignSkill(boss, nearbyPlayers);
        }
    }

    // --- TANG 1: GOBLIN CHIEFTAIN ---
    private void castGoblinChieftainSkill(LivingEntity boss, List<Player> players) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        if (rng.nextBoolean() || activeMinionIds.size() >= 4) {
            // Dap chuy tao song xung kich canh bao truoc 1.5s (30 ticks), gay lam cham
            Location center = boss.getLocation().clone();
            double radius = 5.5;
            notifyPlayers(players, "&e⚠ Goblin Chieftain đang giơ chùy! Tránh xa vòng vàng trong &c1.5s&e!");
            boss.getWorld().playSound(center, "entity.ravager.roar", 1.1f, 1.1f);

            scheduleRingTelegraph(center, radius, 30, Color.fromRGB(255, 195, 40), () -> {
                if (!boss.isValid() || boss.isDead()) return;
                World w = center.getWorld();
                if (w == null) return;
                w.playSound(center, "entity.generic.explode", 1.1f, 0.9f);
                w.spawnParticle(Particle.CRIT, center.clone().add(0, 0.5, 0), 40, 2.5, 0.4, 2.5, 0.15);
                PotionEffectType slow = CompatUtil.resolvePotionEffect("slowness", "SLOW");
                for (Player p : getNearbyPlayers(center, radius)) {
                    p.damage(7.0 + portalDifficultyLevel * 0.25, boss);
                    if (slow != null) p.addPotionEffect(new PotionEffect(slow, 70, 1));
                    p.setVelocity(p.getLocation().toVector().subtract(center.toVector()).normalize().multiply(0.9).setY(0.35));
                }
            });
        } else {
            // Goi 2-3 Goblin con
            int summonCount = rng.nextInt(2, 4);
            World w = boss.getWorld();
            w.playSound(boss.getLocation(), "entity.zombie.infect", 1.1f, 1.3f);
            notifyPlayers(players, "&2☠ Goblin Chieftain triệu hồi &a" + summonCount + " Goblin con&2!");
            for (int i = 0; i < summonCount; i++) {
                Location sLoc = boss.getLocation().clone().add(rng.nextDouble(-2.5, 2.5), 0.2, rng.nextDouble(-2.5, 2.5));
                Zombie mini = (Zombie) w.spawnEntity(sLoc, EntityType.ZOMBIE);
                mini.setBaby();
                mini.setRemoveWhenFarAway(false);
                equipMob(mini, Material.LEATHER_HELMET, null, null, null, Material.WOODEN_SWORD);
                double mHp = Math.round(18.0 + portalDifficultyLevel * 0.8);
                CompatUtil.setBaseAttribute(mini, CompatUtil.maxHealthAttribute(), mHp);
                mini.setHealth(mHp);
                plugin.getMobManager().registerPortalMob(mini, portalDifficultyLevel, "&aGoblin Con", false);
                activeMinionIds.add(mini.getUniqueId());
            }
        }
    }

    // --- TANG 2: NECROMANCER LORD ---
    private void castNecromancerLordSkill(LivingEntity boss, List<Player> players) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        int roll = rng.nextInt(3);

        if (roll == 0) {
            // Ban cau bong toi (WitherSkull khong pha block)
            Player target = players.get(rng.nextInt(players.size()));
            Vector dir = target.getEyeLocation().toVector().subtract(boss.getEyeLocation().toVector()).normalize();
            WitherSkull skull = boss.launchProjectile(WitherSkull.class, dir.multiply(1.35));
            skull.setCharged(false);
            skull.setYield(0.0f);
            skull.setIsIncendiary(false);
            skull.getPersistentDataContainer().set(bossProjectileKey, PersistentDataType.BYTE, (byte) 1);
            boss.getWorld().playSound(boss.getLocation(), "entity.wither.shoot", 1.1f, 0.9f);
            target.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&5☠ Necromancer Lord bắn &dCầu Bóng Tối &5về phía bạn!"));
        } else if (roll == 1) {
            // Ve vong tron doc canh bao truoc 1.5s (30 ticks)
            Player target = players.get(rng.nextInt(players.size()));
            Location center = target.getLocation().clone();
            double radius = 4.2;
            notifyPlayers(players, "&2⚠ Necromancer Lord đang vẽ &aVòng Tròn Độc&2! Né ra trong &c1.5s&2!");
            boss.getWorld().playSound(center, "entity.evoker.cast_spell", 1.1f, 0.8f);

            scheduleRingTelegraph(center, radius, 30, Color.fromRGB(95, 220, 75), () -> {
                if (!boss.isValid() || boss.isDead()) return;
                World w = center.getWorld();
                if (w == null) return;
                w.playSound(center, "entity.splash_potion.break", 1.2f, 0.75f);
                w.spawnParticle(Particle.WITCH, center.clone().add(0, 0.5, 0), 35, 1.8, 0.5, 1.8, 0.05);

                PotionEffectType poison = CompatUtil.resolvePotionEffect("poison", "POISON");
                AreaEffectCloud cloud = w.spawn(center, AreaEffectCloud.class, c -> {
                    c.setRadius((float) radius);
                    c.setDuration(80);
                    c.setColor(Color.fromRGB(80, 200, 60));
                    if (poison != null) c.addCustomEffect(new PotionEffect(poison, 80, 1), true);
                    c.setSource(boss);
                });
                if (!cloud.isValid()) cloud.remove();

                for (Player p : getNearbyPlayers(center, radius)) {
                    p.damage(8.5 + portalDifficultyLevel * 0.25, boss);
                    if (poison != null) p.addPotionEffect(new PotionEffect(poison, 80, 1));
                }
            });
        } else {
            // Hoi sinh quai de da chet
            if (activeMinionIds.size() >= 4) {
                return;
            }
            int reviveCount = Math.min(3, Math.max(2, deadMinionGraveCount));
            deadMinionGraveCount = 0;
            World w = boss.getWorld();
            w.playSound(boss.getLocation(), "entity.evoker.prepare_summon", 1.2f, 0.85f);
            w.spawnParticle(Particle.SOUL, boss.getLocation().add(0, 1.2, 0), 30, 1.5, 0.8, 1.5, 0.05);
            notifyPlayers(players, "&5☠ Necromancer Lord thi triển &dHồi Sinh Tử Linh &5gọi dậy " + reviveCount + " quái đệ!");

            for (int i = 0; i < reviveCount; i++) {
                Location sLoc = boss.getLocation().clone().add(rng.nextDouble(-3.0, 3.0), 0.2, rng.nextDouble(-3.0, 3.0));
                LivingEntity revived = (i % 2 == 0)
                        ? (LivingEntity) w.spawnEntity(sLoc, EntityType.SKELETON)
                        : (LivingEntity) w.spawnEntity(sLoc, EntityType.ZOMBIE);
                revived.setRemoveWhenFarAway(false);
                double rHp = Math.round(32.0 + portalDifficultyLevel * 1.1);
                CompatUtil.setBaseAttribute(revived, CompatUtil.maxHealthAttribute(), rHp);
                revived.setHealth(rHp);
                plugin.getMobManager().registerPortalMob(revived, portalDifficultyLevel, "&5Tử Linh Hồi Sinh", false);
                activeMinionIds.add(revived.getUniqueId());
            }
        }
    }

    // --- TANG 3: OBSIDIAN TITAN ---
    private void castObsidianTitanSkill(LivingEntity boss, List<Player> players) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        if (rng.nextBoolean()) {
            // Cau lua dung nham
            Player target = players.get(rng.nextInt(players.size()));
            Vector dir = target.getEyeLocation().toVector().subtract(boss.getEyeLocation().toVector()).normalize();
            Fireball fb = boss.launchProjectile(Fireball.class, dir.multiply(1.3));
            fb.setYield(0.0f);
            fb.setIsIncendiary(false);
            fb.getPersistentDataContainer().set(bossProjectileKey, PersistentDataType.BYTE, (byte) 1);
            boss.getWorld().playSound(boss.getLocation(), "entity.blaze.shoot", 1.2f, 0.7f);
        } else {
            // Chan dong dung nham canh bao 1.5s
            Location center = boss.getLocation().clone();
            double radius = 6.0;
            notifyPlayers(players, "&6⚠ Obsidian Titan sắp đập đất dung nham! Né vòng cam trong &c1.5s&6!");
            scheduleRingTelegraph(center, radius, 30, Color.fromRGB(255, 110, 20), () -> {
                if (!boss.isValid() || boss.isDead()) return;
                World w = center.getWorld();
                if (w == null) return;
                w.playSound(center, "entity.generic.explode", 1.3f, 0.65f);
                w.spawnParticle(Particle.LAVA, center.clone().add(0, 0.5, 0), 30, 2.5, 0.5, 2.5, 0.08);
                for (Player p : getNearbyPlayers(center, radius)) {
                    p.damage(12.0 + portalDifficultyLevel * 0.25, boss);
                    p.setFireTicks(Math.max(p.getFireTicks(), 80));
                    p.setVelocity(new Vector(0, 0.65, 0));
                }
            });
        }
    }

    // --- TANG 4: FROST WYRM ---
    private void castFrostWyrmSkill(LivingEntity boss, List<Player> players) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        if (rng.nextBoolean()) {
            // Phun hoi tho bang hinh non canh bao hat tuyet truoc 1.2s (24 ticks)
            Player target = players.get(rng.nextInt(players.size()));
            Location origin = boss.getEyeLocation().clone();
            Vector dir = target.getEyeLocation().toVector().subtract(origin.toVector()).normalize();
            double coneLength = 14.0;
            double maxSpread = 3.5;

            notifyPlayers(players, "&b⚠ Frost Wyrm đang hít hơi băng! Tránh khỏi vùng tuyết hình nón!");
            boss.getWorld().playSound(origin, "entity.ender_dragon.growl", 1.1f, 1.4f);

            BukkitTask task = new BukkitRunnable() {
                int step = 0;

                @Override
                public void run() {
                    if (!boss.isValid() || boss.isDead() || state != PortalState.BOSS_COMBAT) {
                        cancel();
                        return;
                    }
                    World w = origin.getWorld();
                    if (w == null) { cancel(); return; }

                    step += 4;
                    // Ve hinh non canh bao
                    for (double d = 1.5; d <= coneLength; d += 1.5) {
                        double r = (d / coneLength) * maxSpread;
                        Location p = origin.clone().add(dir.clone().multiply(d));
                        w.spawnParticle(Particle.SNOWFLAKE, p, 6, r * 0.4, r * 0.3, r * 0.4, 0.02);
                    }

                    if (step >= 24) {
                        w.playSound(origin, "block.glass.break", 1.3f, 0.7f);
                        PotionEffectType slow = CompatUtil.resolvePotionEffect("slowness", "SLOW");
                        for (double d = 1.5; d <= coneLength; d += 1.2) {
                            double r = (d / coneLength) * maxSpread;
                            Location p = origin.clone().add(dir.clone().multiply(d));
                            w.spawnParticle(Particle.BLOCK, p, 10, r * 0.4, r * 0.3, r * 0.4, 0.0, Material.PACKED_ICE.createBlockData());
                        }
                        for (Player p : getNearbyPlayers(origin, coneLength + 1.0)) {
                            Vector toP = p.getEyeLocation().toVector().subtract(origin.toVector());
                            double dist = toP.length();
                            if (dist > 0.5 && dist <= coneLength && toP.normalize().dot(dir) >= 0.80) {
                                p.damage(13.0 + portalDifficultyLevel * 0.22, boss);
                                if (slow != null) p.addPotionEffect(new PotionEffect(slow, 70, 2));
                            }
                        }
                        cancel();
                    }
                }
            }.runTaskTimer(plugin, 0L, 4L);
            activeSkillTasks.add(task);
        } else {
            // Bao tuyet lam cham toan vung cong (5 giay)
            notifyPlayers(players, "&b❄ Frost Wyrm triệu hồi &fBão Tuyết Đỉnh Tuyết &blàm chậm toàn vùng cổng!");
            portalLocation.getWorld().playSound(portalLocation, "weather.rain.above", 1.2f, 0.8f);
            PotionEffectType slow = CompatUtil.resolvePotionEffect("slowness", "SLOW");

            BukkitTask blizzard = new BukkitRunnable() {
                int ticks = 0;

                @Override
                public void run() {
                    if (!boss.isValid() || boss.isDead() || state != PortalState.BOSS_COMBAT || ticks >= 100) {
                        cancel();
                        return;
                    }
                    World w = portalLocation.getWorld();
                    if (w == null) { cancel(); return; }

                    w.spawnParticle(Particle.SNOWFLAKE, portalLocation.clone().add(0, 4.5, 0), 65, 8.0, 2.5, 8.0, 0.06);
                    if (ticks % 20 == 0) {
                        for (Player p : getNearbyPlayers(portalLocation, 14.0)) {
                            if (slow != null) p.addPotionEffect(new PotionEffect(slow, 40, 1));
                            p.damage(4.0, boss);
                        }
                    }
                    ticks += 10;
                }
            }.runTaskTimer(plugin, 0L, 10L);
            activeSkillTasks.add(blizzard);
        }
    }

    // --- TANG 5: ABYSSAL SOVEREIGN (2 PHA) ---
    public void checkBossPhaseTransition(LivingEntity boss) {
        if (state != PortalState.BOSS_COMBAT || currentTier != PortalTier.TIER_5 || abyssalPhase2Triggered) {
            return;
        }
        if (!activeBossIds.contains(boss.getUniqueId())) {
            return;
        }
        double maxHp = CompatUtil.getMaxHealth(boss);
        if (boss.getHealth() > maxHp * 0.50) {
            return;
        }

        abyssalPhase2Triggered = true;

        // Hoi 15% mau toi da + tang toc + no hat do den
        double heal = maxHp * 0.15;
        boss.setHealth(Math.min(maxHp, boss.getHealth() + heal));
        CompatUtil.setBaseAttribute(boss, CompatUtil.movementSpeedAttribute(), 0.42);
        PotionEffectType speed = CompatUtil.resolvePotionEffect("speed", "SPEED");
        if (speed != null) {
            boss.addPotionEffect(new PotionEffect(speed, 20 * 120, 1));
        }

        World w = boss.getWorld();
        Location loc = boss.getLocation().add(0, 1.0, 0);
        w.playSound(loc, "entity.wither.spawn", 1.5f, 0.7f);
        w.spawnParticle(Particle.DUST, loc, 60, 2.2, 1.5, 2.2, 0.0, new Particle.DustOptions(Color.fromRGB(220, 15, 25), 1.8f));
        w.spawnParticle(Particle.DUST, loc, 60, 2.2, 1.5, 2.2, 0.0, new Particle.DustOptions(Color.fromRGB(15, 10, 20), 1.8f));

        broadcast("&4&l☠ ABYSSAL SOVEREIGN BƯỚC VÀO PHA 2: CUỒNG NỘ VỰC THẲM! &c(+15% Máu, Tăng Tốc, Đòn Diện Rộng Chết Người!)");
        for (Player p : getNearbyPlayers(loc, 24.0)) {
            p.showTitle(Title.title(
                    ColorUtil.toComponent("&4&l☠ PHA 2: CUỒNG NỘ ☠"),
                    ColorUtil.toComponent("&cChuẩn bị dùng &bLướt (Nhảy 2 lần) &cđể né đòn đỏ!"),
                    Title.Times.times(Duration.ofMillis(200), Duration.ofSeconds(3), Duration.ofMillis(400))
            ));
        }
    }

    private void castAbyssalSovereignSkill(LivingEntity boss, List<Player> players) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        Player target = players.get(rng.nextInt(players.size()));

        if (!abyssalPhase2Triggered) {
            // PHA 1: Chem song kiem tam xa + Dich chuyen ap sat
            if (rng.nextBoolean()) {
                castAbyssalSwordWave(boss, target);
            } else {
                // Dich chuyen ap sat sau lung muc tieu
                World w = boss.getWorld();
                w.spawnParticle(Particle.PORTAL, boss.getLocation().add(0, 1, 0), 30, 0.4, 0.7, 0.4, 0.15);
                Vector back = target.getLocation().getDirection().setY(0).normalize().multiply(-1.8);
                Location blinkLoc = target.getLocation().clone().add(back);
                boss.teleport(blinkLoc);
                w.playSound(blinkLoc, "entity.enderman.teleport", 1.3f, 0.75f);
                w.spawnParticle(Particle.SWEEP_ATTACK, target.getLocation().add(0, 1, 0), 3, 0.5, 0.3, 0.5, 0.0);
                target.damage(14.0 + portalDifficultyLevel * 0.2, boss);
                target.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&4☠ Abyssal Sovereign dịch chuyển áp sát chém trúng bạn!"));
            }
        } else {
            // PHA 2: Don dien rong canh bao do ruc 1.5s buoc dung ky nang Luot de ne, xen ke song kiem
            if (rng.nextDouble() < 0.65) {
                Location center = boss.getLocation().clone();
                double radius = 7.5;
                for (Player p : getNearbyPlayers(center, 18.0)) {
                    p.showTitle(Title.title(
                            ColorUtil.toComponent("&4&l⚠ NGUY HIỂM CỰC ĐỘ ⚠"),
                            ColorUtil.toComponent("&eDùng &bLướt (Nhảy 2 lần) &era khỏi vòng ĐỎ ngay!"),
                            Title.Times.times(Duration.ofMillis(100), Duration.ofMillis(1400), Duration.ofMillis(200))
                    ));
                }
                boss.getWorld().playSound(center, "entity.warden.sonic_charge", 1.3f, 0.9f);

                scheduleRingTelegraph(center, radius, 30, Color.fromRGB(255, 15, 15), () -> {
                    if (!boss.isValid() || boss.isDead()) return;
                    World w = center.getWorld();
                    if (w == null) return;
                    w.playSound(center, "entity.warden.sonic_boom", 1.4f, 0.8f);
                    w.spawnParticle(Particle.DUST, center.clone().add(0, 1, 0), 80, 3.5, 1.0, 3.5, 0.0, new Particle.DustOptions(Color.fromRGB(255, 10, 10), 2.0f));
                    w.spawnParticle(Particle.DUST, center.clone().add(0, 1, 0), 60, 3.5, 1.0, 3.5, 0.0, new Particle.DustOptions(Color.fromRGB(10, 5, 15), 2.0f));

                    PotionEffectType wither = CompatUtil.resolvePotionEffect("wither", "WITHER");
                    for (Player p : getNearbyPlayers(center, radius)) {
                        p.damage(26.0 + portalDifficultyLevel * 0.25, boss);
                        if (wither != null) p.addPotionEffect(new PotionEffect(wither, 100, 1));
                        Vector push = p.getLocation().toVector().subtract(center.toVector());
                        if (push.lengthSquared() < 0.01) push = new Vector(0, 0, 1);
                        p.setVelocity(push.normalize().multiply(1.4).setY(0.75));
                    }
                });
            } else {
                castAbyssalSwordWave(boss, target);
            }
        }
    }

    private void castAbyssalSwordWave(LivingEntity boss, Player target) {
        World w = boss.getWorld();
        Location origin = boss.getEyeLocation().clone();
        Vector dir = target.getEyeLocation().toVector().subtract(origin.toVector()).normalize();
        w.playSound(origin, "entity.player.attack.sweep", 1.3f, 0.7f);

        Set<UUID> hit = new HashSet<>();
        for (double d = 1.0; d <= 14.0; d += 0.7) {
            Location pt = origin.clone().add(dir.clone().multiply(d));
            w.spawnParticle(Particle.DRAGON_BREATH, pt, 3, 0.15, 0.15, 0.15, 0.01);
            if (((int) d) % 2 == 0) {
                w.spawnParticle(Particle.SWEEP_ATTACK, pt, 1, 0.0, 0.0, 0.0, 0.0);
            }
            for (Player p : getNearbyPlayers(pt, 1.6)) {
                if (hit.add(p.getUniqueId())) {
                    p.damage(15.0 + portalDifficultyLevel * 0.2, boss);
                }
            }
        }
    }

    private void scheduleRingTelegraph(Location center, double radius, int durationTicks, Color color, Runnable onDetonate) {
        Particle.DustOptions dust = new Particle.DustOptions(color, 1.4f);
        BukkitTask task = new BukkitRunnable() {
            int elapsed = 0;

            @Override
            public void run() {
                if (state != PortalState.BOSS_COMBAT || center.getWorld() == null) {
                    cancel();
                    return;
                }
                World w = center.getWorld();
                for (int i = 0; i < 36; i++) {
                    double rad = Math.toRadians(i * 10.0);
                    Location pt = center.clone().add(Math.cos(rad) * radius, 0.25, Math.sin(rad) * radius);
                    w.spawnParticle(Particle.DUST, pt, 1, 0.0, 0.0, 0.0, 0.0, dust);
                }
                elapsed += 5;
                if (elapsed >= durationTicks) {
                    onDetonate.run();
                    cancel();
                }
            }
        }.runTaskTimer(plugin, 0L, 5L);
        activeSkillTasks.add(task);
    }

    // ==================== HELPER & QUAN LY TRANG THAI ====================

    private LivingEntity getFirstLivingBoss() {
        for (UUID id : activeBossIds) {
            Entity e = Bukkit.getEntity(id);
            if (e instanceof LivingEntity le && !le.isDead() && le.isValid()) {
                return le;
            }
        }
        return null;
    }

    private List<Player> getNearbyPlayers(Location center, double radius) {
        if (center.getWorld() == null) return List.of();
        double rSq = radius * radius;
        List<Player> list = new ArrayList<>();
        for (Player p : center.getWorld().getPlayers()) {
            if (!p.isDead() && p.getLocation().distanceSquared(center) <= rSq) {
                list.add(p);
            }
        }
        return list;
    }

    private void notifyPlayers(List<Player> players, String msg) {
        Component comp = ColorUtil.toComponent(plugin.getPrefix() + msg);
        for (Player p : players) {
            p.sendMessage(comp);
        }
    }

    private void updateBossBar() {
        if (bossBar == null || activeBossIds.isEmpty() || portalLocation == null) {
            return;
        }

        double totalMaxHp = 0.0;
        double totalCurHp = 0.0;
        int aliveCount = 0;

        for (UUID id : activeBossIds) {
            Entity entity = Bukkit.getEntity(id);
            if (entity instanceof LivingEntity boss && !boss.isDead() && boss.isValid()) {
                totalMaxHp += Math.max(1.0, CompatUtil.getMaxHealth(boss));
                totalCurHp += Math.max(0.0, boss.getHealth());
                aliveCount++;
            }
        }

        if (aliveCount == 0 || totalMaxHp <= 0.0) {
            return;
        }

        float progress = (float) Math.max(0.0, Math.min(1.0, totalCurHp / totalMaxHp));
        String extra = "";
        if (currentTier == PortalTier.TIER_3 && !activeCrystalPillars.isEmpty()) {
            extra = " &d[🛡 Trụ: " + activeCrystalPillars.size() + "/3]";
        } else if (currentTier == PortalTier.TIER_5 && abyssalPhase2Triggered) {
            extra = " &4[PHA 2]";
        }

        bossBar.name(ColorUtil.toComponent(
                currentTier.getBossDisplayName() + extra + " &7(&c" + (int) Math.ceil(totalCurHp) + "/" + (int) Math.ceil(totalMaxHp) + " HP&7)"
        ));
        bossBar.progress(progress);

        for (Player player : Bukkit.getOnlinePlayers()) {
            boolean shouldSee = player.getWorld().equals(portalLocation.getWorld())
                    && (participants.contains(player.getUniqueId())
                    || player.getLocation().distanceSquared(portalLocation) <= 6400.0);

            if (shouldSee) {
                if (bossBarViewers.add(player.getUniqueId())) {
                    player.showBossBar(bossBar);
                }
            } else if (bossBarViewers.remove(player.getUniqueId())) {
                player.hideBossBar(bossBar);
            }
        }
    }

    public boolean isBossProjectile(Entity entity) {
        return entity != null && entity.getPersistentDataContainer().has(bossProjectileKey, PersistentDataType.BYTE);
    }

    public boolean isPortalMob(UUID uuid) {
        return activeWaveMobs.contains(uuid)
                || activeBossIds.contains(uuid)
                || activeMinionIds.contains(uuid)
                || activeCrystalPillars.contains(uuid);
    }

    public boolean isWaveMob(UUID uuid) {
        return activeWaveMobs.contains(uuid);
    }

    public boolean isBoss(UUID uuid) {
        return activeBossIds.contains(uuid);
    }

    public boolean isCrystalPillar(UUID uuid) {
        return activeCrystalPillars.contains(uuid);
    }

    public boolean hasActiveCrystalPillars() {
        return !activeCrystalPillars.isEmpty();
    }

    public int getAliveCrystalPillarCount() {
        return activeCrystalPillars.size();
    }

    public boolean shouldReduceBossDamage(UUID entityUuid) {
        return state == PortalState.BOSS_COMBAT
                && currentTier == PortalTier.TIER_3
                && activeBossIds.contains(entityUuid)
                && !activeCrystalPillars.isEmpty();
    }

    public void recordParticipant(Player player, double damageDealt) {
        if (state == PortalState.WAVE_COMBAT || state == PortalState.BOSS_COMBAT) {
            UUID uuid = player.getUniqueId();
            participants.add(uuid);
            if (damageDealt > 0.0) {
                damageContribution.merge(uuid, damageDealt, Double::sum);
            }
        }
    }

    public double calculateEliteExpReward(int mobLevel) {
        double base = plugin.getConfig().getDouble("leveling.portal-elite-exp-base", 18.0);
        double perLv = plugin.getConfig().getDouble("leveling.portal-elite-exp-per-level", 2.5);
        return Math.round((base + mobLevel * perLv) * 10.0) / 10.0;
    }

    public double calculateBossExpReward(int bossLevel) {
        double base = plugin.getConfig().getDouble("leveling.portal-boss-exp-base", 30.0);
        double perLv = plugin.getConfig().getDouble("leveling.portal-boss-exp-per-level", 5.5);
        double multiplier = plugin.getConfig().getDouble("leveling.portal-boss-exp-multiplier", 1.30);
        return Math.round((base + bossLevel * perLv) * multiplier * 10.0) / 10.0;
    }

    public void handleEntityDeath(LivingEntity entity) {
        UUID uuid = entity.getUniqueId();
        int entityLevel = plugin.getMobManager().getMobLevel(entity);

        if (activeCrystalPillars.remove(uuid)) {
            if (entity.getKiller() != null) {
                participants.add(entity.getKiller().getUniqueId());
            }
            entity.getWorld().playSound(entity.getLocation(), "block.amethyst_block.break", 1.4f, 0.7f);
            updateHologramText();
            updateBossBar();
            if (activeCrystalPillars.isEmpty()) {
                broadcast("&a&l💥 TOÀN BỘ 3 TRỤ TINH THỂ ĐÃ BỊ PHÁ HỦY! &eGiáp giảm 90% sát thương của Obsidian Titan đã sụp đổ!");
            } else {
                broadcast("&d✦ Đã phá hủy 1 Trụ Tinh Thể! Còn lại &e" + activeCrystalPillars.size() + "/3 &dtrụ!");
            }
            return;
        }

        if (activeMinionIds.remove(uuid)) {
            deadMinionGraveCount++;
            return;
        }

        if (activeWaveMobs.remove(uuid)) {
            deadMinionGraveCount++;
            if (entity.getKiller() != null) {
                participants.add(entity.getKiller().getUniqueId());
            }
            updateHologramText();
            if (activeWaveMobs.isEmpty() && state == PortalState.WAVE_COMBAT) {
                spawnTierBoss();
            }
            return;
        }

        if (activeBossIds.remove(uuid)) {
            if (entity.getKiller() != null) {
                participants.add(entity.getKiller().getUniqueId());
            }

            double bossExp = calculateBossExpReward(entityLevel);
            distributeBossKillExp(bossExp, entityLevel);

            if (activeBossIds.isEmpty()) {
                rewardPortalCompletion();
                cleanupPortal();
            } else {
                updateHologramText();
                updateBossBar();
            }
        }
    }

    private void distributeBossKillExp(double totalBossExp, int bossLevel) {
        List<Player> onlineParticipants = new ArrayList<>();
        for (UUID id : participants) {
            Player p = Bukkit.getPlayer(id);
            if (p != null && p.isOnline()) {
                onlineParticipants.add(p);
            }
        }
        if (onlineParticipants.isEmpty()) {
            return;
        }

        double share = onlineParticipants.size() == 1
                ? totalBossExp
                : Math.max(totalBossExp * 0.65, totalBossExp / onlineParticipants.size());
        share = Math.round(share * 10.0) / 10.0;

        for (Player p : onlineParticipants) {
            plugin.getPlayerDataManager().addExp(p, share);
            plugin.getQuestManager().recordPortalBossClear(p);
            p.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&aHạ gục Boss " + currentTier.getBossDisplayName()
                            + " &cLv." + bossLevel + "&a! Nhận được &e+"
                            + ColorUtil.formatDecimal(share) + " EXP&a!"
            ));
        }
    }

    private void rewardPortalCompletion() {
        int rewardPoints = plugin.getConfig().getInt("portal.boss-reward-skill-points", 2)
                + (currentTier.getTierNumber() >= 4 ? 1 : 0);

        broadcast("&6&l★ CÁNH CỔNG TẦNG " + currentTier.getTierNumber() + " (" + currentTier.getZoneName() + ") ĐÃ BỊ CHINH PHỤC! ★");
        broadcast("&aTất cả chiến binh tham gia nhận thưởng &b+" + rewardPoints + " Điểm Kỹ Năng&a!");

        for (UUID participantId : participants) {
            Player player = Bukkit.getPlayer(participantId);
            if (player == null || !player.isOnline()) {
                continue;
            }
            PlayerProfile profile = plugin.getPlayerDataManager().getProfile(participantId);
            profile.addSkillPoints(rewardPoints);
            plugin.getPlayerDataManager().saveProfile(profile);
            plugin.getScoreboardManager().updatePlayer(player);

            player.playSound(player.getLocation(), "ui.toast.challenge_complete", 1.0f, 1.0f);
        }
    }

    public void cleanupPortal() {
        cancelVisualTask();

        for (BukkitTask t : activeSkillTasks) {
            if (t != null && !t.isCancelled()) {
                t.cancel();
            }
        }
        activeSkillTasks.clear();

        if (hologramUuid != null) {
            Entity holo = Bukkit.getEntity(hologramUuid);
            if (holo != null) {
                holo.remove();
            }
            hologramUuid = null;
        }

        removeEntities(activeWaveMobs);
        removeEntities(activeBossIds);
        removeEntities(activeMinionIds);
        removeEntities(activeCrystalPillars);

        if (bossBar != null) {
            for (UUID viewerId : bossBarViewers) {
                Player p = Bukkit.getPlayer(viewerId);
                if (p != null) {
                    p.hideBossBar(bossBar);
                }
            }
            bossBarViewers.clear();
            bossBar = null;
        }

        if (ticketedChunk != null) {
            ticketedChunk.removePluginChunkTicket(plugin);
            ticketedChunk = null;
        }

        participants.clear();
        damageContribution.clear();
        portalLocation = null;
        abyssalPhase2Triggered = false;
        deadMinionGraveCount = 0;
        state = PortalState.NONE;
    }

    private void removeEntities(Set<UUID> ids) {
        for (UUID id : ids) {
            Entity e = Bukkit.getEntity(id);
            if (e != null && !e.isDead()) {
                e.remove();
            }
        }
        ids.clear();
    }

    private void cancelVisualTask() {
        if (visualAndCheckTask != null && !visualAndCheckTask.isCancelled()) {
            visualAndCheckTask.cancel();
            visualAndCheckTask = null;
        }
    }

    private World resolveMainWorld() {
        String configuredName = plugin.getConfig().getString("portal.world-name", "");
        if (configuredName != null && !configuredName.isBlank()) {
            World w = Bukkit.getWorld(configuredName.trim());
            if (w != null) {
                return w;
            }
        }
        for (World world : Bukkit.getWorlds()) {
            if (world.getEnvironment() == World.Environment.NORMAL) {
                return world;
            }
        }
        return Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
    }

    private void broadcast(String message) {
        Component comp = ColorUtil.toComponent(plugin.getPrefix() + message);
        Bukkit.getServer().sendMessage(comp);
    }

    public void shutdown() {
        if (countdownTask != null && !countdownTask.isCancelled()) {
            countdownTask.cancel();
        }
        cleanupPortal();
    }
}
