package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ScoreboardManager {

    private static final String[] ENTRIES = {"§1", "§2", "§3", "§4", "§5", "§6"};

    private final KwokkuRPG plugin;
    private final Map<UUID, Scoreboard> boards = new ConcurrentHashMap<>();

    public ScoreboardManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public void startTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) updateScoreboard(player);
        }, 20L, 20L);
    }

    public void removeBoard(UUID uuid) { boards.remove(uuid); }

    public void updateScoreboard(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();

        Scoreboard board = boards.computeIfAbsent(player.getUniqueId(), id -> createBoard(en));
        Objective obj = board.getObjective("kwokkurpg");
        if (obj == null) {
            board = createBoard(en);
            boards.put(player.getUniqueId(), board);
            obj = board.getObjective("kwokkurpg");
        }
        if (obj != null) obj.displayName(ColorUtil.toComponent(en ? "&6&lPLAYER STATUS" : "&6&lTHÔNG TIN PLAYER"));

        int maxLvl = plugin.getPlayerDataManager().getMaxLevel();
        double reqExp = plugin.getPlayerDataManager().getRequiredExp(profile.getLevel());
        int pct = profile.getLevel() >= maxLvl ? 100 : (int) Math.min(100, Math.round((profile.getExp() / Math.max(1.0, reqExp)) * 100.0));
        int filled = pct / 20;
        String bar = "&a" + "■".repeat(Math.max(0, Math.min(5, filled))) + "&7" + "□".repeat(Math.max(0, 5 - Math.min(5, filled)));

        double maxMana = plugin.getPlayerDataManager().getMaxMana(profile);
        long sec = plugin.getPortalManager().getSecondsUntilNextGate();
        String gateTimer = plugin.getPortalManager().hasActiveGate()
                ? (en ? "&aOPEN (/k tpgate)" : "&aĐANG MỞ (/k tpgate)")
                : String.format("&e%02d:%02d", sec / 60, sec % 60);

        String guildLine = profile.isGuildRegistered()
                ? (en ? "&7• Guild: " : "&7• Hội: ") + profile.getGuildRank().getBadge() + " &e(" + profile.getGuildFame() + ")"
                : (en ? "&7• Guild: &8/k guild" : "&7• Hội: &8Chưa ĐK (/k guild)");

        String[] lines = {
                (en ? "&7• Level: &aLv." : "&7• Cấp độ: &aLv.") + profile.getLevel() + "/" + maxLvl,
                (en ? "&7• EXP: &8[" : "&7• Kinh nghiệm: &8[") + bar + "&8] &f" + pct + "%",
                (en ? "&7• Mana: &b" : "&7• Mana: &b") + (int) profile.getCurrentMana() + "/" + (int) maxMana,
                (en ? "&7• Skill Points: &e" : "&7• Điểm kỹ năng: &e") + profile.getSkillPoints(),
                guildLine,
                (en ? "&7• Next Gate: " : "&7• Cổng tiếp theo: ") + gateTimer
        };

        for (int i = 0; i < ENTRIES.length; i++) {
            Team team = board.getTeam("line" + i);
            if (team != null) team.prefix(ColorUtil.toComponent(lines[i]));
        }

        if (player.getScoreboard() != board) player.setScoreboard(board);
    }

    private Scoreboard createBoard(boolean en) {
        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();
        Objective obj = board.registerNewObjective("kwokkurpg", Criteria.DUMMY,
                ColorUtil.toComponent(en ? "&6&lPLAYER STATUS" : "&6&lTHÔNG TIN PLAYER"));
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);
        for (int i = 0; i < ENTRIES.length; i++) {
            Team team = board.registerNewTeam("line" + i);
            team.addEntry(ENTRIES[i]);
            obj.getScore(ENTRIES[i]).setScore(ENTRIES.length - i);
        }
        return board;
    }
}
