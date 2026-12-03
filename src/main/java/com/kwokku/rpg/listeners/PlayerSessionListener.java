package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerSessionListener implements Listener {

    private final KwokkuRPG plugin;

    public PlayerSessionListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getPlayerDataManager().getProfile(player.getUniqueId());
        plugin.getPlayerDataManager().applyStats(player);
        plugin.getScoreboardManager().setupPlayer(player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player.getUniqueId());
        plugin.getPlayerDataManager().saveProfile(profile);
        plugin.getPlayerDataManager().clearSession(player.getUniqueId());
        plugin.getCooldownManager().clearPlayer(player.getUniqueId());
        plugin.getScoreboardManager().removePlayer(player);
    }
}
