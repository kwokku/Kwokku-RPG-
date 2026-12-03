package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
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

    public static final String WEAPON_ID_TANBINH = "tanbinh_sword";

    private static final UUID ATTACK_DAMAGE_MOD_UUID =
            UUID.nameUUIDFromBytes("kwokkurpg_weapon_attack_damage".getBytes(StandardCharsets.UTF_8));
    private static final UUID ATTACK_SPEED_MOD_UUID =
            UUID.nameUUIDFromBytes("kwokkurpg_weapon_attack_speed".getBytes(StandardCharsets.UTF_8));

    private final KwokkuRPG plugin;
    private final NamespacedKey weaponIdKey;
    private final NamespacedKey enhanceLevelKey;
    private final NamespacedKey baseDamageKey;
    private final NamespacedKey skillDamageKey;
    private final NamespacedKey skillCooldownKey;

    public WeaponManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        this.weaponIdKey = new NamespacedKey(plugin, "rpg_weapon_id");
        this.enhanceLevelKey = new NamespacedKey(plugin, "enhance_level");
        this.baseDamageKey = new NamespacedKey(plugin, "base_damage");
        this.skillDamageKey = new NamespacedKey(plugin, "skill_damage");
        this.skillCooldownKey = new NamespacedKey(plugin, "skill_cooldown");
    }

    public ItemStack createTanBinhSword() {
        ItemStack sword = new ItemStack(Material.IRON_SWORD);
        ItemMeta meta = sword.getItemMeta();
        if (meta == null) {
            return sword;
        }

        double initialBaseDamage = plugin.getConfig().getDouble("weapon.initial-base-damage", 6.0);
        double initialSkillDamage = plugin.getConfig().getDouble("weapon.initial-skill-damage", 8.0);
        double initialCooldown = plugin.getConfig().getDouble("weapon.initial-cooldown-seconds", 5.0);

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(weaponIdKey, PersistentDataType.STRING, WEAPON_ID_TANBINH);
        pdc.set(enhanceLevelKey, PersistentDataType.INTEGER, 0);
        pdc.set(baseDamageKey, PersistentDataType.DOUBLE, initialBaseDamage);
        pdc.set(skillDamageKey, PersistentDataType.DOUBLE, initialSkillDamage);
        pdc.set(skillCooldownKey, PersistentDataType.DOUBLE, initialCooldown);

        Enchantment unbreaking = CompatUtil.resolveEnchantment("unbreaking");
        if (unbreaking != null) {
            meta.addEnchant(unbreaking, 1, true);
        }

        sword.setItemMeta(meta);
        refreshWeaponMeta(sword);
        return sword;
    }

    public List<ItemStack> createStarterArmor() {
        List<Component> armorLore = new ArrayList<>();
        armorLore.add(ColorUtil.toItemComponent("&8&m────────────────────────"));
        armorLore.add(ColorUtil.toItemComponent("&7Phẩm chất: &aTân Binh"));
        armorLore.add(ColorUtil.toItemComponent("&7Trang bị bảo vệ cơ bản cho hành trình"));
        armorLore.add(ColorUtil.toItemComponent("&7sinh tồn trên vùng đất mới."));
        armorLore.add(ColorUtil.toItemComponent("&8&m────────────────────────"));

        List<ItemStack> set = new ArrayList<>(4);
        set.add(buildArmorPiece(Material.IRON_HELMET, "&bMũ Giáp Tân Binh", armorLore));
        set.add(buildArmorPiece(Material.IRON_CHESTPLATE, "&bÁo Giáp Tân Binh", armorLore));
        set.add(buildArmorPiece(Material.IRON_LEGGINGS, "&bQuần Giáp Tân Binh", armorLore));
        set.add(buildArmorPiece(Material.IRON_BOOTS, "&bGiày Giáp Tân Binh", armorLore));
        return set;
    }

    private ItemStack buildArmorPiece(Material material, String displayName, List<Component> lore) {
        ItemStack piece = new ItemStack(material);
        ItemMeta meta = piece.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toItemComponent(displayName));
            meta.lore(lore);
            Enchantment unbreaking = CompatUtil.resolveEnchantment("unbreaking");
            if (unbreaking != null) {
                meta.addEnchant(unbreaking, 1, true);
            }
            piece.setItemMeta(meta);
        }
        return piece;
    }

    public boolean isRpgSword(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }
        String weaponId = meta.getPersistentDataContainer().get(weaponIdKey, PersistentDataType.STRING);
        return WEAPON_ID_TANBINH.equals(weaponId);
    }

    public int getEnhanceLevel(ItemStack item) {
        if (!isRpgSword(item)) {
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

    /**
     * Cuong hoa +1 cap cho vu khi RPG, cap nhat PDC, Ten, Lore va AttributeModifier.
     */
    public boolean enhanceWeapon(ItemStack sword) {
        if (!isRpgSword(sword)) {
            return false;
        }

        int currentLevel = getEnhanceLevel(sword);
        int maxLevel = getMaxEnhanceLevel();
        if (currentLevel >= maxLevel) {
            return false;
        }

        double addBaseDamage = plugin.getConfig().getDouble("weapon.damage-per-enhance", 1.5);
        double addSkillDamage = plugin.getConfig().getDouble("weapon.skill-damage-per-enhance", 2.0);
        double reduceCooldown = plugin.getConfig().getDouble("weapon.cooldown-reduction-per-enhance", 0.1);
        double minCooldown = plugin.getConfig().getDouble("weapon.min-cooldown-seconds", 2.0);

        int newLevel = currentLevel + 1;
        double newBaseDamage = round1(getBaseDamage(sword) + addBaseDamage);
        double newSkillDamage = round1(getSkillDamage(sword) + addSkillDamage);
        double newCooldown = round1(Math.max(minCooldown, getSkillCooldown(sword) - reduceCooldown));

        ItemMeta meta = sword.getItemMeta();
        if (meta == null) {
            return false;
        }

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        pdc.set(enhanceLevelKey, PersistentDataType.INTEGER, newLevel);
        pdc.set(baseDamageKey, PersistentDataType.DOUBLE, newBaseDamage);
        pdc.set(skillDamageKey, PersistentDataType.DOUBLE, newSkillDamage);
        pdc.set(skillCooldownKey, PersistentDataType.DOUBLE, newCooldown);

        sword.setItemMeta(meta);
        refreshWeaponMeta(sword);
        return true;
    }

    /**
     * Cap nhat Ten kiem, Item Lore RPG chi tiet va AttributeModifier sat thuong thuc te.
     */
    @SuppressWarnings("deprecation")
    public void refreshWeaponMeta(ItemStack sword) {
        if (!isRpgSword(sword)) {
            return;
        }

        ItemMeta meta = sword.getItemMeta();
        if (meta == null) {
            return;
        }

        int level = getEnhanceLevel(sword);
        int maxLevel = getMaxEnhanceLevel();
        double baseDamage = getBaseDamage(sword);
        double skillDamage = getSkillDamage(sword);
        double cooldown = getSkillCooldown(sword);
        double range = plugin.getConfig().getDouble("weapon.skill-range", 10.0);

        String baseName = plugin.getConfig().getString("weapon.base-name", "&6&l⚔ Kiếm Tân Binh");
        String quality = plugin.getConfig().getString("weapon.quality-name", "&aTân Binh");

        meta.displayName(ColorUtil.toItemComponent(baseName + " &e[+" + level + "]"));

        List<Component> lore = new ArrayList<>();
        lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));
        lore.add(ColorUtil.toItemComponent("&7Phẩm chất: " + quality));
        lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));
        lore.add(ColorUtil.toItemComponent("&e&lCHỈ SỐ CƠ BẢN"));
        lore.add(ColorUtil.toItemComponent("&7• &fSát thương vật lý: &c" + formatNumber(baseDamage)));
        lore.add(ColorUtil.toItemComponent("&7• &fCấp cường hóa: &e[+" + level + "/" + maxLevel + "]"));
        lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));
        lore.add(ColorUtil.toItemComponent("&b&lKỸ NĂNG CHUỘT TRÁI: &fKiếm Khí"));
        lore.add(ColorUtil.toItemComponent("&7• &fSát thương phép: &d" + formatNumber(skillDamage)));
        lore.add(ColorUtil.toItemComponent("&7• &fTầm xa: &b" + formatNumber(range) + " block"));
        lore.add(ColorUtil.toItemComponent("&7• &fThời gian hồi chiêu: &e" + formatNumber(cooldown) + "s"));
        lore.add(ColorUtil.toItemComponent("&8&m──────────────────────────"));
        lore.add(ColorUtil.toItemComponent("&8Dùng &7/nangcap &8để cường hóa vũ khí"));
        meta.lore(lore);

        // Ap dung AttributeModifier truc tiep len sat thuong vat ly va giu nguyen toc do danh kiem
        Attribute attackDamageAttr = CompatUtil.attackDamageAttribute();
        if (attackDamageAttr != null) {
            meta.removeAttributeModifier(attackDamageAttr);
            // Tru 1.0 vi nguoi choi mac dinh co 1.0 sat thuong tay khong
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
            // Toc do danh mac dinh cua kiem trong Minecraft la 1.6 (4.0 - 2.4)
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

        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        sword.setItemMeta(meta);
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
