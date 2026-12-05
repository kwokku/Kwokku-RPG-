package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class DungeonArenaManager {

    private static final int ARENA_HALF_SIZE = 25; // 50x50 arena
    private static final int ARENA_Y = 210;

    private final KwokkuRPG plugin;
    private boolean activeRun = false;
    private PortalTier currentTier = PortalTier.TIER_1;
    private Location arenaCenter;
    private final Map<UUID, Location> returnLocations = new HashMap<>();
    private final Set<UUID> activeMobs = new HashSet<>();
    private UUID activeBossId;
    private BukkitTask transitionTask;
    private BukkitTask timeoutTask;

    public DungeonArenaManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public boolean isActiveRun() {
        return activeRun;
    }

    public boolean isInDungeon(UUID uuid) {
        return returnLocations.containsKey(uuid);
    }

    public Location getArenaCenter() {
        return arenaCenter;
    }

    public boolean isInsideArenaBounds(Location loc) {
        if (arenaCenter == null || loc == null || loc.getWorld() == null || !loc.getWorld().equals(arenaCenter.getWorld())) {
            return false;
        }
        return Math.abs(loc.getBlockX() - arenaCenter.getBlockX()) <= ARENA_HALF_SIZE + 2
                && Math.abs(loc.getBlockZ() - arenaCenter.getBlockZ()) <= ARENA_HALF_SIZE + 2
                && loc.getY() >= ARENA_Y - 5;
    }

    public void enterDungeon(Player player, PortalTier startingTier, Location gateLocation) {
        if (isInDungeon(player.getUniqueId())) {
            return;
        }
        World world = gateLocation.getWorld();
        if (world == null) {
            return;
        }
        if (!activeRun) {
            activeRun = true;
            currentTier = startingTier;
            arenaCenter = new Location(world, gateLocation.getBlockX(), ARENA_Y, gateLocation.getBlockZ());
            buildArenaPlatform(arenaCenter, currentTier.getArenaFloorMaterial());
            spawnCurrentFloorWave();
            scheduleCombatTimeout();
        }
        returnLocations.put(player.getUniqueId(), player.getLocation().clone());
        Location spawnSpot = arenaCenter.clone().add(0.5, 1.2, -16.5);
        spawnSpot.setYaw(0f);
        player.teleport(spawnSpot);
        player.playSound(spawnSpot, Sound.BLOCK_PORTAL_TRAVEL, 0.9f, 1.0f);

        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&dEntered Floor " + currentTier.getTierNumber() + " (" + currentTier.getBiomeName(true) + ")! Use &e/k leave &dto retreat anytime."
                : "&dBạn đã bước vào Tầng " + currentTier.getTierNumber() + " (" + currentTier.getBiomeName(false) + ")! Dùng &e/k leave &dđể rút lui bất cứ lúc nào.")));
    }

    private void buildArenaPlatform(Location center, Material floorMat) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }
        int cx = center.getBlockX();
        int cy = center.getBlockY();
        int cz = center.getBlockZ();
        for (int dx = -ARENA_HALF_SIZE; dx <= ARENA_HALF_SIZE; dx++) {
            for (int dz = -ARENA_HALF_SIZE; dz <= ARENA_HALF_SIZE; dz++) {
                boolean border = Math.abs(dx) == ARENA_HALF_SIZE || Math.abs(dz) == ARENA_HALF_SIZE;
                world.getBlockAt(cx + dx, cy, cz + dz).setType(border ? Material.POLISHED_BLACKSTONE_BRICKS : floorMat, false);
                for (int dy = 1; dy <= 8; dy++) {
                    if (border && dy <= 4) {
                        world.getBlockAt(cx + dx, cy + dy, cz + dz).setType(Material.BARRIER, false);
                    } else {
                        world.getBlockAt(cx + dx, cy + dy, cz + dz).setType(Material.AIR, false);
                    }
                }
            }
        }
    }

    private void clearArenaPlatform() {
        if (arenaCenter == null || arenaCenter.getWorld() == null) {
            return;
        }
        World world = arenaCenter.getWorld();
        int cx = arenaCenter.getBlockX();
        int cy = arenaCenter.getBlockY();
        int cz = arenaCenter.getBlockZ();
        for (int dx = -ARENA_HALF_SIZE; dx <= ARENA_HALF_SIZE; dx++) {
            for (int dz = -ARENA_HALF_SIZE; dz <= ARENA_HALF_SIZE; dz++) {
                for (int dy = 0; dy <= 5; dy++) {
                    world.getBlockAt(cx + dx, cy + dy, cz + dz).setType(Material.AIR, false);
                }
            }
        }
    }

    private void spawnCurrentFloorWave() {
        clearActiveEntities();
        if (arenaCenter == null || arenaCenter.getWorld() == null) {
            return;
        }
        int eliteCount = plugin.getConfig().getInt("portal.elite-mob-count", 6);
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int i = 0; i < eliteCount; i++) {
            double rx = rng.nextDouble(-14.0, 14.0);
            double rz = rng.nextDouble(-4.0, 16.0);
            Location loc = arenaCenter.clone().add(rx, 1.2, rz);
            LivingEntity elite = plugin.getMobManager().spawnElite(loc, currentTier);
            activeMobs.add(elite.getUniqueId());
        }

        Location bossLoc = arenaCenter.clone().add(0.5, 1.2, 12.5);
        LivingEntity boss = plugin.getMobManager().spawnBoss(bossLoc, currentTier, arenaCenter);
        activeBossId = boss.getUniqueId();
        activeMobs.add(boss.getUniqueId());

        broadcastArena(
                "&6&l⚔ TẦNG " + currentTier.getTierNumber() + " BẮT ĐẦU! &eBoss: " + currentTier.getBossDisplayName(false),
                "&6&l⚔ FLOOR " + currentTier.getTierNumber() + " STARTED! &eBoss: " + currentTier.getBossDisplayName(true)
        );
    }

    public void onDungeonMobKilled(LivingEntity mob, Player killer) {
        if (!activeRun || !activeMobs.remove(mob.getUniqueId())) {
            return;
        }
        if (mob.getUniqueId().equals(activeBossId)) {
            plugin.getMobManager().stopBossAi(mob.getUniqueId());
            plugin.getSkillEffectEngine().detachBossVisuals(mob.getUniqueId());
            activeBossId = null;

            int spReward = plugin.getConfig().getInt("portal.boss-reward-skill-points", 2);
            for (UUID pid : returnLocations.keySet()) {
                Player p = Bukkit.getPlayer(pid);
                if (p != null && p.isOnline()) {
                    var profile = plugin.getPlayerDataManager().getProfile(p);
                    profile.setSkillPoints(profile.getSkillPoints() + spReward);
                    profile.setBossKillQuestProgress(profile.getBossKillQuestProgress() + 1);
                    plugin.getPlayerDataManager().saveProfile(profile);
                }
            }
            handleFloorCleared();
        }
    }

    private void handleFloorCleared() {
        PortalTier next = currentTier.next();
        if (next == null) {
            broadcastArena(
                    "&a&l🏆 CHÚC MỪNG! ĐÃ CHINH PHỤC TOÀN BỘ 5 TẦNG PHÓ BẢN CÁNH CỔNG!",
                    "&a&l🏆 VICTORY! ALL 5 GATE DUNGEON FLOORS HAVE BEEN CONQUERED!"
            );
            Bukkit.getScheduler().runTaskLater(plugin, this::endDungeonRun, 20L * 10);
            return;
        }
        int delaySec = plugin.getConfig().getInt("portal.floor-transition-seconds", 20);
        broadcastArena(
                "&a✔ Đã tiêu diệt Boss Tầng " + currentTier.getTierNumber() + "! Chuyển sang Tầng " + next.getTierNumber() + " sau &e" + delaySec + "s &7(dùng &b/k leave &7để rút lui giữ thưởng).",
                "&a✔ Floor " + currentTier.getTierNumber() + " Boss defeated! Advancing to Floor " + next.getTierNumber() + " in &e" + delaySec + "s &7(use &b/k leave &7to exit safely)."
        );
        if (transitionTask != null) {
            transitionTask.cancel();
        }
        transitionTask = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!activeRun || returnLocations.isEmpty()) {
                endDungeonRun();
                return;
            }
            currentTier = next;
            buildArenaPlatform(arenaCenter, currentTier.getArenaFloorMaterial());
            spawnCurrentFloorWave();
        }, 20L * delaySec);
    }

    public boolean leaveDungeon(Player player) {
        Location ret = returnLocations.remove(player.getUniqueId());
        if (ret == null) {
            return false;
        }
        player.teleport(ret);
        player.playSound(ret, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&aYou safely retreated from the Gate Dungeon with all your rewards!"
                : "&aBạn đã rút lui an toàn khỏi Phó Bản Cánh Cổng và giữ nguyên toàn bộ phần thưởng!")));
        if (returnLocations.isEmpty()) {
            endDungeonRun();
        }
        return true;
    }

    private void scheduleCombatTimeout() {
        if (timeoutTask != null) {
            timeoutTask.cancel();
        }
        int timeoutSec = plugin.getConfig().getInt("portal.combat-timeout-seconds", 900);
        timeoutTask = Bukkit.getScheduler().runTaskLater(plugin, this::endDungeonRun, 20L * timeoutSec);
    }

    private void clearActiveEntities() {
        for (UUID id : new HashSet<>(activeMobs)) {
            plugin.getMobManager().stopBossAi(id);
            plugin.getSkillEffectEngine().detachBossVisuals(id);
            var entity = Bukkit.getEntity(id);
            if (entity != null && entity.isValid()) {
                entity.remove();
            }
        }
        activeMobs.clear();
        activeBossId = null;
    }

    public void endDungeonRun() {
        if (transitionTask != null) {
            transitionTask.cancel();
            transitionTask = null;
        }
        if (timeoutTask != null) {
            timeoutTask.cancel();
            timeoutTask = null;
        }
        clearActiveEntities();
        for (Map.Entry<UUID, Location> entry : new HashMap<>(returnLocations).entrySet()) {
            Player p = Bukkit.getPlayer(entry.getKey());
            if (p != null && p.isOnline()) {
                p.teleport(entry.getValue());
            }
        }
        returnLocations.clear();
        clearArenaPlatform();
        activeRun = false;
        arenaCenter = null;
    }

    private void broadcastArena(String viMsg, String enMsg) {
        for (UUID pid : returnLocations.keySet()) {
            Player p = Bukkit.getPlayer(pid);
            if (p != null && p.isOnline()) {
                boolean en = plugin.getPlayerDataManager().getProfile(p).isEnglish();
                p.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? enMsg : viMsg)));
            }
        }
    }
}
