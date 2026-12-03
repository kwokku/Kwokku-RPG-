package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.RpgRarity;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class LootManager {

    public static final String CONSUMABLE_HEAL_POTION = "heal_potion_50";
    public static final String CONSUMABLE_ATTACK_CHARM = "attack_charm_25";
    public static final String CONSUMABLE_ENHANCE_STONE = "enhance_stone";

    private final KwokkuRPG plugin;
    private final NamespacedKey consumableKey;

    public LootManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        this.consumableKey = new NamespacedKey(plugin, "rpg_consumable_id");
    }

    // ==================== VAT PHAM HO TRO CUA HANG ====================

    public ItemStack createHealPotion(int amount) {
        double percent = plugin.getConfig().getDouble("consumables.potion-heal-percent", 50.0);
        double cd = plugin.getConfig().getDouble("consumables.potion-cooldown-seconds", 10.0);
        return buildConsumable(
                Material.HONEY_BOTTLE,
                amount,
                CONSUMABLE_HEAL_POTION,
                "&c&lBình Máu Hồi Phục Tức Thì",
                List.of(
                        "&8&m──────────────────────────",
                        "&7Loại: &aVật Phẩm Hỗ Trợ",
                        "&8&m──────────────────────────",
                        "&e&lCÔNG DỤNG",
                        "&7• &fChuột phải để hồi ngay &c" + (int) percent + "% Máu tối đa&f.",
                        "&7• &fThời gian hồi chiêu: &e" + (int) cd + " giây",
                        "&8&m──────────────────────────"
                )
        );
    }

    public ItemStack createAttackCharm(int amount) {
        double bonus = plugin.getConfig().getDouble("consumables.charm-damage-percent", 25.0);
        int duration = plugin.getConfig().getInt("consumables.charm-duration-seconds", 180);
        return buildConsumable(
                Material.PAPER,
                amount,
                CONSUMABLE_ATTACK_CHARM,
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
                Material.AMETHYST_SHARD,
                amount,
                CONSUMABLE_ENHANCE_STONE,
                "&b&lĐá Cường Hóa Vũ Khí",
                List.of(
                        "&8&m──────────────────────────",
                        "&7Loại: &bNguyên Liệu Rèn",
                        "&8&m──────────────────────────",
                        "&e&lCÔNG DỤNG",
                        "&7• &fDùng thay thế &b1 Điểm Kỹ Năng &fkhi nâng",
                        "&7  cấp trang bị tại giao diện &e/nangcap&f.",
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

    public int countEnhanceStones(org.bukkit.entity.Player player) {
        int total = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (isEnhanceStone(item)) {
                total += item.getAmount();
            }
        }
        return total;
    }

    public boolean consumeOneEnhanceStone(org.bukkit.entity.Player player) {
        org.bukkit.inventory.PlayerInventory inv = player.getInventory();
        for (int slot = 0; slot < inv.getSize(); slot++) {
            ItemStack item = inv.getItem(slot);
            if (!isEnhanceStone(item)) {
                continue;
            }
            if (item.getAmount() <= 1) {
                inv.setItem(slot, null);
            } else {
                item.setAmount(item.getAmount() - 1);
            }
            return true;
        }
        return false;
    }

    // ==================== BO TRANG BI CUA HANG SAN BOSS ====================

    public ItemStack createVoidWarriorHelmet() {
        return plugin.getWeaponManager().createRpgArmor(
                Material.DIAMOND_HELMET, "void_helmet", "&5&lMũ Chiến Binh Hư Không",
                RpgRarity.EPIC, 3.0, 2.0, 6.0, 5.0, 0.0, 5.0, 0.0
        );
    }

    public ItemStack createVoidWarriorChestplate() {
        return plugin.getWeaponManager().createRpgArmor(
                Material.DIAMOND_CHESTPLATE, "void_chestplate", "&5&lGiáp Ngực Chiến Binh Hư Không",
                RpgRarity.EPIC, 8.0, 2.0, 12.0, 8.0, 5.0, 0.0, 0.0
        );
    }

    public ItemStack createVoidWarriorLeggings() {
        return plugin.getWeaponManager().createRpgArmor(
                Material.DIAMOND_LEGGINGS, "void_leggings", "&5&lQuần Giáp Chiến Binh Hư Không",
                RpgRarity.EPIC, 6.0, 2.0, 8.0, 5.0, 0.0, 5.0, 5.0
        );
    }

    public ItemStack createVoidWarriorBoots() {
        return plugin.getWeaponManager().createRpgArmor(
                Material.DIAMOND_BOOTS, "void_boots", "&5&lGiày Chiến Binh Hư Không",
                RpgRarity.EPIC, 3.0, 2.0, 6.0, 0.0, 0.0, 5.0, 12.0
        );
    }

    public ItemStack createBossSlayerSword() {
        return plugin.getWeaponManager().createRpgWeapon(
                Material.NETHERITE_SWORD, "boss_slayer_sword", "&6&l⚔ Kiếm Săn Boss",
                RpgRarity.LEGENDARY, 11.0, 18.0, 4.0, "SOUL_FIRE_FLAME", 1.45,
                6.0, 20.0, 8.0, 15.0, 10.0
        );
    }

    // ==================== 8 TRANG BI ROI TU QUAI & BOSS ====================

    public List<ItemStack> createAllDropGearPool() {
        WeaponManager wm = plugin.getWeaponManager();
        List<ItemStack> pool = new ArrayList<>(8);

        // 1. Hiem: Kiem Tho San Hu Khong
        pool.add(wm.createRpgWeapon(
                Material.IRON_SWORD, "drop_void_hunter_sword", "&9⚔ Kiếm Thợ Săn Hư Không",
                RpgRarity.RARE, 7.5, 11.0, 4.6, "CRIT", 1.0,
                4.0, 15.0, 5.0, 10.0, 0.0
        ));

        // 2. Hiem: Mu Trinh Sat Bóng Dem
        pool.add(wm.createRpgArmor(
                Material.CHAINMAIL_HELMET, "drop_shadow_hood", "&9Mũ Trinh Sát Bóng Đêm",
                RpgRarity.RARE, 2.5, 1.0, 5.0, 0.0, 0.0, 10.0, 10.0
        ));

        // 3. Hiem: Giay Gio Nhe
        pool.add(wm.createRpgArmor(
                Material.IRON_BOOTS, "drop_wind_boots", "&9Giày Gió Nhẹ Hư Không",
                RpgRarity.RARE, 2.5, 1.0, 4.0, 0.0, 0.0, 10.0, 15.0
        ));

        // 4. Su Thi: Giap Nguc Huyet Chien
        pool.add(wm.createRpgArmor(
                Material.DIAMOND_CHESTPLATE, "drop_blood_chestplate", "&5Giáp Ngực Huyết Chiến",
                RpgRarity.EPIC, 7.5, 2.0, 14.0, 20.0, 10.0, 0.0, 0.0
        ));

        // 5. Su Thi: Quan Giap Anh Trang
        pool.add(wm.createRpgArmor(
                Material.DIAMOND_LEGGINGS, "drop_moonlight_leggings", "&5Quần Giáp Ánh Trăng",
                RpgRarity.EPIC, 6.0, 2.0, 10.0, 15.0, 0.0, 20.0, 12.0
        ));

        // 6. Su Thi: Kiem Huyet Nguyet
        pool.add(wm.createRpgWeapon(
                Material.DIAMOND_SWORD, "drop_bloodmoon_blade", "&5⚔ Huyết Nguyệt Đao",
                RpgRarity.EPIC, 9.0, 14.0, 4.3, "DRAGON_BREATH", 1.15,
                6.0, 25.0, 12.0, 18.0, 10.0
        ));

        // 7. Truyen Thuyet: Vuong Mien Chua Te Hu Khong
        pool.add(wm.createRpgArmor(
                Material.NETHERITE_HELMET, "drop_overlord_crown", "&6&lVương Miện Chúa Tể Hư Không",
                RpgRarity.LEGENDARY, 4.0, 3.0, 20.0, 30.0, 10.0, 25.0, 15.0
        ));

        // 8. Truyen Thuyet: Thanh Kiem Diet Than
        pool.add(wm.createRpgWeapon(
                Material.NETHERITE_SWORD, "drop_godslayer_sword", "&6&l⚔ Thánh Kiếm Diệt Thần",
                RpgRarity.LEGENDARY, 12.5, 22.0, 3.8, "END_ROD", 1.35,
                12.0, 40.0, 15.0, 30.0, 20.0
        ));

        return pool;
    }

    public ItemStack rollRandomGearDrop(boolean isBoss) {
        List<ItemStack> pool = createAllDropGearPool();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double roll = random.nextDouble();

        RpgRarity targetRarity;
        if (isBoss) {
            if (roll < 0.25) {
                targetRarity = RpgRarity.LEGENDARY;
            } else if (roll < 0.70) {
                targetRarity = RpgRarity.EPIC;
            } else {
                targetRarity = RpgRarity.RARE;
            }
        } else {
            if (roll < 0.05) {
                targetRarity = RpgRarity.LEGENDARY;
            } else if (roll < 0.30) {
                targetRarity = RpgRarity.EPIC;
            } else {
                targetRarity = RpgRarity.RARE;
            }
        }

        List<ItemStack> filtered = new ArrayList<>();
        WeaponManager wm = plugin.getWeaponManager();
        for (ItemStack item : pool) {
            if (wm.getRarity(item) == targetRarity) {
                filtered.add(item);
            }
        }
        if (filtered.isEmpty()) {
            return pool.get(random.nextInt(pool.size()));
        }
        return filtered.get(random.nextInt(filtered.size()));
    }
}
