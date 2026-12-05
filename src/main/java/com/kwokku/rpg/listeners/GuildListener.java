package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.GuildQuest;
import com.kwokku.rpg.models.GuildQuestType;
import com.kwokku.rpg.models.GuildRank;
import com.kwokku.rpg.models.PlayerProfile;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.FurnaceExtractEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitTask;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class GuildListener implements Listener {

    private final KwokkuRPG plugin;
    private final Map<UUID, Location> lastTrackedLocation = new ConcurrentHashMap<>();
    private BukkitTask explorationTask;

    public GuildListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public void startExplorationTask() {
        shutdown();
        explorationTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tickExploration, 40L, 40L);
    }

    public void shutdown() {
        if (explorationTask != null && !explorationTask.isCancelled()) {
            explorationTask.cancel();
            explorationTask = null;
        }
        lastTrackedLocation.clear();
    }

    private void tickExploration() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            PlayerProfile profile = plugin.getPlayerDataManager().getProfile(p);
            if (!profile.isGuildRegistered() || profile.getActiveGuildQuests().isEmpty()) {
                lastTrackedLocation.remove(p.getUniqueId());
                continue;
            }
            boolean needsDist = false;
            boolean needsBiome = false;
            for (String qid : profile.getActiveGuildQuests().keySet()) {
                GuildQuest q = plugin.getGuildManager().getQuestCatalog().getById(qid);
                if (q == null) continue;
                if (q.getType() == GuildQuestType.EXPLORE_DISTANCE) needsDist = true;
                else if (q.getType() == GuildQuestType.VISIT_BIOME) needsBiome = true;
            }
            if (!needsDist && !needsBiome) {
                lastTrackedLocation.remove(p.getUniqueId());
                continue;
            }

            Location now = p.getLocation();
            if (needsDist) {
                Location prev = lastTrackedLocation.put(p.getUniqueId(), now.clone());
                if (prev != null && prev.getWorld() != null && prev.getWorld().equals(now.getWorld())) {
                    double dist = prev.distance(now);
                    if (dist >= 1.0 && dist <= 80.0) {
                        int blocks = (int) Math.round(dist);
                        if (p.isInWater() || p.isInsideVehicle()) {
                            plugin.getGuildManager().onProgress(p, GuildQuestType.EXPLORE_DISTANCE, "WATER", blocks);
                        }
                        plugin.getGuildManager().onProgress(p, GuildQuestType.EXPLORE_DISTANCE, "WALK", blocks);
                    }
                }
            }

            if (needsBiome) {
                World.Environment env = now.getWorld().getEnvironment();
                if (env == World.Environment.NETHER) {
                    plugin.getGuildManager().onProgress(p, GuildQuestType.VISIT_BIOME, "NETHER", 1);
                } else if (env == World.Environment.THE_END) {
                    plugin.getGuildManager().onProgress(p, GuildQuestType.VISIT_BIOME, "END", 1);
                } else {
                    String biomeKey = now.getBlock().getBiome().getKey().getKey().toLowerCase(Locale.ROOT);
                    if (biomeKey.contains("forest")) plugin.getGuildManager().onProgress(p, GuildQuestType.VISIT_BIOME, "FOREST", 1);
                    else if (biomeKey.contains("desert") || biomeKey.contains("badlands")) plugin.getGuildManager().onProgress(p, GuildQuestType.VISIT_BIOME, "DESERT", 1);
                    else if (biomeKey.contains("snow") || biomeKey.contains("frozen") || biomeKey.contains("ice") || biomeKey.contains("grove")) plugin.getGuildManager().onProgress(p, GuildQuestType.VISIT_BIOME, "SNOW", 1);
                    else if (biomeKey.contains("swamp") || biomeKey.contains("mangrove")) plugin.getGuildManager().onProgress(p, GuildQuestType.VISIT_BIOME, "SWAMP", 1);
                    else if (biomeKey.contains("jungle")) plugin.getGuildManager().onProgress(p, GuildQuestType.VISIT_BIOME, "JUNGLE", 1);
                    else if (biomeKey.contains("ocean")) plugin.getGuildManager().onProgress(p, GuildQuestType.VISIT_BIOME, "OCEAN", 1);
                    else if (biomeKey.contains("plains") || biomeKey.contains("meadow") || biomeKey.contains("savanna")) plugin.getGuildManager().onProgress(p, GuildQuestType.VISIT_BIOME, "PLAINS", 1);
                    else if (biomeKey.contains("river")) plugin.getGuildManager().onProgress(p, GuildQuestType.VISIT_BIOME, "RIVER", 1);
                    else if (biomeKey.contains("hills") || biomeKey.contains("peak") || biomeKey.contains("mountain") || biomeKey.contains("slope")) plugin.getGuildManager().onProgress(p, GuildQuestType.VISIT_BIOME, "MOUNTAIN", 1);
                }
            }
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastTrackedLocation.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteractReceptionist(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (plugin.getGuildManager().isReceptionistNpc(event.getRightClicked())) {
            event.setCancelled(true);
            plugin.getGuiManager().openGuildReceptionGui(event.getPlayer());
        }
    }

    @EventHandler
    public void onInteractCardCrateOrBoard(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;
        Player player = event.getPlayer();

        if (action == Action.RIGHT_CLICK_BLOCK && event.getClickedBlock() != null
                && plugin.getGuildManager().isQuestBoardBlock(event.getClickedBlock())) {
            event.setCancelled(true);
            plugin.getGuiManager().openGuildBoardGui(player, 1);
            return;
        }

        ItemStack hand = player.getInventory().getItemInMainHand();
        if (plugin.getWeaponManager().isGuildCard(hand)) {
            event.setCancelled(true);
            plugin.getGuiManager().openGuildActiveGui(player);
            return;
        }

        Optional<GuildRank> crateTier = plugin.getWeaponManager().getGuildCrateTier(hand);
        if (crateTier.isPresent()) {
            event.setCancelled(true);
            plugin.getGuildManager().openGuildCrate(player, hand, crateTier.get());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onProtectQuestBoard(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (!plugin.getGuildManager().isQuestBoardBlock(block)) {
            return;
        }
        Player player = event.getPlayer();
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        if (!player.hasPermission("kwokkurpg.admin")) {
            event.setCancelled(true);
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&cYou cannot break the Adventurer's Guild Quest Board!"
                    : "&cBạn không thể phá Bảng Ủy Thác của Hội Mạo Hiểm Giả!")));
            return;
        }
        plugin.getGuildManager().unregisterQuestBoardBlock(block);
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&eRemoved this Adventurer's Guild Quest Board."
                : "&eĐã gỡ bỏ Bảng Ủy Thác Hội Mạo Hiểm Giả tại đây.")));
    }

    private boolean isFullyGrownCrop(Block block) {
        if (block.getBlockData() instanceof Ageable ageable) {
            return ageable.getAge() >= ageable.getMaximumAge();
        }
        return true;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        Material mat = block.getType();
        String name = mat.name();

        if (name.endsWith("_COAL_ORE") || mat == Material.COAL_ORE) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "COAL_ORE", 1);
        else if (name.endsWith("COPPER_ORE")) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "COPPER_ORE", 1);
        else if (name.endsWith("IRON_ORE")) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "IRON_ORE", 1);
        else if (mat == Material.GOLD_ORE || mat == Material.DEEPSLATE_GOLD_ORE) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "GOLD_ORE", 1);
        else if (name.endsWith("REDSTONE_ORE")) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "REDSTONE_ORE", 1);
        else if (name.endsWith("LAPIS_ORE")) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "LAPIS_ORE", 1);
        else if (name.endsWith("DIAMOND_ORE")) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "DIAMOND_ORE", 1);
        else if (name.endsWith("EMERALD_ORE")) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "EMERALD_ORE", 1);
        else if (mat == Material.NETHER_QUARTZ_ORE) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "NETHER_QUARTZ_ORE", 1);
        else if (mat == Material.NETHER_GOLD_ORE) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "NETHER_GOLD_ORE", 1);
        else if (mat == Material.ANCIENT_DEBRIS) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "ANCIENT_DEBRIS", 1);
        else if (mat == Material.OBSIDIAN || mat == Material.CRYING_OBSIDIAN) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "OBSIDIAN", 1);
        else if (mat == Material.AMETHYST_CLUSTER) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "AMETHYST", 1);
        else if (mat == Material.STONE || mat == Material.DEEPSLATE || mat == Material.COBBLESTONE) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "STONE", 1);
        else if (mat == Material.DIRT || mat == Material.GRASS_BLOCK || mat == Material.SAND || mat == Material.RED_SAND || mat == Material.GRAVEL) plugin.getGuildManager().onProgress(player, GuildQuestType.MINE_BLOCK, "DIRT_SAND", 1);

        if (mat == Material.WHEAT && isFullyGrownCrop(block)) plugin.getGuildManager().onProgress(player, GuildQuestType.HARVEST_CROP, "WHEAT", 1);
        else if (mat == Material.CARROTS && isFullyGrownCrop(block)) plugin.getGuildManager().onProgress(player, GuildQuestType.HARVEST_CROP, "CARROT", 1);
        else if (mat == Material.POTATOES && isFullyGrownCrop(block)) plugin.getGuildManager().onProgress(player, GuildQuestType.HARVEST_CROP, "POTATO", 1);
        else if (mat == Material.BEETROOTS && isFullyGrownCrop(block)) plugin.getGuildManager().onProgress(player, GuildQuestType.HARVEST_CROP, "BEETROOT", 1);
        else if (mat == Material.MELON || mat == Material.PUMPKIN) plugin.getGuildManager().onProgress(player, GuildQuestType.HARVEST_CROP, "MELON_PUMPKIN", 1);
        else if (mat == Material.SUGAR_CANE) plugin.getGuildManager().onProgress(player, GuildQuestType.HARVEST_CROP, "SUGAR_CANE", 1);
        else if (name.endsWith("_LOG") || name.endsWith("_STEM")) {
            plugin.getGuildManager().onProgress(player, GuildQuestType.CHOP_WOOD, "ANY_LOG", 1);
            if (mat == Material.OAK_LOG) plugin.getGuildManager().onProgress(player, GuildQuestType.CHOP_WOOD, "OAK_LOG", 1);
            else if (mat == Material.BIRCH_LOG) plugin.getGuildManager().onProgress(player, GuildQuestType.CHOP_WOOD, "BIRCH_LOG", 1);
            else if (mat == Material.SPRUCE_LOG) plugin.getGuildManager().onProgress(player, GuildQuestType.CHOP_WOOD, "SPRUCE_LOG", 1);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() == PlayerFishEvent.State.CAUGHT_FISH) {
            plugin.getGuildManager().onProgress(event.getPlayer(), GuildQuestType.FISH_CATCH, "ANY_FISH", 1);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShear(PlayerShearEntityEvent event) {
        plugin.getGuildManager().onProgress(event.getPlayer(), GuildQuestType.SHEAR_OR_BREED, "SHEAR", 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreed(EntityBreedEvent event) {
        if (event.getBreeder() instanceof Player player) {
            plugin.getGuildManager().onProgress(player, GuildQuestType.SHEAR_OR_BREED, "BREED", 1);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            plugin.getGuildManager().onProgress(player, GuildQuestType.SMELT_OR_CRAFT, "CRAFT", 1);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFurnaceExtract(FurnaceExtractEvent event) {
        plugin.getGuildManager().onProgress(event.getPlayer(), GuildQuestType.SMELT_OR_CRAFT, "SMELT", Math.max(1, event.getItemAmount()));
    }
}
