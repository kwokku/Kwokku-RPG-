package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

public final class EquipmentListener implements Listener {

    private final KwokkuRPG plugin;

    public EquipmentListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    private void scheduleStatRefresh(Player player) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.isOnline()) {
                plugin.getPlayerDataManager().applyStats(player);
            }
        });
    }

    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        scheduleStatRefresh(event.getPlayer());
    }

    @EventHandler
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        scheduleStatRefresh(event.getPlayer());
    }

    @EventHandler
    public void onDropItem(PlayerDropItemEvent event) {
        scheduleStatRefresh(event.getPlayer());
    }

    @EventHandler
    public void onEquipInteract(PlayerInteractEvent event) {
        scheduleStatRefresh(event.getPlayer());
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player) {
            scheduleStatRefresh(player);
        }
    }
}
