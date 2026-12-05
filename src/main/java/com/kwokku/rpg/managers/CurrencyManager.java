package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public final class CurrencyManager {

    public static final String COPPER = "COPPER";
    public static final String SILVER = "SILVER";
    public static final String GOLD = "GOLD";

    private final KwokkuRPG plugin;

    public CurrencyManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public ItemStack createCurrency(String type, int amount, boolean english) {
        Material mat;
        String name;
        List<String> lore;
        switch (type.toUpperCase()) {
            case GOLD -> {
                mat = Material.GOLD_NUGGET;
                name = english ? "&6&l✦ Gold Coin" : "&6&l✦ Hạt Vàng";
                lore = english
                        ? List.of("&7RPG Premium Currency", "&e1 Gold = 5 Silver = 25 Copper")
                        : List.of("&7Tiền tệ cao cấp KwokkuRPG", "&e1 Hạt Vàng = 5 Hạt Bạc = 25 Hạt Đồng");
            }
            case SILVER -> {
                mat = Material.IRON_NUGGET;
                name = english ? "&f&l✦ Silver Coin" : "&f&l✦ Hạt Bạc";
                lore = english
                        ? List.of("&7RPG Standard Currency", "&e5 Silver = 1 Gold | 1 Silver = 5 Copper")
                        : List.of("&7Tiền tệ tiêu chuẩn KwokkuRPG", "&e5 Hạt Bạc = 1 Hạt Vàng | 1 Hạt Bạc = 5 Hạt Đồng");
            }
            default -> {
                mat = Material.RAW_COPPER;
                name = english ? "&c&l✦ Copper Coin" : "&c&l✦ Hạt Đồng";
                lore = english
                        ? List.of("&7RPG Basic Currency", "&e5 Copper = 1 Silver")
                        : List.of("&7Tiền tệ cơ bản KwokkuRPG", "&e5 Hạt Đồng = 1 Hạt Bạc");
            }
        }
        ItemStack stack = new ItemStack(mat, Math.max(1, amount));
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(name));
            meta.lore(ColorUtil.toLore(lore));
            meta.getPersistentDataContainer().set(plugin.getKeys().currencyType, PersistentDataType.STRING, type.toUpperCase());
            stack.setItemMeta(meta);
        }
        return stack;
    }

    public String getCurrencyType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        return item.getItemMeta().getPersistentDataContainer().get(plugin.getKeys().currencyType, PersistentDataType.STRING);
    }

    public int countCurrency(Player player, String type) {
        int total = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (type.equalsIgnoreCase(getCurrencyType(item))) {
                total += item.getAmount();
            }
        }
        return total;
    }

    public boolean takeCurrency(Player player, String type, int amount) {
        if (amount <= 0) {
            return true;
        }
        if (countCurrency(player, type) < amount) {
            return false;
        }
        int remaining = amount;
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length && remaining > 0; i++) {
            ItemStack item = contents[i];
            if (!type.equalsIgnoreCase(getCurrencyType(item))) {
                continue;
            }
            int take = Math.min(remaining, item.getAmount());
            if (take >= item.getAmount()) {
                contents[i] = null;
            } else {
                item.setAmount(item.getAmount() - take);
            }
            remaining -= take;
        }
        player.getInventory().setContents(contents);
        return true;
    }

    public void giveCurrency(Player player, String type, int amount, boolean english) {
        if (amount <= 0) {
            return;
        }
        int remaining = amount;
        while (remaining > 0) {
            int batch = Math.min(64, remaining);
            ItemStack coin = createCurrency(type, batch, english);
            var leftovers = player.getInventory().addItem(coin);
            for (ItemStack drop : leftovers.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
            remaining -= batch;
        }
    }
}
