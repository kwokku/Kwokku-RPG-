package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;

public final class EquipmentListener implements Listener {

    private final KwokkuRPG plugin;

    public EquipmentListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.getPlayerDataManager().applyPlayerAttributes(player), 2L);
    }
}
