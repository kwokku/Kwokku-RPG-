package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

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
                PlayerProfile profile = new PlayerProfile(
                        uuid,
                        config.getBoolean(path + ".claimed-tanbinh", false),
                        config.getInt(path + ".level", 1),
                        config.getInt(path + ".exp", 0),
                        config.getInt(path + ".skill-points", 0),
                        config.getInt(path + ".stats.health-level", 0),
                        config.getInt(path + ".stats.damage-level", 0)
                );
                profiles.put(uuid, profile);
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Bo qua UUID khong hop le trong players.yml: " + key);
            }
        }
    }

    public PlayerProfile getProfile(UUID uuid) {
        return profiles.computeIfAbsent(uuid, id -> new PlayerProfile(id, false, 1, 0, 0, 0, 0));
    }

    public void saveProfile(PlayerProfile profile) {
        String path = "players." + profile.getUuid();
        config.set(path + ".claimed-tanbinh", profile.hasClaimedTanBinh());
        config.set(path + ".level", profile.getLevel());
        config.set(path + ".exp", profile.getExp());
        config.set(path + ".skill-points", profile.getSkillPoints());
        config.set(path + ".stats.health-level", profile.getHealthStatLevel());
        config.set(path + ".stats.damage-level", profile.getDamageStatLevel());
        writeFile();
    }

    public void saveAll() {
        for (PlayerProfile profile : profiles.values()) {
            String path = "players." + profile.getUuid();
            config.set(path + ".claimed-tanbinh", profile.hasClaimedTanBinh());
            config.set(path + ".level", profile.getLevel());
            config.set(path + ".exp", profile.getExp());
            config.set(path + ".skill-points", profile.getSkillPoints());
            config.set(path + ".stats.health-level", profile.getHealthStatLevel());
            config.set(path + ".stats.damage-level", profile.getDamageStatLevel());
        }
        writeFile();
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

    public int getRequiredExp(int currentLevel) {
        int base = plugin.getConfig().getInt("leveling.base-exp-required", 100);
        int perLevel = plugin.getConfig().getInt("leveling.exp-increase-per-level", 50);
        return Math.max(10, base + (currentLevel - 1) * perLevel);
    }

    public int getExpPercentage(PlayerProfile profile) {
        int required = getRequiredExp(profile.getLevel());
        return (int) Math.min(100, Math.floor((profile.getExp() * 100.0) / Math.max(1, required)));
    }

    public double getBonusHealth(PlayerProfile profile) {
        double perLevel = plugin.getConfig().getDouble("leveling.health-per-stat-level", 2.0);
        return profile.getHealthStatLevel() * perLevel;
    }

    public double getBonusDamagePercent(PlayerProfile profile) {
        double perLevel = plugin.getConfig().getDouble("leveling.damage-percent-per-stat-level", 5.0);
        return profile.getDamageStatLevel() * perLevel;
    }

    public double getDamageMultiplier(UUID uuid) {
        PlayerProfile profile = getProfile(uuid);
        return 1.0 + (getBonusDamagePercent(profile) / 100.0);
    }

    public void applyStats(Player player) {
        PlayerProfile profile = getProfile(player.getUniqueId());
        double targetMaxHealth = 20.0 + getBonusHealth(profile);
        CompatUtil.setBaseAttribute(player, CompatUtil.maxHealthAttribute(), targetMaxHealth);
        if (player.getHealth() > targetMaxHealth) {
            player.setHealth(targetMaxHealth);
        }
    }

    public void addExp(Player player, int amount) {
        if (amount <= 0) {
            return;
        }

        PlayerProfile profile = getProfile(player.getUniqueId());
        profile.setExp(profile.getExp() + amount);

        int levelsGained = 0;
        while (profile.getExp() >= getRequiredExp(profile.getLevel())) {
            int required = getRequiredExp(profile.getLevel());
            profile.setExp(profile.getExp() - required);
            profile.setLevel(profile.getLevel() + 1);
            profile.addSkillPoints(1);
            levelsGained++;
        }

        if (levelsGained > 0) {
            applyStats(player);
            double maxHealth = CompatUtil.getMaxHealth(player);
            player.setHealth(maxHealth);

            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&a&lCHÚC MỪNG LÊN CẤP! &fBạn đã đạt &aLv." + profile.getLevel()
                            + " &f(+&b" + levelsGained + " Điểm Kỹ Năng&f, hồi đầy máu)!"
            ));
            player.playSound(player.getLocation(), "entity.player.levelup", 1.0f, 1.15f);
        }

        saveProfile(profile);
        plugin.getScoreboardManager().updatePlayer(player);
    }
}
