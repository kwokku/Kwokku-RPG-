package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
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

    // ==================== TRANG BI ROI TU TINH NHUE & BOSS CONG ====================

    public ItemStack rollPortalGearDrop(boolean isBoss, int portalLevel) {
        WeaponManager wm = plugin.getWeaponManager();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double scale = 1.0 + (Math.min(100, portalLevel) * 0.008);

        if (isBoss) {
            int pick = random.nextInt(4);
            return switch (pick) {
                case 0 -> wm.createRpgWeapon(
                        Material.NETHERITE_SWORD, "boss_void_greatsword", "&6&l⚔ Trọng Kiếm Chúa Tể Hư Không",
                        RpgRarity.LEGENDARY,
                        round1(14.5 * scale), round1(24.0 * scale), 6.2,
                        "DRAGON_BREATH", 1.5,
                        12.0, 30.0, 2.0, 35.0, 14.0, 10.0, 8.0, 6.0
                );
                case 1 -> wm.createRpgArmor(
                        Material.NETHERITE_HELMET, "boss_overlord_crown", "&6&lVương Miện Chúa Tể Hư Không",
                        RpgRarity.LEGENDARY, 4.5, 3.0,
                        round1(18.0 * scale), 35.0, 3.0, 25.0, 10.0, 20.0, 12.0, 8.0
                );
                case 2 -> wm.createRpgArmor(
                        Material.NETHERITE_CHESTPLATE, "boss_abyss_armor", "&6&lChiến Giáp Vực Thẳm",
                        RpgRarity.LEGENDARY, 9.0, 3.0,
                        round1(22.0 * scale), 40.0, 3.0, 30.0, 15.0, 15.0, 10.0, 6.0
                );
                default -> wm.createRpgWeapon(
                        Material.DIAMOND_SWORD, "boss_bloodmoon_blade", "&5&l⚔ Huyết Nguyệt Ma Đao",
                        RpgRarity.EPIC,
                        round1(11.5 * scale), round1(18.0 * scale), 5.6,
                        "SOUL_FIRE_FLAME", 1.3,
                        8.0, 20.0, 1.5, 28.0, 15.0, 12.0, 14.0, 5.0
                );
            };
        } else {
            int pick = random.nextInt(3);
            return switch (pick) {
                case 0 -> wm.createRpgWeapon(
                        Material.IRON_SWORD, "elite_void_hunter", "&9⚔ Kiếm Thợ Săn Hư Không",
                        RpgRarity.RARE,
                        round1(8.0 * scale), round1(12.0 * scale), 4.7,
                        "CRIT", 1.0,
                        4.0, 15.0, 1.0, 15.0, 6.0, 10.0, 5.0, 3.0
                );
                case 1 -> wm.createRpgArmor(
                        Material.IRON_HELMET, "elite_shadow_helm", "&9Mũ Trinh Sát Bóng Đêm",
                        RpgRarity.RARE, 3.0, 1.0,
                        round1(6.0 * scale), 15.0, 1.0, 8.0, 0.0, 10.0, 10.0, 3.0
                );
                default -> wm.createRpgArmor(
                        Material.DIAMOND_LEGGINGS, "elite_moon_legs", "&5Quần Giáp Ánh Trăng",
                        RpgRarity.EPIC, 6.5, 2.0,
                        round1(10.0 * scale), 20.0, 1.5, 14.0, 5.0, 14.0, 12.0, 4.0
                );
            };
        }
    }

    private double round1(double val) {
        return Math.round(val * 10.0) / 10.0;
    }
}
