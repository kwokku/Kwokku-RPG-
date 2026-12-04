package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.gui.RpgGuiHolder;
import com.kwokku.rpg.gui.RpgGuiManager;
import com.kwokku.rpg.managers.CurrencyManager;
import com.kwokku.rpg.managers.LootManager;
import com.kwokku.rpg.managers.PlayerDataManager;
import com.kwokku.rpg.managers.WeaponManager;
import com.kwokku.rpg.models.ElementalBowType;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.RpgRarity;
import com.kwokku.rpg.utils.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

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
        Inventory top = event.getView().getTopInventory();

        // 1. GUI Ban Do: Cho phep tuong tac 18 o tren (0..17), khoa thanh dieu khien (18..26)
        if (guiType == RpgGuiHolder.GuiType.SHOP_SELL) {
            if (event.getClickedInventory() != null && event.getClickedInventory().equals(top)) {
                int rawSlot = event.getRawSlot();
                if (rawSlot >= 18 && rawSlot < 27) {
                    event.setCancelled(true);
                    handleSellBarClick(player, top, rawSlot);
                }
            }
            return;
        }

        // 2. GUI Cuong Hoa (/nangcap): Chi cho phep bo/lay do o 2 o Input (11 va 13)
        if (guiType == RpgGuiHolder.GuiType.UPGRADE) {
            if (event.getClickedInventory() != null && event.getClickedInventory().equals(top)) {
                int rawSlot = event.getRawSlot();
                if (rawSlot != RpgGuiManager.UPGRADE_GEAR_INPUT_SLOT
                        && rawSlot != RpgGuiManager.UPGRADE_MATERIAL_INPUT_SLOT) {
                    event.setCancelled(true);
                    handleUpgradeBarClick(player, top, rawSlot);
                }
            }
            return;
        }

        // 3. Cac GUI con lai khoa tuyet doi
        event.setCancelled(true);

        if (event.getClickedInventory() == null || !event.getClickedInventory().equals(top)) {
            return;
        }

        int slot = event.getRawSlot();
        switch (guiType) {
            case SKILL -> handleSkillGuiClick(player, slot);
            case SHOP_MAIN -> handleShopMainClick(player, slot);
            case SHOP_GEAR -> handleShopGearClick(player, slot);
            case QUEST -> handleQuestGuiClick(player, slot);
            default -> {
            }
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getInventory().getHolder() instanceof RpgGuiHolder holder)) {
            return;
        }
        RpgGuiHolder.GuiType type = holder.getGuiType();
        if (type == RpgGuiHolder.GuiType.SHOP_SELL) {
            for (int rawSlot : event.getRawSlots()) {
                if (rawSlot >= 18 && rawSlot < 27) {
                    event.setCancelled(true);
                    return;
                }
            }
            return;
        }
        if (type == RpgGuiHolder.GuiType.UPGRADE) {
            for (int rawSlot : event.getRawSlots()) {
                if (rawSlot < 27
                        && rawSlot != RpgGuiManager.UPGRADE_GEAR_INPUT_SLOT
                        && rawSlot != RpgGuiManager.UPGRADE_MATERIAL_INPUT_SLOT) {
                    event.setCancelled(true);
                    return;
                }
            }
            return;
        }
        event.setCancelled(true);
    }

    /**
     * Bat buoc tra lai toan bo vat pham nguoi choi da dat trong /nangcap hoac /shop ban do khi thoat GUI.
     */
    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getInventory().getHolder() instanceof RpgGuiHolder holder)) {
            return;
        }
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }

        Inventory top = event.getInventory();
        if (holder.getGuiType() == RpgGuiHolder.GuiType.SHOP_SELL) {
            returnAllItemsFromSellGrid(player, top);
        } else if (holder.getGuiType() == RpgGuiHolder.GuiType.UPGRADE) {
            returnUpgradeInputs(player, top);
        }
    }

    // ==================== /skill (4 NHANH) ====================

    private void handleSkillGuiClick(Player player, int slot) {
        if (slot == RpgGuiManager.GUI_CLOSE_SLOT) {
            player.closeInventory();
            player.playSound(player.getLocation(), "ui.button.click", 0.8f, 1.0f);
            return;
        }

        PlayerDataManager data = plugin.getPlayerDataManager();
        PlayerProfile profile = data.getProfile(player.getUniqueId());
        int maxStatLv = plugin.getConfig().getInt("leveling.max-stat-level", 25);

        if (slot == RpgGuiManager.SKILL_HEALTH_PLUS_SLOT) {
            if (profile.getHealthStatLevel() >= maxStatLv) {
                notifyMaxStat(player);
                return;
            }
            if (!profile.consumeSkillPoints(1)) {
                notifyNoSkillPoint(player);
                return;
            }
            profile.incrementHealthStatLevel();
            finishSkillUpgrade(player, profile, "&cThể Lực (Máu Tối Đa)", profile.getHealthStatLevel());
        } else if (slot == RpgGuiManager.SKILL_MANA_PLUS_SLOT) {
            if (profile.getManaStatLevel() >= maxStatLv) {
                notifyMaxStat(player);
                return;
            }
            if (!profile.consumeSkillPoints(1)) {
                notifyNoSkillPoint(player);
                return;
            }
            profile.incrementManaStatLevel();
            finishSkillUpgrade(player, profile, "&bNội Lực (Mana & Hồi Mana)", profile.getManaStatLevel());
        } else if (slot == RpgGuiManager.SKILL_CDR_PLUS_SLOT) {
            if (profile.getCdrStatLevel() >= maxStatLv) {
                notifyMaxStat(player);
                return;
            }
            if (!profile.consumeSkillPoints(1)) {
                notifyNoSkillPoint(player);
                return;
            }
            profile.incrementCdrStatLevel();
            finishSkillUpgrade(player, profile, "&eThần Tốc (Giảm Hồi Chiêu)", profile.getCdrStatLevel());
        } else if (slot == RpgGuiManager.SKILL_DAMAGE_LUCK_PLUS_SLOT) {
            if (profile.getDamageLuckStatLevel() >= maxStatLv) {
                notifyMaxStat(player);
                return;
            }
            if (!profile.consumeSkillPoints(1)) {
                notifyNoSkillPoint(player);
                return;
            }
            profile.incrementDamageLuckStatLevel();
            finishSkillUpgrade(player, profile, "&6Sức Mạnh & May Mắn", profile.getDamageLuckStatLevel());
        }
    }

    private void finishSkillUpgrade(Player player, PlayerProfile profile, String branchName, int newLv) {
        PlayerDataManager data = plugin.getPlayerDataManager();
        data.saveProfile(profile);
        data.applyStats(player);
        plugin.getScoreboardManager().updatePlayer(player);

        player.sendMessage(ColorUtil.toComponent(
                plugin.getPrefix() + "&aĐã nâng cấp " + branchName + " &alên cấp &e" + newLv + "&a!"
        ));
        player.playSound(player.getLocation(), "entity.experience_orb.pickup", 1.0f, 1.2f);
        plugin.getGuiManager().openSkillGui(player);
    }

    private void notifyMaxStat(Player player) {
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&eNhánh kỹ năng này đã đạt cấp tối đa!"));
        player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
    }

    private void notifyNoSkillPoint(Player player) {
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&cBạn không đủ Điểm Kỹ Năng!"));
        player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
    }

    // ==================== /nangcap (DAT DO, BUA & TI LE VO) ====================

    private void handleUpgradeBarClick(Player player, Inventory top, int slot) {
        if (slot == RpgGuiManager.GUI_CLOSE_SLOT) {
            player.closeInventory();
            player.playSound(player.getLocation(), "ui.button.click", 0.8f, 1.0f);
            return;
        }
        if (slot != RpgGuiManager.UPGRADE_CONFIRM_SLOT) {
            return;
        }

        WeaponManager weapons = plugin.getWeaponManager();
        LootManager loot = plugin.getLootManager();
        ItemStack gear = top.getItem(RpgGuiManager.UPGRADE_GEAR_INPUT_SLOT);
        ItemStack mat = top.getItem(RpgGuiManager.UPGRADE_MATERIAL_INPUT_SLOT);

        if (!weapons.isEnhanceableGear(gear)) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cVui lòng đặt &6Kiếm &choặc &bGiáp RPG &cvào ô bên trái trước khi bấm cường hóa!"
            ));
            player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
            return;
        }

        int currentLevel = weapons.getEnhanceLevel(gear);
        int maxLevel = weapons.getMaxEnhanceLevel();
        if (currentLevel >= maxLevel) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&eTrang bị này đã đạt cấp cường hóa tối đa &6[+" + maxLevel + "]&e!"
            ));
            player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
            return;
        }

        // Kiem tra nguyen lieu/bua dat o o giua (slot 13)
        boolean hasStoneInSlot = loot.isEnhanceStone(mat);
        boolean hasProtectCharmInSlot = loot.isProtectionCharm(mat);

        PlayerDataManager data = plugin.getPlayerDataManager();
        PlayerProfile profile = data.getProfile(player.getUniqueId());

        if (!hasStoneInSlot && profile.getSkillPoints() < 1) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cBạn cần đặt &d1 Đá Cường Hóa &cvào ô giữa hoặc có &b1 Điểm Kỹ Năng&c!"
            ));
            player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
            return;
        }

        // Tru chi phi cuong hoa
        String costLabel;
        if (hasStoneInSlot) {
            consumeOneFromSlot(top, RpgGuiManager.UPGRADE_MATERIAL_INPUT_SLOT);
            costLabel = "&d1 Đá Cường Hóa";
        } else {
            profile.consumeSkillPoints(1);
            data.saveProfile(profile);
            plugin.getScoreboardManager().updatePlayer(player);
            costLabel = "&b1 Điểm Kỹ Năng";
        }

        plugin.getQuestManager().recordEnhanceAttempt(player);

        // Tinh ti le vo nat (+0->+1: 1%, +1->+2: 5%, +2->+3: 10%...)
        double breakChance = weapons.getBreakChancePercent(currentLevel);
        double roll = ThreadLocalRandom.current().nextDouble(0.0, 100.0);

        if (roll < breakChance) {
            // That bai roi vao nguong vo nat!
            if (hasProtectCharmInSlot) {
                consumeOneFromSlot(top, RpgGuiManager.UPGRADE_MATERIAL_INPUT_SLOT);
                player.sendMessage(ColorUtil.toComponent(
                        plugin.getPrefix() + "&e&lCƯỜNG HÓA THẤT BẠI! &aNhờ có &eBùa Bảo Hộ&a, trang bị của bạn đã được giữ nguyên an toàn!"
                ));
                player.playSound(player.getLocation(), "item.shield.break", 1.0f, 1.0f);
            } else {
                // Vo nat va xoa mat trang bi!
                top.setItem(RpgGuiManager.UPGRADE_GEAR_INPUT_SLOT, null);
                player.getWorld().spawnParticle(Particle.SMOKE, player.getLocation().add(0, 1.2, 0), 25, 0.4, 0.4, 0.4, 0.05);
                player.playSound(player.getLocation(), "entity.item.break", 1.2f, 0.7f);

                Component serverBreakMsg = ColorUtil.toComponent(
                        plugin.getPrefix() + "&4&l💥 BI KỊCH LÒ RÈN! &c" + player.getName()
                                + " &fđã làm &4&lVỠ NÁT &ftrang bị khi cường hóa lên &e[+" + (currentLevel + 1) + "]&f!"
                );
                Bukkit.getServer().sendMessage(serverBreakMsg);
            }
            return;
        }

        // Cuong hoa thanh cong!
        if (weapons.enhanceGear(gear)) {
            top.setItem(RpgGuiManager.UPGRADE_GEAR_INPUT_SLOT, gear);
            int newLevel = weapons.getEnhanceLevel(gear);
            RpgRarity newRarity = weapons.getRarity(gear);

            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&a&lCƯỜNG HÓA THÀNH CÔNG! &fTrang bị lên &e[+" + newLevel
                            + "] &7(Phẩm chất: " + newRarity.getDisplayName() + " &7| Tiêu hao: " + costLabel + "&7)"
            ));
            player.playSound(player.getLocation(), "block.anvil.use", 1.0f, 1.15f);

            // Thong bao toan server khi cuong hoa thanh cong len +5 tro len
            if (newLevel >= 5) {
                Component serverSuccessMsg = ColorUtil.toComponent(
                        plugin.getPrefix() + "&6&l★ KỲ TÍCH LÒ RÈN! &e" + player.getName()
                                + " &fđã cường hóa thành công trang bị lên &6&l[+" + newLevel + "] &7(" + newRarity.getDisplayName() + "&7)!"
                );
                Bukkit.getServer().sendMessage(serverSuccessMsg);
            }
        }
    }

    private void consumeOneFromSlot(Inventory inv, int slot) {
        ItemStack item = inv.getItem(slot);
        if (item == null || item.getType().isAir()) {
            return;
        }
        if (item.getAmount() <= 1) {
            inv.setItem(slot, null);
        } else {
            item.setAmount(item.getAmount() - 1);
        }
    }

    private void returnUpgradeInputs(Player player, Inventory top) {
        int[] slots = {RpgGuiManager.UPGRADE_GEAR_INPUT_SLOT, RpgGuiManager.UPGRADE_MATERIAL_INPUT_SLOT};
        for (int slot : slots) {
            ItemStack item = top.getItem(slot);
            if (item != null && !item.getType().isAir()) {
                top.setItem(slot, null);
                giveOrDrop(player, item);
            }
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
                            plugin.getPrefix() + "&aĐã đổi &610 Hạt Đồng &a➔ &f5 Hạt Bạc&a!"
                    ));
                    player.playSound(player.getLocation(), "entity.experience_orb.pickup", 1.0f, 1.2f);
                    gui.openShopMainGui(player);
                } else {
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&cBạn không đủ &610 Hạt Đồng&c!"));
                    player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
                }
            }
            case RpgGuiManager.SHOP_EXCHANGE_SILVER_TO_GOLD -> {
                if (cm.removeCoins(player, CurrencyManager.CoinType.SILVER, 5)) {
                    cm.giveCoins(player, CurrencyManager.CoinType.GOLD, 1);
                    player.sendMessage(ColorUtil.toComponent(
                            plugin.getPrefix() + "&aĐã đổi &f5 Hạt Bạc &a➔ &e&l1 Vàng&a!"
                    ));
                    player.playSound(player.getLocation(), "entity.experience_orb.pickup", 1.0f, 1.3f);
                    gui.openShopMainGui(player);
                } else {
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&cBạn không đủ &f5 Hạt Bạc&c!"));
                    player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
                }
            }
            case RpgGuiManager.SHOP_EXCHANGE_GOLD_TO_SILVER -> {
                if (cm.removeCoins(player, CurrencyManager.CoinType.GOLD, 1)) {
                    cm.giveCoins(player, CurrencyManager.CoinType.SILVER, 5);
                    player.sendMessage(ColorUtil.toComponent(
                            plugin.getPrefix() + "&aĐã thối &e&l1 Vàng &a➔ &f5 Hạt Bạc&a!"
                    ));
                    player.playSound(player.getLocation(), "entity.experience_orb.pickup", 1.0f, 1.1f);
                    gui.openShopMainGui(player);
                } else {
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&cBạn không có &e&lVàng&c!"));
                    player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
                }
            }
            case RpgGuiManager.SHOP_EXCHANGE_SILVER_TO_COPPER -> {
                if (cm.removeCoins(player, CurrencyManager.CoinType.SILVER, 5)) {
                    cm.giveCoins(player, CurrencyManager.CoinType.COPPER, 10);
                    player.sendMessage(ColorUtil.toComponent(
                            plugin.getPrefix() + "&aĐã thối &f5 Hạt Bạc &a➔ &610 Hạt Đồng&a!"
                    ));
                    player.playSound(player.getLocation(), "entity.experience_orb.pickup", 1.0f, 1.1f);
                    gui.openShopMainGui(player);
                } else {
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&cBạn không đủ &f5 Hạt Bạc&c!"));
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
        if (slot == RpgGuiManager.SELL_ROTTEN_FLESH_SLOT) {
            LootManager loot = plugin.getLootManager();
            int totalFlesh = loot.countAllRottenFlesh(player);
            int batches = totalFlesh / 20;
            if (batches <= 0) {
                player.sendMessage(ColorUtil.toComponent(
                        plugin.getPrefix() + "&cBạn cần ít nhất &220 Thịt Thối &ctrong túi để đổi lấy &61 Hạt Đồng&c!"
                ));
                player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
                return;
            }
            int toConsume = batches * 20;
            loot.removeRottenFlesh(player, toConsume);
            plugin.getCurrencyManager().giveCoins(player, CurrencyManager.CoinType.COPPER, batches);
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&aĐã bán &2" + toConsume + " Thịt Thối &avà nhận &6+" + batches + " Hạt Đồng&a!"
            ));
            player.playSound(player.getLocation(), "entity.experience_orb.pickup", 1.0f, 1.25f);
            plugin.getGuiManager().openShopSellGui(player);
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
                rewardMsg.append("&6").append(totalCopper).append(" Hạt Đồng ");
            }
            if (totalSilver > 0) {
                rewardMsg.append("&f").append(totalSilver).append(" Hạt Bạc ");
            }
            if (totalGold > 0) {
                rewardMsg.append("&e&l").append(totalGold).append(" Vàng ");
            }

            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&aĐã bán &e" + soldCount + " trang bị RPG &avà nhận: " + rewardMsg.toString().trim()
            ));
            player.playSound(player.getLocation(), "entity.player.levelup", 1.0f, 1.3f);
        } else {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&eKhông có trang bị RPG hợp lệ nào để bán!"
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

    // ==================== /shop GEAR (54 O) ====================

    private void handleShopGearClick(Player player, int slot) {
        if (slot == RpgGuiManager.GEAR_BACK_54_SLOT) {
            plugin.getGuiManager().openShopMainGui(player);
            return;
        }
        if (slot == RpgGuiManager.GEAR_CLOSE_54_SLOT) {
            player.closeInventory();
            return;
        }

        LootManager loot = plugin.getLootManager();
        switch (slot) {
            case RpgGuiManager.GEAR_POTION_HP_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.COPPER, 2,
                    loot.createHealPotion(1), "&cBình Máu Hồi Phục Tức Thì"
            );
            case RpgGuiManager.GEAR_POTION_MANA_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.COPPER, 2,
                    loot.createManaPotion(1), "&bBình Hồi Mana Tức Thì"
            );
            case RpgGuiManager.GEAR_CHARM_ATK_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.SILVER, 3,
                    loot.createAttackCharm(1), "&6Bùa Cường Hóa Tấn Công"
            );
            case RpgGuiManager.GEAR_STONE_ENHANCE_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.SILVER, 5,
                    loot.createEnhanceStone(1), "&dĐá Cường Hóa Vũ Khí"
            );
            case RpgGuiManager.GEAR_CHARM_PROTECT_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.GOLD, 1,
                    loot.createProtectionCharm(1), "&eBùa Bảo Hộ Cường Hóa"
            );
            case RpgGuiManager.GEAR_GUARDIAN_HELMET_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.GOLD, 2,
                    loot.createGuardianHelmet(), "&bMũ Giáp Hộ Mệnh"
            );
            case RpgGuiManager.GEAR_GUARDIAN_CHEST_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.GOLD, 5,
                    loot.createGuardianChestplate(), "&bGiáp Ngực Hộ Mệnh"
            );
            case RpgGuiManager.GEAR_GUARDIAN_LEGS_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.GOLD, 4,
                    loot.createGuardianLeggings(), "&bQuần Giáp Hộ Mệnh"
            );
            case RpgGuiManager.GEAR_SWIFT_BOOTS_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.GOLD, 3,
                    loot.createSwiftBoots(), "&aGiày Tốc Hành Hư Không"
            );
            case RpgGuiManager.GEAR_THUNDER_SWORD_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.GOLD, 5,
                    loot.createThunderSword(), "&e&l⚡ Kiếm Lôi Điện"
            );
            case RpgGuiManager.GEAR_BOSS_SWORD_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.GOLD, 8,
                    loot.createBossSlayerSword(), "&6&l⚔ Kiếm Săn Boss"
            );
            case RpgGuiManager.GEAR_MANA_RING_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.GOLD, 3,
                    loot.createManaRegenRing(), "&3Nhẫn Hồi Mana Cổ Đại"
            );
            case RpgGuiManager.GEAR_FORTUNE_TALISMAN_SLOT -> processPurchase(
                    player, CurrencyManager.CoinType.SILVER, 8,
                    loot.createFortuneTalisman(), "&aBùa May Mắn Thợ Săn"
            );
            case RpgGuiManager.GEAR_BOW_SPORE_SLOT -> purchaseElementalBow(player, ElementalBowType.SPORE);
            case RpgGuiManager.GEAR_BOW_FIRE_SLOT -> purchaseElementalBow(player, ElementalBowType.FIRE);
            case RpgGuiManager.GEAR_BOW_ICE_SLOT -> purchaseElementalBow(player, ElementalBowType.ICE);
            case RpgGuiManager.GEAR_BOW_NATURE_SLOT -> purchaseElementalBow(player, ElementalBowType.NATURE);
            case RpgGuiManager.GEAR_BOW_EARTH_SLOT -> purchaseElementalBow(player, ElementalBowType.EARTH);
            case RpgGuiManager.GEAR_BOW_WIND_SLOT -> purchaseElementalBow(player, ElementalBowType.WIND);
            default -> {
            }
        }
    }

    private void purchaseElementalBow(Player player, ElementalBowType type) {
        processPurchase(
                player,
                type.getShopCoinType(),
                type.getShopPrice(),
                plugin.getWeaponManager().createElementalBow(type),
                type.getDisplayName()
        );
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

    // ==================== /quest ====================

    private void handleQuestGuiClick(Player player, int slot) {
        if (slot == RpgGuiManager.GUI_CLOSE_SLOT) {
            player.closeInventory();
            player.playSound(player.getLocation(), "ui.button.click", 0.8f, 1.0f);
            return;
        }

        int questIdx = switch (slot) {
            case RpgGuiManager.QUEST_DAILY_1_SLOT -> 1;
            case RpgGuiManager.QUEST_DAILY_2_SLOT -> 2;
            case RpgGuiManager.QUEST_DAILY_3_SLOT -> 3;
            case RpgGuiManager.QUEST_WEEKLY_1_SLOT -> 4;
            case RpgGuiManager.QUEST_WEEKLY_2_SLOT -> 5;
            default -> -1;
        };

        if (questIdx > 0) {
            plugin.getQuestManager().claimQuestReward(player, questIdx);
            plugin.getGuiManager().openQuestGui(player);
        }
    }

    private void giveOrDrop(Player player, ItemStack item) {
        Map<Integer, ItemStack> overflow = player.getInventory().addItem(item);
        for (ItemStack drop : overflow.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }
    }
}
