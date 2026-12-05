package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public final class DungeonListener implements Listener {

    private final KwokkuRPG plugin;

    public DungeonListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (plugin.getDungeonArenaManager().isInsideArenaBounds(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (plugin.getDungeonArenaManager().isInsideArenaBounds(event.getBlock().getLocation())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (plugin.getDungeonArenaManager().isInDungeon(event.getEntity().getUniqueId())) {
            plugin.getDungeonArenaManager().leaveDungeon(event.getEntity());
        }
    }
}
