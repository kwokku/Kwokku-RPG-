package com.kwokku.rpg.gui;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.managers.CurrencyManager;
import com.kwokku.rpg.managers.QuestManager;
import com.kwokku.rpg.models.ElementalBowType;
import com.kwokku.rpg.models.ItemRarity;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.ShopCategory;
import com.kwokku.rpg.models.ShopOffer;
import com.kwokku.rpg.models.SpellBookType;
import com.kwokku.rpg.models.SwordSkillBookType;
import com.kwokku.rpg.utils.ColorUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RpgGuiManager {

    private static final int[] CATEGORY_ITEM_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34
    };

    private final KwokkuRPG plugin;
    private final Map<ShopCategory, List<ShopOffer>> categoryOffers = new EnumMap<>(ShopCategory.class);
    private final Map<String, ShopOffer> offerById = new HashMap<>();

    public RpgGuiManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        initShopCatalog();
    }

    private void registerOffer(ShopCategory category, ShopOffer offer) {
        categoryOffers.computeIfAbsent(category, k -> new ArrayList<>()).add(offer);
        offerById.put(offer.getOfferId(), offer);
    }

    public ShopOffer getOfferById(String offerId) {
        if (offerId == null) {
            return null;
        }
        return offerById.get(offerId);
    }

    private void initShopCatalog() {
        // 1. FOOD SHOP (/k shop doan | /k shop food)
        registerOffer(ShopCategory.FOOD, new ShopOffer("food_bread", CurrencyManager.COPPER, 1,
                en -> plugin.getWeaponManager().createShopFoodItem(Material.BREAD, 16,
                        "&e🍞 Bánh Mì Nóng x16", "&e🍞 Fresh Bread x16",
                        "Lương thực cơ bản giá rẻ cho hành trình dài.", "Affordable staple food for long journeys.", en)));
        registerOffer(ShopCategory.FOOD, new ShopOffer("food_steak", CurrencyManager.COPPER, 2,
                en -> plugin.getWeaponManager().createShopFoodItem(Material.COOKED_BEEF, 8,
                        "&6🥩 Thịt Bò Nướng x8", "&6🥩 Grilled Steak x8",
                        "Hồi phục độ no nhanh khi chiến đấu.", "Restores high saturation during combat.", en)));
        registerOffer(ShopCategory.FOOD, new ShopOffer("food_pork", CurrencyManager.COPPER, 2,
                en -> plugin.getWeaponManager().createShopFoodItem(Material.COOKED_PORKCHOP, 8,
                        "&6🍖 Thịt Heo Nướng x8", "&6🍖 Roasted Porkchop x8",
                        "Thịt nướng đậm đà giàu năng lượng.", "Hearty roasted meat packed with energy.", en)));
        registerOffer(ShopCategory.FOOD, new ShopOffer("food_chicken", CurrencyManager.COPPER, 1,
                en -> plugin.getWeaponManager().createShopFoodItem(Material.COOKED_CHICKEN, 8,
                        "&e🍗 Gà Nướng x8", "&e🍗 Roast Chicken x8",
                        "Nhẹ nhàng, tiện mang theo khi farm quái.", "Light and convenient for mob farming.", en)));
        registerOffer(ShopCategory.FOOD, new ShopOffer("food_salmon", CurrencyManager.COPPER, 2,
                en -> plugin.getWeaponManager().createShopFoodItem(Material.COOKED_SALMON, 8,
                        "&b🐟 Cá Hồi Nướng x8", "&b🐟 Cooked Salmon x8",
                        "Bổ sung sức bền cho những chuyến đi xa.", "Great stamina food for exploration.", en)));
        registerOffer(ShopCategory.FOOD, new ShopOffer("food_pie", CurrencyManager.COPPER, 2,
                en -> plugin.getWeaponManager().createShopFoodItem(Material.PUMPKIN_PIE, 8,
                        "&6🥧 Bánh Bí Ngô x8", "&6🥧 Pumpkin Pie x8",
                        "Món tráng miệng ngọt hồi thanh đói tức thì.", "Sweet baked pie restoring hunger fast.", en)));
        registerOffer(ShopCategory.FOOD, new ShopOffer("food_golden_carrot", CurrencyManager.COPPER, 4,
                en -> plugin.getWeaponManager().createShopFoodItem(Material.GOLDEN_CARROT, 8,
                        "&6🥕 Cà Rốt Vàng x8", "&6🥕 Golden Carrot x8",
                        "Độ no cực đại, chuẩn mực cho leo Phó Bản.", "Peak saturation ideal for Gate Dungeons.", en)));
        registerOffer(ShopCategory.FOOD, new ShopOffer("food_golden_apple", CurrencyManager.SILVER, 2,
                en -> plugin.getWeaponManager().createShopFoodItem(Material.GOLDEN_APPLE, 1,
                        "&e🍎 Táo Vàng", "&e🍎 Golden Apple",
                        "Tăng hấp thụ sát thương & hồi máu tức thì.", "Grants Absorption and Regeneration.", en)));
        registerOffer(ShopCategory.FOOD, new ShopOffer("food_enchanted_gapple", CurrencyManager.GOLD, 3,
                en -> plugin.getWeaponManager().createShopFoodItem(Material.ENCHANTED_GOLDEN_APPLE, 1,
                        "&d&l🍎 Táo Vàng Phù Phép", "&d&l🍎 Enchanted Golden Apple",
                        "Báu vật sinh tồn giúp chống chịu trước Boss Tầng 5.", "Ultimate survival fruit against Tier 5 Bosses.", en)));
        registerOffer(ShopCategory.FOOD, new ShopOffer("food_honey_bottle", CurrencyManager.COPPER, 3,
                en -> plugin.getWeaponManager().createShopFoodItem(Material.HONEY_BOTTLE, 4,
                        "&6🍯 Mật Ong Giải Độc x4", "&6🍯 Antidote Honey x4",
                        "Giải hiệu ứng Trúng Độc ngay khi uống.", "Cures Poison instantly when consumed.", en)));

        // 2. WEAPON & ARMOR SHOP (/k shop vukhi | /k shop weapon) -> 27 items (Page 1 & Page 2!)
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_sword_common", CurrencyManager.SILVER, 3,
                en -> plugin.getWeaponManager().createRpgSword(ItemRarity.COMMON, 0, en, null)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_sword_uncommon", CurrencyManager.SILVER, 8,
                en -> plugin.getWeaponManager().createRpgSword(ItemRarity.UNCOMMON, 1, en, null)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_sword_rare", CurrencyManager.GOLD, 3,
                en -> plugin.getWeaponManager().createRpgSword(ItemRarity.RARE, 2, en, null)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_sword_epic", CurrencyManager.GOLD, 7,
                en -> plugin.getWeaponManager().createRpgSword(ItemRarity.EPIC, 3, en, null)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_sword_legendary", CurrencyManager.GOLD, 15,
                en -> plugin.getWeaponManager().createRpgSword(ItemRarity.LEGENDARY, 4, en, null)));

        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_iron_helm", CurrencyManager.SILVER, 2,
                en -> plugin.getWeaponManager().createRpgArmor(Material.IRON_HELMET, ItemRarity.COMMON, 0, en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_iron_chest", CurrencyManager.SILVER, 3,
                en -> plugin.getWeaponManager().createRpgArmor(Material.IRON_CHESTPLATE, ItemRarity.COMMON, 0, en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_iron_legs", CurrencyManager.SILVER, 3,
                en -> plugin.getWeaponManager().createRpgArmor(Material.IRON_LEGGINGS, ItemRarity.COMMON, 0, en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_iron_boots", CurrencyManager.SILVER, 2,
                en -> plugin.getWeaponManager().createRpgArmor(Material.IRON_BOOTS, ItemRarity.COMMON, 0, en)));

        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_dia_helm", CurrencyManager.GOLD, 2,
                en -> plugin.getWeaponManager().createRpgArmor(Material.DIAMOND_HELMET, ItemRarity.RARE, 1, en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_dia_chest", CurrencyManager.GOLD, 3,
                en -> plugin.getWeaponManager().createRpgArmor(Material.DIAMOND_CHESTPLATE, ItemRarity.RARE, 1, en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_dia_legs", CurrencyManager.GOLD, 3,
                en -> plugin.getWeaponManager().createRpgArmor(Material.DIAMOND_LEGGINGS, ItemRarity.RARE, 1, en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_dia_boots", CurrencyManager.GOLD, 2,
                en -> plugin.getWeaponManager().createRpgArmor(Material.DIAMOND_BOOTS, ItemRarity.RARE, 1, en)));

        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_neth_helm", CurrencyManager.GOLD, 5,
                en -> plugin.getWeaponManager().createRpgArmor(Material.NETHERITE_HELMET, ItemRarity.EPIC, 2, en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_neth_chest", CurrencyManager.GOLD, 7,
                en -> plugin.getWeaponManager().createRpgArmor(Material.NETHERITE_CHESTPLATE, ItemRarity.EPIC, 2, en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_neth_legs", CurrencyManager.GOLD, 6,
                en -> plugin.getWeaponManager().createRpgArmor(Material.NETHERITE_LEGGINGS, ItemRarity.EPIC, 2, en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_neth_boots", CurrencyManager.GOLD, 5,
                en -> plugin.getWeaponManager().createRpgArmor(Material.NETHERITE_BOOTS, ItemRarity.EPIC, 2, en)));

        // 4 Magic Staffs
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_staff_uncommon", CurrencyManager.GOLD, 1,
                en -> plugin.getWeaponManager().createMagicStaff(ItemRarity.UNCOMMON, null, en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_staff_rare", CurrencyManager.GOLD, 2,
                en -> plugin.getWeaponManager().createMagicStaff(ItemRarity.RARE, null, en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_staff_epic", CurrencyManager.GOLD, 5,
                en -> plugin.getWeaponManager().createMagicStaff(ItemRarity.EPIC, null, en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_staff_legendary", CurrencyManager.GOLD, 10,
                en -> plugin.getWeaponManager().createMagicStaff(ItemRarity.LEGENDARY, null, en)));

        // 6 Elemental Bows (naturally spills into Page 2!)
        for (ElementalBowType bow : ElementalBowType.values()) {
            registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_bow_" + bow.getId(), CurrencyManager.GOLD, 4,
                    en -> plugin.getWeaponManager().createElementalBow(bow, ItemRarity.RARE, en)));
        }

        // 3. RINGS & RELICS SHOP (/k shop nhan | /k shop ring) -> 16 items
        String[] ringTypes = {"HEALTH", "MANA", "DAMAGE", "DEFENSE", "LUCK"};
        ItemRarity[] ringTiers = {ItemRarity.UNCOMMON, ItemRarity.RARE, ItemRarity.EPIC};
        int[] ringGoldPrices = {2, 4, 8};
        for (int t = 0; t < ringTiers.length; t++) {
            ItemRarity tier = ringTiers[t];
            int price = ringGoldPrices[t];
            for (String bonusType : ringTypes) {
                registerOffer(ShopCategory.RING, new ShopOffer(
                        "ring_" + tier.name().toLowerCase() + "_" + bonusType.toLowerCase(),
                        CurrencyManager.GOLD,
                        price,
                        en -> plugin.getWeaponManager().createSpecificRing(bonusType, tier, en)
                ));
            }
        }
        registerOffer(ShopCategory.RING, new ShopOffer("ring_mystery_legendary", CurrencyManager.GOLD, 12,
                en -> plugin.getWeaponManager().createRing(ItemRarity.LEGENDARY, en)));

        // 4. POTIONS & MATERIALS SHOP (/k shop thuoc | /k shop potion) -> 14 items
        registerOffer(ShopCategory.POTION, new ShopOffer("pot_hp_1", CurrencyManager.COPPER, 2,
                en -> plugin.getWeaponManager().createConsumable("HEALTH_POTION", 1, en)));
        registerOffer(ShopCategory.POTION, new ShopOffer("pot_hp_5", CurrencyManager.SILVER, 2,
                en -> plugin.getWeaponManager().createConsumable("HEALTH_POTION", 5, en)));
        registerOffer(ShopCategory.POTION, new ShopOffer("pot_mana_1", CurrencyManager.COPPER, 2,
                en -> plugin.getWeaponManager().createConsumable("MANA_POTION", 1, en)));
        registerOffer(ShopCategory.POTION, new ShopOffer("pot_mana_5", CurrencyManager.SILVER, 2,
                en -> plugin.getWeaponManager().createConsumable("MANA_POTION", 5, en)));
        registerOffer(ShopCategory.POTION, new ShopOffer("pot_charm_1", CurrencyManager.SILVER, 2,
                en -> plugin.getWeaponManager().createConsumable("DAMAGE_CHARM", 1, en)));
        registerOffer(ShopCategory.POTION, new ShopOffer("pot_charm_3", CurrencyManager.GOLD, 1,
                en -> plugin.getWeaponManager().createConsumable("DAMAGE_CHARM", 3, en)));
        registerOffer(ShopCategory.POTION, new ShopOffer("mat_stone_1", CurrencyManager.SILVER, 3,
                en -> plugin.getWeaponManager().createEnhanceStone(1, en)));
        registerOffer(ShopCategory.POTION, new ShopOffer("mat_stone_5", CurrencyManager.GOLD, 3,
                en -> plugin.getWeaponManager().createEnhanceStone(5, en)));
        registerOffer(ShopCategory.POTION, new ShopOffer("mat_protect_1", CurrencyManager.GOLD, 1,
                en -> plugin.getWeaponManager().createProtectionCharm(1, en)));
        registerOffer(ShopCategory.POTION, new ShopOffer("mat_protect_3", CurrencyManager.GOLD, 3,
                en -> plugin.getWeaponManager().createProtectionCharm(3, en)));
        registerOffer(ShopCategory.POTION, new ShopOffer("mat_blaze", CurrencyManager.SILVER, 2,
                en -> plugin.getWeaponManager().createShopFoodItem(Material.BLAZE_POWDER, 8,
                        "&6🔥 Bột Quỷ Lửa x8", "&6🔥 Blaze Powder x8",
                        "Nguyên liệu pha chế & chế tạo phép thuật.", "Brewing and arcane crafting reagent.", en)));
        registerOffer(ShopCategory.POTION, new ShopOffer("mat_pearl", CurrencyManager.SILVER, 3,
                en -> plugin.getWeaponManager().createShopFoodItem(Material.ENDER_PEARL, 4,
                        "&3🟣 Ngọc Ender x4", "&3🟣 Ender Pearl x4",
                        "Hỗ trợ cơ động di chuyển khi khám phá.", "Useful utility for rapid positioning.", en)));
        registerOffer(ShopCategory.POTION, new ShopOffer("mat_amethyst", CurrencyManager.SILVER, 2,
                en -> plugin.getWeaponManager().createShopFoodItem(Material.AMETHYST_SHARD, 8,
                        "&d💎 Mảnh Thạch Anh Tím x8", "&d💎 Amethyst Shard x8",
                        "Tinh thể ma thuật dùng chế tác trang sức.", "Arcane crystal shard for crafting.", en)));
        registerOffer(ShopCategory.POTION, new ShopOffer("mat_arrow", CurrencyManager.COPPER, 3,
                en -> plugin.getWeaponManager().createShopFoodItem(Material.ARROW, 32,
                        "&f🏹 Tên Chiến Đấu x32", "&f🏹 Battle Arrows x32",
                        "Đạn dược cho các Cung Nguyên Tố.", "Ammunition for Elemental Bows.", en)));

        // 5. SPELLBOOKS & SWORD SKILL BOOKS SHOP (/k shop sach | /k shop book)
        // Flat unified price: 10 Silver Coins per book!
        for (SpellBookType spell : SpellBookType.values()) {
            registerOffer(ShopCategory.BOOK, new ShopOffer("book_spell_" + spell.getId(), CurrencyManager.SILVER, 10,
                    en -> plugin.getWeaponManager().createSpellBook(spell, en)));
        }
        for (SwordSkillBookType skillBook : SwordSkillBookType.values()) {
            registerOffer(ShopCategory.BOOK, new ShopOffer("book_sword_" + skillBook.getId(), CurrencyManager.SILVER, 10,
                    en -> plugin.getWeaponManager().createSwordSkillBook(skillBook, en)));
        }
    }

    private ItemStack createIcon(Material mat, String name, List<String> lore) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toComponent(name));
            meta.lore(ColorUtil.toLore(lore));
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
            item.setItemMeta(meta);
        }
        return item;
    }

    private void fillBackground(Inventory inv, Material paneMat) {
        ItemStack pane = createIcon(paneMat, " ", List.of());
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, pane);
        }
    }

    private String formatPrice(String currencyType, int price, boolean english) {
        return switch (currencyType) {
            case CurrencyManager.GOLD -> (english ? "&ePrice: &6" + price + " Gold Coin(s)" : "&eGiá mua: &6" + price + " Hạt Vàng");
            case CurrencyManager.SILVER -> (english ? "&ePrice: &f" + price + " Silver Coin(s)" : "&eGiá mua: &f" + price + " Hạt Bạc");
            default -> (english ? "&ePrice: &c" + price + " Copper Coin(s)" : "&eGiá mua: &c" + price + " Hạt Đồng");
        };
    }

    private ItemStack createBalanceIcon(Player player, boolean en) {
        int copper = plugin.getCurrencyManager().countCurrency(player, CurrencyManager.COPPER);
        int silver = plugin.getCurrencyManager().countCurrency(player, CurrencyManager.SILVER);
        int gold = plugin.getCurrencyManager().countCurrency(player, CurrencyManager.GOLD);
        return createIcon(Material.SUNFLOWER,
                en ? "&6&l💰 YOUR RPG WALLET" : "&6&l💰 TÚI TIỀN RPG CỦA BẠN",
                List.of(
                        "&8&m-------------------------",
                        (en ? "&6• Gold Coins: &f" : "&6• Hạt Vàng: &f") + gold,
                        (en ? "&f• Silver Coins: &f" : "&f• Hạt Bạc: &f") + silver,
                        (en ? "&c• Copper Coins: &f" : "&c• Hạt Đồng: &f") + copper,
                        "&8&m-------------------------"
                ));
    }

    // =========================================================================
    // 1. SHOP MAIN HUB (27 SLOTS: 5 CATEGORY ICONS + EXCHANGE + SELL)
    // =========================================================================

    public void openShopMainGui(Player player) {
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.SHOP_MAIN);
        Inventory inv = Bukkit.createInventory(holder, 27,
                ColorUtil.toComponent(en ? "&6&l🛒 KWOKKURPG SHOP MENU" : "&6&l🛒 MENU TỔNG CỬA HÀNG RPG"));
        holder.setInventory(inv);
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        // 5 Category Icons on Row 2 (Slots 11..15)
        ShopCategory[] ordered = {
                ShopCategory.FOOD,
                ShopCategory.WEAPON,
                ShopCategory.RING,
                ShopCategory.POTION,
                ShopCategory.BOOK
        };
        int[] catSlots = {11, 12, 13, 14, 15};
        for (int i = 0; i < ordered.length; i++) {
            ShopCategory cat = ordered[i];
            int count = categoryOffers.getOrDefault(cat, List.of()).size();
            String cmdHint = "/k shop " + cat.getCommandKey(en);
            inv.setItem(catSlots[i], createIcon(
                    cat.getIcon(),
                    cat.getMenuName(en),
                    List.of(
                            "&8&m-------------------------",
                            "&7" + cat.getDescription(en),
                            (en ? "&7Items available: &e" : "&7Số vật phẩm: &e") + count,
                            (en ? "&7Direct command: &b" : "&7Lệnh mở nhanh: &b") + cmdHint,
                            "&8&m-------------------------",
                            en ? "&a▸ Click to enter shop!" : "&a▸ Bấm để mở cửa hàng!"
                    )));
        }

        // Row 3: Currency Exchange (Slot 20), Wallet (Slot 22), Sell Menu (Slot 24)
        inv.setItem(20, createIcon(Material.GOLD_NUGGET,
                en ? "&e&l⇄ CURRENCY EXCHANGE" : "&e&l⇄ ĐỔI TIỀN TỆ RPG",
                List.of(
                        en ? "&7Convert between Copper, Silver & Gold." : "&7Quy đổi 2 chiều Hạt Đồng ⇄ Hạt Bạc ⇄ Hạt Vàng.",
                        en ? "&a▸ Click to open Exchange!" : "&a▸ Bấm để mở Quầy Đổi Tiền!"
                )));
        inv.setItem(22, createBalanceIcon(player, en));
        inv.setItem(24, createIcon(Material.CHEST,
                en ? "&a&l💰 SELL GEAR & BOOKS" : "&a&l💰 THU MUA TRANG BỊ & SÁCH",
                List.of(
                        en ? "&7Sell Rotten Flesh, RPG Gear & Books." : "&7Bán Thịt Thối, Trang Bị RPG & Sách lấy tiền.",
                        en ? "&7• Spell/Skill Books: &c1 Copper / book" : "&7• Sách Phép / Kỹ Năng: &c1 Hạt Đồng / quyển",
                        en ? "&a▸ Click to open Sell Menu!" : "&a▸ Bấm để mở Quầy Thu Mua!"
                )));

        player.openInventory(inv);
    }

    // =========================================================================
    // 2. SUB-SHOP GUI (54 SLOTS + PAGINATION PAGE 2 + SLOT 49 RED BARRIER BACK)
    // =========================================================================

    public void openShopCategoryGui(Player player, ShopCategory category, int page) {
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        List<ShopOffer> offers = categoryOffers.getOrDefault(category, List.of());
        int perPage = CATEGORY_ITEM_SLOTS.length;
        int totalPages = Math.max(1, (int) Math.ceil((double) offers.size() / perPage));
        int safePage = Math.max(1, Math.min(totalPages, page));

        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.SHOP_CATEGORY, category, safePage);
        String pageSuffix = totalPages > 1 ? (" &8(" + (en ? "Page " : "Trang ") + safePage + "/" + totalPages + ")") : "";
        Inventory inv = Bukkit.createInventory(holder, 54,
                ColorUtil.toComponent(category.getGuiTitle(en) + pageSuffix));
        holder.setInventory(inv);
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        // Top banner info at slot 4
        inv.setItem(4, createIcon(category.getIcon(),
                category.getMenuName(en),
                List.of(
                        "&7" + category.getDescription(en),
                        (en ? "&7Command: &b/k shop " : "&7Lệnh: &b/k shop ") + category.getCommandKey(en)
                )));

        // Clear item slots and populate current page
        int startIndex = (safePage - 1) * perPage;
        for (int i = 0; i < perPage; i++) {
            int guiSlot = CATEGORY_ITEM_SLOTS[i];
            int offerIdx = startIndex + i;
            if (offerIdx < offers.size()) {
                ShopOffer offer = offers.get(offerIdx);
                inv.setItem(guiSlot, buildShopOfferDisplay(offer, en));
            } else {
                inv.setItem(guiSlot, null);
            }
        }

        // Row 4 separator (slots 36-44) with wallet at slot 40
        ItemStack darkPane = createIcon(Material.BLACK_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 36; i <= 53; i++) {
            inv.setItem(i, darkPane);
        }
        inv.setItem(40, createBalanceIcon(player, en));

        // Bottom Navigation Row (45..53)
        if (safePage > 1) {
            inv.setItem(45, createIcon(Material.ARROW,
                    en ? "&e&l◀ PREVIOUS PAGE (" + (safePage - 1) + ")" : "&e&l◀ TRANG TRƯỚC (Trang " + (safePage - 1) + ")",
                    List.of(en ? "&7Click to go back a page." : "&7Bấm để quay về trang trước.")));
        }

        inv.setItem(48, createIcon(Material.CHEST,
                en ? "&a&l💰 SELL ITEMS" : "&a&l💰 THU MUA ĐỒ",
                List.of(en ? "&7Quick open Sell Menu." : "&7Mở nhanh Quầy Thu Mua.")));

        // Slot 49: Red Barrier BACK TO SHOP MENU (exact spec)
        inv.setItem(49, createIcon(Material.BARRIER,
                en ? "&c&l[ ✖ ] BACK TO SHOP MENU" : "&c&l[ ✖ ] QUAY LẠI MENU SHOP",
                List.of(en ? "&7Click to return to /k shop main menu." : "&7Bấm để quay lại Menu Tổng /k shop.")));

        inv.setItem(50, createIcon(Material.PAPER,
                en ? "&ePage " + safePage + " / " + totalPages : "&eTrang " + safePage + " / " + totalPages,
                List.of(en ? "&7Use arrows to switch pages." : "&7Dùng nút mũi tên để chuyển trang.")));

        if (safePage < totalPages) {
            inv.setItem(53, createIcon(Material.ARROW,
                    en ? "&a&lNEXT PAGE (" + (safePage + 1) + ") ▶" : "&a&lTRANG SAU (Trang " + (safePage + 1) + ") ▶",
                    List.of(en ? "&7Click to view Page " + (safePage + 1) + "." : "&7Bấm để xem Trang " + (safePage + 1) + ".")));
        }

        player.openInventory(inv);
    }

    private ItemStack buildShopOfferDisplay(ShopOffer offer, boolean en) {
        ItemStack copy = offer.createRewardItem(en).clone();
        ItemMeta meta = copy.getItemMeta();
        if (meta != null) {
            List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
            lore.add(ColorUtil.toComponent(" "));
            lore.add(ColorUtil.toComponent(formatPrice(offer.getCurrencyType(), offer.getPrice(), en)));
            lore.add(ColorUtil.toComponent(en ? "&a▸ Click to purchase!" : "&a▸ Bấm để mua ngay!"));
            meta.lore(lore);
            meta.getPersistentDataContainer().set(plugin.getKeys().shopOfferId, PersistentDataType.STRING, offer.getOfferId());
            copy.setItemMeta(meta);
        }
        return copy;
    }

    // =========================================================================
    // 3. CURRENCY EXCHANGE GUI (27 SLOTS)
    // =========================================================================

    public void openExchangeGui(Player player) {
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.SHOP_EXCHANGE);
        Inventory inv = Bukkit.createInventory(holder, 27,
                ColorUtil.toComponent(en ? "&e&l⇄ RPG CURRENCY EXCHANGE" : "&e&l⇄ QUẦY ĐỔI TIỀN TỆ RPG"));
        holder.setInventory(inv);
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        inv.setItem(10, createIcon(Material.IRON_NUGGET,
                en ? "&f&l⇄ 5 Copper -> 1 Silver" : "&f&l⇄ Đổi 5 Hạt Đồng -> 1 Hạt Bạc",
                List.of(en ? "&a▸ Click to exchange." : "&a▸ Bấm để quy đổi.")));
        inv.setItem(12, createIcon(Material.GOLD_NUGGET,
                en ? "&6&l⇄ 5 Silver -> 1 Gold" : "&6&l⇄ Đổi 5 Hạt Bạc -> 1 Hạt Vàng",
                List.of(en ? "&a▸ Click to exchange." : "&a▸ Bấm để quy đổi.")));
        inv.setItem(14, createIcon(Material.RAW_COPPER,
                en ? "&c&l⇄ 1 Silver -> 5 Copper" : "&c&l⇄ Đổi 1 Hạt Bạc -> 5 Hạt Đồng",
                List.of(en ? "&a▸ Click to break down." : "&a▸ Bấm để đổi ra tiền lẻ.")));
        inv.setItem(16, createIcon(Material.IRON_NUGGET,
                en ? "&f&l⇄ 1 Gold -> 5 Silver" : "&f&l⇄ Đổi 1 Hạt Vàng -> 5 Hạt Bạc",
                List.of(en ? "&a▸ Click to break down." : "&a▸ Bấm để đổi ra Hạt Bạc.")));

        inv.setItem(20, createBalanceIcon(player, en));
        inv.setItem(22, createIcon(Material.BARRIER,
                en ? "&c&l[ ✖ ] BACK TO SHOP MENU" : "&c&l[ ✖ ] QUAY LẠI MENU SHOP",
                List.of(en ? "&7Return to /k shop main menu." : "&7Quay lại Menu Tổng /k shop.")));

        player.openInventory(inv);
    }

    // =========================================================================
    // 4. SELL GUI, SKILL GUI, ENHANCE GUI, QUEST GUI, RINGS GUI
    // =========================================================================

    public void openSellGui(Player player) {
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.SELL);
        Inventory inv = Bukkit.createInventory(holder, 27,
                ColorUtil.toComponent(en ? "&6&lSELL GEAR, BOOKS & ROTTEN FLESH" : "&6&lTHU MUA TRANG BỊ, SÁCH & THỊT THỐI"));
        holder.setInventory(inv);
        for (int i = 18; i < 27; i++) {
            inv.setItem(i, createIcon(Material.BLACK_STAINED_GLASS_PANE, " ", List.of()));
        }
        inv.setItem(22, createIcon(Material.EMERALD_BLOCK,
                en ? "&a&l✔ CONFIRM SELL ALL" : "&a&l✔ XÁC NHẬN BÁN TOÀN BỘ",
                List.of(
                        en ? "&7• Rotten Flesh: &c1 Copper &7/ 8 items" : "&7• Thịt thối: &c1 Hạt Đồng &7/ 8 cái",
                        en ? "&7• Spellbooks & Sword Skill Books: &c1 Copper &7/ book" : "&7• Sách Phép & Sách Kỹ Năng: &c1 Hạt Đồng &7/ quyển",
                        en ? "&7• RPG Gear: &f1-7 Silver &7by rarity" : "&7• Trang bị RPG: &f1-7 Hạt Bạc &7tùy phẩm chất"
                )));
        inv.setItem(26, createIcon(Material.BARRIER,
                en ? "&c&l[ ✖ ] BACK TO SHOP MENU" : "&c&l[ ✖ ] QUAY LẠI MENU SHOP",
                List.of(en ? "&7Return to /k shop main menu." : "&7Quay lại Menu Tổng /k shop.")));
        player.openInventory(inv);
    }

    public void openSkillGui(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        int maxStat = plugin.getPlayerDataManager().getMaxStatLevel();

        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.SKILL);
        Inventory inv = Bukkit.createInventory(holder, 27,
                ColorUtil.toComponent(en ? "&6&l⚡ SKILL STATS (Points: " + profile.getSkillPoints() + ")" : "&6&l⚡ NÂNG CHỈ SỐ (Điểm: " + profile.getSkillPoints() + ")"));
        holder.setInventory(inv);
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        inv.setItem(10, createIcon(Material.GOLDEN_APPLE,
                en ? "&c&l❤ Vitality (Health)" : "&c&l❤ Thể Lực (Máu Tối Đa)",
                List.of(
                        (en ? "&7Current: &e" : "&7Hiện tại: &e") + profile.getHealthLevel() + "/" + maxStat,
                        en ? "&7Effect: &a+3 Max HP / level" : "&7Hiệu ứng: &a+3 Máu tối đa / cấp",
                        en ? "&e▸ Click to upgrade (1 Skill Point)" : "&e▸ Bấm để nâng cấp (1 Điểm Kỹ Năng)"
                )));
        inv.setItem(11, createIcon(Material.SHIELD,
                en ? "&9&l🛡 Defense (Mitigation)" : "&9&l🛡 Phòng Thủ (Giảm Sát Thương)",
                List.of(
                        (en ? "&7Current: &e" : "&7Hiện tại: &e") + profile.getDefenseLevel() + "/" + maxStat,
                        en ? "&7Effect: &a+1.2% Damage Reduction / level" : "&7Hiệu ứng: &a+1.2% Giảm sát thương / cấp",
                        en ? "&e▸ Click to upgrade (1 Skill Point)" : "&e▸ Bấm để nâng cấp (1 Điểm Kỹ Năng)"
                )));
        inv.setItem(13, createIcon(Material.DIAMOND_SWORD,
                en ? "&6&l⚔ Sword & Melee Mastery" : "&6&l⚔ Kiếm Thuật & Cận Chiến",
                List.of(
                        (en ? "&7Current: &e" : "&7Hiện tại: &e") + profile.getSwordLevel() + "/" + maxStat,
                        en ? "&7Effect: &a+3% Melee, +3.5% Skill DMG, -1.5% CD" : "&7Hiệu ứng: &a+3% Cận chiến, +3.5% Sát thương chiêu, -1.5% CD",
                        en ? "&e▸ Click to upgrade (1 Skill Point)" : "&e▸ Bấm để nâng cấp (1 Điểm Kỹ Năng)"
                )));
        inv.setItem(15, createIcon(Material.BOW,
                en ? "&b&l🏹 Archery & Bow Mastery" : "&b&l🏹 Xạ Thủ & Cung Nguyên Tố",
                List.of(
                        (en ? "&7Current: &e" : "&7Hiện tại: &e") + profile.getBowLevel() + "/" + maxStat,
                        en ? "&7Effect: &a+3.5% Bow DMG, -1.5% CD / level" : "&7Hiệu ứng: &a+3.5% Sát thương Cung, -1.5% CD / cấp",
                        en ? "&e▸ Click to upgrade (1 Skill Point)" : "&e▸ Bấm để nâng cấp (1 Điểm Kỹ Năng)"
                )));
        inv.setItem(16, createIcon(Material.EMERALD,
                en ? "&a&l🍀 Luck & Drop Rate" : "&a&l🍀 May Mắn & Rơi Đồ Hiếm",
                List.of(
                        (en ? "&7Current: &e" : "&7Hiện tại: &e") + profile.getLuckLevel() + "/" + maxStat,
                        en ? "&7Effect: &a+2% Rare Loot Chance / level" : "&7Hiệu ứng: &a+2% Tỷ lệ rơi đồ hiếm / cấp",
                        en ? "&e▸ Click to upgrade (1 Skill Point)" : "&e▸ Bấm để nâng cấp (1 Điểm Kỹ Năng)"
                )));

        player.openInventory(inv);
    }

    public void openEnhanceGui(Player player) {
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.ENHANCE);
        Inventory inv = Bukkit.createInventory(holder, 27,
                ColorUtil.toComponent(en ? "&6&l⚒ RPG BLACKSMITH FORGE" : "&6&l⚒ LÒ RÈN CƯỜNG HÓA & ÉP SÁCH"));
        holder.setInventory(inv);
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        inv.setItem(10, null);
        inv.setItem(12, null);
        inv.setItem(14, null);

        inv.setItem(1, createIcon(Material.OAK_SIGN, en ? "&eSlot 1: Sword / Armor / Staff" : "&eÔ 1: Kiếm / Giáp / Pháp Trượng",
                List.of(en ? "&7Place RPG item here." : "&7Đặt trang bị RPG hoặc Pháp Trượng vào ô dưới.")));
        inv.setItem(3, createIcon(Material.OAK_SIGN, en ? "&bSlot 2: Stone / Spell / Skill Book" : "&bÔ 2: Đá Cường Hóa / Sách Phép / Sách Kiếm",
                List.of(en ? "&7Place Enhance Stone, Spellbook or Sword Skill Book." : "&7Đặt Đá Cường Hóa, Sách Phép hoặc Sách Kỹ Năng Kiếm.")));
        inv.setItem(5, createIcon(Material.OAK_SIGN, en ? "&aSlot 3: Protection Charm (Optional)" : "&aÔ 3: Bùa Bảo Hộ (Tùy chọn)",
                List.of(en ? "&7Protects item from breaking." : "&7Chống vỡ trang bị khi cường hóa xịt.")));

        inv.setItem(16, createIcon(Material.ANVIL,
                en ? "&a&l⚒ FORGE / INFUSE NOW" : "&a&l⚒ BẮT ĐẦU CƯỜNG HÓA / ÉP SÁCH",
                List.of(
                        en ? "&7• Sword/Armor + Stone = Upgrade +1" : "&7• Kiếm/Giáp + Đá Cường Hóa = Nâng cấp +1",
                        en ? "&7• Staff + Spellbook = Infuse Magic Spell" : "&7• Pháp Trượng + Sách Phép = Ép Phép Cổ Đại",
                        en ? "&7• Sword + Skill Book = Infuse Sword Skill" : "&7• Kiếm RPG + Sách Kỹ Năng = Ép Chiêu Kiếm"
                )));
        player.openInventory(inv);
    }

    public void openQuestGui(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.QUEST);
        Inventory inv = Bukkit.createInventory(holder, 27,
                ColorUtil.toComponent(en ? "&6&l📜 ADVENTURER QUESTS" : "&6&l📜 NHIỆM VỤ MẠO HIỂM"));
        holder.setInventory(inv);
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        inv.setItem(11, createIcon(Material.IRON_SWORD,
                en ? "&a&lQuest 1: Monster Hunter" : "&a&lNhiệm Vụ 1: Thợ Săn Quái Vật",
                List.of(
                        (en ? "&7Progress: &e" : "&7Tiến độ: &e") + profile.getMobKillQuestProgress() + "/" + QuestManager.MOB_KILL_GOAL,
                        en ? "&7Reward: &f3 Silver Coins + 80 EXP" : "&7Thưởng: &f3 Hạt Bạc + 80 EXP",
                        profile.isMobKillQuestClaimed()
                                ? (en ? "&a✔ Already Claimed" : "&a✔ Đã nhận thưởng")
                                : (en ? "&e▸ Click to claim reward" : "&e▸ Bấm để nhận thưởng")
                )));
        inv.setItem(15, createIcon(Material.NETHER_STAR,
                en ? "&d&lQuest 2: Gate Boss Slayer" : "&d&lNhiệm Vụ 2: Chinh Phục Boss Cổng",
                List.of(
                        (en ? "&7Progress: &e" : "&7Tiến độ: &e") + profile.getBossKillQuestProgress() + "/" + QuestManager.BOSS_KILL_GOAL,
                        en ? "&7Reward: &61 Gold Coin + 200 EXP" : "&7Thưởng: &61 Hạt Vàng + 200 EXP",
                        profile.isBossKillQuestClaimed()
                                ? (en ? "&a✔ Already Claimed" : "&a✔ Đã nhận thưởng")
                                : (en ? "&e▸ Click to claim reward" : "&e▸ Bấm để nhận thưởng")
                )));
        player.openInventory(inv);
    }

    public void openRingVaultGui(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.RINGS);
        Inventory inv = Bukkit.createInventory(holder, 27,
                ColorUtil.toComponent(en ? "&d&l💍 ANCIENT RING VAULT" : "&d&l💍 KHO NHẪN & CỔ KHÍ"));
        holder.setInventory(inv);
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        int unlocked = profile.getUnlockedRingSlots();
        Map<Integer, ItemStack> rings = profile.getRingItems();
        for (int i = 0; i < PlayerProfile.MAX_RING_SLOTS; i++) {
            int guiSlot = 9 + i;
            if (i < unlocked) {
                inv.setItem(guiSlot, rings.get(i));
            } else {
                inv.setItem(guiSlot, createIcon(Material.IRON_BARS,
                        en ? "&c🔒 Locked Ring Slot #" + (i + 1) : "&c🔒 Ô Nhẫn Đang Khóa #" + (i + 1),
                        List.of(
                                en ? "&7Unlock cost: &62 Gold Coins" : "&7Phí mở khóa: &62 Hạt Vàng",
                                en ? "&e▸ Click to unlock permanently!" : "&e▸ Bấm để mở khóa vĩnh viễn!"
                        )));
            }
        }
        player.openInventory(inv);
    }
}
