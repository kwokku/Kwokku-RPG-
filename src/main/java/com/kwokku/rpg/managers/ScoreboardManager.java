package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import io.papermc.paper.scoreboard.numbers.NumberFormat;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ScoreboardManager {

    private static final String OBJECTIVE_NAME = "kwokkurpg_sb";
    private static final String[] LINE_ENTRIES = {
            "\u00A71\u00A7r",
            "\u00A72\u00A7r",
            "\u00A73\u00A7r",
            "\u00A74\u00A7r"
    };
    private static final String[] TEAM_NAMES = {
            "rpg_l1",
            "rpg_l2",
            "rpg_l3",
            "rpg_l4"
    };

    private final KwokkuRPG plugin;
    private final Map<UUID, Scoreboard> playerBoards = new HashMap<>();
    private final Map<UUID, String[]> lastRenderedLines = new HashMap<>();
    private BukkitTask updateTask;

    public ScoreboardManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public void startScheduler() {
        // Cap nhat dem nguoc cong moi 1 giay (20 ticks)
        this.updateTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                updatePlayer(player);
            }
        }, 20L, 20L);
    }

    /**
     * Khoi tao Scoreboard rieng dung Team + Prefix de chong nhap nhay (flicker-free).
     */
    public void setupPlayer(Player player) {
        org.bukkit.scoreboard.ScoreboardManager bukkitManager = Bukkit.getScoreboardManager();
        Scoreboard board = bukkitManager.getNewScoreboard();

        Objective objective = board.registerNewObjective(
                OBJECTIVE_NAME,
                Criteria.DUMMY,
                ColorUtil.toComponent("&6&lTHÔNG TIN RPG")
        );
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        // An cac con so do ben phai bang (ho tro Paper 1.20.4 - 1.21.4)
        try {
            objective.numberFormat(NumberFormat.blank());
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
        }

        for (int i = 0; i < 4; i++) {
            Team team = board.registerNewTeam(TEAM_NAMES[i]);
            team.addEntry(LINE_ENTRIES[i]);
            objective.getScore(LINE_ENTRIES[i]).setScore(4 - i);
        }

        UUID uuid = player.getUniqueId();
        playerBoards.put(uuid, board);
        lastRenderedLines.put(uuid, new String[]{"", "", "", ""});

        player.setScoreboard(board);
        updatePlayer(player);
    }

    /**
     * Cap nhat ngay lap tuc 4 dong thong tin cho nguoi choi (chi gui goi tin khi noi dung thay doi).
     */
    public void updatePlayer(Player player) {
        UUID uuid = player.getUniqueId();
        Scoreboard board = playerBoards.get(uuid);
        if (board == null) {
            setupPlayer(player);
            return;
        }

        if (player.getScoreboard() != board) {
            player.setScoreboard(board);
        }

        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(uuid);
        int percent = plugin.getPlayerDataManager().getExpPercentage(profile);
        String progressBar = ColorUtil.buildProgressBar5(percent);
        String portalCountdown = plugin.getPortalManager().getFormattedCountdown();

        String[] newLines = new String[]{
                "&7• &fCấp độ: &aLv." + profile.getLevel(),
                "&7• &fKinh nghiệm: &e[" + progressBar + "] " + percent + "%",
                "&7• &fĐiểm kỹ năng: &b" + profile.getSkillPoints(),
                "&7• &fCổng tiếp theo: &c" + portalCountdown
        };

        String[] cached = lastRenderedLines.computeIfAbsent(uuid, k -> new String[]{"", "", "", ""});

        for (int i = 0; i < 4; i++) {
            if (!newLines[i].equals(cached[i])) {
                Team team = board.getTeam(TEAM_NAMES[i]);
                if (team != null) {
                    team.prefix(ColorUtil.toComponent(newLines[i]));
                    cached[i] = newLines[i];
                }
            }
        }
    }

    public void removePlayer(Player player) {
        UUID uuid = player.getUniqueId();
        playerBoards.remove(uuid);
        lastRenderedLines.remove(uuid);
    }

    public void shutdown() {
        if (updateTask != null && !updateTask.isCancelled()) {
            updateTask.cancel();
        }
        playerBoards.clear();
        lastRenderedLines.clear();
    }
}
