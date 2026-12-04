package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.entity.Player;

import java.util.Locale;

public final class QuestManager {

    public static final long DAILY_DURATION_MS = 24L * 60L * 60L * 1000L;
    public static final long WEEKLY_DURATION_MS = 7L * 24L * 60L * 60L * 1000L;

    public static final int DAILY_1_TARGET = 15; // Tieu diet 15 quai
    public static final int DAILY_2_TARGET = 1;  // Hoan thanh 1 Canh Cong
    public static final int DAILY_3_TARGET = 1;  // Cuong hoa trang bi 1 lan

    public static final int WEEKLY_1_TARGET = 3;  // Ha guc 3 Boss Canh Cong
    public static final int WEEKLY_2_TARGET = 80; // Tieu diet 80 quai vat

    private final KwokkuRPG plugin;

    public QuestManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public void checkAndResetTimers(PlayerProfile profile) {
        long now = System.currentTimeMillis();
        boolean changed = false;

        if (profile.getDailyResetTimestamp() <= now) {
            profile.setDailyResetTimestamp(now + DAILY_DURATION_MS);
            profile.setDailyMobKills(0);
            profile.setDailyPortalClears(0);
            profile.setDailyEnhances(0);
            profile.setDaily1Claimed(false);
            profile.setDaily2Claimed(false);
            profile.setDaily3Claimed(false);
            changed = true;
        }

        if (profile.getWeeklyResetTimestamp() <= now) {
            profile.setWeeklyResetTimestamp(now + WEEKLY_DURATION_MS);
            profile.setWeeklyBossKills(0);
            profile.setWeeklyMobKills(0);
            profile.setWeekly1Claimed(false);
            profile.setWeekly2Claimed(false);
            changed = true;
        }

        if (changed) {
            plugin.getPlayerDataManager().saveProfile(profile);
        }
    }

    public String getDailyRemainingFormatted(PlayerProfile profile) {
        checkAndResetTimers(profile);
        long rem = Math.max(0L, profile.getDailyResetTimestamp() - System.currentTimeMillis());
        long hours = rem / 3600000L;
        long mins = (rem % 3600000L) / 60000L;
        long secs = (rem % 60000L) / 1000L;
        return String.format(Locale.US, "%02dh %02dm %02ds", hours, mins, secs);
    }

    public String getWeeklyRemainingFormatted(PlayerProfile profile) {
        checkAndResetTimers(profile);
        long rem = Math.max(0L, profile.getWeeklyResetTimestamp() - System.currentTimeMillis());
        long days = rem / 86400000L;
        long hours = (rem % 86400000L) / 3600000L;
        long mins = (rem % 3600000L) / 60000L;
        return String.format(Locale.US, "%d ngày %02dh %02dm", days, hours, mins);
    }

