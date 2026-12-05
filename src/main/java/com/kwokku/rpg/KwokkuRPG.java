package com.kwokku.rpg;

import com.kwokku.rpg.commands.MainCommand;
import com.kwokku.rpg.gui.RpgGuiManager;
import com.kwokku.rpg.listeners.CombatListener;
import com.kwokku.rpg.listeners.ConsumableListener;
import com.kwokku.rpg.listeners.DungeonListener;
import com.kwokku.rpg.listeners.ElementalBowListener;
import com.kwokku.rpg.listeners.EquipmentListener;
import com.kwokku.rpg.listeners.GuiListener;
import com.kwokku.rpg.listeners.GuildListener;
import com.kwokku.rpg.listeners.MobSpawnListener;
import com.kwokku.rpg.listeners.MovementListener;
import com.kwokku.rpg.listeners.PlayerSessionListener;
import com.kwokku.rpg.listeners.StaffSkillListener;
import com.kwokku.rpg.listeners.SwordSkillListener;
import com.kwokku.rpg.managers.CooldownManager;
import com.kwokku.rpg.managers.CurrencyManager;
import com.kwokku.rpg.managers.DungeonArenaManager;
import com.kwokku.rpg.managers.GuildManager;
import com.kwokku.rpg.managers.LootManager;
import com.kwokku.rpg.managers.ManaManager;
import com.kwokku.rpg.managers.MarketManager;
import com.kwokku.rpg.managers.MobManager;
import com.kwokku.rpg.managers.PlayerDataManager;
import com.kwokku.rpg.managers.PortalManager;
import com.kwokku.rpg.managers.QuestManager;
import com.kwokku.rpg.managers.ScoreboardManager;
import com.kwokku.rpg.managers.SkillEffectEngine;
import com.kwokku.rpg.managers.WeaponManager;
import com.kwokku.rpg.utils.ItemKeys;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class KwokkuRPG extends JavaPlugin {

    private ItemKeys keys;
    private CooldownManager cooldownManager;
    private PlayerDataManager playerDataManager;
    private CurrencyManager currencyManager;
    private ManaManager manaManager;
    private WeaponManager weaponManager;
    private LootManager lootManager;
    private SkillEffectEngine skillEffectEngine;
    private MobManager mobManager;
    private DungeonArenaManager dungeonArenaManager;
    private PortalManager portalManager;
    private QuestManager questManager;
    private GuildManager guildManager;
    private MarketManager marketManager;
    private ScoreboardManager scoreboardManager;
    private RpgGuiManager guiManager;
    private ElementalBowListener elementalBowListener;
    private GuildListener guildListener;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.keys = new ItemKeys(this);
        this.cooldownManager = new CooldownManager();
        this.playerDataManager = new PlayerDataManager(this);
        this.currencyManager = new CurrencyManager(this);
        this.manaManager = new ManaManager(this);
        this.weaponManager = new WeaponManager(this);
        this.lootManager = new LootManager(this);
        this.skillEffectEngine = new SkillEffectEngine(this);
        this.mobManager = new MobManager(this);
        this.dungeonArenaManager = new DungeonArenaManager(this);
        this.portalManager = new PortalManager(this);
        this.questManager = new QuestManager(this);
        this.guildManager = new GuildManager(this);
        this.marketManager = new MarketManager(this);
        this.scoreboardManager = new ScoreboardManager(this);
        this.guiManager = new RpgGuiManager(this);
        this.elementalBowListener = new ElementalBowListener(this);
        this.guildListener = new GuildListener(this);

        registerCommands();
        registerListeners();

        this.manaManager.startManaTask();
        this.portalManager.startScheduler();
        this.guildManager.startScheduler();
        this.marketManager.startScheduler();
        this.scoreboardManager.startTask();
        this.playerDataManager.startAutoSaveTask();
        this.elementalBowListener.startScheduler();
        this.guildListener.startExplorationTask();

        getLogger().info("KwokkuRPG v2.8.2 (Adventurer's Guild: "
                + guildManager.getQuestCatalog().totalSize() + " quests, "
                + guildManager.getRewardCatalog().size() + " rewards) da khoi dong thanh cong!");
    }

    @Override
    public void onDisable() {
        if (this.guildListener != null) this.guildListener.shutdown();
        if (this.elementalBowListener != null) this.elementalBowListener.shutdown();
        if (this.marketManager != null) this.marketManager.shutdown();
        if (this.guildManager != null) this.guildManager.shutdown();
        if (this.mobManager != null) this.mobManager.stopAllBossAi();
        if (this.skillEffectEngine != null) this.skillEffectEngine.clearAllBossVisuals();
        if (this.portalManager != null) this.portalManager.shutdown();
        if (this.dungeonArenaManager != null) this.dungeonArenaManager.shutdown();
        if (this.playerDataManager != null) this.playerDataManager.saveAll();
    }

    private void registerCommands() {
        MainCommand mainCommand = new MainCommand(this);
        PluginCommand cmd = getCommand("k");
        if (cmd != null) {
            cmd.setExecutor(mainCommand);
            cmd.setTabCompleter(mainCommand);
        }
    }

    private void registerListeners() {
        PluginManager pm = Bukkit.getPluginManager();
        pm.registerEvents(new PlayerSessionListener(this), this);
        pm.registerEvents(new CombatListener(this), this);
        pm.registerEvents(new DungeonListener(this), this);
        pm.registerEvents(new MobSpawnListener(this), this);
        pm.registerEvents(new SwordSkillListener(this), this);
        pm.registerEvents(new StaffSkillListener(this), this);
        pm.registerEvents(this.elementalBowListener, this);
        pm.registerEvents(new ConsumableListener(this), this);
        pm.registerEvents(new EquipmentListener(this), this);
        pm.registerEvents(new MovementListener(this), this);
        pm.registerEvents(new GuiListener(this), this);
        pm.registerEvents(this.guildListener, this);
    }

    public String getPrefix() { return getConfig().getString("prefix", "&8[&6&lRPG&8] "); }
    public ItemKeys getKeys() { return keys; }
    public CooldownManager getCooldownManager() { return cooldownManager; }
    public PlayerDataManager getPlayerDataManager() { return playerDataManager; }
    public CurrencyManager getCurrencyManager() { return currencyManager; }
    public ManaManager getManaManager() { return manaManager; }
    public WeaponManager getWeaponManager() { return weaponManager; }
    public LootManager getLootManager() { return lootManager; }
    public SkillEffectEngine getSkillEffectEngine() { return skillEffectEngine; }
    public MobManager getMobManager() { return mobManager; }
    public DungeonArenaManager getDungeonArenaManager() { return dungeonArenaManager; }
    public PortalManager getPortalManager() { return portalManager; }
    public QuestManager getQuestManager() { return questManager; }
    public GuildManager getGuildManager() { return guildManager; }
    public MarketManager getMarketManager() { return marketManager; }
    public ScoreboardManager getScoreboardManager() { return scoreboardManager; }
    public RpgGuiManager getGuiManager() { return guiManager; }
}
