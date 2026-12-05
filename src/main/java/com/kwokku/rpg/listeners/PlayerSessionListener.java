package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.time.Duration;

public final class PlayerSessionListener implements Listener {

    private final KwokkuRPG plugin;

    public PlayerSessionListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        plugin.getPlayerDataManager().applyPlayerAttributes(player);
        plugin.getScoreboardManager().updateScoreboard(player);

        if (!profile.isStarterClaimed()) {
            boolean en = profile.isEnglish();
            Title title = Title.title(
                    ColorUtil.toComponent(en ? "&6&l⚔ KWOKKU RPG ⚔" : "&6&l⚔ CHÀO MỪNG TỚI KWOKKURPG ⚔"),
                    ColorUtil.toComponent(en ? "&eType /k tanthu to claim Starter Gear!" : "&eGõ /k tanthu để nhận Kiếm & Giáp Tân Thủ!"),
                    Title.Times.times(Duration.ofMillis(500), Duration.ofMillis(3000), Duration.ofMillis(800))
            );
            player.showTitle(title);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (plugin.getDungeonArenaManager().isInDungeon(player.getUniqueId())) {
            plugin.getDungeonArenaManager().handlePlayerQuit(player);
        }
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        plugin.getPlayerDataManager().saveProfile(profile);
        plugin.getScoreboardManager().removeBoard(player.getUniqueId());
    }
}
