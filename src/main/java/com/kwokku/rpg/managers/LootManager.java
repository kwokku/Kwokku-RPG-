package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.ElementalBowType;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.models.RpgRarity;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class LootManager {

    public static final String CONSUMABLE_HEAL_POTION = "heal_potion_50";
    public static final String CONSUMABLE_MANA_POTION = "mana_potion_60";
    public static final String CONSUMABLE_ATTACK_CHARM = "attack_charm_25";
    public static final String CONSUMABLE_ENHANCE_STONE = "enhance_stone";
    public static final String CONSUMABLE_PROTECTION_CHARM = "protection_charm";
    public static final String CONSUMABLE_MUTATED_FLESH = "mutated_rotten_flesh";

    private final KwokkuRPG plugin;
    private final NamespacedKey consumableKey;

    public LootManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        this.consumableKey = new NamespacedKey(plugin, "rpg_consumable_id");
    }

    // ==================== VAT PHAM TIEU HAO & NGUYEN LIEU ====================

    public ItemStack createHealPotion(int amount) {
        double percent = plugin.getConfig().getDouble("consumables.potion-heal-percent", 50.0);
        double cd = plugin.getConfig().getDouble("consumables.potion-cooldown-seconds", 10.0);
        return buildConsumable(
                Material.HONEY_BOTTLE, amount, CONSUMABLE_HEAL_POTION,
                "&c&lBình Máu Hồi Phục Tức Thì",
                List.of(
                        "&8&m──────────────────────────",
                        "&7Loại: &aVật Phẩm Hồi Phục",
                        "&8&m──────────────────────────",
                        "&e&lCÔNG DỤNG",
                        "&7• &fChuột phải để hồi ngay &c" + (int) percent + "% Máu tối đa&f.",
                        "&7• &fHồi chiêu: &e" + (int) cd + " giây",
                        "&8&m──────────────────────────"
                )
        );
    }

    public ItemStack createManaPotion(int amount) {
        double percent = plugin.getConfig().getDouble("consumables.mana-potion-percent", 60.0);
        double cd = plugin.getConfig().getDouble("consumables.mana-potion-cooldown-seconds", 8.0);
        return buildConsumable(
                Material.EXPERIENCE_BOTTLE, amount, CONSUMABLE_MANA_POTION,
                "&b&lBình Hồi Mana Tức Thì",
                List.of(
                        "&8&m──────────────────────────",
                        "&7Loại: &bVật Phẩm Hồi Thể Lực",
                        "&8&m──────────────────────────",
                        "&e&lCÔNG DỤNG",
                        "&7• &fChuột phải để hồi ngay &b" + (int) percent + "% Mana tối đa&f.",
                        "&7• &fHồi chiêu: &e" + (int) cd + " giây",
                        "&8&m──────────────────────────"
                )
        );
    }

    public ItemStack createAttackCharm(int amount) {
        double bonus = plugin.getConfig().getDouble("consumables.charm-damage-percent", 25.0);
        int duration = plugin.getConfig().getInt("consumables.charm-duration-seconds", 180);
        return buildConsumable(
                Material.PAPER, amount, CONSUMABLE_ATTACK_CHARM,
                "&6&lBùa Cường Hóa Tấn Công",
                List.of(
                        "&8&m──────────────────────────",
                        "&7Loại: &6Bùa Chú Chiến Đấu",
                        "&8&m──────────────────────────",
                        "&e&lCÔNG DỤNG",
                        "&7• &fChuột phải kích hoạt &c+" + (int) bonus + "% Sát thương",
                        "&7  trong vòng &e" + (duration / 60) + " phút&f.",
                        "&8&m──────────────────────────"
                )
        );
    }

    public ItemStack createEnhanceStone(int amount) {
        return buildConsumable(
                Material.AMETHYST_SHARD, amount, CONSUMABLE_ENHANCE_STONE,
                "&d&lĐá Cường Hóa Vũ Khí",
                List.of(
                        "&8&m──────────────────────────",
                        "&7Loại: &dNguyên Liệu Rèn",
                        "&8&m──────────────────────────",
                        "&e&lCÔNG DỤNG",
                        "&7• &fĐặt vào ô Nguyên Liệu trong &e/nangcap",
                        "&7  để cường hóa (thay cho Điểm Kỹ Năng).",
                        "&8&m──────────────────────────"
                )
        );
    }

    public ItemStack createProtectionCharm(int amount) {
        return buildConsumable(
                Material.TOTEM_OF_UNDYING, amount, CONSUMABLE_PROTECTION_CHARM,
                "&e&lBùa Bảo Hộ Cường Hóa",
                List.of(
                        "&8&m──────────────────────────",
                        "&7Loại: &eBùa Chống Vỡ",
                        "&8&m──────────────────────────",
                        "&e&lCÔNG DỤNG",
                        "&7• &fĐặt kèm vào ô Nguyên Liệu ở &e/nangcap",
                        "&7  để &abảo vệ trang bị không bị vỡ nát&f khi",
                        "&7  cường hóa thất bại!",
                        "&8&m──────────────────────────"
                )
        );
    }

    public ItemStack createMutatedRottenFlesh(int amount) {
        return buildConsumable(
                Material.ROTTEN_FLESH, amount, CONSUMABLE_MUTATED_FLESH,
                "&2Thịt Thối Đột Biến",
                List.of(
                        "&8&m──────────────────────────",
                        "&7Rơi ra từ quái vật vùng đất sinh tồn.",
                        "&c⚠ Ăn vào có tỉ lệ bị Ngộ Độc hoặc Suy Yếu!",
                        "&a▸ Đem tới &e/shop &ađể bán: &620 Thịt = 1 Hạt Đồng",
                        "&8&m──────────────────────────"
                )
        );
    }

    private ItemStack buildConsumable(Material material, int amount, String id, String name, List<String> loreLines) {
        ItemStack item = new ItemStack(material, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toItemComponent(name));
            List<Component> lore = new ArrayList<>(loreLines.size());
            for (String line : loreLines) {
                lore.add(ColorUtil.toItemComponent(line));
            }
            meta.lore(lore);
            meta.getPersistentDataContainer().set(consumableKey, PersistentDataType.STRING, id);
            CompatUtil.addGlow(meta);
            item.setItemMeta(meta);
        }
        return item;
    }

    public String getConsumableId(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        return meta.getPersistentDataContainer().get(consumableKey, PersistentDataType.STRING);
    }

    public boolean isEnhanceStone(ItemStack item) {
        return CONSUMABLE_ENHANCE_STONE.equals(getConsumableId(item));
    }

    public boolean isProtectionCharm(ItemStack item) {
        return CONSUMABLE_PROTECTION_CHARM.equals(getConsumableId(item));
    }

    public boolean isMutatedRottenFlesh(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return false;
        }
        if (CONSUMABLE_MUTATED_FLESH.equals(getConsumableId(item))) {
            return true;
        }
        return item.getType() == Material.ROTTEN_FLESH && !item.hasItemMeta();
    }

    public int countAllRottenFlesh(Player player) {
        int total = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (isMutatedRottenFlesh(item)) {
                total += item.getAmount();
            }
        }
        return total;
    }

    public void removeRottenFlesh(Player player, int amount) {
        int remaining = amount;
        PlayerInventory inv = player.getInventory();
        for (int slot = 0; slot < inv.getSize(); slot++) {
            ItemStack item = inv.getItem(slot);
            if (!isMutatedRottenFlesh(item)) {
                continue;
            }
            int stack = item.getAmount();
            if (stack <= remaining) {
                remaining -= stack;
                inv.setItem(slot, null);
            } else {
                item.setAmount(stack - remaining);
                remaining = 0;
            }
            if (remaining <= 0) {
                break;
            }
        }
    }

    // ==================== TRANG BI DOC QUYEN CHI BAN O SHOP ====================

    public ItemStack createGuardianHelmet() {
        return plugin.getWeaponManager().createRpgArmor(
                Material.DIAMOND_HELMET, "shop_guardian_helmet", "&b&lMũ Giáp Hộ Mệnh",
                RpgRarity.EPIC, 3.5, 2.0, 8.0, 15.0, 1.0, 5.0, 0.0, 6.0, 0.0, 2.0
        );
    }

    public ItemStack createGuardianChestplate() {
        return plugin.getWeaponManager().createRpgArmor(
                Material.DIAMOND_CHESTPLATE, "shop_guardian_chest", "&b&lGiáp Ngực Hộ Mệnh",
                RpgRarity.EPIC, 8.5, 2.5, 16.0, 25.0, 1.5, 8.0, 5.0, 6.0, 0.0, 3.0
        );
    }

    public ItemStack createGuardianLeggings() {
        return plugin.getWeaponManager().createRpgArmor(
                Material.DIAMOND_LEGGINGS, "shop_guardian_legs", "&b&lQuần Giáp Hộ Mệnh",
                RpgRarity.EPIC, 6.5, 2.0, 12.0, 20.0, 1.0, 6.0, 0.0, 6.0, 5.0, 2.0
        );
    }

    public ItemStack createSwiftBoots() {
        return plugin.getWeaponManager().createRpgArmor(
                Material.NETHERITE_BOOTS, "shop_swift_boots", "&a&lGiày Tốc Hành Hư Không",
                RpgRarity.EPIC, 3.5, 2.0, 6.0, 20.0, 2.0, 0.0, 0.0, 8.0, 22.0, 4.0
        );
    }

    public ItemStack createThunderSword() {
        return plugin.getWeaponManager().createRpgWeapon(
                Material.DIAMOND_SWORD, "shop_thunder_sword", "&e&l⚡ Kiếm Lôi Điện",
                RpgRarity.EPIC, 9.5, 15.0, 3.8, "ELECTRIC_SPARK", 1.15,
                4.0, 25.0, 2.0, 18.0, 6.0, 12.0, 12.0, 3.0
        );
    }

    public ItemStack createManaRegenRing() {
        return plugin.getWeaponManager().createRpgAccessory(
                Material.HEART_OF_THE_SEA, "shop_mana_ring", "&3&lNhẫn Hồi Mana Cổ Đại",
                RpgRarity.EPIC, 4.0, 50.0, 6.0, 5.0, 0.0, 15.0, 5.0, 0.0
        );
    }

    public ItemStack createFortuneTalisman() {
        return plugin.getWeaponManager().createRpgAccessory(
                Material.EMERALD, "shop_fortune_talisman", "&a&lBùa May Mắn Thợ Săn",
                RpgRarity.RARE, 2.0, 15.0, 1.5, 5.0, 0.0, 5.0, 8.0, 18.0
        );
    }

    public ItemStack createBossSlayerSword() {
        return plugin.getWeaponManager().createRpgWeapon(
                Material.NETHERITE_SWORD, "shop_boss_slayer_sword", "&6&l⚔ Kiếm Săn Boss",
                RpgRarity.LEGENDARY, 11.5, 19.0, 4.2, "SOUL_FIRE_FLAME", 1.45,
                8.0, 30.0, 2.5, 25.0, 10.0, 15.0, 10.0, 5.0
        );
    }

    // ==================== TRANG BI ROI TU QUAI THUONG (DO BEN THAP) ====================

    public ItemStack rollWildLowTierGear() {
        WeaponManager wm = plugin.getWeaponManager();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int pick = random.nextInt(4);

        ItemStack gear = switch (pick) {
            case 0 -> wm.createRpgWeapon(
                    Material.STONE_SWORD, "wild_rusty_sword", "&7Kiếm Gỉ Sét Cũ Kỹ",
                    RpgRarity.COMMON, 5.0, 6.5, 5.2, "CRIT", 0.85,
                    0, 0, 0, 5.0, 2.0, 0, 0, 1.0
            );
            case 1 -> wm.createRpgArmor(
                    Material.LEATHER_HELMET, "wild_worn_hood", "&7Mũ Da Sờn Rách",
                    RpgRarity.COMMON, 1.5, 0.0, 2.0, 5.0, 0.5, 0, 0, 0, 4.0, 1.0
            );
            case 2 -> wm.createRpgArmor(
                    Material.CHAINMAIL_CHESTPLATE, "wild_broken_mail", "&7Áo Xích Mẻ Góc",
                    RpgRarity.COMMON, 4.5, 0.0, 4.0, 0, 0, 4.0, 0, 0, 0, 0
            );
            default -> wm.createRpgArmor(
                    Material.LEATHER_BOOTS, "wild_mud_boots", "&7Giày Bùn Lầy",
                    RpgRarity.COMMON, 1.5, 0.0, 0, 10.0, 0.5, 0, 3.0, 0, 6.0, 1.0
            );
        };

        // Do ben thap (12% - 25% do ben goc)
        wm.applyLowDurability(gear, random.nextDouble(0.12, 0.25));
        return gear;
    }

    // ==================== TRANG BI ROI TU TINH NHUE & BOSS 5 TANG CONG ====================

    public ItemStack rollPortalGearDrop(boolean isBoss, int portalLevel) {
        return rollTierPortalGearDrop(PortalTier.fromLevel(portalLevel), isBoss, portalLevel);
    }

    public ItemStack rollTierPortalGearDrop(PortalTier tier, boolean isBoss, int mobLevel) {
        PortalTier safeTier = (tier != null) ? tier : PortalTier.fromLevel(mobLevel);
        return switch (safeTier) {
            case TIER_1 -> rollTier1Drop(isBoss, mobLevel);
            case TIER_2 -> rollTier2Drop(isBoss, mobLevel);
            case TIER_3 -> rollTier3Drop(isBoss, mobLevel);
            case TIER_4 -> rollTier4Drop(isBoss, mobLevel);
            case TIER_5 -> rollTier5Drop(isBoss, mobLevel);
        };
    }

    // Tang 1 (Lv 1-20 | Rung Ram): Common - Uncommon
    private ItemStack rollTier1Drop(boolean isBoss, int lv) {
        WeaponManager wm = plugin.getWeaponManager();
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        double scale = 1.0 + (Math.min(20, lv) * 0.01);
        RpgRarity rarity = isBoss
                ? (rng.nextDouble() < 0.70 ? RpgRarity.UNCOMMON : RpgRarity.COMMON)
                : (rng.nextDouble() < 0.30 ? RpgRarity.UNCOMMON : RpgRarity.COMMON);

        int pick = rng.nextInt(4);
        return switch (pick) {
            case 0 -> wm.createRpgWeapon(
                    Material.IRON_AXE, "t1_goblin_cleaver", "&a⚔ Chùy Chiến Goblin Chieftain",
                    rarity, round1(7.0 * scale), round1(10.0 * scale), 4.8,
                    "CRIT", 0.95, 2.0, 5.0, 0.5, 6.0, 2.0, 3.0, 4.0, 2.0
            );
            case 1 -> wm.createRpgWeapon(
                    Material.STONE_SWORD, "t1_forest_blade", "&7⚔ Kiếm Rừng Rậm",
                    rarity, round1(6.2 * scale), round1(8.5 * scale), 5.0,
                    "HAPPY_VILLAGER", 0.9, 0.0, 5.0, 0.5, 5.0, 0.0, 2.0, 5.0, 2.0
            );
            case 2 -> wm.createRpgArmor(
                    Material.LEATHER_CHESTPLATE, "t1_goblin_tunic", "&aÁo Giáp Da Rừng Rậm",
                    rarity, 4.0, 0.0, round1(4.0 * scale), 8.0, 0.5, 3.0, 0.0, 2.0, 6.0, 2.0
            );
            default -> wm.createRpgArmor(
                    Material.CHAINMAIL_HELMET, "t1_wolf_helm", "&7Mũ Sói Xám Hoang Dã",
                    rarity, 2.5, 0.0, round1(3.0 * scale), 5.0, 0.5, 4.0, 2.0, 0.0, 5.0, 2.0
            );
        };
    }

    // Tang 2 (Lv 21-40 | Ham Mo): Uncommon - Rare
    private ItemStack rollTier2Drop(boolean isBoss, int lv) {
        WeaponManager wm = plugin.getWeaponManager();
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        double scale = 1.0 + (Math.min(40, lv) * 0.008);
        RpgRarity rarity = isBoss
                ? (rng.nextDouble() < 0.70 ? RpgRarity.RARE : RpgRarity.UNCOMMON)
                : (rng.nextDouble() < 0.35 ? RpgRarity.RARE : RpgRarity.UNCOMMON);

        int pick = rng.nextInt(4);
        return switch (pick) {
            case 0 -> wm.createRpgWeapon(
                    Material.IRON_SWORD, "t2_necro_scythe", "&9⚔ Lưỡi Hái Tử Linh",
                    rarity, round1(8.5 * scale), round1(13.5 * scale), 4.5,
                    "WITCH", 1.1, 4.0, 18.0, 1.2, 12.0, 6.0, 8.0, 5.0, 3.0
            );
            case 1 -> wm.createRpgArmor(
                    Material.IRON_CHESTPLATE, "t2_crypt_chest", "&9Giáp Xương Hầm Mộ",
                    rarity, 6.5, 1.0, round1(8.0 * scale), 15.0, 1.0, 8.0, 4.0, 6.0, 4.0, 3.0
            );
            case 2 -> wm.createRpgArmor(
                    Material.IRON_BOOTS, "t2_bat_boots", "&aGiày Dơi Quỷ Hầm Mộ",
                    rarity, 2.5, 0.5, round1(4.0 * scale), 12.0, 1.0, 5.0, 3.0, 8.0, 12.0, 3.0
            );
            default -> wm.createRpgAccessory(
                    Material.ENDER_EYE, "t2_necro_amulet", "&9Bùa Triệu Hồi Bóng Tối",
                    rarity, 4.0, 25.0, 2.0, 10.0, 4.0, 8.0, 6.0, 4.0
            );
        };
    }

    // Tang 3 (Lv 41-60 | Nui Lua): Rare - Epic
    private ItemStack rollTier3Drop(boolean isBoss, int lv) {
        WeaponManager wm = plugin.getWeaponManager();
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        double scale = 1.0 + (Math.min(60, lv) * 0.008);
        RpgRarity rarity = isBoss
                ? (rng.nextDouble() < 0.72 ? RpgRarity.EPIC : RpgRarity.RARE)
                : (rng.nextDouble() < 0.35 ? RpgRarity.EPIC : RpgRarity.RARE);

        int pick = rng.nextInt(4);
        return switch (pick) {
            case 0 -> wm.createRpgWeapon(
                    Material.DIAMOND_AXE, "t3_obsidian_hammer", "&5⚔ Đại Chùy Hắc Diện Thạch",
                    rarity, round1(11.0 * scale), round1(17.5 * scale), 4.4,
                    "FLAME", 1.25, 8.0, 20.0, 1.5, 20.0, 8.0, 10.0, 6.0, 4.0
            );
            case 1 -> wm.createRpgArmor(
                    Material.DIAMOND_CHESTPLATE, "t3_titan_plate", "&5Chiến Giáp Obsidian Titan",
                    rarity, 8.5, 2.5, round1(14.0 * scale), 25.0, 1.5, 14.0, 6.0, 10.0, 5.0, 4.0
            );
            case 2 -> wm.createRpgArmor(
                    Material.DIAMOND_HELMET, "t3_volcano_helm", "&5Mũ Tinh Thể Núi Lửa",
                    rarity, 3.5, 2.0, round1(10.0 * scale), 20.0, 1.8, 12.0, 4.0, 12.0, 6.0, 4.0
            );
            default -> wm.createRpgWeapon(
                    Material.DIAMOND_SWORD, "t3_magma_blade", "&9⚔ Kiếm Dung Nham Địa Ngục",
                    rarity, round1(10.2 * scale), round1(16.0 * scale), 4.2,
                    "LAVA", 1.2, 6.0, 18.0, 1.2, 18.0, 7.0, 10.0, 8.0, 4.0
            );
        };
    }

    // Tang 4 (Lv 61-80 | Dinh Tuyet): Epic - Legendary
    private ItemStack rollTier4Drop(boolean isBoss, int lv) {
        WeaponManager wm = plugin.getWeaponManager();
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        double scale = 1.0 + (Math.min(80, lv) * 0.008);
        RpgRarity rarity = isBoss
                ? (rng.nextDouble() < 0.70 ? RpgRarity.LEGENDARY : RpgRarity.EPIC)
                : (rng.nextDouble() < 0.30 ? RpgRarity.LEGENDARY : RpgRarity.EPIC);

        int pick = rng.nextInt(4);
        return switch (pick) {
            case 0 -> wm.createRpgWeapon(
                    Material.NETHERITE_SWORD, "t4_frostwyrm_fang", "&6&l⚔ Long Nha Băng Kiếm",
                    rarity, round1(13.5 * scale), round1(22.0 * scale), 4.0,
                    "SNOWFLAKE", 1.4, 10.0, 35.0, 2.5, 28.0, 12.0, 14.0, 12.0, 6.0
            );
            case 1 -> wm.createRpgArmor(
                    Material.NETHERITE_CHESTPLATE, "t4_frost_plate", "&6&lChiến Giáp Băng Long",
                    rarity, 9.5, 3.0, round1(18.0 * scale), 35.0, 2.5, 22.0, 10.0, 14.0, 10.0, 6.0
            );
            case 2 -> wm.createRpgArmor(
                    Material.NETHERITE_HELMET, "t4_snow_crown", "&5Vương Miện Đỉnh Tuyết",
                    rarity, 4.5, 2.5, round1(14.0 * scale), 30.0, 2.5, 18.0, 8.0, 16.0, 10.0, 6.0
            );
            default -> wm.createRpgArmor(
                    Material.NETHERITE_BOOTS, "t4_blizzard_boots", "&6&lGiày Bão Tuyết Cổ Đại",
                    rarity, 4.0, 2.5, round1(12.0 * scale), 25.0, 2.0, 16.0, 6.0, 14.0, 20.0, 8.0
            );
        };
    }

    // Tang 5 (Lv 81-100 | Vuc Tham Endgame): Legendary - MYTHIC (&4&lThan Thoai)
    private ItemStack rollTier5Drop(boolean isBoss, int lv) {
        WeaponManager wm = plugin.getWeaponManager();
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        double scale = 1.0 + (Math.min(100, lv) * 0.008);

        boolean dropMythic = isBoss && rng.nextDouble() < 0.60;
        if (dropMythic) {
            int pick = rng.nextInt(4);
            return switch (pick) {
                case 0 -> wm.createRpgWeapon(
                        Material.NETHERITE_SWORD, "t5_mythic_abyss_blade", "&4&l⚔ Thần Kiếm Hủy Diệt Vực Thẳm",
                        RpgRarity.MYTHIC,
                        round1(18.5 * scale), round1(32.0 * scale), 3.4,
                        "DRAGON_BREATH", 1.75,
                        24.0, 60.0, 5.0, 50.0, 20.0, 20.0, 18.0, 12.0
                );
                case 1 -> wm.createRpgArmor(
                        Material.NETHERITE_HELMET, "t5_mythic_sovereign_crown", "&4&lVương Miện Đế Vương Vực Thẳm",
                        RpgRarity.MYTHIC, 6.0, 4.0,
                        round1(28.0 * scale), 60.0, 5.0, 35.0, 15.0, 25.0, 15.0, 12.0
                );
                case 2 -> wm.createRpgArmor(
                        Material.NETHERITE_CHESTPLATE, "t5_mythic_immortal_plate", "&4&lThần Giáp Bất Tử Vực Thẳm",
                        RpgRarity.MYTHIC, 11.0, 4.0,
                        round1(36.0 * scale), 70.0, 6.0, 40.0, 20.0, 20.0, 15.0, 10.0
                );
                default -> wm.createRpgAccessory(
                        Material.NETHER_STAR, "t5_mythic_void_relic", "&4&lThánh Tích Thần Thoại Hư Không",
                        RpgRarity.MYTHIC,
                        30.0, 80.0, 8.0, 35.0, 15.0, 25.0, 20.0, 20.0
                );
            };
        }

        // Legendary Tier 5 (cho ca Boss va Quai Tinh Nhue Tang 5)
        int pick = rng.nextInt(4);
        return switch (pick) {
            case 0 -> wm.createRpgWeapon(
                    Material.NETHERITE_SWORD, "t5_leg_void_greatsword", "&6&l⚔ Trọng Kiếm Chúa Tể Hư Không",
                    RpgRarity.LEGENDARY,
                    round1(15.0 * scale), round1(25.0 * scale), 4.0,
                    "SOUL_FIRE_FLAME", 1.5,
                    14.0, 35.0, 2.5, 35.0, 14.0, 15.0, 12.0, 8.0
            );
            case 1 -> wm.createRpgArmor(
                    Material.NETHERITE_HELMET, "t5_leg_overlord_crown", "&6&lVương Miện Chúa Tể Hư Không",
                    RpgRarity.LEGENDARY, 5.0, 3.0,
                    round1(20.0 * scale), 40.0, 3.5, 25.0, 10.0, 20.0, 12.0, 8.0
            );
            case 2 -> wm.createRpgArmor(
                    Material.NETHERITE_CHESTPLATE, "t5_leg_abyss_armor", "&6&lChiến Giáp Vực Thẳm",
                    RpgRarity.LEGENDARY, 9.5, 3.5,
                    round1(24.0 * scale), 45.0, 3.5, 30.0, 15.0, 15.0, 12.0, 8.0
            );
            default -> wm.createRpgArmor(
                    Material.NETHERITE_LEGGINGS, "t5_leg_abyss_legs", "&6&lQuần Chiến Giáp Hư Không",
                    RpgRarity.LEGENDARY, 7.5, 3.0,
                    round1(20.0 * scale), 35.0, 3.0, 25.0, 12.0, 15.0, 14.0, 8.0
            );
        };
    }

    public ItemStack rollElementalBowDrop() {
        ElementalBowType[] types = ElementalBowType.values();
        ElementalBowType chosen = types[ThreadLocalRandom.current().nextInt(types.length)];
        return plugin.getWeaponManager().createElementalBow(chosen);
    }

    private double round1(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}
