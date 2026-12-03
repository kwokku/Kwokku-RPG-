package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.RpgRarity;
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
    public static final String GEAR_TYPE_ARMOR = "ARMOR";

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

    private final NamespacedKey bonusHealthKey;
    private final NamespacedKey bonusDamagePctKey;
    private final NamespacedKey lifestealPctKey;
    private final NamespacedKey cdrPctKey;
    private final NamespacedKey moveSpeedPctKey;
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

        this.bonusHealthKey = new NamespacedKey(plugin, "stat_bonus_health");
        this.bonusDamagePctKey = new NamespacedKey(plugin, "stat_bonus_damage_pct");
        this.lifestealPctKey = new NamespacedKey(plugin, "stat_lifesteal_pct");
        this.cdrPctKey = new NamespacedKey(plugin, "stat_cdr_pct");
        this.moveSpeedPctKey = new NamespacedKey(plugin, "stat_move_speed_pct");
        this.armorPointsKey = new NamespacedKey(plugin, "stat_armor_points");
        this.armorToughnessKey = new NamespacedKey(plugin, "stat_armor_toughness");
    }

    public ItemStack createTanBinhSword() {
        String baseName = plugin.getConfig().getString("weapon.base-name", "&6&l⚔ Kiếm Tân Binh");
        double initialBaseDamage = plugin.getConfig().getDouble("weapon.initial-base-damage", 6.0);
        double initialSkillDamage = plugin.getConfig().getDouble("weapon.initial-skill-damage", 8.0);
        double initialCooldown = plugin.getConfig().getDouble("weapon.initial-cooldown-seconds", 5.0);
        String particle = plugin.getConfig().getString("weapon.beam-particle", "FLAME");
        double radius = plugin.getConfig().getDouble("weapon.skill-hit-radius", 0.9);

        return createRpgWeapon(
                Material.IRON_SWORD,
                "tanbinh_sword",
                baseName,
                RpgRarity.STARTER,
                initialBaseDamage,
                initialSkillDamage,
                initialCooldown,
                particle,
                radius,
                0.0,
                0.0,
                0.0,
                0.0,
                0.0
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
            double bonusDamagePct,
            double lifestealPct,
            double cdrPct,
            double moveSpeedPct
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

        pdc.set(bonusHealthKey, PersistentDataType.DOUBLE, bonusHealth);
        pdc.set(bonusDamagePctKey, PersistentDataType.DOUBLE, bonusDamagePct);
        pdc.set(lifestealPctKey, PersistentDataType.DOUBLE, lifestealPct);
        pdc.set(cdrPctKey, PersistentDataType.DOUBLE, cdrPct);
        pdc.set(moveSpeedPctKey, PersistentDataType.DOUBLE, moveSpeedPct);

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
            double bonusDamagePct,
            double lifestealPct,
            double cdrPct,
            double moveSpeedPct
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

        pdc.set(bonusHealthKey, PersistentDataType.DOUBLE, bonusHealth);
        pdc.set(bonusDamagePctKey, PersistentDataType.DOUBLE, bonusDamagePct);
        pdc.set(lifestealPctKey, PersistentDataType.DOUBLE, lifestealPct);
        pdc.set(cdrPctKey, PersistentDataType.DOUBLE, cdrPct);
        pdc.set(moveSpeedPctKey, PersistentDataType.DOUBLE, moveSpeedPct);

        Enchantment unbreaking = CompatUtil.resolveEnchantment("unbreaking");
        if (unbreaking != null) {
            meta.addEnchant(unbreaking, 2, true);
        }

        armor.setItemMeta(meta);
        refreshGearMeta(armor);
        return armor;
    }

    public List<ItemStack> createStarterArmor() {
        List<ItemStack> set = new ArrayList<>(4);
        set.add(createRpgArmor(Material.IRON_HELMET, "tanbinh_helmet", "&bMũ Giáp Tân Binh", RpgRarity.STARTER, 2.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0));
        set.add(createRpgArmor(Material.IRON_CHESTPLATE, "tanbinh_chest", "&bÁo Giáp Tân Binh", RpgRarity.STARTER, 6.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0));
        set.add(createRpgArmor(Material.IRON_LEGGINGS, "tanbinh_legs", "&bQuần Giáp Tân Binh", RpgRarity.STARTER, 5.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0));
        set.add(createRpgArmor(Material.IRON_BOOTS, "tanbinh_boots", "&bGiày Giáp Tân Binh", RpgRarity.STARTER, 2.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0));
        return set;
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
        return GEAR_TYPE_WEAPON.equals(type) || GEAR_TYPE_ARMOR.equals(type);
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

    public RpgRarity getRarity(ItemStack item) {
        if (!isRpgGear(item)) {
            return RpgRarity.STARTER;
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

    private double getDoubleStat(ItemStack item, NamespacedKey key) {
        if (!isRpgGear(item)) {
            return 0.0;
        }
        Double val = item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.DOUBLE);
        return val != null ? val : 0.0;
    }

    /**
     * Cuong hoa +1 cap cho vu khi RPG hoac giap RPG.
     */
    public boolean enhanceGear(ItemStack gear) {
        if (!isRpgGear(gear)) {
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

        if (isRpgSword(gear)) {
            double addBaseDamage = plugin.getConfig().getDouble("weapon.damage-per-enhance", 1.5);
            double addSkillDamage = plugin.getConfig().getDouble("weapon.skill-damage-per-enhance", 2.0);
            double reduceCooldown = plugin.getConfig().getDouble("weapon.cooldown-reduction-per-enhance", 0.1);
            double minCooldown = plugin.getConfig().getDouble("weapon.min-cooldown-seconds", 2.0);

            double newBaseDamage = round1(getBaseDamage(gear) + addBaseDamage);
            double newSkillDamage = round1(getSkillDamage(gear) + addSkillDamage);
            double newCooldown = round1(Math.max(minCooldown, getSkillCooldown(gear) - reduceCooldown));

            pdc.set(baseDamageKey, PersistentDataType.DOUBLE, newBaseDamage);
            pdc.set(skillDamageKey, PersistentDataType.DOUBLE, newSkillDamage);
            pdc.set(skillCooldownKey, PersistentDataType.DOUBLE, newCooldown);
        } else {
            double curArmor = getDoubleStat(gear, armorPointsKey);
            double curHealth = getBonusHealth(gear);
            pdc.set(armorPointsKey, PersistentDataType.DOUBLE, round1(curArmor + 0.5));
            pdc.set(bonusHealthKey, PersistentDataType.DOUBLE, round1(curHealth + 2.0));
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

        meta.displayName(ColorUtil.toItemComponent(baseName + " &e[+" + level + "]"));

        List<Component> lore = new ArrayList<>();
        lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));
        lore.add(ColorUtil.toItemComponent("&7Phẩm chất: " + rarity.getDisplayName()));
        lore.add(ColorUtil.toItemComponent("&7Cấp cường hóa: &e[+" + level + "/" + maxLevel + "]"));
        lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));

        if (isRpgSword(gear)) {
            double baseDamage = getBaseDamage(gear);
            double skillDamage = getSkillDamage(gear);
            double cooldown = getSkillCooldown(gear);
            double range = plugin.getConfig().getDouble("weapon.skill-range", 10.0);

            lore.add(ColorUtil.toItemComponent("&e&lCHỈ SỐ VŨ KHÍ"));
            lore.add(ColorUtil.toItemComponent("&7• &fSát thương vật lý: &c" + formatNumber(baseDamage)));
            lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));
            lore.add(ColorUtil.toItemComponent("&b&lKỸ NĂNG CHUỘT TRÁI: &fKiếm Khí"));
            lore.add(ColorUtil.toItemComponent("&7• &fSát thương phép: &d" + formatNumber(skillDamage)));
            lore.add(ColorUtil.toItemComponent("&7• &fTầm xa: &b" + formatNumber(range) + " block"));
            lore.add(ColorUtil.toItemComponent("&7• &fThời gian hồi chiêu: &e" + formatNumber(cooldown) + "s"));

            applySwordAttributes(meta, baseDamage);
        } else {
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
        double bonusDmgPct = getBonusDamagePercent(gear);
        double lifesteal = getLifestealPercent(gear);
        double cdr = getCooldownReductionPercent(gear);
        double moveSpeed = getMoveSpeedPercent(gear);

        if (bonusHp > 0 || bonusDmgPct > 0 || lifesteal > 0 || cdr > 0 || moveSpeed > 0) {
            lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));
            lore.add(ColorUtil.toItemComponent("&d&lTHUỘC TÍNH ĐẶC BIỆT"));
            if (bonusHp > 0) {
                lore.add(ColorUtil.toItemComponent("&7• &fMáu tối đa: &c+" + formatNumber(bonusHp) + " HP"));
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
        }

        lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));
        lore.add(ColorUtil.toItemComponent("&7Giá bán Shop: " + rarity.getFormattedSellPrice()));
        lore.add(ColorUtil.toItemComponent("&8Dùng &7/nangcap &8để cường hóa trang bị"));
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
