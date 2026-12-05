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
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.enchantments.Enchantment;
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

    // Exact 2.6.0 slot mapping for /k nhan
    public static final int[] RING_GUI_SLOTS = {10, 11, 12, 13};
    public static final int[] RING_UNLOCK_BUTTON_SLOTS = {20, 21, 22};
    public static final int[] RING_UNLOCK_REQ_LEVEL = {1, 15, 35, 60};
    public static final int[] RING_UNLOCK_REQ_POINTS = {0, 2, 4, 6};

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
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createGlowingIcon(Material mat, String name, List<String> lore) {
        ItemStack item = createIcon(mat, name, lore);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            Enchantment unb = CompatUtil.resolveEnchantment("unbreaking");
            if (unb != null) {
                meta.addEnchant(unb, 1, true);
            }
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS, ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
            item.setItemMeta(meta);
        }
        return item;
    }

    private String formatClean(double val) {
        if (Math.abs(val - Math.rint(val)) < 1e-6) {
            return String.valueOf((long) Math.rint(val));
        }
        return String.format("%.1f", val);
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
        int sp = profile.getSkillPoints();
        int maxStat = plugin.getPlayerDataManager().getMaxStatLevel();

        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.SKILL);
        Inventory inv = Bukkit.createInventory(holder, 45,
                ColorUtil.toComponent(en ? "&6&lSKILL STATS UPGRADE (STATS)" : "&6&lBẢNG NÂNG CẤP CHỈ SỐ (STATS)"));
        holder.setInventory(inv);
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        double hpPerLvl = plugin.getConfig().getDouble("leveling.health-per-stat-level", 3.0);
        double defPerLvl = plugin.getConfig().getDouble("leveling.defense-reduction-per-stat-level", 1.2);
        double meleePerLvl = plugin.getConfig().getDouble("leveling.melee-damage-per-stat-level", 3.0);
        double swordSkillPerLvl = plugin.getConfig().getDouble("leveling.sword-skill-damage-per-stat-level", 3.5);
        double swordCdrPerLvl = plugin.getConfig().getDouble("leveling.sword-cdr-per-stat-level", 1.5);
        double bowPerLvl = plugin.getConfig().getDouble("leveling.bow-damage-per-stat-level", 3.5);
        double bowCdrPerLvl = plugin.getConfig().getDouble("leveling.bow-cdr-per-stat-level", 1.5);
        double luckPerLvl = plugin.getConfig().getDouble("leveling.luck-percent-per-stat-level", 2.0);

        // Row 0: Vitality (Slot 2 = IRON_AXE, Bar 3..5, Button 6)
        renderBloxStatRow(inv, 0, Material.IRON_AXE,
                en ? "&c&l[1] VITALITY (MAX HEALTH)" : "&c&l[1] THỂ LỰC & SINH TỒN (HP)",
                profile.getHealthLevel(), maxStat, sp,
                List.of(
                        en ? "&7• &fEffect: &fIncreases Max HP permanently" : "&7• &fTác dụng: &fTăng Máu tối đa vĩnh viễn",
                        (en ? "&7• &fPer level: &c+" : "&7• &fMỗi cấp: &c+") + formatClean(hpPerLvl) + " HP",
                        (en ? "&7• &fTotal bonus: &c+" : "&7• &fTổng đang cộng: &c+") + formatClean(profile.getHealthLevel() * hpPerLvl) + " HP"
                ), 6, en);

        // Row 1: Defense (Slot 11 = SHIELD, Bar 12..14, Button 15)
        renderBloxStatRow(inv, 1, Material.SHIELD,
                en ? "&a&l[2] DEFENSE (MITIGATION)" : "&a&l[2] PHÒNG THỦ (DEFENSE)",
                profile.getDefenseLevel(), maxStat, sp,
                List.of(
                        en ? "&7• &fEffect: &fReduces all incoming damage" : "&7• &fTác dụng: &fGiảm sát thương nhận vào",
                        (en ? "&7• &fPer level: &a-" : "&7• &fMỗi cấp: &a-") + formatClean(defPerLvl) + (en ? "% DMG taken" : "% ST nhận"),
                        (en ? "&7• &fTotal bonus: &a-" : "&7• &fTổng đang cộng: &a-") + formatClean(profile.getDefenseLevel() * defPerLvl) + (en ? "% DMG taken" : "% ST nhận")
                ), 15, en);

        // Row 2: Sword Mastery (Slot 20 = DIAMOND_SWORD, Bar 21..23, Button 24)
        renderBloxStatRow(inv, 2, Material.DIAMOND_SWORD,
                en ? "&e&l[3] SWORD MASTERY (SWORD)" : "&e&l[3] KIẾM THUẬT (SWORD)",
                profile.getSwordLevel(), maxStat, sp,
                List.of(
                        en ? "&7• &fEffect: &fBoosts melee, sword skills & CDR" : "&7• &fTác dụng: &fTăng sát thương cận chiến, kỹ năng kiếm & giảm hồi chiêu",
                        (en ? "&7• &fPer level: &c+" : "&7• &fMỗi cấp: &c+") + formatClean(meleePerLvl) + "% &8| &d+" + formatClean(swordSkillPerLvl) + "% Skill &8| &e-" + formatClean(swordCdrPerLvl) + "% CD",
                        (en ? "&7• &fTotal bonus: &c+" : "&7• &fTổng đang cộng: &c+") + formatClean(profile.getSwordLevel() * meleePerLvl) + "% &8| &d+" + formatClean(profile.getSwordLevel() * swordSkillPerLvl) + "% &8| &e-" + formatClean(profile.getSwordLevel() * swordCdrPerLvl) + "% CD"
                ), 24, en);

        // Row 3: Archery / Bow (Slot 29 = BOW, Bar 30..32, Button 33)
        renderBloxStatRow(inv, 3, Material.BOW,
                en ? "&b&l[4] ARCHERY / RANGED (BOW)" : "&b&l[4] CUNG / TẦM XA (BOW)",
                profile.getBowLevel(), maxStat, sp,
                List.of(
                        en ? "&7• &fEffect: &fBoosts Elemental Bow DMG & CDR" : "&7• &fTác dụng: &fTăng sát thương 6 Cung Nguyên Tố & giảm hồi chiêu",
                        (en ? "&7• &fPer level: &b+" : "&7• &fMỗi cấp: &b+") + formatClean(bowPerLvl) + (en ? "% Bow DMG &8| &e-" : "% ST Cung &8| &e-") + formatClean(bowCdrPerLvl) + "% CD",
                        (en ? "&7• &fTotal bonus: &b+" : "&7• &fTổng đang cộng: &b+") + formatClean(profile.getBowLevel() * bowPerLvl) + "% &8| &e-" + formatClean(profile.getBowLevel() * bowCdrPerLvl) + "% CD"
                ), 33, en);

        // Row 4: Luck & Drop Rate (Slot 38 = NETHER_STAR, Bar 39..41, Button 42)
        renderBloxStatRow(inv, 4, Material.NETHER_STAR,
                en ? "&d&l[5] LUCK & RARE DROPS" : "&d&l[5] MAY MẮN & RƠI ĐỒ HIẾM",
                profile.getLuckLevel(), maxStat, sp,
                List.of(
                        en ? "&7• &fEffect: &fIncreases rare drop & boss loot rate" : "&7• &fTác dụng: &fTăng tỉ lệ rơi đồ hiếm & kho báu Boss",
                        (en ? "&7• &fPer level: &a+" : "&7• &fMỗi cấp: &a+") + formatClean(luckPerLvl) + (en ? "% Luck" : "% May Mắn"),
                        (en ? "&7• &fTotal bonus: &a+" : "&7• &fTổng đang cộng: &a+") + formatClean(profile.getLuckLevel() * luckPerLvl) + (en ? "% Luck" : "% May Mắn")
                ), 42, en);

        // Slot 36: Skill Points Info Bottle (glowing)
        inv.setItem(36, createGlowingIcon(Material.EXPERIENCE_BOTTLE,
                (en ? "&b&lAVAILABLE SKILL POINTS: &e&l" : "&b&lĐIỂM KỸ NĂNG HIỆN CÓ: &e&l") + sp,
                List.of(
                        "&8&m─────────────────────",
                        (en ? "&7• &fCharacter Level: &aLv." : "&7• &fCấp độ nhân vật: &aLv.") + profile.getLevel() + "/" + plugin.getPlayerDataManager().getMaxLevel(),
                        (en ? "&7• &fAvailable Points: &b" : "&7• &fĐiểm khả dụng: &b") + sp + (en ? " pts" : " điểm"),
                        en ? "&7• &fClick the &a&l[ + ] &7button on each row" : "&7• &fBấm vào nút &a&l[ + ] &7bên phải mỗi hàng",
                        en ? "&7  to allocate your stat points!" : "&7  để phân phối điểm nâng cấp!",
                        "&8&m─────────────────────"
                )));

        // Slot 44: Close Barrier
        inv.setItem(44, createIcon(Material.BARRIER,
                en ? "&c&lCLOSE" : "&c&lĐÓNG BẢNG",
                List.of(en ? "&7Click to exit" : "&7Nhấp để thoát")));

        player.openInventory(inv);
    }

    private void renderBloxStatRow(
            Inventory inv,
            int row,
            Material iconMat,
            String title,
            int curLvl,
            int maxLvl,
            int skillPoints,
            List<String> details,
            int btnSlot,
            boolean en
    ) {
        int base = row * 9;
        boolean maxed = curLvl >= maxLvl;

        List<String> iconLore = new ArrayList<>();
        iconLore.add("&8&m──────────────────────────");
        iconLore.add((en ? "&7Branch Level: &e" : "&7Cấp nhánh: &e") + curLvl + "/" + maxLvl);
        iconLore.addAll(details);
        iconLore.add("&8&m──────────────────────────");

        inv.setItem(base + 2, maxed
                ? createGlowingIcon(Material.GOLD_BLOCK, title, iconLore)
                : createIcon(iconMat, title, iconLore));

        int filledPanes = (int) Math.round(((double) curLvl / Math.max(1, maxLvl)) * 3.0);
        for (int i = 0; i < 3; i++) {
            Material barMat = i < filledPanes ? Material.YELLOW_STAINED_GLASS_PANE : Material.BLACK_STAINED_GLASS_PANE;
            inv.setItem(base + 3 + i, createIcon(barMat,
                    (en ? "&eProgress: &f" : "&eTiến độ: &f") + curLvl + "/" + maxLvl,
                    List.of()));
        }

        List<String> btnLore = new ArrayList<>();
        btnLore.add("&8&m──────────────────────────");
        btnLore.add((en ? "&7Current Level: &e" : "&7Cấp hiện tại: &e") + curLvl + "/" + maxLvl);
        btnLore.addAll(details);
        btnLore.add("&8&m──────────────────────────");

        if (maxed) {
            btnLore.add(en ? "&6&l✔ MAX LEVEL REACHED" : "&6&l✔ ĐÃ ĐẠT CẤP TỐI ĐA");
            inv.setItem(btnSlot, createGlowingIcon(Material.ORANGE_STAINED_GLASS_PANE, "&6&l[ MAX ]", btnLore));
        } else {
            btnLore.add(en ? "&7Cost: &b1 Skill Point" : "&7Chi phí: &b1 Điểm Kỹ Năng");
            btnLore.add(skillPoints > 0
                    ? (en ? "&a▸ Click [ + ] to upgrade (+1)!" : "&a▸ Nhấp chuột vào [ + ] để cộng +1 cấp!")
                    : (en ? "&c✖ Not enough Skill Points!" : "&c✖ Bạn chưa đủ Điểm Kỹ Năng!"));
            Material paneMat = skillPoints > 0 ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE;
            String btnTitle = skillPoints > 0
                    ? (en ? "&a&l[ + ] UPGRADE (+1)" : "&a&l[ + ] NÂNG CẤP (+1)")
                    : (en ? "&c&l[ + ] NO POINTS" : "&c&l[ + ] THIẾU ĐIỂM");
            inv.setItem(btnSlot, skillPoints > 0
                    ? createGlowingIcon(paneMat, btnTitle, btnLore)
                    : createIcon(paneMat, btnTitle, btnLore));
        }
    }

    public void openEnhanceGui(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.ENHANCE);
        Inventory inv = Bukkit.createInventory(holder, 27,
                ColorUtil.toComponent(en ? "&6&lFORGE & REPAIR" : "&6&lLÒ RÈN CƯỜNG HÓA & SỬA ĐỒ"));
        holder.setInventory(inv);
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        // Row 1: Exact 2.6.0 indicator icons at slots 2, 4, 6
        inv.setItem(2, createIcon(Material.ANVIL,
                en ? "&e&lGEAR SLOT (BELOW)" : "&e&lÔ TRANG BỊ (BÊN DƯỚI)",
                List.of(
                        en ? "&7Place an &6RPG Weapon, Armor &7or &dStaff" : "&7Đặt &6Vũ Khí, &bGiáp RPG &7hoặc &dPháp Trượng",
                        en ? "&7into the empty slot directly below to" : "&7vào ô trống ngay phía dưới để Cường Hóa,",
                        en ? "&7Enhance, Infuse Books or Repair." : "&7Ép Sách Kỹ Năng/Phép hoặc Sửa Chữa."
                )));
        inv.setItem(4, createIcon(Material.AMETHYST_SHARD,
                en ? "&d&lMATERIAL / BOOK / CHARM (BELOW)" : "&d&lÔ NGUYÊN LIỆU / SÁCH / BÙA (BÊN DƯỚI)",
                List.of(
                        en ? "&7Place into the empty slot below:" : "&7Có thể đặt vào ô trống phía dưới:",
                        en ? "&7• &dEnhance Stone &7(instead of 1 Skill Point)" : "&7• &dĐá Cường Hóa Vũ Khí &7(thay Điểm Kỹ Năng)",
                        en ? "&7• &bSpellbook / Sword Skill Book &7(infuse)" : "&7• &bSách Phép / Sách Kỹ Năng Kiếm &7(ép chiêu)",
                        en ? "&7• &eProtection Charm &7(100% break protection)" : "&7• &eBùa Bảo Hộ Cường Hóa &7(chống vỡ đồ 100%)"
                )));
        inv.setItem(6, createIcon(Material.BOOK,
                en ? "&c&lFORGE & REPAIR RULES" : "&c&lQUY TẮC RÈN & SỬA CHỮA",
                List.of(
                        "&8&m─────────────────────",
                        (en ? "&7• &fYour Skill Points: &b" : "&7• &fĐiểm kỹ năng của bạn: &b") + profile.getSkillPoints(),
                        en ? "&7• &aEnhance [+]: &fBoosts stats & upgrades Rarity." : "&7• &aCường hóa [+]: &fTăng chỉ số & thăng Phẩm chất.",
                        en ? "&7  Break chance: +0→+1: &e1%&7, +1→+2: &e5%&7, +2→+3: &e10%..." : "&7  Tỉ lệ vỡ: +0→+1: &e1%&7, +1→+2: &e5%&7, +2→+3: &e10%...",
                        en ? "&7• &bInfuse: &fStaff + Spellbook / Sword + Skill Book." : "&7• &bÉp Sách: &fPháp Trượng + Sách Phép / Kiếm + Sách Kiếm.",
                        en ? "&7• &bRepair [⚒]: &fRestores &a100% durability &fsafely." : "&7• &bSửa chữa [⚒]: &fPhục hồi &a100% độ bền &fan toàn.",
                        en ? "&7• &eUse Protection Charm to prevent breaking 100%!" : "&7• &eDùng Bùa Bảo Hộ để chống vỡ nát 100%!",
                        "&8&m─────────────────────"
                )));

        // Row 2: Exact 2.6.0 input slots 11 & 13 (empty), action buttons 15 & 16
        inv.setItem(11, null);
        inv.setItem(13, null);

        inv.setItem(15, createGlowingIcon(Material.LIME_CONCRETE,
                en ? "&a&l[+] ENHANCE / INFUSE NOW" : "&a&l[+] TIẾN HÀNH CƯỜNG HÓA",
                List.of(
                        en ? "&7Place Gear in left slot and Stone/Book/Charm" : "&7Đặt Kiếm/Giáp/Trượng vào ô trái và Đá/Sách/Bùa",
                        en ? "&7in center slot, then click this button!" : "&7vào ô giữa (hoặc dùng 1 Điểm Kỹ Năng), rồi bấm!",
                        "",
                        en ? "&e▸ Click to enhance / infuse!" : "&e▸ Nhấp chuột để cường hóa / ép sách!"
                )));

        inv.setItem(16, createGlowingIcon(Material.CYAN_CONCRETE,
                en ? "&b&l[⚒] REPAIR GEAR (100%)" : "&b&l[⚒] SỬA CHỮA TRANG BỊ (100%)",
                List.of(
                        "&8&m─────────────────────",
                        en ? "&7Restores &a100% max durability &7for the RPG item" : "&7Phục hồi &a100% độ bền tối đa &7cho trang bị RPG",
                        en ? "&7placed in the left slot (or held in main hand)." : "&7đặt ở ô bên trái (hoặc đang cầm trên tay).",
                        "&8&m─────────────────────",
                        en ? "&b▸ Click to repair now!" : "&b▸ Nhấp chuột để sửa chữa ngay!"
                )));

        // Row 3: Exact 2.6.0 Close button at slot 22
        inv.setItem(22, createIcon(Material.BARRIER,
                en ? "&c&lCLOSE FORGE" : "&c&lĐÓNG LÒ RÈN",
                List.of(en ? "&7Return placed items & exit" : "&7Trả lại đồ đang đặt & thoát")));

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
        fillBackground(inv, Material.GRAY_STAINED_GLASS_PANE);

        int unlocked = Math.max(1, Math.min(RING_GUI_SLOTS.length, profile.getUnlockedRingSlots()));
        int level = profile.getLevel();
        int sp = profile.getSkillPoints();
        Map<Integer, ItemStack> rings = profile.getRingItems();

        // Row 2: 4 Ring / Relic slots at 10, 11, 12, 13
        for (int i = 0; i < RING_GUI_SLOTS.length; i++) {
            int guiSlot = RING_GUI_SLOTS[i];
            int reqLv = RING_UNLOCK_REQ_LEVEL[i];
            int reqPts = RING_UNLOCK_REQ_POINTS[i];
            boolean isUnlocked = i < unlocked;

            if (!isUnlocked) {
                boolean canUnlock = (i == unlocked) && level >= reqLv && sp >= reqPts;
                inv.setItem(guiSlot, createIcon(Material.RED_STAINED_GLASS_PANE,
                        en ? "&c&lLOCKED SLOT #" + (i + 1) : "&c&lÔ NHẪN #" + (i + 1) + " (CHƯA MỞ)",
                        List.of(
                                en ? "&7Requires: &eLv." + reqLv + " &7+ &b" + reqPts + " Stat Points"
                                   : "&7Yêu cầu: &eLv." + reqLv + " &7+ &b" + reqPts + " Điểm Kỹ Năng",
                                canUnlock
                                        ? (en ? "&a▸ Click directly here to unlock now!" : "&a▸ Bấm trực tiếp vào ô này để mở khóa ngay!")
                                        : (en ? "&7Unlock here or below once eligible." : "&7Đủ điều kiện có thể bấm trực tiếp để mở khóa.")
                        )));
            } else {
                ItemStack equipped = rings.get(i);
                if (equipped != null && !equipped.getType().isAir()) {
                    inv.setItem(guiSlot, equipped.clone());
                } else {
                    inv.setItem(guiSlot, createGlowingIcon(Material.LIME_STAINED_GLASS_PANE,
                            en ? "&a&lEMPTY RING SLOT #" + (i + 1) : "&a&lÔ NHẪN #" + (i + 1) + " (TRỐNG)",
                            List.of(
                                    en ? "&7Click a Ring/Relic/Accessory below to auto-equip"
                                       : "&7Bấm vào Nhẫn/Cổ Khí/Phụ Kiện ở túi để đeo ngay",
                                    en ? "&7or drag & drop it directly into this slot."
                                       : "&7hoặc cầm & bấm trực tiếp vào ô trống này."
                            )));
                }
            }
        }

        // Row 3: 3 Unlock buttons at slots 20, 21, 22 (for slots #2, #3, #4)
        for (int idx = 1; idx <= 3; idx++) {
            int btnSlot = RING_UNLOCK_BUTTON_SLOTS[idx - 1];
            int reqLv = RING_UNLOCK_REQ_LEVEL[idx];
            int reqPts = RING_UNLOCK_REQ_POINTS[idx];
            boolean isUnlocked = idx < unlocked;

            if (isUnlocked) {
                inv.setItem(btnSlot, createGlowingIcon(Material.EMERALD_BLOCK,
                        en ? "&a&l✔ SLOT #" + (idx + 1) + " UNLOCKED" : "&a&l✔ ĐÃ MỞ Ô #" + (idx + 1),
                        List.of("&7Lv." + reqLv + " &8| &b" + reqPts + " pts")));
            } else {
                boolean lvOk = level >= reqLv;
                boolean ptsOk = sp >= reqPts;
                boolean eligible = (idx == unlocked) && lvOk && ptsOk;
                Material btnMat = eligible ? Material.YELLOW_CONCRETE : Material.GRAY_CONCRETE;
                String lvStatus = lvOk ? (en ? "&aOK" : "&aĐủ") : (en ? "&cLv." + level : "&cHiện Lv." + level);
                String ptsStatus = ptsOk ? (en ? "&aOK" : "&aĐủ") : (en ? "&c" + sp : "&cCó " + sp);
                List<String> lore = List.of(
                        en ? "&7Need: &fLv." + reqLv + " &8(" + lvStatus + "&8)"
                           : "&7Cần: &fLv." + reqLv + " &8(" + lvStatus + "&8)",
                        en ? "&7Cost: &b" + reqPts + " Stat Points &8(" + ptsStatus + "&8)"
                           : "&7Tốn: &b" + reqPts + " Điểm Kỹ Năng &8(" + ptsStatus + "&8)",
                        eligible
                                ? (en ? "&a▸ Click to unlock!" : "&a▸ Nhấp để mở khóa!")
                                : (en ? "&c✖ Requirements not met" : "&c✖ Chưa đủ điều kiện")
                );
                String btnTitle = en ? "&e&lUNLOCK SLOT #" + (idx + 1) : "&e&lMỞ KHÓA Ô #" + (idx + 1);
                inv.setItem(btnSlot, eligible
                        ? createGlowingIcon(btnMat, btnTitle, lore)
                        : createIcon(btnMat, btnTitle, lore));
            }
        }

        // Slot 26: Close Barrier
        inv.setItem(26, createIcon(Material.BARRIER,
                en ? "&c&lCLOSE" : "&c&lĐÓNG BẢNG",
                List.of(en ? "&7Click to close" : "&7Nhấp để thoát")));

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
