package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.managers.DungeonArenaManager;
import org.bukkit.Location;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public final class DungeonListener implements Listener {

    private final KwokkuRPG plugin;

    public DungeonListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Location to = event.getTo();
        if (to == null || !plugin.getDungeonArenaManager().isDungeonWorld(to.getWorld())) {
            return;
        }

        if (to.getY() < DungeonArenaManager.FLOOR_Y - 12) {
            Location safe = new Location(to.getWorld(), DungeonArenaManager.SPAWN_X, DungeonArenaManager.SPAWN_Y, DungeonArenaManager.SPAWN_Z, -90f, 0f);
            player.teleport(safe);
            return;
        }

        if (plugin.getPortalManager().isRoadWallActive() && to.getX() >= DungeonArenaManager.WALL_X - 0.3) {
            event.setCancelled(true);
            plugin.getDungeonArenaManager().pushBackFromWall(player, plugin.getPortalManager().getRemainingWaveMobCount());
            return;
        }

        if (plugin.getPortalManager().isAwaitingBossTrigger() && to.getX() >= DungeonArenaManager.BOSS_TRIGGER_X) {
            plugin.getPortalManager().triggerBossFromArenaEntry();
            return;
        }

        plugin.getPortalManager().checkPlayerStepIntoAscensionPortal(player);
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (plugin.getDungeonArenaManager().isInsideArenaBounds(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (plugin.getDungeonArenaManager().isInsideArenaBounds(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBucketEmpty(PlayerBucketEmptyEvent event) {
        if (plugin.getDungeonArenaManager().isDungeonWorld(event.getBlock().getWorld())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBucketFill(PlayerBucketFillEvent event) {
        if (plugin.getDungeonArenaManager().isDungeonWorld(event.getBlock().getWorld())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockIgnite(BlockIgniteEvent event) {
        if (plugin.getDungeonArenaManager().isDungeonWorld(event.getBlock().getWorld())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        if (plugin.getDungeonArenaManager().isDungeonWorld(event.getLocation().getWorld())) {
            event.blockList().clear();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        if (plugin.getDungeonArenaManager().isDungeonWorld(event.getBlock().getWorld())) {
            event.blockList().clear();
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDungeonPvpAndCrystals(EntityDamageByEntityEvent event) {
        if (!plugin.getDungeonArenaManager().isDungeonWorld(event.getEntity().getWorld())) {
            return;
        }

        if (event.getEntity() instanceof EnderCrystal crystal && plugin.getPortalManager().isCrystalPillar(crystal)) {
            event.setCancelled(true);
            Player attacker = resolvePlayerDamager(event.getDamager());
            if (attacker != null) {
                plugin.getPortalManager().onCrystalPillarDestroyed(crystal);
                plugin.getGuildManager().onProgress(attacker, com.kwokku.rpg.models.GuildQuestType.GATE_COMBAT, "CRYSTAL_PILLAR", 1);
            }
            return;
        }

        if (event.getEntity() instanceof Player victim) {
            Player attacker = resolvePlayerDamager(event.getDamager());
            if (attacker != null && !attacker.getUniqueId().equals(victim.getUniqueId())) {
                event.setCancelled(true);
            }
        }
    }

    private Player resolvePlayerDamager(Entity damager) {
        if (damager instanceof Player p) {
            return p;
        }
        if (damager instanceof Projectile proj && proj.getShooter() instanceof Player p) {
            return p;
        }
        return null;
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (plugin.getDungeonArenaManager().isInDungeon(player.getUniqueId())
                || plugin.getDungeonArenaManager().isDungeonWorld(player.getWorld())) {
            plugin.getDungeonArenaManager().handlePlayerDeath(player);
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Location ret = plugin.getDungeonArenaManager().consumePendingRespawnLocation(event.getPlayer().getUniqueId());
        if (ret != null && ret.getWorld() != null) {
            event.setRespawnLocation(ret);
        } else if (plugin.getDungeonArenaManager().isDungeonWorld(event.getRespawnLocation().getWorld())) {
            event.setRespawnLocation(plugin.getDungeonArenaManager().getSafeMainWorldSpawn());
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.getDungeonArenaManager().handlePlayerQuit(event.getPlayer());
    }
}
