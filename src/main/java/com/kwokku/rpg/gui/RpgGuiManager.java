package com.kwokku.rpg.gui;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.managers.CurrencyManager;
import com.kwokku.rpg.managers.QuestManager;
import com.kwokku.rpg.models.ElementalBowType;
import com.kwokku.rpg.models.ItemRarity;
import com.kwokku.rpg.models.GuildQuest;
import com.kwokku.rpg.models.GuildQuestType;
import com.kwokku.rpg.models.GuildRank;
import com.kwokku.rpg.models.GuildReward;
import com.kwokku.rpg.models.RingRelicType;
import com.kwokku.rpg.models.StaffType;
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

    // Shared slot mapping for /k nhan: indices 0..3 = Rings (slots 10-13), indices 4..6 = Relics (slots 19-21)
    public static final int[] RING_GUI_SLOTS = {10, 11, 12, 13, 19, 20, 21};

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

    public List<String> getCategoryOfferIds(ShopCategory category) {
        List<ShopOffer> offers = categoryOffers.getOrDefault(category, List.of());
        List<String> ids = new ArrayList<>(offers.size());
        for (ShopOffer o : offers) {
            ids.add(o.getOfferId());
        }
        return ids;
    }

    private void initShopCatalog() {
        // 1. FOOD SHOP (/k shop doan | /k shop food)
        registerOffer(ShopCategory.FOOD, new ShopOffer("food_bread", CurrencyManager.COPPER, 2,
                en -> plugin.getWeaponManager().createRpgFood("rpg_food_bread", 4, en)));
        registerOffer(ShopCategory.FOOD, new ShopOffer("food_steak", CurrencyManager.COPPER, 4,
                en -> plugin.getWeaponManager().createRpgFood("rpg_food_steak", 4, en)));
        registerOffer(ShopCategory.FOOD, new ShopOffer("food_mushroom_stew", CurrencyManager.SILVER, 1,
                en -> plugin.getWeaponManager().createRpgFood("rpg_food_mushroom_stew", 2, en)));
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
                en -> plugin.getWeaponManager().createRpgFood("rpg_food_golden_apple", 1, en)));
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
        for (StaffType st : StaffType.values()) {
            registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_" + st.getId(), CurrencyManager.GOLD, st.getGoldPrice(),
                    en -> plugin.getWeaponManager().createElementalStaff(st, null, en)));
        }
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_thunder_sword", CurrencyManager.GOLD, 8,
                en -> plugin.getWeaponManager().createThunderSword(en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_boss_slayer_sword", CurrencyManager.GOLD, 14,
                en -> plugin.getWeaponManager().createBossSlayerSword(en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_guardian_helm", CurrencyManager.GOLD, 4,
                en -> plugin.getWeaponManager().createGuardianHelmet(en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_guardian_chest", CurrencyManager.GOLD, 6,
                en -> plugin.getWeaponManager().createGuardianChestplate(en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_guardian_legs", CurrencyManager.GOLD, 5,
                en -> plugin.getWeaponManager().createGuardianLeggings(en)));
        registerOffer(ShopCategory.WEAPON, new ShopOffer("wp_swift_boots", CurrencyManager.GOLD, 4,
                en -> plugin.getWeaponManager().createSwiftBoots(en)));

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
        for (RingRelicType relic : RingRelicType.values()) {
            registerOffer(ShopCategory.RING, new ShopOffer("relic_" + relic.getId(), CurrencyManager.GOLD, relic.getGoldPrice(),
                    en -> plugin.getWeaponManager().createRingRelic(relic, en)));
        }
        registerOffer(ShopCategory.RING, new ShopOffer("ring_ancient_mana", CurrencyManager.GOLD, 9,
                en -> plugin.getWeaponManager().createManaRegenRing(en)));
        registerOffer(ShopCategory.RING, new ShopOffer("ring_fortune_talisman", CurrencyManager.GOLD, 13,
                en -> plugin.getWeaponManager().createFortuneTalisman(en)));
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
                inv.setItem(guiSlot, buildShopOfferDisplay(category, offer, player, en));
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

    private ItemStack buildShopOfferDisplay(ShopCategory category, ShopOffer offer, Player player, boolean en) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        int basePrice = offer.getPrice();
        int marketDelta = plugin.getMarketManager().getMarketDeltaPercent(category, offer.getOfferId());
        int finalPrice = plugin.getMarketManager().getEffectiveBuyPrice(player, category, offer);
        int guildDisc = profile.isGuildRegistered() ? profile.getGuildRank().getShopDiscountPercent() : 0;

        ItemStack copy = offer.createRewardItem(en).clone();
        ItemMeta meta = copy.getItemMeta();
        if (meta != null) {
            List<Component> lore = meta.lore() != null ? new ArrayList<>(meta.lore()) : new ArrayList<>();
            lore.add(ColorUtil.toComponent(" "));
            String coinUnit = switch (offer.getCurrencyType()) {
                case CurrencyManager.GOLD -> en ? "Gold" : "Hạt Vàng";
                case CurrencyManager.SILVER -> en ? "Silver" : "Hạt Bạc";
                default -> en ? "Copper" : "Hạt Đồng";
            };
            if (finalPrice != basePrice) {
                String tag;
                if (marketDelta > 0) {
                    tag = en ? " &c(▲ +" + marketDelta + "% High Demand)" : " &c(▲ +" + marketDelta + "% Cầu cao)";
                } else if (marketDelta < 0) {
                    tag = en ? " &a(▼ " + marketDelta + "% Discount)" : " &a(▼ " + marketDelta + "% Giảm giá)";
                } else {
                    tag = " &a(-" + guildDisc + "% " + profile.getGuildRank().getBadge() + "&a)";
                }
                lore.add(ColorUtil.toComponent((en ? "&7Price: &8&m" : "&7Giá: &8&m") + basePrice + " " + coinUnit
                        + "&r &e→ &6&l" + finalPrice + " " + coinUnit + tag));
            } else {
                String trend = "";
                if (marketDelta > 0) {
                    trend = en ? " &c(▲ +" + marketDelta + "% Demand)" : " &c(▲ +" + marketDelta + "% Cầu tăng)";
                } else if (marketDelta < 0) {
                    trend = en ? " &a(▼ " + marketDelta + "% Low Demand)" : " &a(▼ " + marketDelta + "% Ít người mua)";
                }
                lore.add(ColorUtil.toComponent(formatPrice(offer.getCurrencyType(), basePrice, en) + trend));
            }
            if (guildDisc > 0 && marketDelta != 0) {
                lore.add(ColorUtil.toComponent((en ? "&7Guild Rank Bonus: &a-" : "&7Ưu đãi Hạng Hội: &a-") + guildDisc + "% " + profile.getGuildRank().getBadge()));
            }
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
        int fleshPen = plugin.getMarketManager().getSellPenaltyPercent("ROTTEN_FLESH");
        int gearPen = plugin.getMarketManager().getSellPenaltyPercent("RPG_GEAR");
        inv.setItem(22, createIcon(Material.EMERALD_BLOCK,
                en ? "&a&l✔ CONFIRM SELL ALL" : "&a&l✔ XÁC NHẬN BÁN TOÀN BỘ",
                List.of(
                        (en ? "&7• Rotten Flesh: &c1 Copper &7/ 8 items" : "&7• Thịt thối: &c1 Hạt Đồng &7/ 8 cái")
                                + (fleshPen > 0 ? " &c(-" + fleshPen + "% Cung thừa)" : " &a(Giá chuẩn)"),
                        en ? "&7• Spellbooks & Sword Skill Books: &c1 Copper &7/ book" : "&7• Sách Phép & Sách Kỹ Năng: &c1 Hạt Đồng &7/ quyển",
                        (en ? "&7• RPG Gear: &f1-7 Silver &7by rarity" : "&7• Trang bị RPG: &f1-7 Hạt Bạc &7tùy phẩm chất")
                                + (gearPen > 0 ? " &c(-" + gearPen + "% Cung thừa)" : " &a(Giá chuẩn)")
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
                ColorUtil.toComponent(en ? "&6&lSKILL STATS UPGRADE (STATS)" : "&6&lBẢNG NÂNG CẤP CHỈ SỐ (STATS)"));
        holder.setInventory(inv);

        inv.setItem(1, createIcon(Material.STONE_AXE,
                en ? "&e&l🪓 Vitality & Gathering (Points: " + profile.getSkillPoints() + ")" : "&e&l🪓 Thể Lực & Sinh Tồn (Điểm: " + profile.getSkillPoints() + ")",
                List.of(
                        (en ? "&7Current: &e" : "&7Hiện tại: &e") + profile.getHealthLevel() + "/" + maxStat,
                        en ? "&7Effect: &a+3 Max HP / level" : "&7Hiệu ứng: &a+3 Máu tối đa / cấp",
                        en ? "&e▸ Click to upgrade (1 Skill Point)" : "&e▸ Bấm để nâng cấp (1 Điểm Kỹ Năng)"
                )));
        inv.setItem(10, createIcon(Material.SHIELD,
                en ? "&9&l🛡 Defense (Mitigation)" : "&9&l🛡 Phòng Thủ (Giảm Sát Thương)",
                List.of(
                        (en ? "&7Current: &e" : "&7Hiện tại: &e") + profile.getDefenseLevel() + "/" + maxStat,
                        en ? "&7Effect: &a+1.2% Damage Reduction / level" : "&7Hiệu ứng: &a+1.2% Giảm sát thương / cấp",
                        en ? "&e▸ Click to upgrade (1 Skill Point)" : "&e▸ Bấm để nâng cấp (1 Điểm Kỹ Năng)"
                )));
        inv.setItem(19, createIcon(Material.DIAMOND_SWORD,
                en ? "&6&l⚔ Sword & Melee Mastery" : "&6&l⚔ Kiếm Thuật & Cận Chiến",
                List.of(
                        (en ? "&7Current: &e" : "&7Hiện tại: &e") + profile.getSwordLevel() + "/" + maxStat,
                        en ? "&7Effect: &a+3% Melee, +3.5% Skill DMG, -1.5% CD" : "&7Hiệu ứng: &a+3% Cận chiến, +3.5% Sát thương chiêu, -1.5% CD",
                        en ? "&e▸ Click to upgrade (1 Skill Point)" : "&e▸ Bấm để nâng cấp (1 Điểm Kỹ Năng)"
                )));
        inv.setItem(20, createIcon(Material.BOW,
                en ? "&b&l🏹 Archery & Bow Mastery" : "&b&l🏹 Xạ Thủ & Cung Nguyên Tố",
                List.of(
                        (en ? "&7Current: &e" : "&7Hiện tại: &e") + profile.getBowLevel() + "/" + maxStat,
                        en ? "&7Effect: &a+3.5% Bow DMG, -1.5% CD / level" : "&7Hiệu ứng: &a+3.5% Sát thương Cung, -1.5% CD / cấp",
                        en ? "&e▸ Click to upgrade (1 Skill Point)" : "&e▸ Bấm để nâng cấp (1 Điểm Kỹ Năng)"
                )));
        inv.setItem(18, createIcon(Material.EXPERIENCE_BOTTLE,
                en ? "&a&l✨ EXP & Mastery Progress" : "&a&l✨ Tiến Độ Kinh Nghiệm",
                List.of(
                        (en ? "&7Level: &aLv." : "&7Cấp độ: &aLv.") + profile.getLevel(),
                        (en ? "&7Skill Points: &e" : "&7Điểm kỹ năng: &e") + profile.getSkillPoints()
                )));
        inv.setItem(13, createIcon(Material.NETHER_STAR,
                en ? "&d&l🍀 Luck & Drop Rate" : "&d&l🍀 May Mắn & Rơi Đồ Hiếm",
                List.of(
                        (en ? "&7Current: &e" : "&7Hiện tại: &e") + profile.getLuckLevel() + "/" + maxStat,
                        en ? "&7Effect: &a+2% Rare Loot Chance / level" : "&7Hiệu ứng: &a+2% Tỷ lệ rơi đồ hiếm / cấp",
                        en ? "&e▸ Click to upgrade (1 Skill Point)" : "&e▸ Bấm để nâng cấp (1 Điểm Kỹ Năng)"
                )));

        int totalUpgraded = profile.getHealthLevel() + profile.getDefenseLevel()
                + profile.getSwordLevel() + profile.getBowLevel() + profile.getLuckLevel();
        int totalCap = maxStat * 5;
        int[] pinkCol = {6, 15, 24};
        for (int pSlot : pinkCol) {
            inv.setItem(pSlot, createIcon(Material.PINK_TERRACOTTA,
                    (en ? "&dProgress: &f" : "&dTiến độ: &f") + totalUpgraded + "/" + totalCap,
                    List.of(en ? "&7Total stat levels upgraded." : "&7Tổng cấp chỉ số đã nâng.")));
        }
        inv.setItem(26, createIcon(Material.BARRIER,
                en ? "&c&l[ ✖ ] Close" : "&c&l[ ✖ ] Đóng",
                List.of(en ? "&7Close this menu." : "&7Đóng giao diện.")));

        player.openInventory(inv);
    }
    public void openEnhanceGui(Player player) {
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.ENHANCE);
        Inventory inv = Bukkit.createInventory(holder, 27,
                ColorUtil.toComponent(en ? "&6&lFORGE & REPAIR" : "&6&lLÒ RÈN CƯỜNG HÓA & SỬA ĐỒ"));
        holder.setInventory(inv);

        // Row 1: Indicator icons above input slots 10, 12, 14
        inv.setItem(1, createIcon(Material.ANVIL,
                en ? "&e&l⚒ Slot 1: RPG Gear (Place Below)" : "&e&l⚒ Ô 1: Trang Bị RPG (Đặt ô dưới)",
                List.of(
                        en ? "&7Place RPG Sword, Armor or Staff in the slot below." : "&7Đặt Kiếm, Giáp hoặc Pháp Trượng vào ô trống bên dưới.",
                        en ? "&7Supports Enhance, Book Infusion & Quick Repair." : "&7Hỗ trợ Cường Hóa, Ép Sách & Sửa Đồ nhanh."
                )));
        inv.setItem(3, createIcon(Material.AMETHYST_SHARD,
                en ? "&d&l✦ Slot 2: Stone / Book (Place Below)" : "&d&l✦ Ô 2: Đá Cường Hóa / Sách (Đặt ô dưới)",
                List.of(
                        en ? "&7Place Enhance Stone, Spellbook or Sword Skill Book below." : "&7Đặt Đá Cường Hóa, Sách Phép hoặc Sách Kỹ Năng vào ô dưới."
                )));
        inv.setItem(5, createIcon(Material.BOOK,
                en ? "&6&l📖 Slot 3: Protection Charm (Optional)" : "&6&l📖 Ô 3: Bùa Bảo Hộ (Tùy chọn)",
                List.of(
                        en ? "&7Place Protection Charm in the slot below to prevent breaking." : "&7Đặt Bùa Bảo Hộ vào ô trống bên dưới để chống vỡ trang bị."
                )));

        // Row 2: Input slots 10, 12, 14 left empty (null); action buttons at 15 & 16
        inv.setItem(10, null);
        inv.setItem(12, null);
        inv.setItem(14, null);

        inv.setItem(15, createIcon(Material.LIME_CONCRETE,
                en ? "&a&l✔ CONFIRM ENHANCE / INFUSE" : "&a&l✔ XÁC NHẬN CƯỜNG HÓA / ÉP SÁCH",
                List.of(
                        en ? "&7• Sword/Armor + Stone = Upgrade +1" : "&7• Kiếm/Giáp + Đá Cường Hóa = Nâng cấp +1",
                        en ? "&7• Staff + Spellbook = Infuse Magic Spell" : "&7• Pháp Trượng + Sách Phép = Ép Phép Cổ Đại",
                        en ? "&7• Sword + Skill Book = Infuse Skill 2" : "&7• Kiếm RPG + Sách Kỹ Năng = Ép Chiêu 2",
                        en ? "&e▸ Click to forge!" : "&e▸ Bấm để rèn ngay!"
                )));
        inv.setItem(16, createIcon(Material.LIGHT_BLUE_CONCRETE,
                en ? "&b&l🔧 QUICK REPAIR (/k suado)" : "&b&l🔧 SỬA ĐỒ NHANH (/k suado)",
                List.of(
                        en ? "&7Repairs the item in Slot 1 (or held in main hand)." : "&7Sửa bền bỉ trang bị đặt ở Ô 1 (hoặc đang cầm trên tay).",
                        en ? "&e▸ Click to repair!" : "&e▸ Bấm để sửa đồ ngay!"
                )));

        // Row 3: Close button at slot 22
        inv.setItem(22, createIcon(Material.BARRIER,
                en ? "&c&l[ ✖ ] Close" : "&c&l[ ✖ ] Đóng",
                List.of(en ? "&7Close and return any placed items." : "&7Đóng giao diện và trả lại đồ đã đặt.")));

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
                ColorUtil.toComponent(en ? "&d&lRINGS & RELICS (/k nhan)" : "&d&lNHẪN & CỔ KHÍ (/k nhan)"));
        holder.setInventory(inv);

        int unlocked = Math.min(RING_GUI_SLOTS.length, profile.getUnlockedRingSlots());
        Map<Integer, ItemStack> rings = profile.getRingItems();

        for (int i = 0; i < RING_GUI_SLOTS.length; i++) {
            int guiSlot = RING_GUI_SLOTS[i];
            boolean isRelicSlot = (i >= 4);
            if (i < unlocked) {
                ItemStack equipped = rings.get(i);
                if (equipped != null && !equipped.getType().isAir()) {
                    inv.setItem(guiSlot, equipped.clone());
                } else if (isRelicSlot) {
                    inv.setItem(guiSlot, createIcon(Material.DARK_PRISMARINE,
                            en ? "&3&l🏺 Ancient Relic Slot #" + (i - 3) + " (Empty)" : "&3&l🏺 Ô Cổ Khí #" + (i - 3) + " (Trống)",
                            List.of(
                                    en ? "&7Slot unlocked & ready." : "&7Ô cổ khí đã mở khóa.",
                                    en ? "&e▸ Click with Ring/Relic or Shift-Click from inventory!" : "&e▸ Cầm Nhẫn/Cổ Khí bấm vào hoặc Shift-Click từ túi đồ!"
                            )));
                } else {
                    inv.setItem(guiSlot, createIcon(Material.LIME_CONCRETE,
                            en ? "&a&l💍 Ring Slot #" + (i + 1) + " (Empty)" : "&a&l💍 Ô Nhẫn #" + (i + 1) + " (Trống)",
                            List.of(
                                    en ? "&7Slot unlocked & ready." : "&7Ô nhẫn đã mở khóa.",
                                    en ? "&e▸ Click with Ring/Relic or Shift-Click from inventory!" : "&e▸ Cầm Nhẫn/Cổ Khí bấm vào hoặc Shift-Click từ túi đồ!"
                            )));
                }
            } else {
                Material lockMat = isRelicSlot ? Material.DARK_PRISMARINE : Material.RED_TERRACOTTA;
                String lockTitle = isRelicSlot
                        ? (en ? "&c🔒 Locked Relic Slot #" + (i - 3) : "&c🔒 Ô Cổ Khí Đang Khóa #" + (i - 3))
                        : (en ? "&c🔒 Locked Ring Slot #" + (i + 1) : "&c🔒 Ô Nhẫn Đang Khóa #" + (i + 1));
                inv.setItem(guiSlot, createIcon(lockMat, lockTitle,
                        List.of(
                                en ? "&7Unlock cost: &62 Gold Coins" : "&7Phí mở khóa: &62 Hạt Vàng",
                                i == unlocked
                                        ? (en ? "&e▸ Click to unlock permanently!" : "&e▸ Bấm để mở khóa vĩnh viễn!")
                                        : (en ? "&8Unlock previous slot #" + (unlocked + 1) + " first." : "&8Hãy mở khóa ô #" + (unlocked + 1) + " trước.")
                        )));
            }
        }

        inv.setItem(25, createIcon(Material.BARRIER,
                en ? "&c&l[ ✖ ] Close" : "&c&l[ ✖ ] Đóng",
                List.of(en ? "&7Close this menu." : "&7Đóng giao diện.")));

        player.openInventory(inv);
    }
    // =========================================================================
    // ADVENTURER'S GUILD GUIS (RECEPTION, BOARD, ACTIVE QUESTS)
    // =========================================================================

    public void openGuildReceptionGui(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        plugin.getGuildManager().ensureDailyBoard(profile);

        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.GUILD_RECEPTION);
        Inventory inv = Bukkit.createInventory(holder, 27,
                ColorUtil.toComponent(en ? "&6&l🏰 ADVENTURER'S GUILD RECEPTION" : "&6&l🏰 QUẦY TIẾP TÂN HỘI MẠO HIỂM"));
        holder.setInventory(inv);
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        GuildRank rank = profile.getGuildRank();

        if (!profile.isGuildRegistered()) {
            inv.setItem(10, createIcon(Material.EMERALD,
                    en ? "&a&l🪪 Register Adventurer's Card" : "&a&l🪪 Đăng Ký Thẻ Mạo Hiểm Giả",
                    List.of(
                            en ? "&7Join the Adventurer's Guild for free!" : "&7Gia nhập Hội Mạo Hiểm Giả hoàn toàn miễn phí!",
                            en ? "&7Starts at Rank &7[F] Novice" : "&7Bắt đầu từ Hạng &7[F] Tân Binh",
                            en ? "&e▸ Click to register & receive Card!" : "&e▸ Bấm để đăng ký & nhận Thẻ ngay!"
                    )));
        } else {
            inv.setItem(10, createIcon(rank.getCardMaterial(),
                    en ? "&6&l🪪 Adventurer Profile " + rank.getBadge() : "&6&l🪪 Hồ Sơ Mạo Hiểm Giả " + rank.getBadge(),
                    List.of(
                            (en ? "&7Rank: " : "&7Cấp bậc: ") + rank.getFullDisplay(en),
                            (en ? "&7Guild Fame: &e" : "&7Danh vọng: &e") + profile.getGuildFame()
                                    + (rank.next() != null ? " / " + rank.getNextRankFame() : " (MAX)"),
                            (en ? "&7Completed: &a" : "&7Đã hoàn thành: &a") + profile.getGuildQuestsCompleted(),
                            (en ? "&7Max Active Quests: &b" : "&7Nhận tối đa cùng lúc: &b") + rank.getMaxActiveQuests(),
                            (en ? "&7Shop Discount: &a-" : "&7Giảm giá Shop: &a-") + rank.getShopDiscountPercent() + "%",
                            en ? "&e▸ Click to refresh / re-issue Card" : "&e▸ Bấm để cấp lại / cập nhật Thẻ"
                    )));
        }

        inv.setItem(12, createIcon(Material.OAK_SIGN,
                en ? "&e&l📜 Guild Quest Board (100+ Quests)" : "&e&l📜 Bảng Ủy Thác Hội (100+ Nhiệm Vụ)",
                List.of(
                        en ? "&7Browse 12 rotating world commissions" : "&7Xem 12 tờ ủy thác thế giới xoay tua",
                        en ? "&7matched to your Adventurer Rank." : "&7phù hợp với cấp bậc Mạo Hiểm Giả của bạn.",
                        (en ? "&7Next Auto-Refresh: &b" : "&7Tự làm mới sau: &b") + plugin.getGuildManager().getFormattedBoardRefresh(profile),
                        en ? "&a▸ Click to open Quest Board" : "&a▸ Bấm để mở Bảng Ủy Thác"
                )));

        inv.setItem(14, createIcon(Material.WRITABLE_BOOK,
                en ? "&b&l📋 Report / Active Commissions" : "&b&l📋 Báo Cáo & Nhiệm Vụ Đang Nhận",
                List.of(
                        (en ? "&7Active: &e" : "&7Đang nhận: &e") + profile.getActiveGuildQuests().size() + "/" + rank.getMaxActiveQuests(),
                        en ? "&7Deliver items, report completed hunts," : "&7Giao nộp vật phẩm, báo cáo hoàn thành",
                        en ? "&7or abandon unwanted quests." : "&7để lĩnh thưởng hoặc hủy bớt nhiệm vụ.",
                        en ? "&a▸ Click to report & claim rewards" : "&a▸ Bấm để báo cáo & nhận thưởng"
                )));

        List<String> promoLore = new ArrayList<>();
        if (rank.next() == null) {
            promoLore.add(en ? "&6You are a Guild Legend [S]!" : "&6Bạn đã đạt đỉnh cao Huyền Thoại [S]!");
        } else if (profile.getActivePromotionQuestId() != null) {
            GuildQuest exam = plugin.getGuildManager().getQuestCatalog().getById(profile.getActivePromotionQuestId());
            if (exam != null) {
                int cur = exam.getType() == GuildQuestType.DELIVER_ITEM
                        ? plugin.getGuildManager().countDeliveryItems(player, exam.getTargetKey())
                        : profile.getPromotionProgress();
                promoLore.add("&e" + exam.getName(en));
                promoLore.add("&7" + exam.getDescription(en));
                promoLore.add((en ? "&7Progress: &a" : "&7Tiến độ: &a") + cur + "/" + exam.getRequiredAmount());
                promoLore.add(en ? "&6▸ Click to complete & ascend!" : "&6▸ Bấm để nộp bài thi & Thăng Hạng!");
            }
        } else {
            promoLore.add((en ? "&7Next Rank: " : "&7Hạng kế tiếp: ") + rank.next().getFullDisplay(en));
            promoLore.add((en ? "&7Fame Required: &e" : "&7Danh vọng cần: &e") + profile.getGuildFame() + "/" + rank.getNextRankFame());
            if (profile.getGuildFame() >= rank.getNextRankFame()) {
                promoLore.add(en ? "&a✔ Ready! Click to start Promotion Exam!" : "&a✔ Đủ điều kiện! Bấm để nhận Bài Thi!");
            } else {
                promoLore.add(en ? "&cComplete more commissions to earn Fame." : "&cHãy làm thêm ủy thác để tích Danh Vọng.");
            }
        }
        inv.setItem(16, createIcon(Material.NETHER_STAR,
                en ? "&6&l★ Rank Promotion Exam" : "&6&l★ Bài Thi Thăng Hạng",
                promoLore));

        inv.setItem(22, createIcon(Material.BOOK,
                en ? "&d&l✦ Milestone Bonus Quests" : "&d&l✦ Nhiệm Vụ Cột Mốc Cổ Điển",
                List.of(
                        en ? "&7View classic starter milestone quests." : "&7Xem 2 nhiệm vụ cột mốc cơ bản.",
                        en ? "&e▸ Click to open" : "&e▸ Bấm để mở"
                )));

        player.openInventory(inv);
    }

    public void openGuildBoardGui(Player player, int page) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        plugin.getGuildManager().ensureDailyBoard(profile);

        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.GUILD_BOARD, null, page);
        Inventory inv = Bukkit.createInventory(holder, 54,
                ColorUtil.toComponent(en ? "&e&l📜 GUILD QUEST BOARD " + profile.getGuildRank().getBadge()
                        : "&e&l📜 BẢNG ỦY THÁC HỘI " + profile.getGuildRank().getBadge()));
        holder.setInventory(inv);
        fillBackground(inv, Material.BLACK_STAINED_GLASS_PANE);

        List<String> boardIds = profile.getBoardQuestIds();
        int[] slots = {
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34
        };

        for (int i = 0; i < Math.min(boardIds.size(), slots.length); i++) {
            String qid = boardIds.get(i);
            GuildQuest q = plugin.getGuildManager().getQuestCatalog().getById(qid);
            if (q == null) continue;
            boolean accepted = profile.getActiveGuildQuests().containsKey(qid);
            GuildReward rew = plugin.getGuildManager().getRewardCatalog().getById(q.getRewardId());
            List<String> lore = new ArrayList<>();
            lore.add("&8&m-------------------------");
            lore.add((en ? "&7Category: &b" : "&7Loại: &b") + q.getType().getLabel(en));
            lore.add((en ? "&7Min Rank: " : "&7Yêu cầu Hạng: ") + q.getMinRank().getBadge());
            lore.add("&f" + q.getDescription(en));
            lore.add("&8&m-------------------------");
            lore.add((en ? "&7Rewards: &e+" : "&7Thưởng: &e+") + q.getFameReward() + (en ? " Fame, +" : " Danh Vọng, +") + (int) q.getExpReward() + " EXP");
            if (rew != null) lore.add((en ? "&7Item: " : "&7Vật phẩm: ") + rew.getLabel(en));
            lore.add(" ");
            lore.add(accepted
                    ? (en ? "&a✔ Already Accepted (Check Active Quests)" : "&a✔ Đã nhận (Vào mục Đang Nhận để báo cáo)")
                    : (en ? "&e▸ Click to accept this commission!" : "&e▸ Bấm để nhận ủy thác này!"));

            ItemStack icon = createIcon(q.getIcon(), q.getMinRank().getBadge() + " &e" + q.getName(en), lore);
            ItemMeta meta = icon.getItemMeta();
            if (meta != null) {
                meta.getPersistentDataContainer().set(plugin.getKeys().guildQuestId, PersistentDataType.STRING, q.getId());
                icon.setItemMeta(meta);
            }
            inv.setItem(slots[i], icon);
        }

        inv.setItem(45, createIcon(Material.ARROW,
                en ? "&e◀ Back to Reception" : "&e◀ Quay Lại Quầy Tiếp Tân",
                List.of(en ? "&7Return to Guild Reception." : "&7Về Quầy Tiếp Tân Hội.")));

        inv.setItem(48, createIcon(Material.WRITABLE_BOOK,
                en ? "&b&l📋 Active Commissions (" + profile.getActiveGuildQuests().size() + "/" + profile.getGuildRank().getMaxActiveQuests() + ")"
                        : "&b&l📋 Nhiệm Vụ Đang Nhận (" + profile.getActiveGuildQuests().size() + "/" + profile.getGuildRank().getMaxActiveQuests() + ")",
                List.of(en ? "&e▸ Click to report or abandon" : "&e▸ Bấm để báo cáo hoặc hủy nhiệm vụ")));

        int rerollCost = plugin.getConfig().getInt("guild.reroll-cost-silver", 2);
        long todayKey = System.currentTimeMillis() / 86_400_000L;
        boolean freeAvail = profile.getGuildRank().hasFreeDailyReroll() && profile.getFreeRerollDayKey() < todayKey;
        inv.setItem(50, createIcon(Material.CLOCK,
                en ? "&6&l🔄 Refresh Quest Board" : "&6&l🔄 Đổi Mới Bảng Ủy Thác",
                List.of(
                        (en ? "&7Auto-refresh in: &b" : "&7Tự làm mới sau: &b") + plugin.getGuildManager().getFormattedBoardRefresh(profile),
                        freeAvail
                                ? (en ? "&aFree daily refresh available (Rank A+)" : "&aMiễn phí 1 lượt hôm nay (Hạng A+)")
                                : (en ? "&7Cost: &f" + rerollCost + " Silver Coins" : "&7Chi phí: &f" + rerollCost + " Hạt Bạc"),
                        en ? "&e▸ Click to roll 12 new commissions!" : "&e▸ Bấm để đổi 12 nhiệm vụ mới!"
                )));

        inv.setItem(53, createBalanceIcon(player, en));
        player.openInventory(inv);
    }

    public void openGuildActiveGui(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();

        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.GUILD_ACTIVE);
        Inventory inv = Bukkit.createInventory(holder, 27,
                ColorUtil.toComponent(en ? "&b&l📋 ACTIVE COMMISSIONS " + profile.getGuildRank().getBadge()
                        : "&b&l📋 ỦY THÁC ĐANG NHẬN " + profile.getGuildRank().getBadge()));
        holder.setInventory(inv);
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        int[] activeSlots = {10, 11, 12, 13, 14};
        int idx = 0;
        for (Map.Entry<String, Integer> entry : profile.getActiveGuildQuests().entrySet()) {
            if (idx >= activeSlots.length) break;
            GuildQuest q = plugin.getGuildManager().getQuestCatalog().getById(entry.getKey());
            if (q == null) continue;
            int cur = q.getType() == GuildQuestType.DELIVER_ITEM
                    ? plugin.getGuildManager().countDeliveryItems(player, q.getTargetKey())
                    : entry.getValue();
            boolean ready = cur >= q.getRequiredAmount();
            GuildReward rew = plugin.getGuildManager().getRewardCatalog().getById(q.getRewardId());

            List<String> lore = new ArrayList<>();
            lore.add("&8&m-------------------------");
            lore.add("&f" + q.getDescription(en));
            lore.add((en ? "&7Progress: " : "&7Tiến độ: ") + (ready ? "&a&l" : "&e") + cur + "/" + q.getRequiredAmount());
            lore.add((en ? "&7Rewards: &e+" : "&7Thưởng: &e+") + q.getFameReward() + (en ? " Fame, +" : " Danh Vọng, +") + (int) q.getExpReward() + " EXP");
            if (rew != null) lore.add((en ? "&7Item: " : "&7Vật phẩm: ") + rew.getLabel(en));
            lore.add("&8&m-------------------------");
            lore.add(ready
                    ? (en ? "&a&l▸ Left-Click to REPORT & CLAIM!" : "&a&l▸ Chuột Trái để BÁO CÁO & NHẬN THƯỞNG!")
                    : (en ? "&7Left-Click: Check / Deliver items" : "&7Chuột Trái: Kiểm tra / Giao nộp vật phẩm"));
            lore.add(en ? "&c▸ Shift-Click to ABANDON quest" : "&c▸ Shift + Click để HỦY nhiệm vụ");

            ItemStack icon = createIcon(ready ? Material.LIME_CONCRETE : q.getIcon(),
                    q.getMinRank().getBadge() + " &e" + q.getName(en), lore);
            ItemMeta meta = icon.getItemMeta();
            if (meta != null) {
                meta.getPersistentDataContainer().set(plugin.getKeys().guildQuestId, PersistentDataType.STRING, q.getId());
                icon.setItemMeta(meta);
            }
            inv.setItem(activeSlots[idx++], icon);
        }

        if (profile.getActivePromotionQuestId() != null) {
            GuildQuest exam = plugin.getGuildManager().getQuestCatalog().getById(profile.getActivePromotionQuestId());
            if (exam != null) {
                int cur = exam.getType() == GuildQuestType.DELIVER_ITEM
                        ? plugin.getGuildManager().countDeliveryItems(player, exam.getTargetKey())
                        : profile.getPromotionProgress();
                boolean ready = cur >= exam.getRequiredAmount();
                inv.setItem(16, createIcon(Material.NETHER_STAR,
                        "&6&l★ " + exam.getName(en),
                        List.of(
                                "&f" + exam.getDescription(en),
                                (en ? "&7Progress: " : "&7Tiến độ: ") + (ready ? "&a&l" : "&e") + cur + "/" + exam.getRequiredAmount(),
                                ready
                                        ? (en ? "&a▸ Click to complete & ascend!" : "&a▸ Bấm để nộp bài thi & Thăng Hạng!")
                                        : (en ? "&7Complete this exam to rank up." : "&7Hoàn thành để thăng bậc Hội.")
                        )));
            }
        }

        inv.setItem(21, createIcon(Material.ARROW,
                en ? "&e◀ Back to Reception" : "&e◀ Về Quầy Tiếp Tân",
                List.of(en ? "&7Return to Guild Reception." : "&7Quay lại Quầy Tiếp Tân Hội.")));
        inv.setItem(23, createIcon(Material.OAK_SIGN,
                en ? "&e&l📜 Open Quest Board" : "&e&l📜 Mở Bảng Ủy Thác",
                List.of(en ? "&7Accept new world commissions." : "&7Nhận thêm nhiệm vụ thế giới.")));

        player.openInventory(inv);
    }
}
