package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public final class PlayerDataManager {

    private final KwokkuRPG plugin;
    private final File file;
    private FileConfiguration config;
    private final Map<UUID, PlayerProfile> profiles = new HashMap<>();
    private final Map<UUID, Long> attackCharmExpiry = new HashMap<>();

    public PlayerDataManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "players.yml");
        loadAll();
    }

    public void loadAll() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("Khong the tao thu muc du lieu KwokkuRPG.");
        }

        if (!file.exists()) {
            try {
                if (file.createNewFile()) {
                    plugin.getLogger().info("Da tao file players.yml moi.");
                }
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Khong the tao file players.yml!", e);
            }
        }

        this.config = YamlConfiguration.loadConfiguration(file);
        this.profiles.clear();

        ConfigurationSection root = config.getConfigurationSection("players");
        if (root == null) {
            return;
        }

        for (String key : root.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                String path = "players." + key;
                PlayerProfile profile = new PlayerProfile(uuid);
                boolean claimed = config.getBoolean(path + ".claimed-tanthu",
                        config.getBoolean(path + ".claimed-tanbinh", false));
                profile.setClaimedTanThu(claimed);
                profile.setLevel(config.getInt(path + ".level", 1));
                profile.setExp(config.getDouble(path + ".exp", 0.0));
                profile.setSkillPoints(config.getInt(path + ".skill-points", 0));

                profile.setHealthStatLevel(config.getInt(path + ".stats.health-level", 0));
                profile.setManaStatLevel(config.getInt(path + ".stats.mana-level", 0));
                profile.setCdrStatLevel(config.getInt(path + ".stats.cdr-level", 0));
                profile.setDamageLuckStatLevel(config.getInt(path + ".stats.damage-luck-level",
                        config.getInt(path + ".stats.damage-level", 0)));

                profile.setDailyResetTimestamp(config.getLong(path + ".quests.daily.reset", 0L));
                profile.setDailyMobKills(config.getInt(path + ".quests.daily.mob-kills", 0));
                profile.setDailyPortalClears(config.getInt(path + ".quests.daily.portal-clears", 0));
                profile.setDailyEnhances(config.getInt(path + ".quests.daily.enhances", 0));
                profile.setDaily1Claimed(config.getBoolean(path + ".quests.daily.c1", false));
                profile.setDaily2Claimed(config.getBoolean(path + ".quests.daily.c2", false));
                profile.setDaily3Claimed(config.getBoolean(path + ".quests.daily.c3", false));

                profile.setWeeklyResetTimestamp(config.getLong(path + ".quests.weekly.reset", 0L));
                profile.setWeeklyBossKills(config.getInt(path + ".quests.weekly.boss-kills", 0));
                profile.setWeeklyMobKills(config.getInt(path + ".quests.weekly.mob-kills", 0));
                profile.setWeekly1Claimed(config.getBoolean(path + ".quests.weekly.c1", false));
                profile.setWeekly2Claimed(config.getBoolean(path + ".quests.weekly.c2", false));

                profiles.put(uuid, profile);
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Bo qua UUID khong hop le trong players.yml: " + key);
            }
        }
    }

    public PlayerProfile getProfile(UUID uuid) {
        return profiles.computeIfAbsent(uuid, PlayerProfile::new);
    }

    public void saveProfile(PlayerProfile profile) {
        writeProfileToConfig(profile);
        writeFile();
    }

    public void saveAll() {
        for (PlayerProfile profile : profiles.values()) {
            writeProfileToConfig(profile);
        }
        writeFile();
    }

    private void writeProfileToConfig(PlayerProfile profile) {
        String path = "players." + profile.getUuid();
        config.set(path + ".claimed-tanthu", profile.hasClaimedTanThu());
        config.set(path + ".level", profile.getLevel());
        config.set(path + ".exp", profile.getExp());
        config.set(path + ".skill-points", profile.getSkillPoints());

        config.set(path + ".stats.health-level", profile.getHealthStatLevel());
        config.set(path + ".stats.mana-level", profile.getManaStatLevel());
        config.set(path + ".stats.cdr-level", profile.getCdrStatLevel());
        config.set(path + ".stats.damage-luck-level", profile.getDamageLuckStatLevel());

        config.set(path + ".quests.daily.reset", profile.getDailyResetTimestamp());
        config.set(path + ".quests.daily.mob-kills", profile.getDailyMobKills());
        config.set(path + ".quests.daily.portal-clears", profile.getDailyPortalClears());
        config.set(path + ".quests.daily.enhances", profile.getDailyEnhances());
        config.set(path + ".quests.daily.c1", profile.isDaily1Claimed());
        config.set(path + ".quests.daily.c2", profile.isDaily2Claimed());
        config.set(path + ".quests.daily.c3", profile.isDaily3Claimed());

        config.set(path + ".quests.weekly.reset", profile.getWeeklyResetTimestamp());
        config.set(path + ".quests.weekly.boss-kills", profile.getWeeklyBossKills());
        config.set(path + ".quests.weekly.mob-kills", profile.getWeeklyMobKills());
        config.set(path + ".quests.weekly.c1", profile.isWeekly1Claimed());
        config.set(path + ".quests.weekly.c2", profile.isWeekly2Claimed());
    }

    private void writeFile() {
        if (config == null) {
            return;
        }
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Khong the luu file players.yml!", e);
        }
    }

    public int getMaxLevel() {
        return plugin.getConfig().getInt("leveling.max-level", 100);
    }

    public double getRequiredExp(int currentLevel) {
        double base = plugin.getConfig().getDouble("leveling.base-exp-required", 100.0);
        double perLevel = plugin.getConfig().getDouble("leveling.exp-increase-per-level", 35.0);
        return Math.max(10.0, base + (currentLevel - 1) * perLevel);
    }

    public int getExpPercentage(PlayerProfile profile) {
        if (profile.getLevel() >= getMaxLevel()) {
            return 100;
        }
        double required = getRequiredExp(profile.getLevel());
        return (int) Math.min(100, Math.floor((profile.getExp() * 100.0) / Math.max(1.0, required)));
    }

    // ==================== 4 NHANH CHI SO (/skill) ====================

    public double getBonusHealth(PlayerProfile profile) {
        double perLevel = plugin.getConfig().getDouble("leveling.health-per-stat-level", 2.0);
        return profile.getHealthStatLevel() * perLevel;
    }

    public double getBonusMana(PlayerProfile profile) {
        double perLevel = plugin.getConfig().getDouble("mana.bonus-mana-per-level", 15.0);
        return profile.getManaStatLevel() * perLevel;
    }

    public double getBonusManaRegen(PlayerProfile profile) {
        double perLevel = plugin.getConfig().getDouble("mana.bonus-regen-per-level", 1.5);
        return profile.getManaStatLevel() * perLevel;
    }

    public double getStatCdrPercent(PlayerProfile profile) {
        double perLevel = plugin.getConfig().getDouble("leveling.cdr-percent-per-stat-level", 2.0);
        return profile.getCdrStatLevel() * perLevel;
    }

    public double getStatDamagePercent(PlayerProfile profile) {
        double perLevel = plugin.getConfig().getDouble("leveling.damage-percent-per-stat-level", 3.0);
        return profile.getDamageLuckStatLevel() * perLevel;
    }

    public double getStatLuckPercent(PlayerProfile profile) {
        double perLevel = plugin.getConfig().getDouble("leveling.luck-percent-per-stat-level", 2.0);
        return profile.getDamageLuckStatLevel() * perLevel;
    }

    public void activateAttackCharm(UUID uuid, int durationSeconds) {
        attackCharmExpiry.put(uuid, System.currentTimeMillis() + (durationSeconds * 1000L));
    }

    public boolean hasActiveAttackCharm(UUID uuid) {
        Long expiry = attackCharmExpiry.get(uuid);
        if (expiry == null) {
            return false;
        }
        if (System.currentTimeMillis() >= expiry) {
            attackCharmExpiry.remove(uuid);
            return false;
        }
        return true;
    }

    public double getTotalDamageMultiplier(Player player) {
        PlayerProfile profile = getProfile(player.getUniqueId());
        double statPercent = getStatDamagePercent(profile);
        double gearPercent = getEquippedDamageBonusPercent(player);
        double charmPercent = hasActiveAttackCharm(player.getUniqueId())
                ? plugin.getConfig().getDouble("consumables.charm-damage-percent", 25.0)
                : 0.0;
        return 1.0 + ((statPercent + gearPercent + charmPercent) / 100.0);
    }

    public double getTotalLuckPercent(Player player) {
        PlayerProfile profile = getProfile(player.getUniqueId());
        return getStatLuckPercent(profile) + getEquippedLuckPercent(player);
    }

    public double getTotalCooldownReductionPercent(Player player) {
        PlayerProfile profile = getProfile(player.getUniqueId());
        double total = getStatCdrPercent(profile) + getEquippedCooldownReductionPercent(player);
        return Math.min(75.0, total);
    }

    public double getEquippedHealthBonus(Player player) {
        WeaponManager weapons = plugin.getWeaponManager();
        double total = 0.0;
        for (ItemStack item : getActiveGear(player)) {
            total += weapons.getBonusHealth(item);
        }
        return total;
    }

    public double getEquippedManaBonus(Player player) {
        WeaponManager weapons = plugin.getWeaponManager();
        double total = 0.0;
        for (ItemStack item : getActiveGear(player)) {
            total += weapons.getBonusMana(item);
        }
        return total;
    }

    public double getEquippedManaRegenBonus(Player player) {
        WeaponManager weapons = plugin.getWeaponManager();
        double total = 0.0;
        for (ItemStack item : getActiveGear(player)) {
            total += weapons.getBonusManaRegen(item);
        }
        return total;
    }

    public double getEquippedDamageBonusPercent(Player player) {
        WeaponManager weapons = plugin.getWeaponManager();
        double total = 0.0;
        for (ItemStack item : getActiveGear(player)) {
            total += weapons.getBonusDamagePercent(item);
        }
        return total;
    }

    public double getEquippedLifestealPercent(Player player) {
        WeaponManager weapons = plugin.getWeaponManager();
        double total = 0.0;
        for (ItemStack item : getActiveGear(player)) {
            total += weapons.getLifestealPercent(item);
        }
        return Math.min(50.0, total);
    }

    public double getEquippedCooldownReductionPercent(Player player) {
        WeaponManager weapons = plugin.getWeaponManager();
        double total = 0.0;
        for (ItemStack item : getActiveGear(player)) {
            total += weapons.getCooldownReductionPercent(item);
        }
        return total;
    }

    public double getEquippedMoveSpeedPercent(Player player) {
        WeaponManager weapons = plugin.getWeaponManager();
        double total = 0.0;
        for (ItemStack item : getActiveGear(player)) {
            total += weapons.getMoveSpeedPercent(item);
        }
        return Math.min(80.0, total);
    }

    public double getEquippedLuckPercent(Player player) {
        WeaponManager weapons = plugin.getWeaponManager();
        double total = 0.0;
        for (ItemStack item : getActiveGear(player)) {
            total += weapons.getLuckPercent(item);
        }
        return total;
    }

    private ItemStack[] getActiveGear(Player player) {
        PlayerInventory inv = player.getInventory();
        return new ItemStack[]{
                inv.getItemInMainHand(),
                inv.getItemInOffHand(),
                inv.getHelmet(),
                inv.getChestplate(),
                inv.getLeggings(),
                inv.getBoots()
        };
    }

    public void applyStats(Player player) {
        PlayerProfile profile = getProfile(player.getUniqueId());
        double targetMaxHealth = 20.0 + getBonusHealth(profile) + getEquippedHealthBonus(player);
        CompatUtil.setBaseAttribute(player, CompatUtil.maxHealthAttribute(), targetMaxHealth);
        if (player.getHealth() > targetMaxHealth) {
            player.setHealth(targetMaxHealth);
        }

        double speedPercent = getEquippedMoveSpeedPercent(player);
        double targetMoveSpeed = 0.1 * (1.0 + (speedPercent / 100.0));
        CompatUtil.setBaseAttribute(player, CompatUtil.movementSpeedAttribute(), targetMoveSpeed);

        if (plugin.getManaManager() != null) {
            plugin.getManaManager().clampMana(player);
        }
    }

    public void clearSession(UUID uuid) {
        attackCharmExpiry.remove(uuid);
    }

    /**
     * Cong EXP kieu so thuc double, ho tro gioi han cap toi da Lv.100.
     */
    public void addExp(Player player, double amount) {
        if (amount <= 0.0) {
            return;
        }

        PlayerProfile profile = getProfile(player.getUniqueId());
        int maxLevel = getMaxLevel();
        if (profile.getLevel() >= maxLevel) {
            profile.setExp(0.0);
            plugin.getScoreboardManager().updatePlayer(player);
            return;
        }

        profile.setExp(profile.getExp() + amount);

        int levelsGained = 0;
        while (profile.getLevel() < maxLevel && profile.getExp() >= getRequiredExp(profile.getLevel())) {
            double required = getRequiredExp(profile.getLevel());
            profile.setExp(profile.getExp() - required);
            profile.setLevel(profile.getLevel() + 1);
            profile.addSkillPoints(1);
            levelsGained++;
        }

        if (profile.getLevel() >= maxLevel) {
            profile.setExp(0.0);
        }

        if (levelsGained > 0) {
            applyStats(player);
            double maxHealth = CompatUtil.getMaxHealth(player);
            player.setHealth(maxHealth);
            plugin.getManaManager().refillFull(player);

            String maxNote = profile.getLevel() >= maxLevel ? " &6(ĐẠT CẤP TỐI ĐA!)" : "";
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&a&lCHÚC MỪNG LÊN CẤP! &fBạn đã đạt &aLv." + profile.getLevel()
                            + " &f(+&b" + levelsGained + " Điểm Kỹ Năng&f, hồi đầy Máu & Mana)!" + maxNote
            ));
            player.playSound(player.getLocation(), "entity.player.levelup", 1.0f, 1.15f);
        }

        saveProfile(profile);
        plugin.getScoreboardManager().updatePlayer(player);
    }
}
