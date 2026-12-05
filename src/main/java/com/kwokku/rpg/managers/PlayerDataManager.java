package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.GuildRank;
import com.kwokku.rpg.models.RingRelicType;
import com.kwokku.rpg.models.StaffType;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerDataManager {

    private final KwokkuRPG plugin;
    private final File dataDir;
    private final File statsFile;
    private final File legacyPlayersFile;
    private FileConfiguration statsConfig;
    private final Map<UUID, PlayerProfile> profiles = new ConcurrentHashMap<>();
    private final Map<UUID, Long> guardianPendantCooldown = new ConcurrentHashMap<>();

    public PlayerDataManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        this.dataDir = new File(plugin.getDataFolder(), "data");
        this.statsFile = new File(dataDir, "player_stats.yml");
        this.legacyPlayersFile = new File(plugin.getDataFolder(), "players.yml");
        initStorage();
    }

    private void initStorage() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }
        if (!statsFile.exists()) {
            try {
                statsFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Khong the tao tep data/player_stats.yml: " + e.getMessage());
            }
        }
        this.statsConfig = YamlConfiguration.loadConfiguration(statsFile);
        migrateLegacyPlayersIfPresent();
        loadAllFromDisk();
    }

    private void migrateLegacyPlayersIfPresent() {
        if (!legacyPlayersFile.exists()) {
            return;
        }
        FileConfiguration legacy = YamlConfiguration.loadConfiguration(legacyPlayersFile);
        ConfigurationSection source = legacy.isConfigurationSection("players")
                ? legacy.getConfigurationSection("players")
                : legacy;
        if (source == null) {
            return;
        }

        int migrated = 0;
        for (String key : source.getKeys(false)) {
            UUID uuid;
            try {
                uuid = UUID.fromString(key);
            } catch (IllegalArgumentException ignored) {
                continue;
            }
            String targetBase = "players." + uuid;
            if (statsConfig.isConfigurationSection(targetBase)) {
                continue;
            }
            ConfigurationSection sec = source.getConfigurationSection(key);
            if (sec == null) {
                continue;
            }
            PlayerProfile profile = readProfileSection(uuid, sec);
            writeProfileToConfig(profile);
            migrated++;
        }

        if (migrated > 0) {
            saveConfigFile();
            plugin.getLogger().info("[KwokkuRPG] Da tu dong di chuyen " + migrated
                    + " nguoi choi tu players.yml sang data/player_stats.yml!");
        }
    }

    private void loadAllFromDisk() {
        ConfigurationSection playersSection = statsConfig.getConfigurationSection("players");
        if (playersSection == null) {
            return;
        }
        for (String key : playersSection.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                ConfigurationSection sec = playersSection.getConfigurationSection(key);
                if (sec != null) {
                    profiles.put(uuid, readProfileSection(uuid, sec));
                }
            } catch (IllegalArgumentException ignored) {
                // Skip non-UUID entries
            }
        }
    }

    private PlayerProfile readProfileSection(UUID uuid, ConfigurationSection sec) {
        String name = sec.getString("name", sec.getString("last-name", "Unknown"));
        PlayerProfile profile = new PlayerProfile(uuid, name);
        profile.setLevel(sec.getInt("level", 1));
        profile.setExp(sec.getDouble("exp", 0.0));
        profile.setSkillPoints(sec.getInt("skill-points", sec.getInt("skillPoints", 0)));

        // 5 skill branches (with fallback keys for older versions)
        profile.setHealthLevel(sec.getInt("stats.health", sec.getInt("health-level", 0)));
        profile.setDefenseLevel(sec.getInt("stats.defense", sec.getInt("defense-level", 0)));
        profile.setSwordLevel(sec.getInt("stats.sword", sec.getInt("sword-level", 0)));
        profile.setBowLevel(sec.getInt("stats.bow", sec.getInt("bow-level", 0)));
        profile.setLuckLevel(sec.getInt("stats.luck", sec.getInt("luck-level", 0)));

        profile.setLanguage(sec.getString("language", sec.getString("lang", "vi")));
        profile.setStarterClaimed(sec.getBoolean("starter-claimed", false));
        profile.setUnlockedRingSlots(sec.getInt("rings.unlocked-slots", sec.getInt("unlocked-ring-slots", 3)));

        ConfigurationSection ringsSection = sec.getConfigurationSection("rings.items");
        if (ringsSection != null) {
            for (String slotKey : ringsSection.getKeys(false)) {
                try {
                    int slot = Integer.parseInt(slotKey);
                    ItemStack item = ringsSection.getItemStack(slotKey);
                    if (item != null && !item.getType().isAir()) {
                        profile.setRingItem(slot, item);
                    }
                } catch (NumberFormatException ignored) {
                    // Ignore invalid slot
                }
            }
        }

        profile.setMobKillQuestProgress(sec.getInt("quests.mob-kills", 0));
        profile.setMobKillQuestClaimed(sec.getBoolean("quests.mob-claimed", false));
        profile.setBossKillQuestProgress(sec.getInt("quests.boss-kills", 0));
        profile.setBossKillQuestClaimed(sec.getBoolean("quests.boss-claimed", false));

        profile.setGuildRegistered(sec.getBoolean("guild.registered", false));
        profile.setGuildRank(GuildRank.fromCode(sec.getString("guild.rank", "F")));
        profile.setGuildFame(sec.getInt("guild.fame", 0));
        profile.setGuildQuestsCompleted(sec.getInt("guild.completed", 0));
        profile.setBoardResetEpochSeconds(sec.getLong("guild.board-reset", 0L));
        profile.setActivePromotionQuestId(sec.getString("guild.promotion-id", null));
        profile.setPromotionProgress(sec.getInt("guild.promotion-progress", 0));
        profile.setFreeRerollDayKey(sec.getLong("guild.free-reroll-day", 0L));
        profile.getBoardQuestIds().clear();
        profile.getBoardQuestIds().addAll(sec.getStringList("guild.board-ids"));
        ConfigurationSection activeSec = sec.getConfigurationSection("guild.active");
        if (activeSec != null) {
            for (String qid : activeSec.getKeys(false)) {
                profile.getActiveGuildQuests().put(qid, activeSec.getInt(qid, 0));
            }
        }

        profile.setCurrentMana(getMaxMana(profile));
        return profile;
    }

    private void writeProfileToConfig(PlayerProfile profile) {
        String base = "players." + profile.getUuid();
        statsConfig.set(base + ".name", profile.getLastKnownName());
        statsConfig.set(base + ".level", profile.getLevel());
        statsConfig.set(base + ".exp", profile.getExp());
        statsConfig.set(base + ".skill-points", profile.getSkillPoints());

        statsConfig.set(base + ".stats.health", profile.getHealthLevel());
        statsConfig.set(base + ".stats.defense", profile.getDefenseLevel());
        statsConfig.set(base + ".stats.sword", profile.getSwordLevel());
        statsConfig.set(base + ".stats.bow", profile.getBowLevel());
        statsConfig.set(base + ".stats.luck", profile.getLuckLevel());

        statsConfig.set(base + ".language", profile.getLanguage());
        statsConfig.set(base + ".starter-claimed", profile.isStarterClaimed());
        statsConfig.set(base + ".rings.unlocked-slots", profile.getUnlockedRingSlots());
        statsConfig.set(base + ".rings.items", null);
        for (Map.Entry<Integer, ItemStack> entry : profile.getRingItems().entrySet()) {
            if (entry.getValue() != null && !entry.getValue().getType().isAir()) {
                statsConfig.set(base + ".rings.items." + entry.getKey(), entry.getValue());
            }
        }

        statsConfig.set(base + ".quests.mob-kills", profile.getMobKillQuestProgress());
        statsConfig.set(base + ".quests.mob-claimed", profile.isMobKillQuestClaimed());
        statsConfig.set(base + ".quests.boss-kills", profile.getBossKillQuestProgress());
        statsConfig.set(base + ".quests.boss-claimed", profile.isBossKillQuestClaimed());

        statsConfig.set(base + ".guild.registered", profile.isGuildRegistered());
        statsConfig.set(base + ".guild.rank", profile.getGuildRank().getCode());
        statsConfig.set(base + ".guild.fame", profile.getGuildFame());
        statsConfig.set(base + ".guild.completed", profile.getGuildQuestsCompleted());
        statsConfig.set(base + ".guild.board-reset", profile.getBoardResetEpochSeconds());
        statsConfig.set(base + ".guild.promotion-id", profile.getActivePromotionQuestId());
        statsConfig.set(base + ".guild.promotion-progress", profile.getPromotionProgress());
        statsConfig.set(base + ".guild.free-reroll-day", profile.getFreeRerollDayKey());
        statsConfig.set(base + ".guild.board-ids", profile.getBoardQuestIds());
        statsConfig.set(base + ".guild.active", null);
        for (Map.Entry<String, Integer> entry : profile.getActiveGuildQuests().entrySet()) {
            statsConfig.set(base + ".guild.active." + entry.getKey(), entry.getValue());
        }
    }

    public PlayerProfile getProfile(Player player) {
        PlayerProfile profile = profiles.computeIfAbsent(
                player.getUniqueId(),
                id -> {
                    PlayerProfile created = new PlayerProfile(id, player.getName());
                    created.setCurrentMana(getMaxMana(created));
                    return created;
                }
        );
        profile.setLastKnownName(player.getName());
        return profile;
    }

    public PlayerProfile getProfile(UUID uuid) {
        return profiles.computeIfAbsent(uuid, id -> {
            PlayerProfile created = new PlayerProfile(id, "Unknown");
            created.setCurrentMana(getMaxMana(created));
            return created;
        });
    }

    public synchronized void saveProfile(PlayerProfile profile) {
        writeProfileToConfig(profile);
        saveConfigFile();
    }

    public synchronized void saveAll() {
        for (PlayerProfile profile : profiles.values()) {
            writeProfileToConfig(profile);
        }
        saveConfigFile();
    }

    private synchronized void saveConfigFile() {
        try {
            if (!dataDir.exists()) {
                dataDir.mkdirs();
            }
            statsConfig.save(statsFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Loi luu data/player_stats.yml: " + e.getMessage());
        }
    }

    public double getRequiredExp(int level) {
        double base = plugin.getConfig().getDouble("leveling.base-exp-required", 100.0);
        double inc = plugin.getConfig().getDouble("leveling.exp-increase-per-level", 35.0);
        return base + Math.max(0, level - 1) * inc;
    }

    public int getMaxLevel() {
        return plugin.getConfig().getInt("leveling.max-level", 100);
    }

    public int getMaxStatLevel() {
        return plugin.getConfig().getInt("leveling.max-stat-level", 25);
    }

    public void addExp(Player player, double amount) {
        if (amount <= 0) {
            return;
        }
        PlayerProfile profile = getProfile(player);
        int maxLevel = getMaxLevel();
        if (profile.getLevel() >= maxLevel) {
            profile.setExp(0.0);
            return;
        }
        profile.setExp(profile.getExp() + amount);
        boolean leveledUp = false;
        while (profile.getLevel() < maxLevel && profile.getExp() >= getRequiredExp(profile.getLevel())) {
            profile.setExp(profile.getExp() - getRequiredExp(profile.getLevel()));
            profile.setLevel(profile.getLevel() + 1);
            profile.setSkillPoints(profile.getSkillPoints() + 2);
            leveledUp = true;
        }
        if (leveledUp) {
            applyPlayerAttributes(player);
            profile.setCurrentMana(getMaxMana(profile));
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.15f);
            boolean en = profile.isEnglish();
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&a&lLEVEL UP! &eYou reached &6Lv." + profile.getLevel() + " &7(+2 Skill Points, use &b/k skill&7)"
                    : "&a&lLÊN CẤP! &eBạn đã đạt &6Lv." + profile.getLevel() + " &7(+2 Điểm Kỹ Năng, dùng &b/k skill&7)")));
            saveProfile(profile);
        }
    }

    public double getRingBonus(PlayerProfile profile, String bonusType) {
        double total = 0.0;
        for (Map.Entry<Integer, ItemStack> entry : profile.getRingItems().entrySet()) {
            if (entry.getKey() >= profile.getUnlockedRingSlots()) {
                continue;
            }
            ItemStack item = entry.getValue();
            if (item == null || !item.hasItemMeta()) {
                continue;
            }
            var pdc = item.getItemMeta().getPersistentDataContainer();
            String type = pdc.get(plugin.getKeys().ringBonusType, PersistentDataType.STRING);
            Double value = pdc.get(plugin.getKeys().ringBonusValue, PersistentDataType.DOUBLE);
            if (bonusType.equalsIgnoreCase(type) && value != null) {
                total += value;
            }
        }
        return total;
    }

    public double getMaxMana(PlayerProfile profile) {
        double base = plugin.getConfig().getDouble("mana.base-max-mana", 100.0);
        double perLvl = plugin.getConfig().getDouble("mana.bonus-mana-per-level", 15.0);
        double ringMana = getRingBonus(profile, "MANA");
        return base + (profile.getLevel() - 1) * perLvl + ringMana;
    }

    public double getManaRegenPerSecond(PlayerProfile profile) {
        double base = plugin.getConfig().getDouble("mana.base-regen-per-second", 6.0);
        double perLvl = plugin.getConfig().getDouble("mana.bonus-regen-per-level", 1.5);
        return base + (profile.getLevel() - 1) * (perLvl * 0.25);
    }

    public double getDamageMultiplier(PlayerProfile profile, boolean isBow) {
        double statPct = isBow
                ? profile.getBowLevel() * plugin.getConfig().getDouble("leveling.bow-damage-per-stat-level", 3.5)
                : profile.getSwordLevel() * plugin.getConfig().getDouble("leveling.melee-damage-per-stat-level", 3.0);
        double ringPct = getRingBonus(profile, "DAMAGE");
        double charmPct = profile.isDamageCharmActive()
                ? plugin.getConfig().getDouble("consumables.charm-damage-percent", 25.0)
                : 0.0;
        return 1.0 + (statPct + ringPct + charmPct) / 100.0;
    }

    public boolean hasEquippedRelic(PlayerProfile profile, RingRelicType relic) {
        if (profile == null || relic == null) {
            return false;
        }
        for (ItemStack ring : profile.getRingItems().values()) {
            if (ring == null || !ring.hasItemMeta()) {
                continue;
            }
            String id = ring.getItemMeta().getPersistentDataContainer().get(plugin.getKeys().ringId, PersistentDataType.STRING);
            if (relic.getId().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    public double getRingMoveSpeedPercent(PlayerProfile profile) {
        return hasEquippedRelic(profile, RingRelicType.SWIFT_FEATHER) ? 15.0 : 0.0;
    }

    public double getRingDashManaMultiplier(PlayerProfile profile) {
        return hasEquippedRelic(profile, RingRelicType.SWIFT_FEATHER) ? 0.5 : 1.0;
    }

    public void tryTriggerGuardianPendant(Player player, double incomingFinalDamage) {
        if (player == null || !player.isValid() || player.isDead()) {
            return;
        }
        PlayerProfile profile = getProfile(player);
        if (!hasEquippedRelic(profile, RingRelicType.GUARDIAN_PENDANT)) {
            return;
        }
        double maxHp = CompatUtil.getMaxHealth(player);
        double projectedHp = player.getHealth() - incomingFinalDamage;
        if (projectedHp <= 0.0 || projectedHp > maxHp * 0.30) {
            return;
        }
        long now = System.currentTimeMillis();
        long expire = guardianPendantCooldown.getOrDefault(player.getUniqueId(), 0L);
        if (now < expire) {
            return;
        }
        guardianPendantCooldown.put(player.getUniqueId(), now + 45_000L);
        PotionEffectType abs = CompatUtil.resolvePotionEffect("absorption");
        if (abs != null) {
            player.addPotionEffect(new PotionEffect(abs, 200, 1, true, true, true));
        }
        player.playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 0.7f, 1.4f);
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1.0, 0), 20, 0.5, 0.7, 0.5, 0.1);
        boolean en = profile.isEnglish();
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&b🛡 Guardian Pendant triggered! Granted &eAbsorption II (10s)&b."
                : "&b🛡 Ngọc Bội Hộ Thân kích hoạt! Nhận &eKhiên Hấp Thụ II (10s)&b.")));
    }

    public void onMobKilledByPlayer(Player player) {
        if (player == null || !player.isValid() || player.isDead()) {
            return;
        }
        PlayerProfile profile = getProfile(player);
        if (hasEquippedRelic(profile, RingRelicType.SOUL_RING)) {
            double maxHp = CompatUtil.getMaxHealth(player);
            player.setHealth(Math.min(maxHp, player.getHealth() + 2.0));
            double maxMana = getMaxMana(profile);
            profile.setCurrentMana(Math.min(maxMana, profile.getCurrentMana() + 15.0));
            player.getWorld().spawnParticle(Particle.SOUL, player.getLocation().add(0, 1.2, 0), 6, 0.35, 0.4, 0.35, 0.04);
        }
    }

    public double getSkillDamageMultiplier(PlayerProfile profile) {
        double pct = profile.getSwordLevel() * plugin.getConfig().getDouble("leveling.sword-skill-damage-per-stat-level", 3.5)
                + getRingBonus(profile, "DAMAGE");
        if (hasEquippedRelic(profile, RingRelicType.ELEMENTAL_RING)) {
            pct += 15.0;
        }
        if (profile.isDamageCharmActive()) {
            pct += plugin.getConfig().getDouble("consumables.charm-damage-percent", 25.0);
        }
        return 1.0 + pct / 100.0;
    }

    public double getDefenseReductionRatio(PlayerProfile profile) {
        double pct = profile.getDefenseLevel() * plugin.getConfig().getDouble("leveling.defense-reduction-per-stat-level", 1.2)
                + getRingBonus(profile, "DEFENSE");
        return Math.min(0.65, pct / 100.0);
    }

    public double getCooldownReductionRatio(PlayerProfile profile, boolean isBow) {
        double pct = isBow
                ? profile.getBowLevel() * plugin.getConfig().getDouble("leveling.bow-cdr-per-stat-level", 1.5)
                : profile.getSwordLevel() * plugin.getConfig().getDouble("leveling.sword-cdr-per-stat-level", 1.5);
        return Math.min(0.50, pct / 100.0);
    }

    public double getLuckMultiplier(PlayerProfile profile) {
        double pct = profile.getLuckLevel() * plugin.getConfig().getDouble("leveling.luck-percent-per-stat-level", 2.0)
                + getRingBonus(profile, "LUCK");
        return 1.0 + pct / 100.0;
    }

    public void applyPlayerAttributes(Player player) {
        PlayerProfile profile = getProfile(player);
        double healthPerStat = plugin.getConfig().getDouble("leveling.health-per-stat-level", 3.0);
        double ringHealth = getRingBonus(profile, "HEALTH");
        double swordHealth = plugin.getWeaponManager().getSwordBonusHp(player.getInventory().getItemInMainHand());
        double maxHealth = 20.0 + profile.getHealthLevel() * healthPerStat + ringHealth + swordHealth;
        CompatUtil.setBaseAttribute(player, CompatUtil.maxHealthAttribute(), maxHealth);
        if (player.getHealth() > maxHealth) {
            player.setHealth(maxHealth);
        }
        double moveBonusPct = getRingMoveSpeedPercent(profile);
        CompatUtil.setBaseAttribute(player, CompatUtil.movementSpeedAttribute(), 0.1 * (1.0 + moveBonusPct / 100.0));
    }

    public double getHeldStaffMagicBonusPercent(Player player) {
        if (player == null) return 0.0;
        return plugin.getWeaponManager().getStaffType(player.getInventory().getItemInMainHand())
                .map(StaffType::getMagicDamageBonusPct).orElse(0.0);
    }

    public double getHeldStaffManaRegenBonus(Player player) {
        if (player == null) return 0.0;
        return plugin.getWeaponManager().getStaffType(player.getInventory().getItemInMainHand())
                .map(StaffType::getManaRegenBonus).orElse(0.0);
    }

    public int applyGuildShopDiscount(PlayerProfile profile, int rawCost) {
        if (profile == null || !profile.isGuildRegistered() || rawCost <= 1) return rawCost;
        int disc = profile.getGuildRank().getShopDiscountPercent();
        if (disc <= 0) return rawCost;
        return Math.max(1, (int) Math.floor(rawCost * (100.0 - disc) / 100.0));
    }

    public void startAutoSaveTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, this::saveAll, 20L * 180, 20L * 180);
    }
}
