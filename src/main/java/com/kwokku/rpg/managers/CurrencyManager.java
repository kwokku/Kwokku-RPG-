package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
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

import java.util.List;
import java.util.Map;

public final class CurrencyManager {

    public enum CoinType {
        COPPER("COPPER", "&6Hạt Đồng", Material.RAW_COPPER),
        SILVER("SILVER", "&fHạt Bạc", Material.IRON_NUGGET),
        GOLD("GOLD", "&e&lVàng", Material.GOLD_INGOT);

        private final String id;
        private final String displayName;
        private final Material material;

        CoinType(String id, String displayName, Material material) {
            this.id = id;
            this.displayName = displayName;
            this.material = material;
        }

        public String getId() {
            return id;
        }

        public String getDisplayName() {
            return displayName;
        }

        public Material getMaterial() {
            return material;
        }
    }

    private final KwokkuRPG plugin;
    private final NamespacedKey coinKey;

    public CurrencyManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        this.coinKey = new NamespacedKey(plugin, "rpg_coin_type");
    }

    public ItemStack createCoin(CoinType type, int amount) {
        int clampedAmount = Math.max(1, amount);
        ItemStack item = new ItemStack(type.getMaterial(), clampedAmount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toItemComponent(type.getDisplayName()));
            List<Component> lore = List.of(
                    ColorUtil.toItemComponent("&8&m─────────────────────"),
                    ColorUtil.toItemComponent("&7Tiền tệ chính thức trong &6KwokkuRPG&7."),
                    ColorUtil.toItemComponent("&7Kiếm từ bán đồ/thịt thối ở &e/shop &7hoặc &e/quest&7."),
                    ColorUtil.toItemComponent("&8&m─────────────────────")
            );
            meta.lore(lore);
            meta.getPersistentDataContainer().set(coinKey, PersistentDataType.STRING, type.getId());
            CompatUtil.addGlow(meta);
            item.setItemMeta(meta);
        }
        return item;
    }

    public CoinType getCoinType(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        String id = meta.getPersistentDataContainer().get(coinKey, PersistentDataType.STRING);
        if (id == null) {
            return null;
        }
        for (CoinType type : CoinType.values()) {
            if (type.getId().equals(id)) {
                return type;
            }
        }
        return null;
    }

    public boolean isCoin(ItemStack item, CoinType expectedType) {
        return getCoinType(item) == expectedType;
    }

    public int countCoins(Player player, CoinType type) {
        int total = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (isCoin(item, type)) {
                total += item.getAmount();
            }
        }
        return total;
    }

    public boolean hasCoins(Player player, CoinType type, int amount) {
        return countCoins(player, type) >= amount;
    }

    public boolean removeCoins(Player player, CoinType type, int amount) {
        if (amount <= 0) {
            return true;
        }
        if (!hasCoins(player, type, amount)) {
            return false;
        }

        int remaining = amount;
        PlayerInventory inv = player.getInventory();
        for (int slot = 0; slot < inv.getSize(); slot++) {
            ItemStack item = inv.getItem(slot);
            if (!isCoin(item, type)) {
                continue;
            }
            int stackAmount = item.getAmount();
            if (stackAmount <= remaining) {
                remaining -= stackAmount;
                inv.setItem(slot, null);
            } else {
                item.setAmount(stackAmount - remaining);
                remaining = 0;
            }
            if (remaining == 0) {
                break;
            }
        }
        return true;
    }

    public void giveCoins(Player player, CoinType type, int amount) {
        if (amount <= 0) {
            return;
        }
        int remaining = amount;
        while (remaining > 0) {
            int batch = Math.min(64, remaining);
            remaining -= batch;
            ItemStack stack = createCoin(type, batch);
            Map<Integer, ItemStack> overflow = player.getInventory().addItem(stack);
            for (ItemStack drop : overflow.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
        }
    }
}
