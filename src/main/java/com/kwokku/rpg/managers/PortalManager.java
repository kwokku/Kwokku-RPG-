package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.utils.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class PortalManager {

    private final KwokkuRPG plugin;
    private Location activeGateLocation;
    private PortalTier activeGateTier;
    private long nextGateSpawnEpochSeconds;
    private long gateExpireEpochSeconds;
    private BukkitTask visualTask;

    public PortalManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        int interval = plugin.getConfig().getInt("portal.interval-seconds", 3600);
        this.nextGateSpawnEpochSeconds = (System.currentTimeMillis() / 1000L) + interval;
    }

    public void startScheduler() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            long now = System.currentTimeMillis() / 1000L;
            if (activeGateLocation != null && now >= gateExpireEpochSeconds) {
                closeGate();
            }
            if (now >= nextGateSpawnEpochSeconds) {
                spawnGate(null, PortalTier.TIER_1);
                int interval = plugin.getConfig().getInt("portal.interval-seconds", 3600);
                nextGateSpawnEpochSeconds = now + interval;
            }
        }, 20L, 20L);
    }

    public boolean hasActiveGate() {
        return activeGateLocation != null && activeGateLocation.getWorld() != null;
    }

    public Location getActiveGateLocation() {
        return activeGateLocation;
    }

    public PortalTier getActiveGateTier() {
        return activeGateTier;
    }

    public long getSecondsUntilNextGate() {
        long diff = nextGateSpawnEpochSeconds - (System.currentTimeMillis() / 1000L);
        return Math.max(0L, diff);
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
        this.activeGateTier = tier == null ? PortalTier.TIER_1 : tier;
        int idleSec = plugin.getConfig().getInt("portal.idle-duration-seconds", 300);
        this.gateExpireEpochSeconds = (System.currentTimeMillis() / 1000L) + idleSec;

        startGateParticleTask();
        broadcastGateSpawn(adminCaller, activeGateTier, activeGateLocation);
    }

    private World resolvePortalWorld(Player adminCaller) {
        if (adminCaller != null) {
            return adminCaller.getWorld();
        }
        String cfgName = plugin.getConfig().getString("portal.world-name", "");
        if (cfgName != null && !cfgName.isBlank()) {
            World w = Bukkit.getWorld(cfgName);
            if (w != null) {
                return w;
            }
        }
        List<Player> online = new ArrayList<>(Bukkit.getOnlinePlayers());
        if (!online.isEmpty()) {
            return online.get(0).getWorld();
        }
        return Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
    }

    private Location resolveAnchorLocation(World world, Player adminCaller) {
        if (adminCaller != null) {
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
        safeSpot.getWorld().spawnParticle(Particle.PORTAL, safeSpot.clone().add(0, 1.0, 0), 30, 0.5, 0.8, 0.5, 0.15);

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

    private String getCompassDirection(Location from, Location to, boolean english) {
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        double angle = Math.toDegrees(Math.atan2(dz, dx));
        // atan2: +X = 0 (East), +Z = 90 (South), -X = 180 (West), -Z = -90 (North)
        double normalized = (angle + 360.0) % 360.0;
        int index = (int) Math.round(normalized / 45.0) % 8;
        String[] dirsVi = {"ĐÔNG", "ĐÔNG NAM", "NAM", "TÂY NAM", "TÂY", "TÂY BẮC", "BẮC", "ĐÔNG BẮC"};
        String[] dirsEn = {"EAST", "SOUTHEAST", "SOUTH", "SOUTHWEST", "WEST", "NORTHWEST", "NORTH", "NORTHEAST"};
        return english ? dirsEn[index] : dirsVi[index];
    }

    private void startGateParticleTask() {
        stopGateParticleTask();
        visualTask = new BukkitRunnable() {
            private double phase = 0.0;

            @Override
            public void run() {
                if (!hasActiveGate()) {
                    cancel();
                    return;
                }
                World world = activeGateLocation.getWorld();
                double triggerRadius = plugin.getConfig().getDouble("portal.trigger-radius", 4.5);

                // Vertical purple vortex portal
                for (int i = 0; i < 18; i++) {
                    double theta = phase + (2.0 * Math.PI * i / 18.0);
                    double r = 2.2;
                    double px = activeGateLocation.getX() + Math.cos(theta) * r;
                    double py = activeGateLocation.getY() + 1.8 + Math.sin(theta) * 2.2;
                    double pz = activeGateLocation.getZ() + Math.sin(theta * 0.5) * 0.4;
                    world.spawnParticle(Particle.WITCH, px, py, pz, 1, 0, 0, 0, 0);
                    world.spawnParticle(Particle.PORTAL, activeGateLocation.getX(), activeGateLocation.getY() + 1.5, activeGateLocation.getZ(), 2, 0.8, 1.4, 0.8, 0.1);
                }
                phase += 0.25;

                // Check players walking into the gate
                for (Player p : world.getPlayers()) {
                    if (!plugin.getDungeonArenaManager().isInDungeon(p.getUniqueId())
                            && p.getLocation().distanceSquared(activeGateLocation) <= triggerRadius * triggerRadius) {
                        plugin.getDungeonArenaManager().enterDungeon(p, activeGateTier, activeGateLocation);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 4L);
    }

    private void stopGateParticleTask() {
        if (visualTask != null && !visualTask.isCancelled()) {
            visualTask.cancel();
            visualTask = null;
        }
    }

    public void closeGate() {
        stopGateParticleTask();
        this.activeGateLocation = null;
        this.activeGateTier = null;
    }
}
