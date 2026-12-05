package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.GuildQuest;
import com.kwokku.rpg.models.GuildQuestType;
import com.kwokku.rpg.models.GuildRank;
import com.kwokku.rpg.models.GuildReward;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class GuildManager {

    private final KwokkuRPG plugin;
    private final GuildQuestCatalog questCatalog;
    private final GuildRewardCatalog rewardCatalog;

    private final File locationsFile;
    private FileConfiguration locationsConfig;
    private final Set<String> boardBlockKeys = ConcurrentHashMap.newKeySet();

    private UUID activeEmergencyBossId;
    private final Set<UUID> activeEmergencyGuards = ConcurrentHashMap.newKeySet();
    private Location activeEmergencyLocation;
    private long nextEmergencyEpochSeconds;
    private long emergencyExpireEpochSeconds;
    private BukkitTask emergencySchedulerTask;

    // v2.8.2 Undo snapshot for /k guild spawn
    private final java.util.Deque<GuildHallSnapshot> spawnUndoStack = new java.util.ArrayDeque<>();

    private static final class GuildHallSnapshot {
        final String worldName;
        final Map<String, BlockData> originalBlocks = new java.util.LinkedHashMap<>();
        final List<UUID> spawnedEntityIds = new ArrayList<>();
        final Block boardBlock;

        GuildHallSnapshot(String worldName, Block boardBlock) {
            this.worldName = worldName;
            this.boardBlock = boardBlock;
        }
    }

    public GuildManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        this.questCatalog = new GuildQuestCatalog();
        this.rewardCatalog = new GuildRewardCatalog(plugin);
        this.locationsFile = new File(new File(plugin.getDataFolder(), "data"), "guild_locations.yml");
        loadLocations();
        int interval = plugin.getConfig().getInt("guild.emergency-interval-seconds", 2700);
        this.nextEmergencyEpochSeconds = (System.currentTimeMillis() / 1000L) + interval;
    }

    private void loadLocations() {
        File parent = locationsFile.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        if (!locationsFile.exists()) {
            try { locationsFile.createNewFile(); } catch (IOException ignored) {}
        }
        this.locationsConfig = YamlConfiguration.loadConfiguration(locationsFile);
        boardBlockKeys.clear();
        boardBlockKeys.addAll(locationsConfig.getStringList("boards"));
    }

    private void saveLocations() {
        locationsConfig.set("boards", new ArrayList<>(boardBlockKeys));
        try { locationsConfig.save(locationsFile); } catch (IOException e) {
            plugin.getLogger().warning("Khong the luu data/guild_locations.yml: " + e.getMessage());
        }
    }

    public GuildQuestCatalog getQuestCatalog() { return questCatalog; }
    public GuildRewardCatalog getRewardCatalog() { return rewardCatalog; }
    public boolean isRequireVisitHall() { return plugin.getConfig().getBoolean("guild.require-visit-hall", false); }

    public void startScheduler() {
        if (emergencySchedulerTask != null && !emergencySchedulerTask.isCancelled()) emergencySchedulerTask.cancel();
        emergencySchedulerTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tickEmergency, 20L * 5, 20L * 5);
    }

    private void tickEmergency() {
        long now = System.currentTimeMillis() / 1000L;
        if (activeEmergencyBossId != null) {
            Entity e = Bukkit.getEntity(activeEmergencyBossId);
            if (e == null || !e.isValid() || e.isDead()) {
                clearEmergencyState();
            } else if (now >= emergencyExpireEpochSeconds) {
                broadcastAll(
                        "&c⏰ Ủy Thác Khẩn Cấp ngoài thế giới đã kết thúc vì quá thời gian!",
                        "&c⏰ The World Emergency Bounty has expired!"
                );
                clearEmergencyState();
            }
            return;
        }
        if (now >= nextEmergencyEpochSeconds && !Bukkit.getOnlinePlayers().isEmpty()) {
            spawnEmergencyBounty(null);
            int interval = plugin.getConfig().getInt("guild.emergency-interval-seconds", 2700);
            nextEmergencyEpochSeconds = now + interval;
        }
    }

    public void registerAdventurer(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        if (profile.isGuildRegistered()) {
            reissueCard(player);
            return;
        }
        profile.setGuildRegistered(true);
        profile.setGuildRank(GuildRank.F);
        ensureDailyBoard(profile);
        plugin.getPlayerDataManager().saveProfile(profile);
        giveOrDrop(player, plugin.getWeaponManager().createGuildCard(player, profile));
        plugin.getScoreboardManager().updateScoreboard(player);

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.9f, 1.15f);
        player.showTitle(Title.title(
                ColorUtil.toComponent(en ? "&6&l🏰 ADVENTURER REGISTERED!" : "&6&l🏰 ĐĂNG KÝ HỘI THÀNH CÔNG!"),
                ColorUtil.toComponent(en ? "&7Issued Rank [F] Adventurer's Card!" : "&7Đã cấp Thẻ Mạo Hiểm Giả Hạng [F]!"),
                Title.Times.times(Duration.ofMillis(300), Duration.ofMillis(2600), Duration.ofMillis(600))
        ));
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&aWelcome to the &6Adventurer's Guild&a! Right-click your Card anytime or check the Quest Board (&e/k guild board&a)."
                : "&aChào mừng gia nhập &6Hội Mạo Hiểm Giả&a! Chuột phải vào Thẻ bất cứ đâu để xem nhiệm vụ hoặc mở Bảng Ủy Thác (&e/k guild board&a).")));
    }

    public void reissueCard(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        if (!profile.isGuildRegistered()) {
            registerAdventurer(player);
            return;
        }
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            if (plugin.getWeaponManager().isGuildCard(contents[i])) contents[i] = null;
        }
        player.getInventory().setContents(contents);
        giveOrDrop(player, plugin.getWeaponManager().createGuildCard(player, profile));
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.25f);
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&aUpdated & re-issued your Adventurer's Card " + profile.getGuildRank().getBadge() + "&a!"
                : "&aĐã cập nhật & cấp lại Thẻ Mạo Hiểm Giả " + profile.getGuildRank().getBadge() + "&a!")));
    }

    public void ensureDailyBoard(PlayerProfile profile) {
        long now = System.currentTimeMillis() / 1000L;
        if (profile.getBoardQuestIds().isEmpty() || now >= profile.getBoardResetEpochSeconds()) {
            rollNewBoard(profile);
        }
    }

    public void rollNewBoard(PlayerProfile profile) {
        int boardSize = Math.max(6, Math.min(21, plugin.getConfig().getInt("guild.board-size", 12)));
        int hours = Math.max(1, plugin.getConfig().getInt("guild.board-refresh-hours", 24));
        List<String> previousIds = new ArrayList<>(profile.getBoardQuestIds());
        List<GuildQuest> rolled = questCatalog.rollBoardForRank(profile.getGuildRank(), boardSize, previousIds);
        profile.getBoardQuestIds().clear();
        for (GuildQuest q : rolled) profile.getBoardQuestIds().add(q.getId());
        profile.setBoardResetEpochSeconds((System.currentTimeMillis() / 1000L) + (hours * 3600L));
        plugin.getPlayerDataManager().saveProfile(profile);
    }

    public String getFormattedBoardRefresh(PlayerProfile profile) {
        long rem = Math.max(0L, profile.getBoardResetEpochSeconds() - (System.currentTimeMillis() / 1000L));
        return String.format("%02dh %02dm %02ds", rem / 3600L, (rem % 3600L) / 60L, rem % 60L);
    }

    public void rerollBoardForPlayer(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        long todayKey = System.currentTimeMillis() / 86_400_000L;

        if (profile.getGuildRank().hasFreeDailyReroll() && profile.getFreeRerollDayKey() < todayKey) {
            profile.setFreeRerollDayKey(todayKey);
            rollNewBoard(profile);
            player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0f, 1.2f);
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&aUsed your Rank " + profile.getGuildRank().getBadge() + " &afree daily Quest Board refresh!"
                    : "&aĐã dùng lượt làm mới Bảng Ủy Thác miễn phí hôm nay của Hạng " + profile.getGuildRank().getBadge() + "&a!")));
            return;
        }

        int cost = plugin.getConfig().getInt("guild.reroll-cost-silver", 2);
        if (!plugin.getCurrencyManager().takeCurrency(player, CurrencyManager.SILVER, cost)) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&cYou need &f" + cost + " Silver Coins &cto refresh the Quest Board!"
                    : "&cBạn cần &f" + cost + " Hạt Bạc &cđể đổi mới Bảng Ủy Thác ngay!")));
            return;
        }
        rollNewBoard(profile);
        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0f, 1.2f);
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&aRefreshed the Adventurer's Quest Board with 12 new commissions!"
                : "&aĐã làm mới Bảng Ủy Thác với 12 nhiệm vụ ngẫu nhiên mới!")));
    }

    public boolean acceptQuest(Player player, String questId) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        if (!profile.isGuildRegistered()) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&cRegister as an Adventurer first at Guild Reception (&e/k guild register&c)!"
                    : "&cHãy đăng ký Thẻ Mạo Hiểm Giả trước (&e/k guild register&c)!")));
            return false;
        }
        GuildQuest quest = questCatalog.getById(questId);
        if (quest == null || quest.isPromotionExam()) return false;
        if (profile.getActiveGuildQuests().containsKey(questId)) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&eYou already accepted this commission!" : "&eBạn đã nhận ủy thác này rồi!")));
            return false;
        }
        int maxSlots = profile.getGuildRank().getMaxActiveQuests();
        if (profile.getActiveGuildQuests().size() >= maxSlots) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&cMax active quests reached (" + maxSlots + ") for Rank " + profile.getGuildRank().getBadge() + "&c! Finish or abandon one first."
                    : "&cĐã đạt giới hạn nhận cùng lúc (" + maxSlots + " nhiệm vụ) của Hạng " + profile.getGuildRank().getBadge() + "&c! Hãy hoàn thành hoặc hủy bớt.")));
            return false;
        }
        profile.getActiveGuildQuests().put(questId, 0);
        plugin.getPlayerDataManager().saveProfile(profile);
        player.playSound(player.getLocation(), Sound.ITEM_BOOK_PAGE_TURN, 1.0f, 1.15f);
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&aAccepted commission: &e" + quest.getName(true) + " &7(" + quest.getDescription(true) + ")"
                : "&aĐã nhận ủy thác: &e" + quest.getName(false) + " &7(" + quest.getDescription(false) + ")")));
        return true;
    }

    public boolean abandonQuest(Player player, String questId) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        if (profile.getActiveGuildQuests().remove(questId) == null) return false;
        plugin.getPlayerDataManager().saveProfile(profile);
        player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 0.8f);
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&eAbandoned commission. You can pick a new one on the Board."
                : "&eĐã hủy bỏ ủy thác. Bạn có thể nhận tờ mới trên Bảng Nhiệm Vụ.")));
        return true;
    }

    public boolean startPromotionExam(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        GuildRank rank = profile.getGuildRank();
        if (rank.next() == null || rank.getPromotionQuestId() == null) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&6You have already reached the highest Rank [S]!" : "&6Bạn đã đạt cấp bậc cao nhất Huyền Thoại [S]!")));
            return false;
        }
        if (profile.getGuildFame() < rank.getNextRankFame()) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&cYou need &e" + rank.getNextRankFame() + " Fame &cto take the Promotion Exam (Current: " + profile.getGuildFame() + ")."
                    : "&cBạn cần đủ &e" + rank.getNextRankFame() + " Danh Vọng &cđể nhận Bài Thi Thăng Hạng (Hiện có: " + profile.getGuildFame() + ").")));
            return false;
        }
        if (profile.getActivePromotionQuestId() != null) return claimPromotionExam(player);
        GuildQuest exam = questCatalog.getById(rank.getPromotionQuestId());
        if (exam == null) return false;
        profile.setActivePromotionQuestId(exam.getId());
        profile.setPromotionProgress(0);
        plugin.getPlayerDataManager().saveProfile(profile);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 0.6f, 1.4f);
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&6&l★ PROMOTION EXAM STARTED: &e" + exam.getName(true) + " &7— " + exam.getDescription(true)
                : "&6&l★ ĐÃ NHẬN BÀI THI THĂNG HẠNG: &e" + exam.getName(false) + " &7— " + exam.getDescription(false))));
        return true;
    }

    public boolean claimPromotionExam(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        String examId = profile.getActivePromotionQuestId();
        if (examId == null) return false;
        GuildQuest exam = questCatalog.getById(examId);
        if (exam == null) {
            profile.setActivePromotionQuestId(null);
            return false;
        }
        if (exam.getType() == GuildQuestType.DELIVER_ITEM) {
            if (!consumeDeliveryItems(player, exam.getTargetKey(), exam.getRequiredAmount())) {
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                        ? "&cYou don't have enough required items in your inventory for the Promotion Exam!"
                        : "&cBạn chưa đủ vật phẩm giao nộp trong túi cho Bài Thi Thăng Hạng!")));
                return false;
            }
        } else if (profile.getPromotionProgress() < exam.getRequiredAmount()) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&cPromotion Exam progress: &e" + profile.getPromotionProgress() + "/" + exam.getRequiredAmount()
                    : "&cTiến độ Bài Thi Thăng Hạng: &e" + profile.getPromotionProgress() + "/" + exam.getRequiredAmount())));
            return false;
        }

        GuildRank next = profile.getGuildRank().next();
        if (next != null) profile.setGuildRank(next);
        profile.setActivePromotionQuestId(null);
        profile.setPromotionProgress(0);
        profile.setGuildQuestsCompleted(profile.getGuildQuestsCompleted() + 1);
        rollNewBoard(profile);

        plugin.getPlayerDataManager().addExp(player, exam.getExpReward());
        GuildReward rew = rewardCatalog.getById(exam.getRewardId());
        if (rew != null) rew.grant(player, en);
        plugin.getPlayerDataManager().saveProfile(profile);
        reissueCard(player);
        plugin.getScoreboardManager().updateScoreboard(player);

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.1f);
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1.2, 0), 35, 0.7, 0.8, 0.7, 0.15);
        broadcastAll(
                "&6&l★ THĂNG HẠNG HỘI! &e" + player.getName() + " &fđã vượt qua bài thi và thăng lên " + profile.getGuildRank().getFullDisplay(false) + "&f!",
                "&6&l★ GUILD PROMOTION! &e" + player.getName() + " &fpassed the exam and ascended to " + profile.getGuildRank().getFullDisplay(true) + "&f!"
        );
        return true;
    }

    public boolean claimQuest(Player player, String questId) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        Integer prog = profile.getActiveGuildQuests().get(questId);
        if (prog == null) return false;
        GuildQuest quest = questCatalog.getById(questId);
        if (quest == null) {
            profile.getActiveGuildQuests().remove(questId);
            return false;
        }

        if (quest.getType() == GuildQuestType.DELIVER_ITEM) {
            if (!consumeDeliveryItems(player, quest.getTargetKey(), quest.getRequiredAmount())) {
                int have = countDeliveryItems(player, quest.getTargetKey());
                player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                        ? "&cNeed " + quest.getRequiredAmount() + "x " + quest.getTargetKey() + " in inventory (Have: " + have + ")."
                        : "&cBạn cần đủ " + quest.getRequiredAmount() + "x " + quest.getTargetKey() + " trong túi để giao nộp (Đang có: " + have + ").")));
                return false;
            }
        } else if (prog < quest.getRequiredAmount()) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&cNot finished yet! Progress: &e" + prog + "/" + quest.getRequiredAmount()
                    : "&cNhiệm vụ chưa xong! Tiến độ: &e" + prog + "/" + quest.getRequiredAmount())));
            return false;
        }

        profile.getActiveGuildQuests().remove(questId);
        profile.getBoardQuestIds().remove(questId);
        profile.addGuildFame(quest.getFameReward());
        profile.setGuildQuestsCompleted(profile.getGuildQuestsCompleted() + 1);
        plugin.getPlayerDataManager().addExp(player, quest.getExpReward());

        GuildReward reward = rewardCatalog.getById(quest.getRewardId());
        if (reward != null) reward.grant(player, en);
        plugin.getPlayerDataManager().saveProfile(profile);
        plugin.getScoreboardManager().updateScoreboard(player);

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.9f, 1.2f);
        player.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1.2, 0), 16, 0.5, 0.5, 0.5, 0.05);
        String rewLabel = reward != null ? reward.getLabel(en) : "";
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&a&lCOMMISSION CLEARED: &e" + quest.getName(true) + " &7(+" + quest.getFameReward() + " Fame, +" + (int) quest.getExpReward() + " EXP, " + rewLabel + "&7)"
                : "&a&lHOÀN THÀNH ỦY THÁC: &e" + quest.getName(false) + " &7(+" + quest.getFameReward() + " Danh Vọng, +" + (int) quest.getExpReward() + " EXP, " + rewLabel + "&7)")));

        GuildRank rank = profile.getGuildRank();
        if (rank.next() != null && profile.getGuildFame() >= rank.getNextRankFame() && profile.getActivePromotionQuestId() == null) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&6★ You have enough Fame for the &eRank [" + rank.next().getCode() + "] Promotion Exam&6! Visit Guild Reception (&e/k guild&6)."
                    : "&6★ Bạn đã đủ Danh Vọng để làm &eBài Thi Thăng Hạng [" + rank.next().getCode() + "]&6! Hãy gặp Tiếp Tân Hội (&e/k guild&6).")));
        }
        return true;
    }

    public void onProgress(Player player, GuildQuestType type, String targetKey, int delta) {
        if (player == null || delta <= 0) return;
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        if (!profile.isGuildRegistered()) return;
        boolean en = profile.isEnglish();

        if (!profile.getActiveGuildQuests().isEmpty()) {
            for (Map.Entry<String, Integer> entry : new ArrayList<>(profile.getActiveGuildQuests().entrySet())) {
                GuildQuest q = questCatalog.getById(entry.getKey());
                if (q == null || q.getType() != type || !matchesTarget(q.getTargetKey(), targetKey)) continue;
                int prev = entry.getValue();
                if (prev >= q.getRequiredAmount()) continue;
                int next = Math.min(q.getRequiredAmount(), prev + delta);
                profile.getActiveGuildQuests().put(q.getId(), next);
                if (next >= q.getRequiredAmount()) {
                    player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.35f);
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                            ? "&a✔ Commission ready to report: &e" + q.getName(true) + " &7(Report at Guild /k guild active)"
                            : "&a✔ Đã hoàn thành mục tiêu ủy thác: &e" + q.getName(false) + " &7(Báo cáo tại Hội /k guild active)")));
                } else if (type != GuildQuestType.EXPLORE_DISTANCE || next / 100 > prev / 100) {
                    player.sendActionBar(ColorUtil.toComponent("&6[" + q.getName(en) + "] &e" + next + "/" + q.getRequiredAmount()));
                }
            }
        }

        String promoId = profile.getActivePromotionQuestId();
        if (promoId != null) {
            GuildQuest exam = questCatalog.getById(promoId);
            if (exam != null && exam.getType() == type && matchesTarget(exam.getTargetKey(), targetKey)) {
                int prev = profile.getPromotionProgress();
                if (prev < exam.getRequiredAmount()) {
                    int next = Math.min(exam.getRequiredAmount(), prev + delta);
                    profile.setPromotionProgress(next);
                    if (next >= exam.getRequiredAmount()) {
                        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 0.8f, 1.3f);
                        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                                ? "&6★ Promotion Exam objective complete! Report back to Guild Reception (&e/k guild&6)!"
                                : "&6★ Đã xong mục tiêu Bài Thi Thăng Hạng! Hãy về báo cáo Tiếp Tân (&e/k guild&6)!")));
                    } else {
                        player.sendActionBar(ColorUtil.toComponent("&6[" + exam.getName(en) + "] &e" + next + "/" + exam.getRequiredAmount()));
                    }
                }
            }
        }
    }

    private boolean matchesTarget(String questTarget, String eventTarget) {
        return questTarget != null && eventTarget != null && questTarget.equalsIgnoreCase(eventTarget);
    }

    private boolean isEligibleDeliveryStack(ItemStack item, Material targetMat) {
        if (item == null || item.getType() != targetMat) return false;
        if (plugin.getCurrencyManager().getCurrencyType(item) != null) return false;
        String consId = plugin.getWeaponManager().getConsumableId(item);
        if ("mutated_rotten_flesh".equalsIgnoreCase(consId)) {
            return targetMat == Material.ROTTEN_FLESH;
        }
        String itemType = plugin.getWeaponManager().getItemType(item);
        if (itemType != null) return false;
        return !item.hasItemMeta() || !item.getItemMeta().hasDisplayName();
    }

    public int countDeliveryItems(Player player, String materialName) {
        Material mat = Material.matchMaterial(materialName);
        if (mat == null) return 0;
        int total = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (isEligibleDeliveryStack(item, mat)) total += item.getAmount();
        }
        return total;
    }

    private boolean consumeDeliveryItems(Player player, String materialName, int required) {
        if (countDeliveryItems(player, materialName) < required) return false;
        Material mat = Material.matchMaterial(materialName);
        if (mat == null) return false;
        int rem = required;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && rem > 0; i++) {
            ItemStack item = contents[i];
            if (!isEligibleDeliveryStack(item, mat)) continue;
            int take = Math.min(rem, item.getAmount());
            if (take >= item.getAmount()) contents[i] = null;
            else item.setAmount(item.getAmount() - take);
            rem -= take;
        }
        player.getInventory().setContents(contents);
        return true;
    }

    public void openGuildCrate(Player player, ItemStack hand, GuildRank crateRank) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        if (hand.getAmount() <= 1) player.getInventory().setItemInMainHand(null);
        else hand.setAmount(hand.getAmount() - 1);
        GuildReward rew = rewardCatalog.rollRewardForRank(crateRank);
        rew.grant(player, en);
        onProgress(player, GuildQuestType.FORGE_ACTION, "OPEN_CRATE", 1);

        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.3f);
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1.1, 0), 22, 0.5, 0.6, 0.5, 0.12);
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&6🎁 Opened Guild Crate " + crateRank.getBadge() + " &6and received: " + rew.getLabel(true)
                : "&6🎁 Đã mở Rương Thưởng Hội " + crateRank.getBadge() + " &6và nhận được: " + rew.getLabel(false))));
    }

    public Villager spawnReceptionistNpc(Location loc) {
        if (loc == null || loc.getWorld() == null) return null;
        Villager npc = (Villager) loc.getWorld().spawnEntity(loc, EntityType.VILLAGER);
        npc.setAI(false);
        npc.setInvulnerable(true);
        npc.setSilent(true);
        npc.setCollidable(false);
        npc.setRemoveWhenFarAway(false);
        npc.setProfession(Villager.Profession.LIBRARIAN);
        npc.customName(ColorUtil.toComponent("&6&l🏰 Tiếp Tân Hội Mạo Hiểm Giả &7(Chuột Phải)"));
        npc.setCustomNameVisible(true);
        npc.getPersistentDataContainer().set(plugin.getKeys().guildNpc, PersistentDataType.STRING, "RECEPTION");
        return npc;
    }

    public boolean isReceptionistNpc(Entity entity) {
        return entity != null && "RECEPTION".equals(entity.getPersistentDataContainer().get(plugin.getKeys().guildNpc, PersistentDataType.STRING));
    }

    public void registerQuestBoardBlock(Block block) {
        if (block == null || block.getWorld() == null) return;
        boardBlockKeys.add(blockKey(block));
        saveLocations();

        Location holoLoc = block.getLocation().add(0.5, 1.35, 0.5);
        ArmorStand stand = (ArmorStand) block.getWorld().spawnEntity(holoLoc, EntityType.ARMOR_STAND);
        stand.setVisible(false);
        stand.setGravity(false);
        stand.setMarker(true);
        stand.setCustomNameVisible(true);
        stand.setRemoveWhenFarAway(false);
        stand.customName(ColorUtil.toComponent("&e&l📜 Bảng Ủy Thác Hội Mạo Hiểm &7(Chuột Phải)"));
    }

    public boolean isQuestBoardBlock(Block block) {
        return block != null && boardBlockKeys.contains(blockKey(block));
    }

    public void unregisterQuestBoardBlock(Block block) {
        if (block == null || block.getWorld() == null) return;
        if (boardBlockKeys.remove(blockKey(block))) {
            saveLocations();
            Location center = block.getLocation().add(0.5, 1.35, 0.5);
            for (Entity e : block.getWorld().getNearbyEntities(center, 1.0, 1.5, 1.0)) {
                if (e instanceof ArmorStand stand && stand.isMarker()) {
                    stand.remove();
                }
            }
        }
    }

    private String blockKey(Block b) {
        return b.getWorld().getName() + ":" + b.getX() + ":" + b.getY() + ":" + b.getZ();
    }

    public void spawnGuildHallStructure(Player admin) {
        Location base = admin.getLocation().getBlock().getLocation().add(2, 0, -4);
        World w = base.getWorld();
        if (w == null) return;
        int bx = base.getBlockX(), by = base.getBlockY(), bz = base.getBlockZ();

        Block boardBlock = w.getBlockAt(bx + 4, by, bz + 1);
        GuildHallSnapshot snap = new GuildHallSnapshot(w.getName(), boardBlock);
        for (int dx = 0; dx <= 10; dx++) {
            for (int dz = 0; dz <= 8; dz++) {
                for (int dy = -1; dy <= 5; dy++) {
                    Block b = w.getBlockAt(bx + dx, by + dy, bz + dz);
                    snap.originalBlocks.put((bx + dx) + ":" + (by + dy) + ":" + (bz + dz), b.getBlockData().clone());
                }
            }
        }

        for (int dx = 0; dx <= 10; dx++) {
            for (int dz = 0; dz <= 8; dz++) {
                boolean border = (dx == 0 || dx == 10 || dz == 0 || dz == 8);
                boolean corner = (dx == 0 || dx == 10) && (dz == 0 || dz == 8);
                boolean doorway = (dx == 0 && dz >= 3 && dz <= 5);

                w.getBlockAt(bx + dx, by - 1, bz + dz).setType(border ? Material.STONE_BRICKS : Material.OAK_PLANKS, false);
                for (int dy = 0; dy <= 5; dy++) w.getBlockAt(bx + dx, by + dy, bz + dz).setType(Material.AIR, false);

                if (border) {
                    for (int dy = 0; dy <= 3; dy++) {
                        if (doorway && dy <= 2) continue;
                        if (corner) w.getBlockAt(bx + dx, by + dy, bz + dz).setType(Material.SPRUCE_LOG, false);
                        else if (dy == 0) w.getBlockAt(bx + dx, by + dy, bz + dz).setType(Material.COBBLESTONE, false);
                        else if (dy == 2 && (dx == 5 || dz == 4)) w.getBlockAt(bx + dx, by + dy, bz + dz).setType(Material.GLASS_PANE, false);
                        else w.getBlockAt(bx + dx, by + dy, bz + dz).setType(Material.SPRUCE_PLANKS, false);
                    }
                }
                w.getBlockAt(bx + dx, by + 4, bz + dz).setType(border ? Material.SPRUCE_LOG : Material.SPRUCE_PLANKS, false);
                if (!border && dx >= 1 && dx <= 9 && dz >= 1 && dz <= 7) {
                    w.getBlockAt(bx + dx, by + 5, bz + dz).setType(Material.DARK_OAK_FENCE, false);
                }
            }
        }

        for (int dx = 1; dx <= 6; dx++) w.getBlockAt(bx + dx, by, bz + 4).setType(Material.RED_CARPET, false);
        for (int dz = 2; dz <= 6; dz++) w.getBlockAt(bx + 7, by, bz + dz).setType(Material.OAK_STAIRS, false);
        w.getBlockAt(bx + 2, by + 3, bz + 2).setType(Material.LANTERN, false);
        w.getBlockAt(bx + 2, by + 3, bz + 6).setType(Material.LANTERN, false);
        w.getBlockAt(bx + 8, by + 3, bz + 4).setType(Material.LANTERN, false);

        boardBlock.setType(Material.LECTERN, false);
        registerQuestBoardBlock(boardBlock);

        Villager npc = spawnReceptionistNpc(new Location(w, bx + 8.5, by, bz + 4.5, 90f, 0f));
        if (npc != null) snap.spawnedEntityIds.add(npc.getUniqueId());

        spawnUndoStack.push(snap);
        while (spawnUndoStack.size() > 5) spawnUndoStack.removeLast();

        boolean en = plugin.getPlayerDataManager().getProfile(admin).isEnglish();
        admin.playSound(admin.getLocation(), Sound.BLOCK_ANVIL_USE, 0.9f, 1.1f);
        admin.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&a🏰 Built the Adventurer's Guild Hall with Receptionist NPC & Quest Board! (Use &e/k guild undo &ato revert)"
                : "&a🏰 Đã dựng xong Hội Quán Mạo Hiểm Giả kèm NPC Tiếp Tân & Bảng Ủy Thác! (Dùng &e/k guild undo &anếu muốn hoàn tác)")));
    }

    public void undoLastGuildHallSpawn(Player admin) {
        boolean en = plugin.getPlayerDataManager().getProfile(admin).isEnglish();
        if (spawnUndoStack.isEmpty()) {
            admin.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&cNothing to undo! No recent /k guild spawn recorded in this session."
                    : "&cKhông có Hội Quán nào vừa dựng trong phiên này để hoàn tác!")));
            return;
        }
        GuildHallSnapshot snap = spawnUndoStack.pop();
        World w = Bukkit.getWorld(snap.worldName);
        if (w == null) {
            admin.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&cTarget world is not loaded." : "&cThế giới chứa Hội Quán chưa được tải.")));
            return;
        }
        if (snap.boardBlock != null) {
            unregisterQuestBoardBlock(snap.boardBlock);
        }
        for (UUID eid : snap.spawnedEntityIds) {
            Entity e = Bukkit.getEntity(eid);
            if (e != null && e.isValid()) e.remove();
        }
        for (Map.Entry<String, BlockData> entry : snap.originalBlocks.entrySet()) {
            String[] parts = entry.getKey().split(":");
            int x = Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);
            int z = Integer.parseInt(parts[2]);
            w.getBlockAt(x, y, z).setBlockData(entry.getValue(), false);
        }
        admin.playSound(admin.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.9f, 0.9f);
        admin.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&a↩ Reverted the last Guild Hall spawn, removed NPC & restored original terrain!"
                : "&a↩ Đã hoàn tác Hội Quán vừa dựng, xóa NPC Tiếp Tân, Bảng Ủy Thác và trả lại địa hình cũ!")));
    }

    public boolean hasActiveEmergency() {
        return activeEmergencyBossId != null && activeEmergencyLocation != null && activeEmergencyLocation.getWorld() != null;
    }

    public void spawnEmergencyBounty(Player adminCaller) {
        clearEmergencyState();
        World world = resolveOverworld(adminCaller);
        if (world == null) return;
        Location anchor = adminCaller != null ? adminCaller.getLocation()
                : (!world.getPlayers().isEmpty() ? world.getPlayers().get(0).getLocation() : world.getSpawnLocation());
        int minR = adminCaller != null ? 10 : plugin.getConfig().getInt("guild.emergency-min-radius", 60);
        int maxR = adminCaller != null ? 20 : plugin.getConfig().getInt("guild.emergency-max-radius", 180);

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        double angle = rng.nextDouble(0, Math.PI * 2.0);
        double dist = rng.nextDouble(minR, Math.max(minR + 1, maxR));
        int x = (int) Math.round(anchor.getX() + Math.cos(angle) * dist);
        int z = (int) Math.round(anchor.getZ() + Math.sin(angle) * dist);
        int y = world.getHighestBlockYAt(x, z) + 1;
        Location loc = new Location(world, x + 0.5, y, z + 0.5);

        LivingEntity boss = (LivingEntity) world.spawnEntity(loc, EntityType.WITHER_SKELETON);
        CompatUtil.setBaseAttribute(boss, CompatUtil.maxHealthAttribute(), 420.0);
        CompatUtil.setBaseAttribute(boss, CompatUtil.attackDamageAttribute(), 16.0);
        CompatUtil.setEntityScale(boss, 1.45);
        boss.setHealth(420.0);
        boss.customName(ColorUtil.toComponent("&4&l☠ THỦ LĨNH TRUY NÃ KHẨN CẤP &e[Bounty]"));
        boss.setCustomNameVisible(true);
        boss.setRemoveWhenFarAway(false);
        boss.getPersistentDataContainer().set(plugin.getKeys().emergencyBounty, PersistentDataType.BYTE, (byte) 1);
        EntityEquipment eq = boss.getEquipment();
        if (eq != null) {
            eq.setHelmet(new ItemStack(Material.NETHERITE_HELMET));
            eq.setChestplate(new ItemStack(Material.DIAMOND_CHESTPLATE));
            eq.setItemInMainHand(new ItemStack(Material.NETHERITE_AXE));
            eq.setHelmetDropChance(0f);
            eq.setChestplateDropChance(0f);
            eq.setItemInMainHandDropChance(0f);
        }

        this.activeEmergencyBossId = boss.getUniqueId();
        this.activeEmergencyLocation = loc;
        this.emergencyExpireEpochSeconds = (System.currentTimeMillis() / 1000L) + 600L;

        for (int i = 0; i < 3; i++) {
            LivingEntity guard = (LivingEntity) world.spawnEntity(loc.clone().add(rng.nextDouble(-3, 3), 0, rng.nextDouble(-3, 3)), EntityType.PILLAGER);
            CompatUtil.setBaseAttribute(guard, CompatUtil.maxHealthAttribute(), 80.0);
            guard.setHealth(80.0);
            guard.customName(ColorUtil.toComponent("&c⚔ Cận Vệ Truy Nã"));
            guard.setCustomNameVisible(true);
            activeEmergencyGuards.add(guard.getUniqueId());
        }

        for (Player p : Bukkit.getOnlinePlayers()) {
            boolean en = plugin.getPlayerDataManager().getProfile(p).isEnglish();
            p.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&4&l⚠ EMERGENCY GUILD BOUNTY! &fA wanted Boss appeared at &eX: " + x + ", Y: " + y + ", Z: " + z + "&f! Slay it for +80 Fame, 2 Gold & Guild Crate!"
                    : "&4&l⚠ ỦY THÁC KHẨN CẤP NGOÀI WORLD! &fThủ Lĩnh Truy Nã xuất hiện tại &eX: " + x + ", Y: " + y + ", Z: " + z + "&f! Hạ gục nhận ngay +80 Danh Vọng, 2 Hạt Vàng & Rương Hội!")));
            Component btn = ColorUtil.clickableCommand(
                    en ? "&c&l[ ⚔ CLICK TO TELEPORT NEAR BOUNTY ]" : "&c&l[ ⚔ BẤM ĐỂ DỊCH CHUYỂN TỚI GẦN TRUY NÃ ]",
                    "/k guild tpbounty",
                    en ? "&eTeleport safely 12 blocks away from the Emergency Bounty" : "&eDịch chuyển an toàn cách Thủ Lĩnh Truy Nã 12 block"
            );
            p.sendMessage(btn);
            p.playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.5f, 1.3f);
        }
    }

    public void teleportNearEmergency(Player player) {
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        if (!hasActiveEmergency()) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&cNo Emergency Bounty is active right now!" : "&cHiện không có Ủy Thác Khẩn Cấp nào đang diễn ra!")));
            return;
        }
        if (plugin.getCooldownManager().isOnCooldown(player.getUniqueId(), "tpbounty")) {
            double rem = plugin.getCooldownManager().getRemainingSeconds(player.getUniqueId(), "tpbounty");
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + String.format(en
                    ? "&cWait %.1fs before using /k guild tpbounty again!"
                    : "&cChờ %.1fs trước khi dùng lại /k guild tpbounty!", rem)));
            return;
        }
        World w = activeEmergencyLocation.getWorld();
        int tx = activeEmergencyLocation.getBlockX() + 12;
        int tz = activeEmergencyLocation.getBlockZ();
        int ty = w.getHighestBlockYAt(tx, tz) + 1;
        Location spot = new Location(w, tx + 0.5, ty, tz + 0.5);
        spot.setDirection(activeEmergencyLocation.toVector().subtract(spot.toVector()));
        plugin.getCooldownManager().setCooldown(player.getUniqueId(), "tpbounty", 10.0);
        player.teleport(spot);
        player.playSound(spot, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.1f);
    }

    public boolean handleEmergencyBossDeath(LivingEntity entity, Player killer) {
        if (entity == null || !entity.getPersistentDataContainer().has(plugin.getKeys().emergencyBounty, PersistentDataType.BYTE)) {
            return false;
        }
        clearEmergencyState();
        if (killer != null) {
            PlayerProfile profile = plugin.getPlayerDataManager().getProfile(killer);
            boolean en = profile.isEnglish();
            if (profile.isGuildRegistered()) {
                profile.addGuildFame(80);
                onProgress(killer, GuildQuestType.EMERGENCY_BOUNTY, "WORLD_BOUNTY", 1);
            }
            plugin.getCurrencyManager().giveCurrency(killer, CurrencyManager.GOLD, 2, en);
            plugin.getPlayerDataManager().addExp(killer, 220.0);
            giveOrDrop(killer, plugin.getWeaponManager().createGuildCrate(profile.getGuildRank(), 1, en));
            plugin.getPlayerDataManager().saveProfile(profile);
            broadcastAll(
                    "&6&l🏆 ỦY THÁC KHẨN CẤP HOÀN TẤT! &e" + killer.getName() + " &fđã hạ gục Thủ Lĩnh Truy Nã (+80 Danh Vọng, 2 Hạt Vàng & Rương Hội)!",
                    "&6&l🏆 EMERGENCY BOUNTY CLEARED! &e" + killer.getName() + " &fslayed the Bounty Leader (+80 Fame, 2 Gold & Guild Crate)!"
            );
        }
        return true;
    }

    private void clearEmergencyState() {
        if (activeEmergencyBossId != null) {
            Entity e = Bukkit.getEntity(activeEmergencyBossId);
            if (e != null && e.isValid()) e.remove();
            activeEmergencyBossId = null;
        }
        for (UUID gid : new HashSet<>(activeEmergencyGuards)) {
            Entity g = Bukkit.getEntity(gid);
            if (g != null && g.isValid()) g.remove();
        }
        activeEmergencyGuards.clear();
        activeEmergencyLocation = null;
    }

    private World resolveOverworld(Player caller) {
        if (caller != null && !plugin.getDungeonArenaManager().isDungeonWorld(caller.getWorld())) return caller.getWorld();
        return plugin.getDungeonArenaManager().getSafeMainWorldSpawn().getWorld();
    }

    private void broadcastAll(String vi, String en) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            boolean isEn = plugin.getPlayerDataManager().getProfile(p).isEnglish();
            p.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (isEn ? en : vi)));
        }
    }

    private void giveOrDrop(Player player, ItemStack item) {
        var left = player.getInventory().addItem(item);
        for (ItemStack drop : left.values()) player.getWorld().dropItemNaturally(player.getLocation(), drop);
    }

    public void shutdown() {
        if (emergencySchedulerTask != null && !emergencySchedulerTask.isCancelled()) {
            emergencySchedulerTask.cancel();
            emergencySchedulerTask = null;
        }
        clearEmergencyState();
    }
}
