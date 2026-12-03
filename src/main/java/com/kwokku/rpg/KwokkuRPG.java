package com.kwokku.rpg;

import com.kwokku.rpg.commands.NangCapCommand;
import com.kwokku.rpg.commands.SkillCommand;
import com.kwokku.rpg.commands.TanBinhCommand;
import com.kwokku.rpg.gui.RpgGuiManager;
import com.kwokku.rpg.listeners.CombatListener;
import com.kwokku.rpg.listeners.GuiListener;
import com.kwokku.rpg.listeners.PlayerSessionListener;
import com.kwokku.rpg.listeners.SwordSkillListener;
import com.kwokku.rpg.managers.CooldownManager;
import com.kwokku.rpg.managers.PlayerDataManager;
import com.kwokku.rpg.managers.PortalManager;
import com.kwokku.rpg.managers.ScoreboardManager;
import com.kwokku.rpg.managers.WeaponManager;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class KwokkuRPG extends JavaPlugin {

    private PlayerDataManager playerDataManager;
    private WeaponManager weaponManager;
    private CooldownManager cooldownManager;
    private ScoreboardManager scoreboardManager;
    private PortalManager portalManager;
    private RpgGuiManager guiManager;
    private SwordSkillListener swordSkillListener;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.playerDataManager = new PlayerDataManager(this);
        this.weaponManager = new WeaponManager(this);
        this.cooldownManager = new CooldownManager(this);
        this.portalManager = new PortalManager(this);
        this.scoreboardManager = new ScoreboardManager(this);
        this.guiManager = new RpgGuiManager(this);
        this.swordSkillListener = new SwordSkillListener(this);

        registerCommands();
        registerListeners();

        this.portalManager.startScheduler();
        this.scoreboardManager.startScheduler();

        // Ho tro truong hop reload khi da co nguoi choi online
        for (Player online : Bukkit.getOnlinePlayers()) {
            this.playerDataManager.getProfile(online.getUniqueId());
            this.playerDataManager.applyStats(online);
            this.scoreboardManager.setupPlayer(online);
        }

        getLogger().info("KwokkuRPG v" + getPluginMeta().getVersion() + " da khoi dong thanh cong!");
    }

    @Override
    public void onDisable() {
        if (portalManager != null) {
            portalManager.shutdown();
        }
        if (scoreboardManager != null) {
            scoreboardManager.shutdown();
        }
        if (cooldownManager != null) {
            cooldownManager.shutdown();
        }
        if (playerDataManager != null) {
            playerDataManager.saveAll();
        }
        getLogger().info("KwokkuRPG da tat an toan.");
    }

    private void registerCommands() {
        PluginCommand tanBinhCmd = getCommand("tanbinh");
        if (tanBinhCmd != null) {
            tanBinhCmd.setExecutor(new TanBinhCommand(this));
        }

        PluginCommand skillCmd = getCommand("skill");
        if (skillCmd != null) {
            skillCmd.setExecutor(new SkillCommand(this));
        }

        PluginCommand nangCapCmd = getCommand("nangcap");
        if (nangCapCmd != null) {
            nangCapCmd.setExecutor(new NangCapCommand(this));
        }
    }

    private void registerListeners() {
        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new PlayerSessionListener(this), this);
        pm.registerEvents(this.swordSkillListener, this);
        pm.registerEvents(new CombatListener(this), this);
        pm.registerEvents(new GuiListener(this), this);
    }

    public String getPrefix() {
        return getConfig().getString("prefix", "&8[&6&lRPG&8] ");
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public WeaponManager getWeaponManager() {
        return weaponManager;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public ScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }

    public PortalManager getPortalManager() {
        return portalManager;
    }

    public RpgGuiManager getGuiManager() {
        return guiManager;
    }

    public SwordSkillListener getSwordSkillListener() {
        return swordSkillListener;
    }
}
