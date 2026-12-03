package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.gui.RpgGuiHolder;
import com.kwokku.rpg.gui.RpgGuiManager;
import com.kwokku.rpg.managers.CurrencyManager;
import com.kwokku.rpg.managers.LootManager;
import com.kwokku.rpg.managers.PlayerDataManager;
import com.kwokku.rpg.managers.WeaponManager;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.RpgRarity;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public final class GuiListener implements Listener {

    private final KwokkuRPG plugin;

    public GuiListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof RpgGuiHolder holder)) {
            return;
        }

        if (!(event.getWhoClicked() instanceof Player player)) {
            event.setCancelled(true);
            return;
        }

        RpgGuiHolder.GuiType guiType = holder.getGuiType();

        // Rieng GUI Ban Trang Bi RPG cho phep tuong tac voi 18 o tren (0..17) va tui do nguoi choi
        if (guiType == RpgGuiHolder.GuiType.SHOP_SELL) {
            Inventory top = event.getView().getTopInventory();
            if (event.getClickedInventory() != null && event.getClickedInventory().equals(top)) {
                int rawSlot = event.getRawSlot();
                if (rawSlot >= 18 && rawSlot < 27) {
                    event.setCancelled(true);
                    handleSellBarClick(player, top, rawSlot);
                }
            }
            return;
        }

        // Cac GUI con lai khoa tuyet doi
        event.setCancelled(true);

        if (event.getClickedInventory() == null
                || !event.getClickedInventory().equals(event.getView().getTopInventory())) {
            return;
        }

        int slot = event.getRawSlot();
        switch (guiType) {
            case SKILL -> handleSkillGuiClick(player, slot);
            case UPGRADE -> handleUpgradeGuiClick(player, slot);
            case SHOP_MAIN -> handleShopMainClick(player, slot);
            case SHOP_GEAR -> handleShopGearClick(player, slot);
            default -> {
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getInventory().getHolder() instanceof RpgGuiHolder holder)) {
            return;
        }
        if (holder.getGuiType() != RpgGuiHolder.GuiType.SHOP_SELL) {
            event.setCancelled(true);
            return;
        }
        for (int rawSlot : event.getRawSlots()) {
            if (rawSlot >= 18 && rawSlot < 27) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof RpgGuiHolder holder)) {
            return;
        }
        if (holder.getGuiType() == RpgGuiHolder.GuiType.SHOP_SELL && event.getPlayer() instanceof Player player) {
            returnAllItemsFromSellGrid(player, event.getInventory());
        }
    }

    // ==================== /skill ====================

    private void handleSkillGuiClick(Player player, int slot) {
        if (slot == RpgGuiManager.GUI_CLOSE_SLOT) {
            player.closeInventory();
            player.playSound(player.getLocation(), "ui.button.click", 0.8f, 1.0f);
            return;
        }

        PlayerDataManager data = plugin.getPlayerDataManager();
        PlayerProfile profile = data.getProfile(player.getUniqueId());

        if (slot == RpgGuiManager.SKILL_HEALTH_PLUS_SLOT) {
            int maxLv = plugin.getConfig().getInt("leveling.max-health-stat-level", 20);
            if (profile.getHealthStatLevel() >= maxLv) {
                player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&eChỉ số Máu tối đa đã đạt cấp tối đa!"));
                player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
                return;
            }
            if (!profile.consumeSkillPoints(1)) {
                player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&cBạn không đủ Điểm Kỹ Năng!"));
                player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
                return;
            }

            profile.incrementHealthStatLevel();
            data.saveProfile(profile);
            data.applyStats(player);
            plugin.getScoreboardManager().updatePlayer(player);

            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&aĐã nâng cấp &cMáu Tối Đa &alên cấp &e" + profile.getHealthStatLevel()
                            + " &a(Tổng cộng thêm: &c+" + (int) data.getBonusHealth(profile) + " HP&a)!"
            ));
            player.playSound(player.getLocation(), "entity.experience_orb.pickup", 1.0f, 1.2f);
            plugin.getGuiManager().openSkillGui(player);
            return;
        }

        if (slot == RpgGuiManager.SKILL_DAMAGE_PLUS_SLOT) {
            int maxLv = plugin.getConfig().getInt("leveling.max-damage-stat-level", 20);
            if (profile.getDamageStatLevel() >= maxLv) {
                player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&eChỉ số Sát thương đã đạt cấp tối đa!"));
                player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
                return;
            }
            if (!profile.consumeSkillPoints(1)) {
                player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&cBạn không đủ Điểm Kỹ Năng!"));
                player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
                return;
            }

            profile.incrementDamageStatLevel();
            data.saveProfile(profile);
            plugin.getScoreboardManager().updatePlayer(player);

            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&aĐã nâng cấp &6Sát Thương &alên cấp &e" + profile.getDamageStatLevel()
                            + " &a(Tổng cộng thêm: &6+" + (int) data.getBonusDamagePercent(profile) + "%&a)!"
            ));
            player.playSound(player.getLocation(), "entity.experience_orb.pickup", 1.0f, 1.2f);
            plugin.getGuiManager().openSkillGui(player);
        }
    }

    // ==================== /nangcap ====================

    private void handleUpgradeGuiClick(Player player, int slot) {
        if (slot == RpgGuiManager.GUI_CLOSE_SLOT) {
            player.closeInventory();
            player.playSound(player.getLocation(), "ui.button.click", 0.8f, 1.0f);
            return;
        }
        if (slot != RpgGuiManager.UPGRADE_PLUS_SLOT) {
            return;
        }

        WeaponManager weapons = plugin.getWeaponManager();
        ItemStack heldGear = player.getInventory().getItemInMainHand();

        if (!weapons.isRpgGear(heldGear)) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cKhông tìm thấy trang bị RPG trên tay chính của bạn!"
            ));
            player.closeInventory();
            return;
        }

        int currentLevel = weapons.getEnhanceLevel(heldGear);
        int maxLevel = weapons.getMaxEnhanceLevel();
        if (currentLevel >= maxLevel) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&eTrang bị này đã đạt cấp cường hóa tối đa &6[+" + maxLevel + "]&e!"
            ));
            player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
            return;
        }

        LootManager loot = plugin.getLootManager();
        PlayerDataManager data = plugin.getPlayerDataManager();
        PlayerProfile profile = data.getProfile(player.getUniqueId());

        // Uu tien dung Da Cuong Hoa Vu Khi truoc, sau do moi dung Diem Ky Nang
        boolean usedStone = loot.consumeOneEnhanceStone(player);
        boolean usedSkillPoint = false;
        if (!usedStone) {
            usedSkillPoint = profile.consumeSkillPoints(1);
        }

        if (!usedStone && !usedSkillPoint) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cBạn cần &d1 Đá Cường Hóa &choặc &b1 Điểm Kỹ Năng &cđể nâng cấp!"
            ));
            player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
            return;
        }

        if (weapons.enhanceGear(heldGear)) {
            player.getInventory().setItemInMainHand(heldGear);
            data.saveProfile(profile);
            data.applyStats(player);
            plugin.getScoreboardManager().updatePlayer(player);

            int newLevel = weapons.getEnhanceLevel(heldGear);
            String costText = usedStone ? "&d1 Đá Cường Hóa" : "&b1 Điểm Kỹ Năng";
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&a&lCƯỜNG HÓA THÀNH CÔNG! &fTrang bị đạt &e[+" + newLevel
                            + "] &7(Tiêu hao: " + costText + "&7)"
            ));
            player.playSound(player.getLocation(), "block.anvil.use", 1.0f, 1.1f);
            plugin.getGuiManager().openUpgradeGui(player);
        } else {
            if (usedStone) {
                giveOrDrop(player, loot.createEnhanceStone(1));
            } else {
                profile.addSkillPoints(1);
            }
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&cKhông thể cường hóa trang bị lúc này!"));
        }
    }

    // ==================== /shop MAIN ====================

    private void handleShopMainClick(Player player, int slot) {
        if (slot == 25) {
            player.closeInventory();
            player.playSound(player.getLocation(), "ui.button.click", 0.8f, 1.0f);
            return;
        }

        CurrencyManager cm = plugin.getCurrencyManager();
        RpgGuiManager gui = plugin.getGuiManager();

        switch (slot) {
            case RpgGuiManager.SHOP_EXCHANGE_COPPER_TO_SILVER -> {
                if (cm.removeCoins(player, CurrencyManager.CoinType.COPPER, 10)) {
                    cm.giveCoins(player, CurrencyManager.CoinType.SILVER, 5);
                    player.sendMessage(ColorUtil.toComponent(
                            plugin.getPrefix() + "&aĐã đổi &610 Xu Đồng &a➔ &f5 Xu Bạc&a!"
                    ));
                    player.playSound(player.getLocation(), "entity.experience_orb.pickup", 1.0f, 1.2f);
                    gui.openShopMainGui(player);
                } else {
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&cBạn không đủ &610 Xu Đồng&c!"));
                    player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
                }
            }
            case RpgGuiManager.SHOP_EXCHANGE_SILVER_TO_GOLD -> {
                if (cm.removeCoins(player, CurrencyManager.CoinType.SILVER, 5)) {
                    cm.giveCoins(player, CurrencyManager.CoinType.GOLD, 1);
                    player.sendMessage(ColorUtil.toComponent(
                            plugin.getPrefix() + "&aĐã đổi &f5 Xu Bạc &a➔ &e&l1 Xu Vàng&a!"
                    ));
                    player.playSound(player.getLocation(), "entity.experience_orb.pickup", 1.0f, 1.3f);
                    gui.openShopMainGui(player);
                } else {
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&cBạn không đủ &f5 Xu Bạc&c!"));
                    player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
                }
            }
            case RpgGuiManager.SHOP_EXCHANGE_GOLD_TO_SILVER -> {
                if (cm.removeCoins(player, CurrencyManager.CoinType.GOLD, 1)) {
                    cm.giveCoins(player, CurrencyManager.CoinType.SILVER, 5);
                    player.sendMessage(ColorUtil.toComponent(
                            plugin.getPrefix() + "&aĐã thối &e&l1 Xu Vàng &a➔ &f5 Xu Bạc&a!"
                    ));
                    player.playSound(player.getLocation(), "entity.experience_orb.pickup", 1.0f, 1.1f);
                    gui.openShopMainGui(player);
                } else {
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&cBạn không có &e&lXu Vàng&c!"));
                    player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
                }
            }
            case RpgGuiManager.SHOP_EXCHANGE_SILVER_TO_COPPER -> {
                if (cm.removeCoins(player, CurrencyManager.CoinType.SILVER, 5)) {
                    cm.giveCoins(player, CurrencyManager.CoinType.COPPER, 10);
                    player.sendMessage(ColorUtil.toComponent(
                            plugin.getPrefix() + "&aĐã thối &f5 Xu Bạc &a➔ &610 Xu Đồng&a!"
                    ));
                    player.playSound(player.getLocation(), "entity.experience_orb.pickup", 1.0f, 1.1f);
                    gui.openShopMainGui(player);
                } else {
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&cBạn không đủ &f5 Xu Bạc&c!"));
                    player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
                }
            }
            case RpgGuiManager.SHOP_OPEN_SELL_SLOT -> {
                player.playSound(player.getLocation(), "ui.button.click", 0.8f, 1.1f);
                gui.openShopSellGui(player);
            }
            case RpgGuiManager.SHOP_OPEN_GEAR_SLOT -> {
                player.playSound(player.getLocation(), "ui.button.click", 0.8f, 1.1f);
                gui.openShopGearGui(player);
            }
            default -> {
            }
        }
    }

    // ==================== /shop SELL ====================

    private void handleSellBarClick(Player player, Inventory top, int slot) {
        if (slot == RpgGuiManager.SELL_BACK_SLOT) {
            returnAllItemsFromSellGrid(player, top);
            plugin.getGuiManager().openShopMainGui(player);
            return;
        }
        if (slot == RpgGuiManager.SELL_CLOSE_SLOT) {
            player.closeInventory();
            return;
        }
        if (slot != RpgGuiManager.SELL_CONFIRM_SLOT) {
            return;
        }

        WeaponManager wm = plugin.getWeaponManager();
        CurrencyManager cm = plugin.getCurrencyManager();

        int totalCopper = 0;
        int totalSilver = 0;
        int totalGold = 0;
        int soldCount = 0;
        int returnedCount = 0;

        for (int i = 0; i < 18; i++) {
            ItemStack item = top.getItem(i);
            if (item == null || item.getType().isAir()) {
                continue;
            }

            if (wm.isRpgGear(item)) {
                RpgRarity rarity = wm.getRarity(item);
                if (rarity.isSellable()) {
                    int qty = item.getAmount();
                    int value = rarity.getSellPrice() * qty;
                    switch (rarity.getSellCoinType()) {
                        case COPPER -> totalCopper += value;
                        case SILVER -> totalSilver += value;
                        case GOLD -> totalGold += value;
                    }
                    soldCount += qty;
                    top.setItem(i, null);
                    continue;
                }
            }

            // Do thuong hoac do Tan Binh khong ban duoc -> tra lai tui do nguoi choi
            top.setItem(i, null);
            giveOrDrop(player, item);
            returnedCount++;
        }

        if (soldCount > 0) {
            if (totalCopper > 0) {
                cm.giveCoins(player, CurrencyManager.CoinType.COPPER, totalCopper);
            }
            if (totalSilver > 0) {
                cm.giveCoins(player, CurrencyManager.CoinType.SILVER, totalSilver);
            }
            if (totalGold > 0) {
                cm.giveCoins(player, CurrencyManager.CoinType.GOLD, totalGold);
            }

            StringBuilder rewardMsg = new StringBuilder();
            if (totalCopper > 0) {
                rewardMsg.append("&6").append(totalCopper).append(" Xu Đồng ");
            }
            if (totalSilver > 0) {
                rewardMsg.append("&f").append(totalSilver).append(" Xu Bạc ");
            }
            if (totalGold > 0) {
                rewardMsg.append("&e&l").append(totalGold).append(" Xu Vàng ");
            }

            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&aĐã bán &e" + soldCount + " trang bị RPG &avà nhận: " + rewardMsg.toString().trim()
            ));
            player.playSound(player.getLocation(), "entity.player.levelup", 1.0f, 1.3f);
        } else {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&eKhông có trang bị Boss/Quái hợp lệ nào để bán!"
            ));
            player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
        }

        if (returnedCount > 0) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&7Đã hoàn trả &f" + returnedCount + " vật phẩm không thuộc diện thu mua &7về túi đồ của bạn."
            ));
        }
    }

    private void returnAllItemsFromSellGrid(Player player, Inventory top) {
        for (int i = 0; i < 18; i++) {
            ItemStack item = top.getItem(i);
            if (item != null && !item.getType().isAir()) {
                top.setItem(i, null);
                giveOrDrop(player, item);
            }
        }
    }

    // ==================== /shop GEAR ====================

    private void handleShopGearClick(Player player, int slot) {
        if (slot == RpgGuiManager.GEAR_BACK_SLOT) {
            plugin.getGuiManager().openShopMainGui(player);
            return;
        }
        if (slot == 26) {
            player.closeInventory();
            return;
        }

        LootManager loot = plugin.getLootManager();
        switch (slot) {
            case RpgGuiManager.GEAR_BUY_POTION_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.COPPER, 2,
                    loot.createHealPotion(1), "&cBình Máu Hồi Phục Tức Thì"
            );
            case RpgGuiManager.GEAR_BUY_CHARM_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.SILVER, 3,
                    loot.createAttackCharm(1), "&6Bùa Cường Hóa Tấn Công"
            );
            case RpgGuiManager.GEAR_BUY_STONE_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.SILVER, 5,
                    loot.createEnhanceStone(1), "&bĐá Cường Hóa Vũ Khí"
            );
            case RpgGuiManager.GEAR_BUY_VOID_HELMET_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.GOLD, 2,
                    loot.createVoidWarriorHelmet(), "&5Mũ Chiến Binh Hư Không"
            );
            case RpgGuiManager.GEAR_BUY_VOID_CHEST_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.GOLD, 5,
                    loot.createVoidWarriorChestplate(), "&5Giáp Ngực Chiến Binh Hư Không"
            );
            case RpgGuiManager.GEAR_BUY_VOID_LEGS_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.GOLD, 4,
                    loot.createVoidWarriorLeggings(), "&5Quần Giáp Chiến Binh Hư Không"
            );
            case RpgGuiManager.GEAR_BUY_VOID_BOOTS_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.GOLD, 2,
                    loot.createVoidWarriorBoots(), "&5Giày Chiến Binh Hư Không"
            );
            case RpgGuiManager.GEAR_BUY_BOSS_SWORD_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.GOLD, 8,
                    loot.createBossSlayerSword(), "&6&l⚔ Kiếm Săn Boss"
            );
            default -> {
            }
        }
    }

    private void processPurchase(
            Player player,
            CurrencyManager.CoinType coinType,
            int price,
            ItemStack itemToGive,
            String itemDisplayName
    ) {
        CurrencyManager cm = plugin.getCurrencyManager();
        if (!cm.removeCoins(player, coinType, price)) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cBạn không đủ &f" + price + " " + coinType.getDisplayName() + "&c!"
            ));
            player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
            return;
        }

        giveOrDrop(player, itemToGive);
        player.sendMessage(ColorUtil.toComponent(
                plugin.getPrefix() + "&aMua thành công " + itemDisplayName + " &avới giá &f" + price + " " + coinType.getDisplayName() + "&a!"
        ));
        player.playSound(player.getLocation(), "entity.experience_orb.pickup", 1.0f, 1.25f);
        plugin.getGuiManager().openShopGearGui(player);
    }

    private void giveOrDrop(Player player, ItemStack item) {
        Map<Integer, ItemStack> overflow = player.getInventory().addItem(item);
        for (ItemStack drop : overflow.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }
    }
}
