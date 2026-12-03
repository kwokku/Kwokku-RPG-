package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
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

    private BukkitTask countdownTask;
    private BukkitTask visualAndCheckTask;

    private int secondsUntilNextPortal;
    private PortalState state = PortalState.NONE;

    private Location portalLocation;
    private Chunk ticketedChunk;
    private UUID hologramUuid;
    private int portalRemainingSeconds;
    private double vortexAngle = 0.0;

    private final Set<UUID> activeWaveMobs = new HashSet<>();
    private final Set<UUID> participants = new HashSet<>();
    private UUID activeBossUuid;
    private BossBar bossBar;
    private final Set<UUID> bossBarViewers = new HashSet<>();

    public PortalManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        this.secondsUntilNextPortal = Math.max(60, plugin.getConfig().getInt("portal.interval-seconds", 1800));
    }

    public void startScheduler() {
        this.countdownTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tickOneSecond, 20L, 20L);
    }

    private void tickOneSecond() {
        secondsUntilNextPortal--;
        if (secondsUntilNextPortal <= 0) {
            secondsUntilNextPortal = Math.max(60, plugin.getConfig().getInt("portal.interval-seconds", 1800));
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
        this.secondsUntilNextPortal = Math.max(60, plugin.getConfig().getInt("portal.interval-seconds", 1800));
        for (Player online : Bukkit.getOnlinePlayers()) {
            plugin.getScoreboardManager().updatePlayer(online);
        }
    }

    /**
     * Lenh Admin /spawngate: Mo cong ngay truoc mat Admin (bam mat dat bang getHighestBlockYAt + 1),
     * bat dau trieu hoi dot quai tinh nhue + Boss ngay lap tuc va reset dong ho 30 phut.
     */
    public void spawnGateImmediateForAdmin(Player admin) {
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
        initializePortalAt(gateLoc);

        broadcast("&5&l✦ ADMIN " + admin.getName().toUpperCase(Locale.ROOT) + " ĐÃ TRIỆU HỒI CÁNH CỔNG HƯ KHÔNG! ✦");
        broadcast("&fTọa độ: &eX: " + gateLoc.getBlockX()
                + " &7| &eY: " + gateLoc.getBlockY()
                + " &7| &eZ: " + gateLoc.getBlockZ()
                + " &7(Thế giới: &b" + world.getName() + "&7)");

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

        initializePortalAt(chosen);

        broadcast("&5&l✦ SỰ KIỆN CÁNH CỔNG HƯ KHÔNG ĐÃ XUẤT HIỆN! ✦");
        broadcast("&fTọa độ: &eX: " + chosen.getBlockX()
                + " &7| &eY: " + chosen.getBlockY()
                + " &7| &eZ: " + chosen.getBlockZ()
                + " &7(Thế giới: &b" + targetWorld.getName() + "&7)");
        broadcast("&7Hãy di chuyển tới đó trong vòng &c5 phút &7để khiêu chiến tinh nhuệ và Boss!");

        for (Player online : Bukkit.getOnlinePlayers()) {
            online.playSound(online.getLocation(), "block.end_portal.spawn", 0.8f, 1.0f);
        }
    }

    private void initializePortalAt(Location location) {
        this.portalLocation = location;
        this.ticketedChunk = location.getChunk();
        this.ticketedChunk.addPluginChunkTicket(plugin);
        this.state = PortalState.WAITING_FOR_PLAYER;
        this.portalRemainingSeconds = plugin.getConfig().getInt("portal.idle-duration-seconds", 300);
        this.vortexAngle = 0.0;
        this.participants.clear();
        this.activeWaveMobs.clear();
        this.activeBossUuid = null;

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

        String text;
        if (state == PortalState.WAITING_FOR_PLAYER) {
            int mins = Math.max(0, portalRemainingSeconds) / 60;
            int secs = Math.max(0, portalRemainingSeconds) % 60;
            String timeStr = String.format(Locale.US, "%02d:%02d", mins, secs);
            text = "&5&l✦ CÁNH CỔNG HƯ KHÔNG ✦\n&eBước vào để triệu hồi Quái & Boss!\n&7Tự đóng sau: &c" + timeStr;
        } else if (state == PortalState.WAVE_COMBAT) {
            text = "&5&l✦ CÁNH CỔNG ĐANG MỞ ✦\n&cĐợt Tinh Nhuệ còn lại: &e" + activeWaveMobs.size();
        } else {
            text = "&4&l☠ BOSS CUỐI ĐÃ XUẤT HIỆN ☠\n&cHãy tiêu diệt Chúa Tể Cánh Cổng!";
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

            if (state == PortalState.WAITING_FOR_PLAYER) {
                checkPlayerEnterPortal();
            } else if (state == PortalState.WAVE_COMBAT) {
                validateWaveMobs();
            } else if (state == PortalState.BOSS_COMBAT) {
                updateBossBar();
            }
        }, 0L, 4L);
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

        broadcast("&d&l" + triggerPlayer.getName() + " &fđã kích hoạt Cánh Cổng! &cĐợt Quái Tinh Nhuệ đang tràn ra!");
        portalLocation.getWorld().playSound(portalLocation, "entity.wither.spawn", 1.0f, 1.2f);

        spawnEliteWave();
        updateHologramText();
    }

    private void spawnEliteWave() {
        World world = portalLocation.getWorld();
        if (world == null) {
            return;
        }

        int count = Math.max(1, plugin.getConfig().getInt("portal.elite-mob-count", 6));
        double eliteHp = plugin.getConfig().getDouble("portal.elite-health", 40.0);
        double eliteDmg = plugin.getConfig().getDouble("portal.elite-damage", 6.0);
        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 / count) * i;
            double dist = random.nextDouble(2.5, 5.5);
            int mx = portalLocation.getBlockX() + (int) Math.round(Math.cos(angle) * dist);
            int mz = portalLocation.getBlockZ() + (int) Math.round(Math.sin(angle) * dist);
            int my = world.getHighestBlockYAt(mx, mz) + 1;

            Location spawnLoc = new Location(world, mx + 0.5, my, mz + 0.5);
            boolean archer = (i % 3 == 0);
            EntityType type = archer ? EntityType.SKELETON : EntityType.ZOMBIE;

            LivingEntity mob = (LivingEntity) world.spawnEntity(spawnLoc, type);
            mob.customName(ColorUtil.toComponent(archer ? "&5&lCung Thủ Hư Không" : "&c&lChiến Binh Hư Không"));
            mob.setCustomNameVisible(true);
            mob.setRemoveWhenFarAway(false);

            CompatUtil.setBaseAttribute(mob, CompatUtil.maxHealthAttribute(), eliteHp);
            mob.setHealth(eliteHp);
            CompatUtil.setBaseAttribute(mob, CompatUtil.attackDamageAttribute(), eliteDmg);

            EntityEquipment eq = mob.getEquipment();
            if (eq != null) {
                eq.setHelmet(new ItemStack(Material.IRON_HELMET));
                eq.setChestplate(new ItemStack(Material.CHAINMAIL_CHESTPLATE));
                if (mob instanceof Zombie) {
                    eq.setItemInMainHand(new ItemStack(Material.IRON_SWORD));
                } else if (mob instanceof Skeleton) {
                    eq.setItemInMainHand(new ItemStack(Material.BOW));
                }
                eq.setHelmetDropChance(0.0f);
                eq.setChestplateDropChance(0.0f);
                eq.setItemInMainHandDropChance(0.0f);
            }

            activeWaveMobs.add(mob.getUniqueId());
        }
    }

    private void validateWaveMobs() {
        activeWaveMobs.removeIf(uuid -> {
            Entity e = Bukkit.getEntity(uuid);
            return e == null || e.isDead() || !e.isValid();
        });

        if (activeWaveMobs.isEmpty() && state == PortalState.WAVE_COMBAT) {
            spawnFinalBoss();
        }
    }

    private void spawnFinalBoss() {
        World world = portalLocation.getWorld();
        if (world == null) {
            return;
        }

        this.state = PortalState.BOSS_COMBAT;
        int bx = portalLocation.getBlockX();
        int bz = portalLocation.getBlockZ();
        int by = world.getHighestBlockYAt(bx, bz) + 1;
        Location bossLoc = new Location(world, bx + 0.5, by, bz + 0.5);

        String bossName = plugin.getConfig().getString("portal.boss-name", "&4&l☠ CHÚA TỂ CÁNH CỔNG ☠");
        double bossHp = plugin.getConfig().getDouble("portal.boss-health", 220.0);
        double bossDmg = plugin.getConfig().getDouble("portal.boss-damage", 11.0);

        WitherSkeleton boss = (WitherSkeleton) world.spawnEntity(bossLoc, EntityType.WITHER_SKELETON);
        boss.customName(ColorUtil.toComponent(bossName));
        boss.setCustomNameVisible(true);
        boss.setRemoveWhenFarAway(false);

        CompatUtil.setBaseAttribute(boss, CompatUtil.maxHealthAttribute(), bossHp);
        boss.setHealth(bossHp);
        CompatUtil.setBaseAttribute(boss, CompatUtil.attackDamageAttribute(), bossDmg);
        CompatUtil.setBaseAttribute(boss, CompatUtil.movementSpeedAttribute(), 0.31);

        EntityEquipment eq = boss.getEquipment();
        if (eq != null) {
            eq.setHelmet(new ItemStack(Material.NETHERITE_HELMET));
            eq.setChestplate(new ItemStack(Material.NETHERITE_CHESTPLATE));
            eq.setLeggings(new ItemStack(Material.DIAMOND_LEGGINGS));
            eq.setBoots(new ItemStack(Material.DIAMOND_BOOTS));
            eq.setItemInMainHand(new ItemStack(Material.NETHERITE_SWORD));
            eq.setHelmetDropChance(0.0f);
            eq.setChestplateDropChance(0.0f);
            eq.setLeggingsDropChance(0.0f);
            eq.setBootsDropChance(0.0f);
            eq.setItemInMainHandDropChance(0.0f);
        }

        this.activeBossUuid = boss.getUniqueId();
        this.bossBar = BossBar.bossBar(
                ColorUtil.toComponent(bossName + " &7(&c" + (int) bossHp + "/" + (int) bossHp + " HP&7)"),
                1.0f,
                BossBar.Color.RED,
                BossBar.Overlay.NOTCHED_10
        );

        updateHologramText();
        updateBossBar();

        broadcast("&4&l⚠ ĐỢT QUÁI ĐÃ BỊ QUÉT SẠCH! " + bossName + " &cĐÃ GIÁNG LÂM!");
        world.playSound(bossLoc, "entity.ender_dragon.growl", 1.5f, 0.85f);

        Particle explosionParticle = CompatUtil.resolveParticle(
                "EXPLOSION_EMITTER",
                CompatUtil.resolveParticle("EXPLOSION_HUGE", Particle.FLAME)
        );
        world.spawnParticle(explosionParticle, bossLoc.clone().add(0, 1, 0), 1);
    }

    private void updateBossBar() {
        if (bossBar == null || activeBossUuid == null || portalLocation == null) {
            return;
        }

        Entity entity = Bukkit.getEntity(activeBossUuid);
        if (!(entity instanceof LivingEntity boss) || boss.isDead() || !boss.isValid()) {
            return;
        }

        double maxHp = Math.max(1.0, CompatUtil.getMaxHealth(boss));
        double currentHp = Math.max(0.0, boss.getHealth());
        float progress = (float) Math.max(0.0, Math.min(1.0, currentHp / maxHp));

        String bossName = plugin.getConfig().getString("portal.boss-name", "&4&l☠ CHÚA TỂ CÁNH CỔNG ☠");
        bossBar.name(ColorUtil.toComponent(
                bossName + " &7(&c" + (int) Math.ceil(currentHp) + "/" + (int) Math.ceil(maxHp) + " HP&7)"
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

    public boolean isPortalMob(UUID uuid) {
        return activeWaveMobs.contains(uuid) || (activeBossUuid != null && activeBossUuid.equals(uuid));
    }

    public boolean isWaveMob(UUID uuid) {
        return activeWaveMobs.contains(uuid);
    }

    public boolean isBoss(UUID uuid) {
        return activeBossUuid != null && activeBossUuid.equals(uuid);
    }

    public void recordParticipant(Player player) {
        if (state == PortalState.WAVE_COMBAT || state == PortalState.BOSS_COMBAT) {
            participants.add(player.getUniqueId());
        }
    }

    public void handleEntityDeath(LivingEntity entity) {
        UUID uuid = entity.getUniqueId();

        if (activeWaveMobs.remove(uuid)) {
            if (entity.getKiller() != null) {
                participants.add(entity.getKiller().getUniqueId());
            }
            updateHologramText();
            if (activeWaveMobs.isEmpty() && state == PortalState.WAVE_COMBAT) {
                spawnFinalBoss();
            }
            return;
        }

        if (activeBossUuid != null && activeBossUuid.equals(uuid)) {
            if (entity.getKiller() != null) {
                participants.add(entity.getKiller().getUniqueId());
            }
            rewardBossKill();
            cleanupPortal();
        }
    }

    private void rewardBossKill() {
        int rewardExp = plugin.getConfig().getInt("portal.boss-reward-exp", 350);
        int rewardPoints = plugin.getConfig().getInt("portal.boss-reward-skill-points", 2);

        broadcast("&6&l★ CHÚA TỂ CÁNH CỔNG ĐÃ BỊ HẠ GỤC! ★");
        broadcast("&aTất cả chiến binh tham gia nhận được &e+" + rewardExp + " EXP &avà &b+" + rewardPoints + " Điểm Kỹ Năng&a!");

        for (UUID participantId : participants) {
            Player player = Bukkit.getPlayer(participantId);
            if (player == null || !player.isOnline()) {
                continue;
            }
            PlayerProfile profile = plugin.getPlayerDataManager().getProfile(participantId);
            profile.addSkillPoints(rewardPoints);
            plugin.getPlayerDataManager().saveProfile(profile);
            plugin.getPlayerDataManager().addExp(player, rewardExp);

            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&aPhần thưởng Boss: &e+" + rewardExp
                            + " EXP &avà &b+" + rewardPoints + " Điểm Kỹ Năng&a!"
            ));
            player.playSound(player.getLocation(), "ui.toast.challenge_complete", 1.0f, 1.0f);
        }
    }

    public void cleanupPortal() {
        cancelVisualTask();

        if (hologramUuid != null) {
            Entity holo = Bukkit.getEntity(hologramUuid);
            if (holo != null) {
                holo.remove();
            }
            hologramUuid = null;
        }

        for (UUID mobId : activeWaveMobs) {
            Entity mob = Bukkit.getEntity(mobId);
            if (mob != null && !mob.isDead()) {
                mob.remove();
            }
        }
        activeWaveMobs.clear();

        if (activeBossUuid != null) {
            Entity boss = Bukkit.getEntity(activeBossUuid);
            if (boss != null && !boss.isDead()) {
                boss.remove();
            }
            activeBossUuid = null;
        }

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
        portalLocation = null;
        state = PortalState.NONE;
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
