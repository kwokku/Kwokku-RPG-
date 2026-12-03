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
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player.getUniqueId());
        plugin.getQuestManager().checkAndResetTimers(profile);
        plugin.getPlayerDataManager().applyStats(player);
        plugin.getManaManager().initPlayer(player);
        plugin.getScoreboardManager().setupPlayer(player);

        // Nhac nho tan thu neu chua nhan goi /tanthu
        if (!profile.hasClaimedTanThu()) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&eChào mừng tân thủ! Hãy gõ lệnh &a/tanthu &eđể nhận trang bị khởi đầu!"
            ));
            Title welcomeTitle = Title.title(
                    ColorUtil.toComponent("&6&lCHÀO MỪNG TÂN THỦ"),
                    ColorUtil.toComponent("&eGõ lệnh &a/tanthu &eđể nhận trang bị khởi đầu!"),
                    Title.Times.times(Duration.ofMillis(300), Duration.ofSeconds(4), Duration.ofMillis(500))
            );
            player.showTitle(welcomeTitle);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player.getUniqueId());
        plugin.getPlayerDataManager().saveProfile(profile);
        plugin.getPlayerDataManager().clearSession(player.getUniqueId());
        plugin.getManaManager().removePlayer(player.getUniqueId());
        plugin.getCooldownManager().clearPlayer(player.getUniqueId());
        plugin.getScoreboardManager().removePlayer(player);
    }
}
