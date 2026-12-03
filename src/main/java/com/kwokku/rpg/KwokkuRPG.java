package com.kwokku.rpg;

import com.kwokku.rpg.commands.NangCapCommand;
import com.kwokku.rpg.commands.ShopCommand;
import com.kwokku.rpg.commands.SkillCommand;
import com.kwokku.rpg.commands.SpawnGateCommand;
import com.kwokku.rpg.commands.TanBinhCommand;
import com.kwokku.rpg.gui.RpgGuiManager;
import com.kwokku.rpg.listeners.CombatListener;
import com.kwokku.rpg.listeners.ConsumableListener;
import com.kwokku.rpg.listeners.EquipmentListener;
import com.kwokku.rpg.listeners.GuiListener;
import com.kwokku.rpg.listeners.PlayerSessionListener;
import com.kwokku.rpg.listeners.SwordSkillListener;
import com.kwokku.rpg.managers.CooldownManager;
import com.kwokku.rpg.managers.CurrencyManager;
import com.kwokku.rpg.managers.LootManager;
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
    private CurrencyManager currencyManager;
    private WeaponManager weaponManager;
    private LootManager lootManager;
    private CooldownManager cooldownManager;
    private ScoreboardManager scoreboardManager;
    private PortalManager portalManager;
    private RpgGuiManager guiManager;
    private SwordSkillListener swordSkillListener;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.playerDataManager = new PlayerDataManager(this);
        this.currencyManager = new CurrencyManager(this);
        this.weaponManager = new WeaponManager(this);
        this.lootManager = new LootManager(this);
        this.cooldownManager = new CooldownManager(this);
        this.portalManager = new PortalManager(this);
        this.scoreboardManager = new ScoreboardManager(this);
        this.guiManager = new RpgGuiManager(this);
        this.swordSkillListener = new SwordSkillListener(this);

        registerCommands();
        registerListeners();

        this.portalManager.startScheduler();
        this.scoreboardManager.startScheduler();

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

        PluginCommand shopCmd = getCommand("shop");
        if (shopCmd != null) {
            shopCmd.setExecutor(new ShopCommand(this));
        }

        PluginCommand spawnGateCmd = getCommand("spawngate");
        if (spawnGateCmd != null) {
            spawnGateCmd.setExecutor(new SpawnGateCommand(this));
        }
    }

    private void registerListeners() {
        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new PlayerSessionListener(this), this);
        pm.registerEvents(this.swordSkillListener, this);
        pm.registerEvents(new CombatListener(this), this);
        pm.registerEvents(new GuiListener(this), this);
        pm.registerEvents(new ConsumableListener(this), this);
        pm.registerEvents(new EquipmentListener(this), this);
    }

    public String getPrefix() {
        return getConfig().getString("prefix", "&8[&6&lRPG&8] ");
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public CurrencyManager getCurrencyManager() {
        return currencyManager;
    }

    public WeaponManager getWeaponManager() {
        return weaponManager;
    }

    public LootManager getLootManager() {
        return lootManager;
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
