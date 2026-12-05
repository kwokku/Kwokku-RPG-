package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Difficulty;
import org.bukkit.GameRule;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DungeonArenaManager {

    public static final String DUNGEON_WORLD_NAME = "kwokku_dungeon";
    public static final int FLOOR_Y = 64;
    public static final double SPAWN_X = 4.5;
    public static final double SPAWN_Y = 65.2;
    public static final double SPAWN_Z = 0.5;
    public static final int WALL_X = 30;
    public static final int BOSS_TRIGGER_X = 34;
    public static final double BOSS_CENTER_X = 57.5;
    public static final double BOSS_CENTER_Y = 65.2;
    public static final double BOSS_CENTER_Z = 0.5;
    public static final double ASCEND_PORTAL_X = 75.5;
    public static final double ASCEND_PORTAL_Y = 65.2;
    public static final double ASCEND_PORTAL_Z = 0.5;

    public enum TierTheme {
        TIER_1(Material.MOSSY_STONE_BRICKS, Material.MOSSY_COBBLESTONE, Material.GLOWSTONE, Particle.HAPPY_VILLAGER),
        TIER_2(Material.DEEPSLATE_BRICKS, Material.CRACKED_DEEPSLATE_BRICKS, Material.SEA_LANTERN, Particle.SOUL_FIRE_FLAME),
        TIER_3(Material.OBSIDIAN, Material.BLACKSTONE, Material.SHROOMLIGHT, Particle.FLAME),
        TIER_4(Material.PACKED_ICE, Material.BLUE_ICE, Material.SEA_LANTERN, Particle.SNOWFLAKE),
        TIER_5(Material.POLISHED_BLACKSTONE_BRICKS, Material.CRYING_OBSIDIAN, Material.SHROOMLIGHT, Particle.WITCH);

        public final Material floor;
        public final Material wall;
        public final Material light;
        public final Particle wallParticle;

        TierTheme(Material floor, Material wall, Material light, Particle wallParticle) {
            this.floor = floor;
            this.wall = wall;
            this.light = light;
            this.wallParticle = wallParticle;
        }

        public static TierTheme fromPortalTier(PortalTier tier) {
            if (tier == null) {
                return TIER_1;
            }
            return switch (tier) {
                case TIER_1 -> TIER_1;
                case TIER_2 -> TIER_2;
                case TIER_3 -> TIER_3;
                case TIER_4 -> TIER_4;
                case TIER_5 -> TIER_5;
            };
        }
    }

    public static final class VoidChunkGenerator extends ChunkGenerator {
        @Override
        @SuppressWarnings("deprecation")
        public @NotNull ChunkData generateChunkData(@NotNull World world, @NotNull Random random, int x, int z, @NotNull BiomeGrid biome) {
            return createChunkData(world);
        }
    }

    private final KwokkuRPG plugin;
    private World dungeonWorld;
    private boolean frameBuilt = false;
    private PortalTier currentThemeTier = PortalTier.TIER_1;
    private final Set<UUID> inDungeonPlayers = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Location> savedLocations = new ConcurrentHashMap<>();
    private final Map<UUID, Location> pendingRespawnReturns = new ConcurrentHashMap<>();
    private final Map<UUID, Long> teleportCooldowns = new ConcurrentHashMap<>();
    private final Map<UUID, Long> wallWarningCooldowns = new ConcurrentHashMap<>();
    private BukkitTask wallParticleTask;

    public DungeonArenaManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public void initWorldAndFrame() {
        if (dungeonWorld == null) {
            World existing = Bukkit.getWorld(DUNGEON_WORLD_NAME);
            if (existing != null) {
                dungeonWorld = existing;
            } else {
                WorldCreator creator = new WorldCreator(DUNGEON_WORLD_NAME);
                creator.environment(World.Environment.NORMAL);
                creator.generator(new VoidChunkGenerator());
                creator.generateStructures(false);
                dungeonWorld = creator.createWorld();
            }
        }
        if (dungeonWorld == null) {
            plugin.getLogger().severe("Khong the tao/tai the gioi pho ban kwokku_dungeon!");
            return;
        }
        dungeonWorld.setDifficulty(Difficulty.HARD);
        dungeonWorld.setGameRule(GameRule.DO_DAYLIGHT_CYCLE, false);
        dungeonWorld.setGameRule(GameRule.DO_WEATHER_CYCLE, false);
        dungeonWorld.setGameRule(GameRule.DO_MOB_SPAWNING, false);
        dungeonWorld.setGameRule(GameRule.DO_FIRE_TICK, false);
        dungeonWorld.setGameRule(GameRule.MOB_GRIEFING, false);
        dungeonWorld.setTime(18000L);

        buildFixedFrameOnce();
        startWallParticleTask();
    }

    private void buildFixedFrameOnce() {
        if (frameBuilt || dungeonWorld == null) {
            return;
        }
        frameBuilt = true;
        applyTierMaterials(PortalTier.TIER_1);
    }

    public void prepareForTier(PortalTier tier) {
        initWorldAndFrame();
        if (dungeonWorld == null) {
            return;
        }
        clearNonPlayerEntities();
        applyTierMaterials(tier == null ? PortalTier.TIER_1 : tier);
    }

    public void applyTierMaterials(PortalTier tier) {
        if (dungeonWorld == null) {
            return;
        }
        this.currentThemeTier = tier == null ? PortalTier.TIER_1 : tier;
        TierTheme theme = TierTheme.fromPortalTier(this.currentThemeTier);

        for (int x = 0; x <= 31; x++) {
            for (int z = -8; z <= 8; z++) {
                boolean border = (x == 0 || z == -8 || z == 8);
                dungeonWorld.getBlockAt(x, FLOOR_Y - 1, z).setType(Material.BEDROCK, false);
                if (border) {
                    dungeonWorld.getBlockAt(x, FLOOR_Y, z).setType(theme.wall, false);
                    for (int dy = 1; dy <= 5; dy++) {
                        dungeonWorld.getBlockAt(x, FLOOR_Y + dy, z).setType(dy <= 2 ? theme.wall : Material.BARRIER, false);
                    }
                } else {
                    boolean lightSpot = (x % 6 == 0 && Math.abs(z) == 5);
                    dungeonWorld.getBlockAt(x, FLOOR_Y, z).setType(lightSpot ? theme.light : theme.floor, false);
                    for (int dy = 1; dy <= 7; dy++) {
                        dungeonWorld.getBlockAt(x, FLOOR_Y + dy, z).setType(Material.AIR, false);
                    }
                }
            }
        }

        for (int x = 32; x <= 82; x++) {
            for (int z = -25; z <= 25; z++) {
                boolean entranceGap = (x == 32 && Math.abs(z) <= 7);
                boolean border = !entranceGap && (x == 32 || x == 82 || z == -25 || z == 25);
                dungeonWorld.getBlockAt(x, FLOOR_Y - 1, z).setType(Material.BEDROCK, false);
                if (border) {
                    dungeonWorld.getBlockAt(x, FLOOR_Y, z).setType(theme.wall, false);
                    for (int dy = 1; dy <= 7; dy++) {
                        dungeonWorld.getBlockAt(x, FLOOR_Y + dy, z).setType(dy <= 3 ? theme.wall : Material.BARRIER, false);
                    }
                } else {
                    boolean lightSpot = ((x - 32) % 10 == 5 && Math.abs(z) % 10 == 5);
                    dungeonWorld.getBlockAt(x, FLOOR_Y, z).setType(lightSpot ? theme.light : theme.floor, false);
                    for (int dy = 1; dy <= 9; dy++) {
                        dungeonWorld.getBlockAt(x, FLOOR_Y + dy, z).setType(Material.AIR, false);
                    }
                }
            }
        }

        int[][] pillars = {{36, -21}, {36, 21}, {78, -21}, {78, 21}};
        for (int[] p : pillars) {
            for (int dy = 1; dy <= 6; dy++) {
                dungeonWorld.getBlockAt(p[0], FLOOR_Y + dy, p[1]).setType(dy == 6 ? theme.light : theme.wall, false);
            }
        }
    }

    public void clearNonPlayerEntities() {
        if (dungeonWorld == null) {
            return;
        }
        for (Entity e : dungeonWorld.getEntities()) {
            if (!(e instanceof Player)) {
                e.remove();
            }
        }
    }

    public boolean isOnTeleportCooldown(UUID uuid) {
        long expire = teleportCooldowns.getOrDefault(uuid, 0L);
        return System.currentTimeMillis() < expire;
    }

    public void enterDungeon(Player player, PortalTier tier) {
        if (player == null || !player.isOnline()) {
            return;
        }
        if (isInDungeon(player.getUniqueId()) || isOnTeleportCooldown(player.getUniqueId())) {
            return;
        }
        initWorldAndFrame();
        if (dungeonWorld == null) {
            return;
        }
        if (inDungeonPlayers.isEmpty()) {
            applyTierMaterials(tier);
        }
        savedLocations.putIfAbsent(player.getUniqueId(), player.getLocation().clone());
        inDungeonPlayers.add(player.getUniqueId());
        teleportCooldowns.put(player.getUniqueId(), System.currentTimeMillis() + 2000L);

        Location spawn = new Location(dungeonWorld, SPAWN_X, SPAWN_Y, SPAWN_Z, -90f, 0f);
        player.teleport(spawn);
        player.playSound(spawn, Sound.BLOCK_PORTAL_TRAVEL, 0.9f, 1.0f);

        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&aEntered &e5-Floor Dungeon — Floor " + tier.getTierNumber() + "/5 &7(" + tier.getBiomeName(true) + ")&a! Clear road mobs to unlock the Boss Arena. Use &e/k leave &ato extract anytime."
                : "&aĐã tiến vào &ePhó Bản Leo 5 Tầng — Tầng " + tier.getTierNumber() + "/5 &7(" + tier.getBiomeName(false) + ")&a! Dọn sạch quái đường vào để mở Sàn Boss. Dùng &e/k leave &ađể rút lui bất cứ lúc nào.")));
    }

    public boolean leaveDungeon(Player player) {
        if (player == null) {
            return false;
        }
        UUID id = player.getUniqueId();
        boolean wasIn = inDungeonPlayers.remove(id);
        Location ret = savedLocations.remove(id);
        if (!wasIn && !isDungeonWorld(player.getWorld())) {
            return false;
        }
        Location target = ret != null && ret.getWorld() != null ? ret : getSafeMainWorldSpawn();
        teleportCooldowns.put(id, System.currentTimeMillis() + 2000L);
        if (player.isOnline()) {
            player.teleport(target);
            player.playSound(target, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
            boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&eYou left the dungeon and returned to your previous location."
                    : "&eBạn đã rút lui khỏi phó bản và trở về vị trí cũ an toàn.")));
        }
        plugin.getPortalManager().onDungeonPlayerRemoved(id);
        return true;
    }

    public void handlePlayerDeath(Player player) {
        UUID id = player.getUniqueId();
        inDungeonPlayers.remove(id);
        Location ret = savedLocations.remove(id);
        if (ret != null && ret.getWorld() != null) {
            pendingRespawnReturns.put(id, ret);
        }
        plugin.getPortalManager().onDungeonPlayerRemoved(id);
    }

    public Location consumePendingRespawnLocation(UUID uuid) {
        return pendingRespawnReturns.remove(uuid);
    }

    public void handlePlayerQuit(Player player) {
        UUID id = player.getUniqueId();
        boolean wasIn = inDungeonPlayers.remove(id);
        Location ret = savedLocations.remove(id);
        if (wasIn || isDungeonWorld(player.getWorld())) {
            Location target = ret != null && ret.getWorld() != null ? ret : getSafeMainWorldSpawn();
            player.teleport(target);
            plugin.getPortalManager().onDungeonPlayerRemoved(id);
        }
    }

    public void returnAllPlayers() {
        Set<UUID> snapshot = new HashSet<>(inDungeonPlayers);
        if (dungeonWorld != null) {
            for (Player p : dungeonWorld.getPlayers()) {
                snapshot.add(p.getUniqueId());
            }
        }
        for (UUID id : snapshot) {
            Player p = Bukkit.getPlayer(id);
            Location ret = savedLocations.remove(id);
            inDungeonPlayers.remove(id);
            if (p != null && p.isOnline()) {
                Location target = ret != null && ret.getWorld() != null ? ret : getSafeMainWorldSpawn();
                p.teleport(target);
            }
        }
        inDungeonPlayers.clear();
        savedLocations.clear();
    }

    public void transitionPlayersToNextFloor(PortalTier nextTier) {
        prepareForTier(nextTier);
        if (dungeonWorld == null) {
            return;
        }
        Location spawn = new Location(dungeonWorld, SPAWN_X, SPAWN_Y, SPAWN_Z, -90f, 0f);
        for (UUID id : new HashSet<>(inDungeonPlayers)) {
            Player p = Bukkit.getPlayer(id);
            if (p == null || !p.isOnline()) {
                continue;
            }
            p.teleport(spawn);
            double maxHp = CompatUtil.getMaxHealth(p);
            p.setHealth(Math.min(maxHp, p.getHealth() + maxHp * 0.35));
            PlayerProfile profile = plugin.getPlayerDataManager().getProfile(p);
            double maxMana = plugin.getPlayerDataManager().getMaxMana(profile);
            profile.setCurrentMana(Math.min(maxMana, profile.getCurrentMana() + maxMana * 0.60));
            boolean en = profile.isEnglish();

            p.playSound(spawn, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.2f);
            p.showTitle(Title.title(
                    ColorUtil.toComponent(en ? "&d&lFLOOR " + nextTier.getTierNumber() + "/5" : "&d&lTẦNG " + nextTier.getTierNumber() + "/5"),
                    ColorUtil.toComponent(en
                            ? "&eLv." + nextTier.getDifficultyLevel() + " &8| &a+35% HP &b+60% Mana Restored &8| &7(/k leave anytime)"
                            : "&eLv." + nextTier.getDifficultyLevel() + " &8| &aHồi +35% HP &b+60% Mana &8| &7(/k leave để rút lui)"),
                    Title.Times.times(Duration.ofMillis(300), Duration.ofMillis(2200), Duration.ofMillis(500))
            ));
        }
    }

    public void pushBackFromWall(Player player, int remainingMobs) {
        if (player == null) {
            return;
        }
        Vector push = new Vector(-0.75, 0.25, 0.0);
        player.setVelocity(push);
        long now = System.currentTimeMillis();
        long expire = wallWarningCooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now >= expire) {
            wallWarningCooldowns.put(player.getUniqueId(), now + 2000L);
            boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&cThe barrier at X=30 is sealed! Defeat the remaining &e" + remainingMobs + " &croad mobs first."
                    : "&cBức tường năng lượng tại X=30 đang khóa! Hãy tiêu diệt hết &e" + remainingMobs + " &cquái dọn đường trước.")));
            player.playSound(player.getLocation(), Sound.BLOCK_GLASS_BREAK, 0.7f, 0.8f);
        }
    }

    public void playBossSummonLightningEffect() {
        Location center = getBossArenaCenter();
        if (center == null || center.getWorld() == null) {
            return;
        }
        center.getWorld().strikeLightningEffect(center);
        center.getWorld().playSound(center, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 0.9f);
    }

    private void startWallParticleTask() {
        if (wallParticleTask != null && !wallParticleTask.isCancelled()) {
            wallParticleTask.cancel();
        }
        wallParticleTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (dungeonWorld == null || inDungeonPlayers.isEmpty()) {
                    return;
                }
                if (!plugin.getPortalManager().isRoadWallActive()) {
                    return;
                }
                TierTheme theme = TierTheme.fromPortalTier(currentThemeTier);
                for (int z = -7; z <= 7; z += 2) {
                    for (int y = FLOOR_Y + 1; y <= FLOOR_Y + 4; y++) {
                        dungeonWorld.spawnParticle(theme.wallParticle, WALL_X + 0.5, y + 0.2, z + 0.5, 1, 0.05, 0.05, 0.05, 0);
                    }
                }
            }
        }.runTaskTimer(plugin, 10L, 10L);
    }

    public Location getSafeMainWorldSpawn() {
        String cfg = plugin.getConfig().getString("portal.world-name", "");
        if (cfg != null && !cfg.isBlank()) {
            World w = Bukkit.getWorld(cfg);
            if (w != null && !DUNGEON_WORLD_NAME.equals(w.getName())) {
                return w.getSpawnLocation();
            }
        }
        for (World w : Bukkit.getWorlds()) {
            if (!DUNGEON_WORLD_NAME.equals(w.getName())) {
                return w.getSpawnLocation();
            }
        }
        return Bukkit.getWorlds().get(0).getSpawnLocation();
    }

    public Location getBossArenaCenter() {
        if (dungeonWorld == null) {
            return null;
        }
        return new Location(dungeonWorld, BOSS_CENTER_X, BOSS_CENTER_Y, BOSS_CENTER_Z);
    }

    public Location getArenaCenter() {
        return getBossArenaCenter();
    }

    public Location getAscensionPortalLocation() {
        if (dungeonWorld == null) {
            return null;
        }
        return new Location(dungeonWorld, ASCEND_PORTAL_X, ASCEND_PORTAL_Y, ASCEND_PORTAL_Z);
    }

    public World getDungeonWorld() {
        return dungeonWorld;
    }

    public boolean isDungeonWorld(World world) {
        return world != null && DUNGEON_WORLD_NAME.equals(world.getName());
    }

    public boolean isInDungeon(UUID uuid) {
        return inDungeonPlayers.contains(uuid);
    }

    public boolean isInsideArenaBounds(Location loc) {
        return loc != null && isDungeonWorld(loc.getWorld());
    }

    public Set<UUID> getInDungeonPlayers() {
        return new HashSet<>(inDungeonPlayers);
    }

    public void endDungeonRun() {
        returnAllPlayers();
        clearNonPlayerEntities();
    }

    public void shutdown() {
        if (wallParticleTask != null && !wallParticleTask.isCancelled()) {
            wallParticleTask.cancel();
            wallParticleTask = null;
        }
        endDungeonRun();
    }
}
