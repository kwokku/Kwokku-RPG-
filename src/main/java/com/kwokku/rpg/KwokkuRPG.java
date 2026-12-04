package com.kwokku.rpg;

import com.kwokku.rpg.commands.NangCapCommand;
import com.kwokku.rpg.commands.QuestCommand;
import com.kwokku.rpg.commands.ShopCommand;
import com.kwokku.rpg.commands.SkillCommand;
import com.kwokku.rpg.commands.SpawnGateCommand;
import com.kwokku.rpg.commands.TanThuCommand;
import com.kwokku.rpg.gui.RpgGuiManager;
import com.kwokku.rpg.listeners.CombatListener;
import com.kwokku.rpg.listeners.ConsumableListener;
import com.kwokku.rpg.listeners.ElementalBowListener;
import com.kwokku.rpg.listeners.EquipmentListener;
import com.kwokku.rpg.listeners.GuiListener;
import com.kwokku.rpg.listeners.MobSpawnListener;
import com.kwokku.rpg.listeners.MovementListener;
import com.kwokku.rpg.listeners.PlayerSessionListener;
import com.kwokku.rpg.listeners.SwordSkillListener;
import com.kwokku.rpg.managers.CooldownManager;
import com.kwokku.rpg.managers.CurrencyManager;
import com.kwokku.rpg.managers.LootManager;
import com.kwokku.rpg.managers.ManaManager;
import com.kwokku.rpg.managers.MobManager;
import com.kwokku.rpg.managers.PlayerDataManager;
import com.kwokku.rpg.managers.PortalManager;
import com.kwokku.rpg.managers.QuestManager;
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
    private ManaManager manaManager;
    private MobManager mobManager;
    private QuestManager questManager;
    private CooldownManager cooldownManager;
    private ScoreboardManager scoreboardManager;
    private PortalManager portalManager;
    private RpgGuiManager guiManager;
    private SwordSkillListener swordSkillListener;
    private ElementalBowListener elementalBowListener;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.playerDataManager = new PlayerDataManager(this);
        this.currencyManager = new CurrencyManager(this);
        this.weaponManager = new WeaponManager(this);
        this.lootManager = new LootManager(this);
        this.manaManager = new ManaManager(this);
        this.mobManager = new MobManager(this);
        this.questManager = new QuestManager(this);
        this.cooldownManager = new CooldownManager(this);
        this.portalManager = new PortalManager(this);
        this.scoreboardManager = new ScoreboardManager(this);
        this.guiManager = new RpgGuiManager(this);
        this.swordSkillListener = new SwordSkillListener(this);
        this.elementalBowListener = new ElementalBowListener(this);

        registerCommands();
        registerListeners();

        this.manaManager.startScheduler();
        this.portalManager.startScheduler();
        this.scoreboardManager.startScheduler();
        this.elementalBowListener.startScheduler();

        for (Player online : Bukkit.getOnlinePlayers()) {
            this.playerDataManager.getProfile(online.getUniqueId());
            this.playerDataManager.applyStats(online);
            this.manaManager.initPlayer(online);
            this.scoreboardManager.setupPlayer(online);
        }

        getLogger().info("KwokkuRPG v" + getPluginMeta().getVersion() + " da khoi dong thanh cong!");
    }

    @Override
    public void onDisable() {
        if (portalManager != null) {
            portalManager.shutdown();
        }
        if (manaManager != null) {
            manaManager.shutdown();
        }
        if (scoreboardManager != null) {
            scoreboardManager.shutdown();
        }
        if (elementalBowListener != null) {
            elementalBowListener.shutdown();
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
        bindCommand("tanthu", new TanThuCommand(this));
        bindCommand("skill", new SkillCommand(this));
        bindCommand("nangcap", new NangCapCommand(this));
        bindCommand("shop", new ShopCommand(this));
        bindCommand("quest", new QuestCommand(this));
        bindCommand("spawngate", new SpawnGateCommand(this));
    }

    private void bindCommand(String name, org.bukkit.command.CommandExecutor executor) {
        PluginCommand cmd = getCommand(name);
        if (cmd != null) {
            cmd.setExecutor(executor);
            if (executor instanceof org.bukkit.command.TabCompleter completer) {
                cmd.setTabCompleter(completer);
            }
        }
    }

    private void registerListeners() {
        PluginManager pm = getServer().getPluginManager();
        pm.registerEvents(new PlayerSessionListener(this), this);
        pm.registerEvents(this.swordSkillListener, this);
        pm.registerEvents(this.elementalBowListener, this);
        pm.registerEvents(new CombatListener(this), this);
        pm.registerEvents(new GuiListener(this), this);
        pm.registerEvents(new ConsumableListener(this), this);
        pm.registerEvents(new EquipmentListener(this), this);
        pm.registerEvents(new MovementListener(this), this);
        pm.registerEvents(new MobSpawnListener(this), this);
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

    public ManaManager getManaManager() {
        return manaManager;
    }

    public MobManager getMobManager() {
        return mobManager;
    }

    public QuestManager getQuestManager() {
        return questManager;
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

    public ElementalBowListener getElementalBowListener() {
        return elementalBowListener;
    }
}
