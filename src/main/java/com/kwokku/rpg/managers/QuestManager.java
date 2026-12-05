package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public final class QuestManager {

    public static final int MOB_KILL_GOAL = 20;
    public static final int BOSS_KILL_GOAL = 1;

    private final KwokkuRPG plugin;

    public QuestManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public void claimMobKillQuest(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        if (profile.isMobKillQuestClaimed()) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&eYou already claimed this quest!" : "&eBạn đã nhận thưởng nhiệm vụ này rồi!")));
            return;
        }
        if (profile.getMobKillQuestProgress() < MOB_KILL_GOAL) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&cQuest not completed yet!" : "&cChưa hoàn thành mục tiêu nhiệm vụ!")));
            return;
        }
        profile.setMobKillQuestClaimed(true);
        plugin.getCurrencyManager().giveCurrency(player, CurrencyManager.SILVER, 3, en);
        plugin.getPlayerDataManager().addExp(player, 80.0);
        plugin.getPlayerDataManager().saveProfile(profile);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.3f);
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&aClaimed reward: &f3 Silver Coins &e+ 80 EXP!"
                : "&aĐã nhận thưởng: &f3 Hạt Bạc &e+ 80 EXP!")));
    }

    public void claimBossKillQuest(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        if (profile.isBossKillQuestClaimed()) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&eYou already claimed this quest!" : "&eBạn đã nhận thưởng nhiệm vụ này rồi!")));
            return;
        }
        if (profile.getBossKillQuestProgress() < BOSS_KILL_GOAL) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&cDefeat a Gate Boss first!" : "&cHãy tiêu diệt ít nhất 1 Boss Cánh Cổng trước!")));
            return;
        }
        profile.setBossKillQuestClaimed(true);
        plugin.getCurrencyManager().giveCurrency(player, CurrencyManager.GOLD, 1, en);
        plugin.getPlayerDataManager().addExp(player, 200.0);
        plugin.getPlayerDataManager().saveProfile(profile);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.3f);
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&aClaimed reward: &61 Gold Coin &e+ 200 EXP!"
                : "&aĐã nhận thưởng: &61 Hạt Vàng &e+ 200 EXP!")));
    }
}