    public void recordMobKill(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player.getUniqueId());
        checkAndResetTimers(profile);
        profile.setDailyMobKills(profile.getDailyMobKills() + 1);
        profile.setWeeklyMobKills(profile.getWeeklyMobKills() + 1);
        plugin.getPlayerDataManager().saveProfile(profile);
    }

    public void recordPortalBossClear(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player.getUniqueId());
        checkAndResetTimers(profile);
        profile.setDailyPortalClears(profile.getDailyPortalClears() + 1);
        profile.setWeeklyBossKills(profile.getWeeklyBossKills() + 1);
        plugin.getPlayerDataManager().saveProfile(profile);
    }

    public void recordEnhanceAttempt(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player.getUniqueId());
        checkAndResetTimers(profile);
        profile.setDailyEnhances(profile.getDailyEnhances() + 1);
        plugin.getPlayerDataManager().saveProfile(profile);
    }

    public void claimQuestReward(Player player, int questIndex) {
        PlayerDataManager data = plugin.getPlayerDataManager();
        CurrencyManager cm = plugin.getCurrencyManager();
        PlayerProfile profile = data.getProfile(player.getUniqueId());
        checkAndResetTimers(profile);

        switch (questIndex) {
            case 1 -> {
                if (profile.isDaily1Claimed() || profile.getDailyMobKills() < DAILY_1_TARGET) {
                    notifyNotReady(player);
                    return;
                }
                profile.setDaily1Claimed(true);
                profile.addSkillPoints(1);
                data.saveProfile(profile);
                cm.giveCoins(player, CurrencyManager.CoinType.COPPER, 8);
                data.addExp(player, 25.0);
                notifyClaimed(player, "Thợ Săn Ngày (15 Quái)", "+25 EXP, +1 Điểm Kỹ Năng, +8 Hạt Đồng");
            }
            case 2 -> {
                if (profile.isDaily2Claimed() || profile.getDailyPortalClears() < DAILY_2_TARGET) {
                    notifyNotReady(player);
                    return;
                }
                profile.setDaily2Claimed(true);
                profile.addSkillPoints(1);
                data.saveProfile(profile);
                cm.giveCoins(player, CurrencyManager.CoinType.SILVER, 3);
                data.addExp(player, 60.0);
                notifyClaimed(player, "Chinh Phục Cánh Cổng", "+60 EXP, +1 Điểm Kỹ Năng, +3 Hạt Bạc");
            }
            case 3 -> {
                if (profile.isDaily3Claimed() || profile.getDailyEnhances() < DAILY_3_TARGET) {
                    notifyNotReady(player);
                    return;
                }
                profile.setDaily3Claimed(true);
                data.saveProfile(profile);
                cm.giveCoins(player, CurrencyManager.CoinType.COPPER, 6);
                cm.giveCoins(player, CurrencyManager.CoinType.SILVER, 1);
                data.addExp(player, 20.0);
                notifyClaimed(player, "Thợ Rèn Tập Sự", "+20 EXP, +6 Hạt Đồng, +1 Hạt Bạc");
            }
            case 4 -> {
                if (profile.isWeekly1Claimed() || profile.getWeeklyBossKills() < WEEKLY_1_TARGET) {
                    notifyNotReady(player);
                    return;
                }
                profile.setWeekly1Claimed(true);
                profile.addSkillPoints(3);
                data.saveProfile(profile);
                cm.giveCoins(player, CurrencyManager.CoinType.GOLD, 2);
                data.addExp(player, 220.0);
                notifyClaimed(player, "Diệt Chúa Tể Tuần (3 Boss)", "+220 EXP, +3 Điểm Kỹ Năng, +2 Vàng");
            }
            case 5 -> {
                if (profile.isWeekly2Claimed() || profile.getWeeklyMobKills() < WEEKLY_2_TARGET) {
                    notifyNotReady(player);
                    return;
                }
                profile.setWeekly2Claimed(true);
                profile.addSkillPoints(2);
                data.saveProfile(profile);
                cm.giveCoins(player, CurrencyManager.CoinType.SILVER, 6);
                cm.giveCoins(player, CurrencyManager.CoinType.GOLD, 1);
                data.addExp(player, 150.0);
                notifyClaimed(player, "Thanh Trừng Tuần (80 Quái)", "+150 EXP, +2 Điểm Kỹ Năng, +6 Hạt Bạc, +1 Vàng");
            }
            default -> {
            }
        }
    }

    private void notifyNotReady(Player player) {
        player.sendMessage(ColorUtil.toComponent(
                plugin.getPrefix() + "&cNhiệm vụ này chưa hoàn thành hoặc bạn đã nhận thưởng rồi!"
        ));
        player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
    }

    private void notifyClaimed(Player player, String questName, String rewards) {
        player.sendMessage(ColorUtil.toComponent(
                plugin.getPrefix() + "&a&lHOÀN THÀNH NHIỆM VỤ: &e" + questName + " &7(" + rewards + "&7)"
        ));
        player.playSound(player.getLocation(), "ui.toast.challenge_complete", 1.0f, 1.15f);
    }
}
