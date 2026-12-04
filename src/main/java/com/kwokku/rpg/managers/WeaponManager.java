package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.ElementalBowType;
import com.kwokku.rpg.models.RpgRarity;
import java.util.Optional;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public final class WeaponManager {

    public static final String GEAR_TYPE_WEAPON = "WEAPON";
    public static final String GEAR_TYPE_BOW = "BOW";
    public static final String GEAR_TYPE_ARMOR = "ARMOR";
    public static final String GEAR_TYPE_ACCESSORY = "ACCESSORY";

    private static final UUID ATTACK_DAMAGE_MOD_UUID =
            UUID.nameUUIDFromBytes("kwokkurpg_weapon_attack_damage".getBytes(StandardCharsets.UTF_8));
    private static final UUID ATTACK_SPEED_MOD_UUID =
            UUID.nameUUIDFromBytes("kwokkurpg_weapon_attack_speed".getBytes(StandardCharsets.UTF_8));
    private static final UUID ARMOR_MOD_UUID =
            UUID.nameUUIDFromBytes("kwokkurpg_armor_defense".getBytes(StandardCharsets.UTF_8));
    private static final UUID ARMOR_TOUGHNESS_MOD_UUID =
            UUID.nameUUIDFromBytes("kwokkurpg_armor_toughness".getBytes(StandardCharsets.UTF_8));

    private final KwokkuRPG plugin;
    private final NamespacedKey gearTypeKey;
    private final NamespacedKey itemTemplateKey;
    private final NamespacedKey displayBaseNameKey;
    private final NamespacedKey rarityKey;
    private final NamespacedKey enhanceLevelKey;
    private final NamespacedKey baseDamageKey;
    private final NamespacedKey skillDamageKey;
    private final NamespacedKey skillCooldownKey;
    private final NamespacedKey skillBeamParticleKey;
    private final NamespacedKey skillHitRadiusKey;
    private final NamespacedKey elementalBowIdKey;

    private final NamespacedKey bonusHealthKey;
    private final NamespacedKey bonusManaKey;
    private final NamespacedKey bonusManaRegenKey;
    private final NamespacedKey bonusDamagePctKey;
    private final NamespacedKey lifestealPctKey;
    private final NamespacedKey cdrPctKey;
    private final NamespacedKey moveSpeedPctKey;
    private final NamespacedKey luckPctKey;
    private final NamespacedKey armorPointsKey;
    private final NamespacedKey armorToughnessKey;

    public WeaponManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        this.gearTypeKey = new NamespacedKey(plugin, "rpg_gear_type");
        this.itemTemplateKey = new NamespacedKey(plugin, "rpg_template_id");
        this.displayBaseNameKey = new NamespacedKey(plugin, "rpg_base_name");
        this.rarityKey = new NamespacedKey(plugin, "rpg_rarity");
        this.enhanceLevelKey = new NamespacedKey(plugin, "enhance_level");
        this.baseDamageKey = new NamespacedKey(plugin, "base_damage");
        this.skillDamageKey = new NamespacedKey(plugin, "skill_damage");
        this.skillCooldownKey = new NamespacedKey(plugin, "skill_cooldown");
        this.skillBeamParticleKey = new NamespacedKey(plugin, "skill_beam_particle");
        this.skillHitRadiusKey = new NamespacedKey(plugin, "skill_hit_radius");
        this.elementalBowIdKey = new NamespacedKey(plugin, "elemental_bow_id");

        this.bonusHealthKey = new NamespacedKey(plugin, "stat_bonus_health");
        this.bonusManaKey = new NamespacedKey(plugin, "stat_bonus_mana");
        this.bonusManaRegenKey = new NamespacedKey(plugin, "stat_bonus_mana_regen");
        this.bonusDamagePctKey = new NamespacedKey(plugin, "stat_bonus_damage_pct");
        this.lifestealPctKey = new NamespacedKey(plugin, "stat_lifesteal_pct");
        this.cdrPctKey = new NamespacedKey(plugin, "stat_cdr_pct");
        this.moveSpeedPctKey = new NamespacedKey(plugin, "stat_move_speed_pct");
        this.luckPctKey = new NamespacedKey(plugin, "stat_luck_pct");
        this.armorPointsKey = new NamespacedKey(plugin, "stat_armor_points");
        this.armorToughnessKey = new NamespacedKey(plugin, "stat_armor_toughness");
    }

    public ItemStack createElementalBow(ElementalBowType type) {
        ItemStack bow = new ItemStack(Material.BOW);
        ItemMeta meta = bow.getItemMeta();
        if (meta == null) {
            return bow;
        }

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(gearTypeKey, PersistentDataType.STRING, GEAR_TYPE_BOW);
        pdc.set(itemTemplateKey, PersistentDataType.STRING, type.getId());
        pdc.set(elementalBowIdKey, PersistentDataType.STRING, type.getId());
        pdc.set(displayBaseNameKey, PersistentDataType.STRING, type.getDisplayName());
        pdc.set(rarityKey, PersistentDataType.STRING, type.getRarity().getId());
        pdc.set(enhanceLevelKey, PersistentDataType.INTEGER, 0);
        pdc.set(baseDamageKey, PersistentDataType.DOUBLE, type.getBaseDamage());
        pdc.set(skillDamageKey, PersistentDataType.DOUBLE, type.getBonusMagicDamage());
        pdc.set(skillCooldownKey, PersistentDataType.DOUBLE, type.getCooldownSeconds());

        writeBonusStats(pdc, 0.0, 15.0, 1.0, 8.0, 0.0, 5.0, 5.0, 3.0);

        Enchantment unbreaking = CompatUtil.resolveEnchantment("unbreaking");
        if (unbreaking != null) {
            meta.addEnchant(unbreaking, 3, true);
        }
        Enchantment power = CompatUtil.resolveEnchantment("power");
        if (power != null) {
            meta.addEnchant(power, 2, true);
        }

        bow.setItemMeta(meta);
        refreshGearMeta(bow);
        return bow;
    }

    public boolean isRpgBow(ItemStack item) {
        if (!isRpgGear(item)) {
            return false;
        }
        String type = item.getItemMeta().getPersistentDataContainer().get(gearTypeKey, PersistentDataType.STRING);
        return GEAR_TYPE_BOW.equals(type);
    }

    public Optional<ElementalBowType> getElementalBowType(ItemStack item) {
        if (!isRpgBow(item)) {
            return Optional.empty();
        }
        String id = item.getItemMeta().getPersistentDataContainer().get(elementalBowIdKey, PersistentDataType.STRING);
        return ElementalBowType.fromId(id);
    }

    public ItemStack createTanThuSword() {
        String baseName = plugin.getConfig().getString("weapon.base-name", "&6&l⚔ Kiếm Tân Thủ");
        double initialBaseDamage = plugin.getConfig().getDouble("weapon.initial-base-damage", 6.0);
        double initialSkillDamage = plugin.getConfig().getDouble("weapon.initial-skill-damage", 8.0);
        double initialCooldown = plugin.getConfig().getDouble("weapon.initial-cooldown-seconds", 5.0);
        String particle = plugin.getConfig().getString("weapon.beam-particle", "FLAME");
        double radius = plugin.getConfig().getDouble("weapon.skill-hit-radius", 0.9);

        return createRpgWeapon(
                Material.IRON_SWORD,
                "tanthu_sword",
                baseName,
                RpgRarity.COMMON,
                initialBaseDamage,
                initialSkillDamage,
                initialCooldown,
                particle,
                radius,
                0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0
        );
    }

    public ItemStack createRpgWeapon(
            Material material,
            String templateId,
            String baseName,
            RpgRarity rarity,
            double baseDamage,
            double skillDamage,
            double cooldownSeconds,
            String beamParticle,
            double hitRadius,
            double bonusHealth,
            double bonusMana,
            double bonusManaRegen,
            double bonusDamagePct,
            double lifestealPct,
            double cdrPct,
            double moveSpeedPct,
            double luckPct
    ) {
        ItemStack sword = new ItemStack(material);
        ItemMeta meta = sword.getItemMeta();
        if (meta == null) {
            return sword;
        }

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(gearTypeKey, PersistentDataType.STRING, GEAR_TYPE_WEAPON);
        pdc.set(itemTemplateKey, PersistentDataType.STRING, templateId);
        pdc.set(displayBaseNameKey, PersistentDataType.STRING, baseName);
        pdc.set(rarityKey, PersistentDataType.STRING, rarity.getId());
        pdc.set(enhanceLevelKey, PersistentDataType.INTEGER, 0);
        pdc.set(baseDamageKey, PersistentDataType.DOUBLE, baseDamage);
        pdc.set(skillDamageKey, PersistentDataType.DOUBLE, skillDamage);
        pdc.set(skillCooldownKey, PersistentDataType.DOUBLE, cooldownSeconds);
        pdc.set(skillBeamParticleKey, PersistentDataType.STRING, beamParticle);
        pdc.set(skillHitRadiusKey, PersistentDataType.DOUBLE, hitRadius);

        writeBonusStats(pdc, bonusHealth, bonusMana, bonusManaRegen, bonusDamagePct, lifestealPct, cdrPct, moveSpeedPct, luckPct);

        Enchantment unbreaking = CompatUtil.resolveEnchantment("unbreaking");
        if (unbreaking != null) {
            meta.addEnchant(unbreaking, 2, true);
        }

        sword.setItemMeta(meta);
        refreshGearMeta(sword);
        return sword;
    }

    public ItemStack createRpgArmor(
            Material material,
            String templateId,
            String baseName,
            RpgRarity rarity,
            double armorPoints,
            double toughnessPoints,
            double bonusHealth,
            double bonusMana,
            double bonusManaRegen,
            double bonusDamagePct,
            double lifestealPct,
            double cdrPct,
            double moveSpeedPct,
            double luckPct
    ) {
        ItemStack armor = new ItemStack(material);
        ItemMeta meta = armor.getItemMeta();
        if (meta == null) {
            return armor;
        }

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(gearTypeKey, PersistentDataType.STRING, GEAR_TYPE_ARMOR);
        pdc.set(itemTemplateKey, PersistentDataType.STRING, templateId);
        pdc.set(displayBaseNameKey, PersistentDataType.STRING, baseName);
        pdc.set(rarityKey, PersistentDataType.STRING, rarity.getId());
        pdc.set(enhanceLevelKey, PersistentDataType.INTEGER, 0);
        pdc.set(armorPointsKey, PersistentDataType.DOUBLE, armorPoints);
        pdc.set(armorToughnessKey, PersistentDataType.DOUBLE, toughnessPoints);

        writeBonusStats(pdc, bonusHealth, bonusMana, bonusManaRegen, bonusDamagePct, lifestealPct, cdrPct, moveSpeedPct, luckPct);

        Enchantment unbreaking = CompatUtil.resolveEnchantment("unbreaking");
        if (unbreaking != null) {
            meta.addEnchant(unbreaking, 2, true);
        }

        armor.setItemMeta(meta);
        refreshGearMeta(armor);
        return armor;
    }

    public ItemStack createRpgAccessory(
            Material material,
            String templateId,
            String baseName,
            RpgRarity rarity,
            double bonusHealth,
            double bonusMana,
            double bonusManaRegen,
            double bonusDamagePct,
            double lifestealPct,
            double cdrPct,
            double moveSpeedPct,
            double luckPct
    ) {
        ItemStack acc = new ItemStack(material);
        ItemMeta meta = acc.getItemMeta();
        if (meta == null) {
            return acc;
        }

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(gearTypeKey, PersistentDataType.STRING, GEAR_TYPE_ACCESSORY);
        pdc.set(itemTemplateKey, PersistentDataType.STRING, templateId);
        pdc.set(displayBaseNameKey, PersistentDataType.STRING, baseName);
        pdc.set(rarityKey, PersistentDataType.STRING, rarity.getId());
        pdc.set(enhanceLevelKey, PersistentDataType.INTEGER, 0);

        writeBonusStats(pdc, bonusHealth, bonusMana, bonusManaRegen, bonusDamagePct, lifestealPct, cdrPct, moveSpeedPct, luckPct);
        CompatUtil.addGlow(meta);

        acc.setItemMeta(meta);
        refreshGearMeta(acc);
        return acc;
    }

    private void writeBonusStats(
            PersistentDataContainer pdc,
            double bonusHealth,
            double bonusMana,
            double bonusManaRegen,
            double bonusDamagePct,
            double lifestealPct,
            double cdrPct,
            double moveSpeedPct,
            double luckPct
    ) {
        pdc.set(bonusHealthKey, PersistentDataType.DOUBLE, bonusHealth);
        pdc.set(bonusManaKey, PersistentDataType.DOUBLE, bonusMana);
        pdc.set(bonusManaRegenKey, PersistentDataType.DOUBLE, bonusManaRegen);
        pdc.set(bonusDamagePctKey, PersistentDataType.DOUBLE, bonusDamagePct);
        pdc.set(lifestealPctKey, PersistentDataType.DOUBLE, lifestealPct);
        pdc.set(cdrPctKey, PersistentDataType.DOUBLE, cdrPct);
        pdc.set(moveSpeedPctKey, PersistentDataType.DOUBLE, moveSpeedPct);
        pdc.set(luckPctKey, PersistentDataType.DOUBLE, luckPct);
    }

    public List<ItemStack> createStarterArmor() {
        List<ItemStack> set = new ArrayList<>(4);
        set.add(createRpgArmor(Material.IRON_HELMET, "tanthu_helmet", "&bMũ Giáp Tân Thủ", RpgRarity.COMMON, 2.0, 0.0, 0, 0, 0, 0, 0, 0, 0, 0));
        set.add(createRpgArmor(Material.IRON_CHESTPLATE, "tanthu_chest", "&bÁo Giáp Tân Thủ", RpgRarity.COMMON, 6.0, 0.0, 0, 0, 0, 0, 0, 0, 0, 0));
        set.add(createRpgArmor(Material.IRON_LEGGINGS, "tanthu_legs", "&bQuần Giáp Tân Thủ", RpgRarity.COMMON, 5.0, 0.0, 0, 0, 0, 0, 0, 0, 0, 0));
        set.add(createRpgArmor(Material.IRON_BOOTS, "tanthu_boots", "&bGiày Giáp Tân Thủ", RpgRarity.COMMON, 2.0, 0.0, 0, 0, 0, 0, 0, 0, 0, 0));
        return set;
    }

    public void applyLowDurability(ItemStack item, double remainingPercent) {
        if (item == null || !item.hasItemMeta()) {
            return;
        }
        int maxDurability = item.getType().getMaxDurability();
        if (maxDurability <= 0) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta instanceof Damageable damageable) {
            int remaining = Math.max(5, (int) Math.round(maxDurability * remainingPercent));
            damageable.setDamage(Math.max(1, maxDurability - remaining));
            item.setItemMeta(meta);
        }
    }

    public boolean isRpgGear(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        String type = meta.getPersistentDataContainer().get(gearTypeKey, PersistentDataType.STRING);
        return GEAR_TYPE_WEAPON.equals(type) || GEAR_TYPE_BOW.equals(type) || GEAR_TYPE_ARMOR.equals(type) || GEAR_TYPE_ACCESSORY.equals(type);
    }

    public boolean isEnhanceableGear(ItemStack item) {
        return isRpgSword(item) || isRpgArmor(item);
    }

    public boolean isRpgSword(ItemStack item) {
        if (!isRpgGear(item)) {
            return false;
        }
        String type = item.getItemMeta().getPersistentDataContainer().get(gearTypeKey, PersistentDataType.STRING);
        return GEAR_TYPE_WEAPON.equals(type);
    }

    public boolean isRpgArmor(ItemStack item) {
        if (!isRpgGear(item)) {
            return false;
        }
        String type = item.getItemMeta().getPersistentDataContainer().get(gearTypeKey, PersistentDataType.STRING);
        return GEAR_TYPE_ARMOR.equals(type);
    }

    public boolean isRpgAccessory(ItemStack item) {
        if (!isRpgGear(item)) {
            return false;
        }
        String type = item.getItemMeta().getPersistentDataContainer().get(gearTypeKey, PersistentDataType.STRING);
        return GEAR_TYPE_ACCESSORY.equals(type);
    }

    public RpgRarity getRarity(ItemStack item) {
        if (!isRpgGear(item)) {
            return RpgRarity.COMMON;
        }
        String raw = item.getItemMeta().getPersistentDataContainer().get(rarityKey, PersistentDataType.STRING);
        return RpgRarity.fromId(raw);
    }

    public int getEnhanceLevel(ItemStack item) {
        if (!isRpgGear(item)) {
            return 0;
        }
        Integer val = item.getItemMeta().getPersistentDataContainer().get(enhanceLevelKey, PersistentDataType.INTEGER);
        return val != null ? val : 0;
    }

    public int getMaxEnhanceLevel() {
        return plugin.getConfig().getInt("weapon.max-enhance-level", 10);
    }

    /**
     * Ti le vo nat trang bi theo cap hien tai: +0->+1 la 1%, +1->+2 la 5%, +2->+3 la 10%...
     */
    public double getBreakChancePercent(int currentLevel) {
        return switch (currentLevel) {
            case 0 -> 1.0;
            case 1 -> 5.0;
            case 2 -> 10.0;
            case 3 -> 16.0;
            case 4 -> 22.0;
            case 5 -> 30.0;
            case 6 -> 38.0;
            case 7 -> 46.0;
            case 8 -> 55.0;
            default -> 65.0;
        };
    }

    public double getBaseDamage(ItemStack item) {
        if (!isRpgSword(item)) {
            return 6.0;
        }
        Double val = item.getItemMeta().getPersistentDataContainer().get(baseDamageKey, PersistentDataType.DOUBLE);
        return val != null ? val : plugin.getConfig().getDouble("weapon.initial-base-damage", 6.0);
    }

    public double getSkillDamage(ItemStack item) {
        if (!isRpgSword(item)) {
            return 8.0;
        }
        Double val = item.getItemMeta().getPersistentDataContainer().get(skillDamageKey, PersistentDataType.DOUBLE);
        return val != null ? val : plugin.getConfig().getDouble("weapon.initial-skill-damage", 8.0);
    }

    public double getSkillCooldown(ItemStack item) {
        if (!isRpgSword(item)) {
            return 5.0;
        }
        Double val = item.getItemMeta().getPersistentDataContainer().get(skillCooldownKey, PersistentDataType.DOUBLE);
        return val != null ? val : plugin.getConfig().getDouble("weapon.initial-cooldown-seconds", 5.0);
    }

    public String getSkillBeamParticle(ItemStack item) {
        if (!isRpgSword(item)) {
            return plugin.getConfig().getString("weapon.beam-particle", "FLAME");
        }
        String val = item.getItemMeta().getPersistentDataContainer().get(skillBeamParticleKey, PersistentDataType.STRING);
        return val != null ? val : plugin.getConfig().getString("weapon.beam-particle", "FLAME");
    }

    public double getSkillHitRadius(ItemStack item) {
        if (!isRpgSword(item)) {
            return plugin.getConfig().getDouble("weapon.skill-hit-radius", 0.9);
        }
        Double val = item.getItemMeta().getPersistentDataContainer().get(skillHitRadiusKey, PersistentDataType.DOUBLE);
        return val != null ? val : plugin.getConfig().getDouble("weapon.skill-hit-radius", 0.9);
    }

    public double getBonusHealth(ItemStack item) {
        return getDoubleStat(item, bonusHealthKey);
    }

    public double getBonusMana(ItemStack item) {
        return getDoubleStat(item, bonusManaKey);
    }

    public double getBonusManaRegen(ItemStack item) {
        return getDoubleStat(item, bonusManaRegenKey);
    }

    public double getBonusDamagePercent(ItemStack item) {
        return getDoubleStat(item, bonusDamagePctKey);
    }

    public double getLifestealPercent(ItemStack item) {
        return getDoubleStat(item, lifestealPctKey);
    }

    public double getCooldownReductionPercent(ItemStack item) {
        return getDoubleStat(item, cdrPctKey);
    }

    public double getMoveSpeedPercent(ItemStack item) {
        return getDoubleStat(item, moveSpeedPctKey);
    }

    public double getLuckPercent(ItemStack item) {
        return getDoubleStat(item, luckPctKey);
    }

    private double getDoubleStat(ItemStack item, NamespacedKey key) {
        if (!isRpgGear(item)) {
            return 0.0;
        }
        Double val = item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.DOUBLE);
        return val != null ? val : 0.0;
    }

    /**
     * Cuong hoa +1 cap: tang manh chi so, nang bac hieu ung va tu dong nang bac Hiem (Thuong -> Hiem -> Su Thi -> Truyen Thuyet).
     */
    public boolean enhanceGear(ItemStack gear) {
        if (!isEnhanceableGear(gear)) {
            return false;
        }

        int currentLevel = getEnhanceLevel(gear);
        int maxLevel = getMaxEnhanceLevel();
        if (currentLevel >= maxLevel) {
            return false;
        }

        ItemMeta meta = gear.getItemMeta();
        if (meta == null) {
            return false;
        }

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        int newLevel = currentLevel + 1;
        pdc.set(enhanceLevelKey, PersistentDataType.INTEGER, newLevel);

        // Tu dong thang bac Pham chat (Thuong -> Hiem -> Su Thi -> Truyen Thuyet)
        RpgRarity currentRarity = getRarity(gear);
        RpgRarity upgradedRarity = currentRarity.nextTier();
        pdc.set(rarityKey, PersistentDataType.STRING, upgradedRarity.getId());

        if (isRpgSword(gear)) {
            double addBaseDamage = plugin.getConfig().getDouble("weapon.damage-per-enhance", 1.8);
            double addSkillDamage = plugin.getConfig().getDouble("weapon.skill-damage-per-enhance", 2.5);
            double reduceCooldown = plugin.getConfig().getDouble("weapon.cooldown-reduction-per-enhance", 0.1);
            double minCooldown = plugin.getConfig().getDouble("weapon.min-cooldown-seconds", 1.8);

            double newBaseDamage = round1(getBaseDamage(gear) + addBaseDamage);
            double newSkillDamage = round1(getSkillDamage(gear) + addSkillDamage);
            double newCooldown = round1(Math.max(minCooldown, getSkillCooldown(gear) - reduceCooldown));

            pdc.set(baseDamageKey, PersistentDataType.DOUBLE, newBaseDamage);
            pdc.set(skillDamageKey, PersistentDataType.DOUBLE, newSkillDamage);
            pdc.set(skillCooldownKey, PersistentDataType.DOUBLE, newCooldown);
            pdc.set(bonusDamagePctKey, PersistentDataType.DOUBLE, round1(getBonusDamagePercent(gear) + 3.0));
        } else {
            double curArmor = getDoubleStat(gear, armorPointsKey);
            double curHealth = getBonusHealth(gear);
            pdc.set(armorPointsKey, PersistentDataType.DOUBLE, round1(curArmor + 0.8));
            pdc.set(bonusHealthKey, PersistentDataType.DOUBLE, round1(curHealth + 3.0));
        }

        // Nang cap phu phep phat sang theo cap cuong hoa
        Enchantment sharpness = CompatUtil.resolveEnchantment("sharpness");
        Enchantment protection = CompatUtil.resolveEnchantment("protection");
        if (isRpgSword(gear) && sharpness != null) {
            meta.addEnchant(sharpness, Math.min(10, newLevel), true);
        } else if (isRpgArmor(gear) && protection != null) {
            meta.addEnchant(protection, Math.min(8, newLevel), true);
        }

        gear.setItemMeta(meta);
        refreshGearMeta(gear);
        return true;
    }

    @SuppressWarnings("deprecation")
    public void refreshGearMeta(ItemStack gear) {
        if (!isRpgGear(gear)) {
            return;
        }

        ItemMeta meta = gear.getItemMeta();
        if (meta == null) {
            return;
        }

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        int level = getEnhanceLevel(gear);
        int maxLevel = getMaxEnhanceLevel();
        RpgRarity rarity = getRarity(gear);
        String baseName = pdc.getOrDefault(displayBaseNameKey, PersistentDataType.STRING, "&6&lTrang Bị RPG");

        if (isRpgAccessory(gear)) {
            meta.displayName(ColorUtil.toItemComponent(baseName));
        } else {
            meta.displayName(ColorUtil.toItemComponent(baseName + " &e[+" + level + "]"));
        }

        List<Component> lore = new ArrayList<>();
        lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));
        lore.add(ColorUtil.toItemComponent("&7Phẩm chất: " + rarity.getDisplayName()));
        if (!isRpgAccessory(gear)) {
            lore.add(ColorUtil.toItemComponent("&7Cấp cường hóa: &e[+" + level + "/" + maxLevel + "]"));
        } else {
            lore.add(ColorUtil.toItemComponent("&7Loại: &bPhụ Kiện (Cầm tay phụ hoặc tay chính)"));
        }
        lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));

        if (isRpgSword(gear)) {
            double baseDamage = getBaseDamage(gear);
            double skillDamage = getSkillDamage(gear);
            double cooldown = getSkillCooldown(gear);
            double range = plugin.getConfig().getDouble("weapon.skill-range", 10.0);

            lore.add(ColorUtil.toItemComponent("&e&lCHỈ SỐ VŨ KHÍ"));
            lore.add(ColorUtil.toItemComponent("&7• &fSát thương vật lý: &c" + formatNumber(baseDamage)));
            lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));
            lore.add(ColorUtil.toItemComponent("&b&lKỸ NĂNG CHUỘT PHẢI: &fKiếm Khí"));
            lore.add(ColorUtil.toItemComponent("&7• &fSát thương phép: &d" + formatNumber(skillDamage)));
            lore.add(ColorUtil.toItemComponent("&7• &fTầm xa: &b" + formatNumber(range) + " block"));
            lore.add(ColorUtil.toItemComponent("&7• &fThời gian hồi chiêu: &e" + formatNumber(cooldown) + "s"));

            applySwordAttributes(meta, baseDamage);
        } else if (isRpgBow(gear)) {
            ElementalBowType bowType = getElementalBowType(gear).orElse(ElementalBowType.FIRE);
            lore.add(ColorUtil.toItemComponent("&e&lCHỈ SỐ CUNG NGUYÊN TỐ"));
            lore.add(ColorUtil.toItemComponent("&7• &fHệ nguyên tố: " + bowType.getElementLabel()));
            lore.add(ColorUtil.toItemComponent("&7• &fSát thương tên cơ bản: &c" + formatNumber(bowType.getBaseDamage())));
            lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));
            lore.add(ColorUtil.toItemComponent("&b&lKỸ NĂNG TỤ LỰC (GIỮ CHUỘT PHẢI)"));
            lore.add(ColorUtil.toItemComponent("&7• &fSát thương phép kỹ năng: &d" + formatNumber(bowType.getBonusMagicDamage())));
            lore.add(ColorUtil.toItemComponent("&7• &fTiêu hao Mana: &b" + formatNumber(bowType.getManaCost()) + " Mana"));
            lore.add(ColorUtil.toItemComponent("&7• &fThời gian hồi chiêu: &e" + formatNumber(bowType.getCooldownSeconds()) + "s"));
            for (String line : bowType.getSkillLoreLines()) {
                lore.add(ColorUtil.toItemComponent(line));
            }
        } else if (isRpgArmor(gear)) {
            double armorPts = getDoubleStat(gear, armorPointsKey);
            double toughnessPts = getDoubleStat(gear, armorToughnessKey);
            lore.add(ColorUtil.toItemComponent("&e&lCHỈ SỐ PHÒNG THỦ"));
            lore.add(ColorUtil.toItemComponent("&7• &fGiáp bảo vệ: &9+" + formatNumber(armorPts)));
            if (toughnessPts > 0.0) {
                lore.add(ColorUtil.toItemComponent("&7• &fĐộ cứng giáp: &3+" + formatNumber(toughnessPts)));
            }
            applyArmorAttributes(gear.getType(), meta, armorPts, toughnessPts);
        }

        double bonusHp = getBonusHealth(gear);
        double bonusMana = getBonusMana(gear);
        double bonusManaRegen = getBonusManaRegen(gear);
        double bonusDmgPct = getBonusDamagePercent(gear);
        double lifesteal = getLifestealPercent(gear);
        double cdr = getCooldownReductionPercent(gear);
        double moveSpeed = getMoveSpeedPercent(gear);
        double luck = getLuckPercent(gear);

        if (bonusHp > 0 || bonusMana > 0 || bonusManaRegen > 0 || bonusDmgPct > 0
                || lifesteal > 0 || cdr > 0 || moveSpeed > 0 || luck > 0) {
            lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));
            lore.add(ColorUtil.toItemComponent("&d&lTHUỘC TÍNH ĐẶC BIỆT"));
            if (bonusHp > 0) {
                lore.add(ColorUtil.toItemComponent("&7• &fMáu tối đa: &c+" + formatNumber(bonusHp) + " HP"));
            }
            if (bonusMana > 0) {
                lore.add(ColorUtil.toItemComponent("&7• &fMana tối đa: &b+" + formatNumber(bonusMana)));
            }
            if (bonusManaRegen > 0) {
                lore.add(ColorUtil.toItemComponent("&7• &fHồi Mana: &3+" + formatNumber(bonusManaRegen) + "/s"));
            }
            if (bonusDmgPct > 0) {
                lore.add(ColorUtil.toItemComponent("&7• &fSát thương vật lý: &6+" + formatNumber(bonusDmgPct) + "%"));
            }
            if (lifesteal > 0) {
                lore.add(ColorUtil.toItemComponent("&7• &fHút máu khi đánh quái: &a+" + formatNumber(lifesteal) + "%"));
            }
            if (cdr > 0) {
                lore.add(ColorUtil.toItemComponent("&7• &fGiảm hồi chiêu Skill: &b-" + formatNumber(cdr) + "%"));
            }
            if (moveSpeed > 0) {
                lore.add(ColorUtil.toItemComponent("&7• &fTốc độ di chuyển: &e+" + formatNumber(moveSpeed) + "%"));
            }
            if (luck > 0) {
                lore.add(ColorUtil.toItemComponent("&7• &fMay mắn rơi đồ: &a+" + formatNumber(luck) + "%"));
            }
        }

        lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));
        lore.add(ColorUtil.toItemComponent("&7Giá bán Shop: " + rarity.getFormattedSellPrice()));
        if (!isRpgAccessory(gear)) {
            lore.add(ColorUtil.toItemComponent("&8Dùng &7/nangcap &8để cường hóa trang bị"));
        }
        meta.lore(lore);

        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        gear.setItemMeta(meta);
    }

    @SuppressWarnings("deprecation")
    private void applySwordAttributes(ItemMeta meta, double baseDamage) {
        Attribute attackDamageAttr = CompatUtil.attackDamageAttribute();
        if (attackDamageAttr != null) {
            meta.removeAttributeModifier(attackDamageAttr);
            double modifierDamage = Math.max(0.0, baseDamage - 1.0);
            meta.addAttributeModifier(
                    attackDamageAttr,
                    new AttributeModifier(
                            ATTACK_DAMAGE_MOD_UUID,
                            "kwokkurpg_attack_damage",
                            modifierDamage,
                            AttributeModifier.Operation.ADD_NUMBER,
                            EquipmentSlot.HAND
                    )
            );
        }

        Attribute attackSpeedAttr = CompatUtil.attackSpeedAttribute();
        if (attackSpeedAttr != null) {
            meta.removeAttributeModifier(attackSpeedAttr);
            meta.addAttributeModifier(
                    attackSpeedAttr,
                    new AttributeModifier(
                            ATTACK_SPEED_MOD_UUID,
                            "kwokkurpg_attack_speed",
                            -2.4,
                            AttributeModifier.Operation.ADD_NUMBER,
                            EquipmentSlot.HAND
                    )
            );
        }
    }

    @SuppressWarnings("deprecation")
    private void applyArmorAttributes(Material material, ItemMeta meta, double armorPts, double toughnessPts) {
        EquipmentSlot slot = resolveArmorSlot(material);
        Attribute armorAttr = CompatUtil.armorAttribute();
        if (armorAttr != null) {
            meta.removeAttributeModifier(armorAttr);
            if (armorPts > 0.0) {
                meta.addAttributeModifier(
                        armorAttr,
                        new AttributeModifier(
                                ARMOR_MOD_UUID,
                                "kwokkurpg_armor_" + slot.name().toLowerCase(Locale.ROOT),
                                armorPts,
                                AttributeModifier.Operation.ADD_NUMBER,
                                slot
                        )
                );
            }
        }

        Attribute toughnessAttr = CompatUtil.armorToughnessAttribute();
        if (toughnessAttr != null) {
            meta.removeAttributeModifier(toughnessAttr);
            if (toughnessPts > 0.0) {
                meta.addAttributeModifier(
                        toughnessAttr,
                        new AttributeModifier(
                                ARMOR_TOUGHNESS_MOD_UUID,
                                "kwokkurpg_toughness_" + slot.name().toLowerCase(Locale.ROOT),
                                toughnessPts,
                                AttributeModifier.Operation.ADD_NUMBER,
                                slot
                        )
                );
            }
        }
    }

    private EquipmentSlot resolveArmorSlot(Material material) {
        String name = material.name();
        if (name.endsWith("_HELMET")) {
            return EquipmentSlot.HEAD;
        }
        if (name.endsWith("_CHESTPLATE")) {
            return EquipmentSlot.CHEST;
        }
        if (name.endsWith("_LEGGINGS")) {
            return EquipmentSlot.LEGS;
        }
        return EquipmentSlot.FEET;
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    public String formatNumber(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.001) {
            return String.valueOf((long) Math.rint(value));
        }
        return String.format(Locale.US, "%.1f", value);
    }
}
