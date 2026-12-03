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
            "\u00A74\u00A7r",
            "\u00A75\u00A7r"
    };
    private static final String[] TEAM_NAMES = {
            "rpg_l1",
            "rpg_l2",
            "rpg_l3",
            "rpg_l4",
            "rpg_l5"
    };

    private final KwokkuRPG plugin;
    private final Map<UUID, Scoreboard> playerBoards = new HashMap<>();
    private final Map<UUID, String[]> lastRenderedLines = new HashMap<>();
    private BukkitTask updateTask;

    public ScoreboardManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public void startScheduler() {
        this.updateTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                updatePlayer(player);
            }
        }, 10L, 10L);
    }

    public void setupPlayer(Player player) {
        org.bukkit.scoreboard.ScoreboardManager bukkitManager = Bukkit.getScoreboardManager();
        Scoreboard board = bukkitManager.getNewScoreboard();

        Objective objective = board.registerNewObjective(
                OBJECTIVE_NAME,
                Criteria.DUMMY,
                ColorUtil.toComponent("&6&lTHÔNG TIN PLAYER")
        );
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        try {
            objective.numberFormat(NumberFormat.blank());
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
        }

        for (int i = 0; i < 5; i++) {
            Team team = board.registerNewTeam(TEAM_NAMES[i]);
            team.addEntry(LINE_ENTRIES[i]);
            objective.getScore(LINE_ENTRIES[i]).setScore(5 - i);
        }

        UUID uuid = player.getUniqueId();
        playerBoards.put(uuid, board);
        lastRenderedLines.put(uuid, new String[]{"", "", "", "", ""});

        player.setScoreboard(board);
        updatePlayer(player);
    }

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
        int maxLevel = plugin.getPlayerDataManager().getMaxLevel();
        int percent = plugin.getPlayerDataManager().getExpPercentage(profile);
        String progressBar = ColorUtil.buildProgressBar5(percent);

        int curMana = (int) Math.round(plugin.getManaManager().getCurrentMana(player));
        int maxMana = (int) Math.round(plugin.getManaManager().getMaxMana(player));
        String portalCountdown = plugin.getPortalManager().getFormattedCountdown();

        String[] newLines = new String[]{
                "&7• &fCấp độ: &aLv." + profile.getLevel() + "/" + maxLevel,
                "&7• &fKinh nghiệm: &e[" + progressBar + "] " + percent + "%",
                "&7• &fMana: &b" + curMana + "/" + maxMana,
                "&7• &fĐiểm kỹ năng: &d" + profile.getSkillPoints(),
                "&7• &fCổng tiếp theo: &c" + portalCountdown
        };

        String[] cached = lastRenderedLines.computeIfAbsent(uuid, k -> new String[]{"", "", "", "", ""});

        for (int i = 0; i < 5; i++) {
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
