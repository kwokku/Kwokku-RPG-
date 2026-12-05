package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.gui.RpgGuiHolder;
import com.kwokku.rpg.managers.CurrencyManager;
import com.kwokku.rpg.models.ItemRarity;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.ShopCategory;
import com.kwokku.rpg.models.ShopOffer;
import com.kwokku.rpg.models.GuildQuestType;
import com.kwokku.rpg.models.SpellBookType;
import com.kwokku.rpg.models.StaffType;
import com.kwokku.rpg.models.SwordSkillBookType;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public final class GuiListener implements Listener {

    private final KwokkuRPG plugin;

    public GuiListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        Inventory top = event.getView().getTopInventory();
        if (!(top.getHolder() instanceof RpgGuiHolder holder)) {
            return;
        }

        int raw = event.getRawSlot();
        boolean clickedTop = raw >= 0 && raw < top.getSize();

        switch (holder.getGuiType()) {
            case SKILL -> {
                event.setCancelled(true);
                if (clickedTop) {
                    handleSkillClick(player, raw);
                }
            }
            case ENHANCE -> {
                if (clickedTop && raw != 10 && raw != 12 && raw != 14) {
                    event.setCancelled(true);
                    if (raw == 16) {
                        handleEnhanceOrInfuse(player, top);
                    }
                }
            }
            case SHOP_MAIN -> {
                event.setCancelled(true);
                if (clickedTop) {
                    handleShopMainClick(player, raw);
                }
            }
            case SHOP_CATEGORY -> {
                event.setCancelled(true);
                if (clickedTop) {
                    handleShopCategoryClick(player, holder, top, raw);
                }
            }
            case SHOP_EXCHANGE -> {
                event.setCancelled(true);
                if (clickedTop) {
                    handleExchangeClick(player, raw);
                }
            }
            case SELL -> {
                if (clickedTop && raw >= 18) {
                    event.setCancelled(true);
                    if (raw == 22) {
                        handleSellAll(player, top);
                    } else if (raw == 26) {
                        plugin.getGuiManager().openShopMainGui(player);
                    }
                }
            }
            case QUEST -> {
                event.setCancelled(true);
                if (clickedTop) {
                    if (raw == 11) {
                        plugin.getQuestManager().claimMobKillQuest(player);
                        plugin.getGuiManager().openQuestGui(player);
                    } else if (raw == 15) {
                        plugin.getQuestManager().claimBossKillQuest(player);
                        plugin.getGuiManager().openQuestGui(player);
                    }
                }
            }
            case RINGS -> handleRingClick(event, player, raw, clickedTop);
            case GUILD_RECEPTION -> {
                event.setCancelled(true);
                if (clickedTop) handleGuildReceptionClick(player, raw);
            }
            case GUILD_BOARD -> {
                event.setCancelled(true);
                if (clickedTop) handleGuildBoardClick(player, top, raw);
            }
            case GUILD_ACTIVE -> {
                event.setCancelled(true);
                if (clickedTop) handleGuildActiveClick(event, player, top, raw);
            }
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        Inventory top = event.getInventory();
        if (!(top.getHolder() instanceof RpgGuiHolder holder)) {
            return;
        }
        switch (holder.getGuiType()) {
            case ENHANCE -> {
                returnSlot(player, top, 10);
                returnSlot(player, top, 12);
                returnSlot(player, top, 14);
            }
            case SELL -> {
                for (int i = 0; i < 18; i++) {
                    returnSlot(player, top, i);
                }
            }
            case RINGS -> {
                PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
                int unlocked = profile.getUnlockedRingSlots();
                for (int i = 0; i < unlocked; i++) {
                    ItemStack item = top.getItem(9 + i);
                    if (item != null && !item.getType().isAir() && "RING".equals(plugin.getWeaponManager().getItemType(item))) {
                        profile.setRingItem(i, item);
                    } else {
                        profile.setRingItem(i, null);
                        if (item != null && !item.getType().isAir()) {
                            giveOrDrop(player, item);
                        }
                    }
                }
                plugin.getPlayerDataManager().saveProfile(profile);
                plugin.getPlayerDataManager().applyPlayerAttributes(player);
            }
            default -> {
            }
        }
    }

    private void handleShopMainClick(Player player, int slot) {
        switch (slot) {
            case 11 -> plugin.getGuiManager().openShopCategoryGui(player, ShopCategory.FOOD, 1);
            case 12 -> plugin.getGuiManager().openShopCategoryGui(player, ShopCategory.WEAPON, 1);
            case 13 -> plugin.getGuiManager().openShopCategoryGui(player, ShopCategory.RING, 1);
            case 14 -> plugin.getGuiManager().openShopCategoryGui(player, ShopCategory.POTION, 1);
            case 15 -> plugin.getGuiManager().openShopCategoryGui(player, ShopCategory.BOOK, 1);
            case 20 -> plugin.getGuiManager().openExchangeGui(player);
            case 24 -> plugin.getGuiManager().openSellGui(player);
            default -> {
            }
        }
    }

    private void handleShopCategoryClick(Player player, RpgGuiHolder holder, Inventory top, int slot) {
        ShopCategory category = holder.getShopCategory();
        int currentPage = holder.getPage();
        if (category == null) {
            plugin.getGuiManager().openShopMainGui(player);
            return;
        }

        if (slot == 49) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.0f);
            plugin.getGuiManager().openShopMainGui(player);
            return;
        }
        if (slot == 48) {
            plugin.getGuiManager().openSellGui(player);
            return;
        }
        if (slot == 45 && currentPage > 1) {
            player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);
            plugin.getGuiManager().openShopCategoryGui(player, category, currentPage - 1);
            return;
        }
        if (slot == 53) {
            ItemStack nextBtn = top.getItem(53);
            if (nextBtn != null && nextBtn.getType() == Material.ARROW) {
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.8f, 1.1f);
                plugin.getGuiManager().openShopCategoryGui(player, category, currentPage + 1);
            }
            return;
        }

        ItemStack clicked = top.getItem(slot);
        if (clicked == null || !clicked.hasItemMeta()) {
            return;
        }
        String offerId = clicked.getItemMeta().getPersistentDataContainer()
                .get(plugin.getKeys().shopOfferId, PersistentDataType.STRING);
        if (offerId == null) {
            return;
        }
        ShopOffer offer = plugin.getGuiManager().getOfferById(offerId);
        if (offer == null) {
            return;
        }

        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        int effectivePrice = plugin.getMarketManager().getEffectiveBuyPrice(player, category, offer);
        if (buyItemExact(player, offer.getCurrencyType(), effectivePrice, offer.createRewardItem(en), en)) {
            plugin.getMarketManager().recordPurchase(category, offer.getOfferId(), plugin.getGuiManager().getCategoryOfferIds(category));
        }
        plugin.getGuiManager().openShopCategoryGui(player, category, currentPage);
    }

    private void handleExchangeClick(Player player, int slot) {
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        CurrencyManager cm = plugin.getCurrencyManager();

        switch (slot) {
            case 10 -> {
                if (cm.takeCurrency(player, CurrencyManager.COPPER, 5)) {
                    cm.giveCurrency(player, CurrencyManager.SILVER, 1, en);
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_YES, 1.0f, 1.2f);
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&aExchanged 5 Copper -> 1 Silver!" : "&aĐã đổi 5 Hạt Đồng -> 1 Hạt Bạc!")));
                    plugin.getGuiManager().openExchangeGui(player);
                } else {
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&cYou don't have 5 Copper!" : "&cBạn không đủ 5 Hạt Đồng!")));
                }
            }
            case 12 -> {
                if (cm.takeCurrency(player, CurrencyManager.SILVER, 5)) {
                    cm.giveCurrency(player, CurrencyManager.GOLD, 1, en);
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_YES, 1.0f, 1.2f);
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&aExchanged 5 Silver -> 1 Gold!" : "&aĐã đổi 5 Hạt Bạc -> 1 Hạt Vàng!")));
                    plugin.getGuiManager().openExchangeGui(player);
                } else {
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&cYou don't have 5 Silver!" : "&cBạn không đủ 5 Hạt Bạc!")));
                }
            }
            case 14 -> {
                if (cm.takeCurrency(player, CurrencyManager.SILVER, 1)) {
                    cm.giveCurrency(player, CurrencyManager.COPPER, 5, en);
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_YES, 1.0f, 1.2f);
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&aExchanged 1 Silver -> 5 Copper!" : "&aĐã đổi 1 Hạt Bạc -> 5 Hạt Đồng!")));
                    plugin.getGuiManager().openExchangeGui(player);
                } else {
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&cYou don't have 1 Silver!" : "&cBạn không đủ 1 Hạt Bạc!")));
                }
            }
            case 16 -> {
                if (cm.takeCurrency(player, CurrencyManager.GOLD, 1)) {
                    cm.giveCurrency(player, CurrencyManager.SILVER, 5, en);
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_YES, 1.0f, 1.2f);
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&aExchanged 1 Gold -> 5 Silver!" : "&aĐã đổi 1 Hạt Vàng -> 5 Hạt Bạc!")));
                    plugin.getGuiManager().openExchangeGui(player);
                } else {
                    player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&cYou don't have 1 Gold!" : "&cBạn không đủ 1 Hạt Vàng!")));
                }
            }
            case 22 -> plugin.getGuiManager().openShopMainGui(player);
            default -> {
            }
        }
    }

    private void handleSkillClick(Player player, int slot) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        int maxStat = plugin.getPlayerDataManager().getMaxStatLevel();
        if (profile.getSkillPoints() <= 0) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&cYou have no Skill Points left!" : "&cBạn không còn Điểm Kỹ Năng!")));
            return;
        }

        boolean upgraded = false;
        switch (slot) {
            case 10 -> {
                if (profile.getHealthLevel() < maxStat) {
                    profile.setHealthLevel(profile.getHealthLevel() + 1);
                    upgraded = true;
                }
            }
            case 11 -> {
                if (profile.getDefenseLevel() < maxStat) {
                    profile.setDefenseLevel(profile.getDefenseLevel() + 1);
                    upgraded = true;
                }
            }
            case 13 -> {
                if (profile.getSwordLevel() < maxStat) {
                    profile.setSwordLevel(profile.getSwordLevel() + 1);
                    upgraded = true;
                }
            }
            case 15 -> {
                if (profile.getBowLevel() < maxStat) {
                    profile.setBowLevel(profile.getBowLevel() + 1);
                    upgraded = true;
                }
            }
            case 16 -> {
                if (profile.getLuckLevel() < maxStat) {
                    profile.setLuckLevel(profile.getLuckLevel() + 1);
                    upgraded = true;
                }
            }
            default -> {
                return;
            }
        }

        if (!upgraded) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&eThis stat is already maxed!" : "&eChỉ số này đã đạt cấp tối đa!")));
            return;
        }
        profile.setSkillPoints(profile.getSkillPoints() - 1);
        plugin.getPlayerDataManager().applyPlayerAttributes(player);
        plugin.getPlayerDataManager().saveProfile(profile);
        player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.3f);
        plugin.getGuiManager().openSkillGui(player);
    }

    private void handleEnhanceOrInfuse(Player player, Inventory inv) {
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        ItemStack slot1 = inv.getItem(10);
        ItemStack slot2 = inv.getItem(12);
        ItemStack slot3 = inv.getItem(14);
        if (slot1 == null || slot2 == null) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&cPlace target gear and material first!" : "&cHãy đặt trang bị và nguyên liệu vào ô 1 & ô 2 trước!")));
            return;
        }

        String type1 = plugin.getWeaponManager().getItemType(slot1);
        String type2 = plugin.getWeaponManager().getItemType(slot2);

        // Staff + SpellBook Infusion
        if ("STAFF".equals(type1) && "SPELLBOOK".equals(type2)) {
            Optional<SpellBookType> book = plugin.getWeaponManager().getSpellBook(slot2);
            if (book.isPresent()) {
                Optional<StaffType> elemStaff = plugin.getWeaponManager().getStaffType(slot1);
                if (elemStaff.isPresent()) {
                    inv.setItem(10, plugin.getWeaponManager().createElementalStaff(elemStaff.get(), book.get(), en));
                } else {
                    ItemRarity rarity = plugin.getWeaponManager().getRarity(slot1);
                    inv.setItem(10, plugin.getWeaponManager().createMagicStaff(rarity, book.get(), en));
                }
                decrementSlot(inv, 12);
                plugin.getGuildManager().onProgress(player, GuildQuestType.FORGE_ACTION, "INFUSE", 1);
                player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.3f);
                player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                        ? "&aInfused " + book.get().getName(true) + " &aonto your Magic Staff!"
                        : "&aĐã ép thành công " + book.get().getName(false) + " &alên Pháp Trượng!")));
                return;
            }
        }

        // Sword + Sword Skill Book Infusion
        if ("SWORD".equals(type1) && "SWORD_SKILL_BOOK".equals(type2)) {
            Optional<SwordSkillBookType> skillBook = plugin.getWeaponManager().getSwordSkillBook(slot2);
            if (skillBook.isPresent()) {
                ItemRarity rarity = plugin.getWeaponManager().getRarity(slot1);
                int curLvl = plugin.getWeaponManager().getEnhanceLevel(slot1);
                inv.setItem(10, plugin.getWeaponManager().createRpgSword(rarity, curLvl, en, null, skillBook.get()));
                decrementSlot(inv, 12);
                plugin.getGuildManager().onProgress(player, GuildQuestType.FORGE_ACTION, "INFUSE", 1);
                player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.3f);
                player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                        ? "&aInfused " + skillBook.get().getName(true) + " &aonto your RPG Sword!"
                        : "&aĐã ép thành công " + skillBook.get().getName(false) + " &alên Kiếm RPG!")));
                return;
            }
        }

        // Sword or Armor + Enhance Stone
        if (("SWORD".equals(type1) || "ARMOR".equals(type1)) && "ENHANCE_STONE".equals(type2)) {
            int maxLvl = plugin.getConfig().getInt("weapon.max-enhance-level", 10);
            int curLvl = plugin.getWeaponManager().getEnhanceLevel(slot1);
            if (curLvl >= maxLvl) {
                player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&eItem is already at max enhance level!" : "&eTrang bị đã đạt cấp cường hóa tối đa!")));
                return;
            }
            boolean hasCharm = slot3 != null && "PROTECT_CHARM".equals(plugin.getWeaponManager().getItemType(slot3));
            decrementSlot(inv, 12);
            plugin.getGuildManager().onProgress(player, GuildQuestType.FORGE_ACTION, "ENHANCE", 1);
            if (hasCharm) {
                decrementSlot(inv, 14);
            }

            double breakChance = Math.min(0.65, curLvl == 0 ? 0.01 : curLvl * 0.05);
            boolean success = ThreadLocalRandom.current().nextDouble() >= breakChance;

            if (success) {
                int nextLvl = curLvl + 1;
                ItemRarity rarity = plugin.getWeaponManager().getRarity(slot1);
                if (nextLvl == 3 || nextLvl == 6 || nextLvl == 9) {
                    rarity = rarity.next();
                }
                SwordSkillBookType boundSkill = plugin.getWeaponManager().getSwordBoundSkill(slot1).orElse(null);
                ItemStack upgraded = "SWORD".equals(type1)
                        ? plugin.getWeaponManager().createRpgSword(rarity, nextLvl, en, null, boundSkill)
                        : plugin.getWeaponManager().createRpgArmor(slot1.getType(), rarity, nextLvl, en);
                inv.setItem(10, upgraded);
                player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_USE, 1.0f, 1.2f);
                player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                        ? "&a&lSUCCESS! &eEnhanced to &6[+" + nextLvl + "]!"
                        : "&a&lTHÀNH CÔNG! &eTrang bị đã lên cấp &6[+" + nextLvl + "]!")));
                if (nextLvl >= 5) {
                    Bukkit.broadcast(ColorUtil.toComponent(plugin.getPrefix() + "&6&l★ &e" + player.getName()
                            + " &acường hóa thành công trang bị lên &6&l[+" + nextLvl + "]!"));
                }
            } else if (hasCharm) {
                player.playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 0.9f, 1.0f);
                player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                        ? "&eEnhance failed, but your Protection Charm saved the item!"
                        : "&eCường hóa thất bại, nhưng Bùa Bảo Hộ đã giữ trang bị an toàn!")));
            } else {
                inv.setItem(10, null);
                player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_DESTROY, 1.0f, 0.8f);
                Bukkit.broadcast(ColorUtil.toComponent(plugin.getPrefix() + "&c💥 &e" + player.getName()
                        + " &cđã làm vỡ nát trang bị khi cường hóa lên &6[+" + (curLvl + 1) + "]!"));
            }
        }
    }

    private boolean buyItemExact(Player player, String currency, int finalCost, ItemStack reward, boolean en) {
        if (!plugin.getCurrencyManager().takeCurrency(player, currency, finalCost)) {
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1.0f, 1.0f);
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&cNot enough currency!" : "&cBạn không đủ tiền tệ để mua vật phẩm này!")));
            return false;
        }
        giveOrDrop(player, reward);
        plugin.getGuildManager().onProgress(player, GuildQuestType.FORGE_ACTION, "SHOP_BUY", 1);
        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_YES, 1.0f, 1.2f);
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&aPurchase successful!" : "&aMua vật phẩm thành công!")));
        return true;
    }

    private void handleSellAll(Player player, Inventory inv) {
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        int bookCopper = 0;
        int rawGearSilver = 0;
        int gearSoldUnits = 0;
        int rottenCount = 0;

        for (int i = 0; i < 18; i++) {
            ItemStack item = inv.getItem(i);
            if (item == null || item.getType().isAir()) {
                continue;
            }
            if (item.getType() == Material.ROTTEN_FLESH) {
                rottenCount += item.getAmount();
                inv.setItem(i, null);
                continue;
            }
            String type = plugin.getWeaponManager().getItemType(item);
            if ("SPELLBOOK".equals(type) || "SWORD_SKILL_BOOK".equals(type)) {
                bookCopper += item.getAmount();
                inv.setItem(i, null);
            } else if ("SWORD".equals(type) || "ARMOR".equals(type) || "BOW".equals(type) || "STAFF".equals(type) || "RING".equals(type)) {
                ItemRarity rarity = plugin.getWeaponManager().getRarity(item);
                rawGearSilver += Math.max(1, rarity.getRank()) * item.getAmount();
                gearSoldUnits += item.getAmount();
                inv.setItem(i, null);
            }
        }
        int fleshBatches = rottenCount / 8;
        int leftoverRotten = rottenCount % 8;
        if (leftoverRotten > 0) {
            giveOrDrop(player, new ItemStack(Material.ROTTEN_FLESH, leftoverRotten));
        }

        int fleshCopper = plugin.getMarketManager().applySellSupplyAdjustment("ROTTEN_FLESH", fleshBatches, fleshBatches * 8);
        int copperEarned = bookCopper + fleshCopper;
        int silverEarned = plugin.getMarketManager().applySellSupplyAdjustment("RPG_GEAR", rawGearSilver, gearSoldUnits);

        if (copperEarned == 0 && silverEarned == 0) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en ? "&eNo sellable RPG items found!" : "&eKhông có vật phẩm hợp lệ để bán!")));
            return;
        }
        if (copperEarned > 0) {
            plugin.getCurrencyManager().giveCurrency(player, CurrencyManager.COPPER, copperEarned, en);
        }
        if (silverEarned > 0) {
            plugin.getCurrencyManager().giveCurrency(player, CurrencyManager.SILVER, silverEarned, en);
        }
        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_YES, 1.0f, 1.2f);
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&aSold items for &f" + silverEarned + " Silver &aand &c" + copperEarned + " Copper!"
                : "&aĐã bán đồ thu về &f" + silverEarned + " Hạt Bạc &avà &c" + copperEarned + " Hạt Đồng!")));
    }

    private void handleRingClick(InventoryClickEvent event, Player player, int raw, boolean clickedTop) {
        if (!clickedTop) {
            return;
        }
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        if (raw < 9 || raw >= 18) {
            event.setCancelled(true);
            return;
        }
        int ringSlot = raw - 9;
        if (ringSlot >= profile.getUnlockedRingSlots()) {
            event.setCancelled(true);
            if (ringSlot == profile.getUnlockedRingSlots()) {
                if (plugin.getCurrencyManager().takeCurrency(player, CurrencyManager.GOLD, 2)) {
                    profile.setUnlockedRingSlots(profile.getUnlockedRingSlots() + 1);
                    plugin.getPlayerDataManager().saveProfile(profile);
                    player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.3f);
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                            ? "&aUnlocked Ring Slot #" + profile.getUnlockedRingSlots() + " permanently!"
                            : "&aĐã mở khóa vĩnh viễn Ô Nhẫn #" + profile.getUnlockedRingSlots() + "!")));
                    plugin.getGuiManager().openRingVaultGui(player);
                } else {
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                            ? "&cYou need 2 Gold Coins to unlock the next Ring Slot!"
                            : "&cBạn cần 2 Hạt Vàng để mở khóa Ô Nhẫn tiếp theo!")));
                }
            }
        }
    }

    private void decrementSlot(Inventory inv, int slot) {
        ItemStack item = inv.getItem(slot);
        if (item == null) {
            return;
        }
        if (item.getAmount() <= 1) {
            inv.setItem(slot, null);
        } else {
            item.setAmount(item.getAmount() - 1);
        }
    }

    private void returnSlot(Player player, Inventory inv, int slot) {
        ItemStack item = inv.getItem(slot);
        if (item != null && !item.getType().isAir()) {
            giveOrDrop(player, item);
            inv.setItem(slot, null);
        }
    }

    private void giveOrDrop(Player player, ItemStack item) {
        var leftover = player.getInventory().addItem(item);
        for (ItemStack drop : leftover.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), drop);
        }
    }

    private void handleGuildReceptionClick(Player player, int slot) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        switch (slot) {
            case 10 -> {
                if (!profile.isGuildRegistered()) plugin.getGuildManager().registerAdventurer(player);
                else plugin.getGuildManager().reissueCard(player);
                plugin.getGuiManager().openGuildReceptionGui(player);
            }
            case 12 -> plugin.getGuiManager().openGuildBoardGui(player, 1);
            case 14 -> plugin.getGuiManager().openGuildActiveGui(player);
            case 16 -> {
                if (profile.getActivePromotionQuestId() != null) plugin.getGuildManager().claimPromotionExam(player);
                else plugin.getGuildManager().startPromotionExam(player);
                plugin.getGuiManager().openGuildReceptionGui(player);
            }
            case 22 -> plugin.getGuiManager().openQuestGui(player);
        }
    }

    private void handleGuildBoardClick(Player player, Inventory top, int slot) {
        if (slot == 45) { plugin.getGuiManager().openGuildReceptionGui(player); return; }
        if (slot == 48) { plugin.getGuiManager().openGuildActiveGui(player); return; }
        if (slot == 50) {
            plugin.getGuildManager().rerollBoardForPlayer(player);
            plugin.getGuiManager().openGuildBoardGui(player, 1);
            return;
        }
        ItemStack clicked = top.getItem(slot);
        if (clicked == null || !clicked.hasItemMeta()) return;
        String questId = clicked.getItemMeta().getPersistentDataContainer().get(plugin.getKeys().guildQuestId, PersistentDataType.STRING);
        if (questId != null) {
            plugin.getGuildManager().acceptQuest(player, questId);
            plugin.getGuiManager().openGuildBoardGui(player, 1);
        }
    }

    private void handleGuildActiveClick(InventoryClickEvent event, Player player, Inventory top, int slot) {
        if (slot == 21) { plugin.getGuiManager().openGuildReceptionGui(player); return; }
        if (slot == 23) { plugin.getGuiManager().openGuildBoardGui(player, 1); return; }
        if (slot == 16) {
            plugin.getGuildManager().claimPromotionExam(player);
            plugin.getGuiManager().openGuildActiveGui(player);
            return;
        }
        ItemStack clicked = top.getItem(slot);
        if (clicked == null || !clicked.hasItemMeta()) return;
        String questId = clicked.getItemMeta().getPersistentDataContainer().get(plugin.getKeys().guildQuestId, PersistentDataType.STRING);
        if (questId == null) return;
        if (event.isShiftClick()) plugin.getGuildManager().abandonQuest(player, questId);
        else plugin.getGuildManager().claimQuest(player, questId);
        plugin.getGuiManager().openGuildActiveGui(player);
    }
}
