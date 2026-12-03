package com.kwokku.rpg.gui;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.managers.CurrencyManager;
import com.kwokku.rpg.managers.LootManager;
import com.kwokku.rpg.managers.PlayerDataManager;
import com.kwokku.rpg.managers.WeaponManager;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class RpgGuiManager {

    // /skill & /nangcap
    public static final int SKILL_HEALTH_PLUS_SLOT = 12;
    public static final int SKILL_DAMAGE_PLUS_SLOT = 15;
    public static final int GUI_CLOSE_SLOT = 22;

    public static final int UPGRADE_SWORD_SLOT = 13;
    public static final int UPGRADE_PLUS_SLOT = 15;

    // /shop Main Menu (27 o chia 3 khu vuc)
    public static final int SHOP_EXCHANGE_COPPER_TO_SILVER = 1;
    public static final int SHOP_EXCHANGE_SILVER_TO_GOLD = 10;
    public static final int SHOP_EXCHANGE_GOLD_TO_SILVER = 19;
    public static final int SHOP_EXCHANGE_SILVER_TO_COPPER = 20;

    public static final int SHOP_OPEN_SELL_SLOT = 13;
    public static final int SHOP_OPEN_GEAR_SLOT = 16;

    // /shop Sell GUI (27 o: 0..17 la o bo do, 18..26 la thanh dieu khien)
    public static final int SELL_BACK_SLOT = 18;
    public static final int SELL_CONFIRM_SLOT = 22;
    public static final int SELL_CLOSE_SLOT = 26;

    // /shop Gear & Consumables GUI (27 o)
    public static final int GEAR_BUY_POTION_SLOT = 10;
    public static final int GEAR_BUY_CHARM_SLOT = 11;
    public static final int GEAR_BUY_STONE_SLOT = 12;

    public static final int GEAR_BUY_VOID_HELMET_SLOT = 13;
    public static final int GEAR_BUY_VOID_CHEST_SLOT = 14;
    public static final int GEAR_BUY_VOID_LEGS_SLOT = 15;
    public static final int GEAR_BUY_VOID_BOOTS_SLOT = 16;
    public static final int GEAR_BUY_BOSS_SWORD_SLOT = 22;
    public static final int GEAR_BACK_SLOT = 18;

    private final KwokkuRPG plugin;

    public RpgGuiManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public void openSkillGui(Player player) {
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.SKILL);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.toComponent("&6&lBẢNG NÂNG CẤP KỸ NĂNG"));
        holder.setInventory(inv);

        fillBackground(inv);

        PlayerDataManager data = plugin.getPlayerDataManager();
        PlayerProfile profile = data.getProfile(player.getUniqueId());
        int points = profile.getSkillPoints();

        int maxHealthLv = plugin.getConfig().getInt("leveling.max-health-stat-level", 20);
        int maxDamageLv = plugin.getConfig().getInt("leveling.max-damage-stat-level", 20);
        double healthPerLv = plugin.getConfig().getDouble("leveling.health-per-stat-level", 2.0);
        double damagePerLv = plugin.getConfig().getDouble("leveling.damage-percent-per-stat-level", 5.0);

        inv.setItem(4, createGuiItem(
                Material.NETHER_STAR,
                "&e&lHỒ SƠ CHIẾN BINH",
                List.of(
                        "&8&m─────────────────────",
                        "&7• &fCấp độ: &aLv." + profile.getLevel(),
                        "&7• &fĐiểm kỹ năng hiện có: &b" + points,
                        "&7• &fMáu tối đa cộng thêm: &c+" + formatClean(data.getBonusHealth(profile)) + " HP",
                        "&7• &fSát thương cộng thêm: &6+" + formatClean(data.getBonusDamagePercent(profile)) + "%",
                        "&8&m─────────────────────"
                )
        ));

        inv.setItem(11, createGuiItem(
                Material.GOLDEN_APPLE,
                "&c&lTHỂ LỰC (MÁU TỐI ĐA)",
                List.of(
                        "&7Cấp hiện tại: &e" + profile.getHealthStatLevel() + "/" + maxHealthLv,
                        "&7Hiệu quả mỗi cấp: &a+" + formatClean(healthPerLv) + " máu tối đa",
                        "&7Tổng cộng thêm: &c+" + formatClean(data.getBonusHealth(profile)) + " HP"
                )
        ));

        boolean canUpgradeHealth = points > 0 && profile.getHealthStatLevel() < maxHealthLv;
        inv.setItem(SKILL_HEALTH_PLUS_SLOT, createGuiItem(
                profile.getHealthStatLevel() >= maxHealthLv
                        ? Material.GOLD_BLOCK
                        : (canUpgradeHealth ? Material.LIME_CONCRETE : Material.RED_CONCRETE),
                profile.getHealthStatLevel() >= maxHealthLv
                        ? "&6&lĐÃ ĐẠT TỐI ĐA"
                        : "&a&l[+] NÂNG MÁU TỐI ĐA",
                profile.getHealthStatLevel() >= maxHealthLv
                        ? List.of("&7Chỉ số này đã đạt cấp tối đa.")
                        : List.of(
                                "&7Chi phí: &b1 Điểm Kỹ Năng",
                                "&7Nhận ngay: &a+" + formatClean(healthPerLv) + " Máu tối đa",
                                "",
                                canUpgradeHealth ? "&e▸ Nhấp chuột để nâng cấp!" : "&c✖ Bạn chưa đủ Điểm Kỹ Năng!"
                        )
        ));

        inv.setItem(14, createGuiItem(
                Material.BLAZE_POWDER,
                "&6&lSỨC MẠNH (SÁT THƯƠNG)",
                List.of(
                        "&7Cấp hiện tại: &e" + profile.getDamageStatLevel() + "/" + maxDamageLv,
                        "&7Hiệu quả mỗi cấp: &a+" + formatClean(damagePerLv) + "% sát thương",
                        "&7Tổng cộng thêm: &6+" + formatClean(data.getBonusDamagePercent(profile)) + "%"
                )
        ));

        boolean canUpgradeDamage = points > 0 && profile.getDamageStatLevel() < maxDamageLv;
        inv.setItem(SKILL_DAMAGE_PLUS_SLOT, createGuiItem(
                profile.getDamageStatLevel() >= maxDamageLv
                        ? Material.GOLD_BLOCK
                        : (canUpgradeDamage ? Material.LIME_CONCRETE : Material.RED_CONCRETE),
                profile.getDamageStatLevel() >= maxDamageLv
                        ? "&6&lĐÃ ĐẠT TỐI ĐA"
                        : "&a&l[+] NÂNG SÁT THƯƠNG",
                profile.getDamageStatLevel() >= maxDamageLv
                        ? List.of("&7Chỉ số này đã đạt cấp tối đa.")
                        : List.of(
                                "&7Chi phí: &b1 Điểm Kỹ Năng",
                                "&7Nhận ngay: &a+" + formatClean(damagePerLv) + "% Sát thương",
                                "",
                                canUpgradeDamage ? "&e▸ Nhấp chuột để nâng cấp!" : "&c✖ Bạn chưa đủ Điểm Kỹ Năng!"
                        )
        ));

        inv.setItem(GUI_CLOSE_SLOT, createGuiItem(Material.BARRIER, "&c&lĐÓNG BẢNG", List.of("&7Nhấp để thoát")));
        player.openInventory(inv);
    }

    public void openUpgradeGui(Player player) {
        WeaponManager weapons = plugin.getWeaponManager();
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        if (!weapons.isRpgGear(mainHand)) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cBạn phải cầm &6Vũ Khí hoặc Giáp RPG &ctrên tay chính để cường hóa!"
            ));
            return;
        }

        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.UPGRADE);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.toComponent("&6&lCƯỜNG HÓA TRANG BỊ RPG"));
        holder.setInventory(inv);

        fillBackground(inv);

        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player.getUniqueId());
        int stones = plugin.getLootManager().countEnhanceStones(player);
        int currentLevel = weapons.getEnhanceLevel(mainHand);
        int maxLevel = weapons.getMaxEnhanceLevel();
        boolean isMax = currentLevel >= maxLevel;
        boolean canEnhance = profile.getSkillPoints() >= 1 || stones >= 1;

        List<String> infoLore = new ArrayList<>();
        infoLore.add("&8&m─────────────────────");
        infoLore.add("&7• &fCấp hiện tại: &e[+" + currentLevel + "/" + maxLevel + "]");
        infoLore.add("&7• &fĐiểm kỹ năng hiện có: &b" + profile.getSkillPoints());
        infoLore.add("&7• &fĐá Cường Hóa hiện có: &d" + stones);
        infoLore.add("&8&m─────────────────────");
        infoLore.add("&eChi phí cường hóa (ưu tiên Đá trước):");
        infoLore.add("&7▸ &d1 Đá Cường Hóa &7hoặc &b1 Điểm Kỹ Năng");
        if (weapons.isRpgSword(mainHand)) {
            double addDamage = plugin.getConfig().getDouble("weapon.damage-per-enhance", 1.5);
            double addSkillDamage = plugin.getConfig().getDouble("weapon.skill-damage-per-enhance", 2.0);
            infoLore.add("&8&m─────────────────────");
            infoLore.add("&aMỗi cấp cường hóa tăng:");
            infoLore.add("&7▸ &fSát thương vật lý: &c+" + weapons.formatNumber(addDamage));
            infoLore.add("&7▸ &fSát thương kỹ năng: &d+" + weapons.formatNumber(addSkillDamage));
        } else {
            infoLore.add("&8&m─────────────────────");
            infoLore.add("&aMỗi cấp cường hóa tăng:");
            infoLore.add("&7▸ &fGiáp bảo vệ: &9+0.5");
            infoLore.add("&7▸ &fMáu tối đa: &c+2 HP");
        }

        inv.setItem(11, createGuiItem(Material.ANVIL, "&e&lTHÔNG TIN CƯỜNG HÓA", infoLore));
        inv.setItem(UPGRADE_SWORD_SLOT, mainHand.clone());

        List<String> plusLore = new ArrayList<>();
        if (isMax) {
            plusLore.add("&7Trang bị này đã đạt cấp cường hóa tối đa!");
        } else {
            plusLore.add("&7Tiêu tốn: &d1 Đá Cường Hóa &7hoặc &b1 Điểm Kỹ Năng");
            plusLore.add("&7Cấp tiếp theo: &e[+" + (currentLevel + 1) + "/" + maxLevel + "]");
            plusLore.add("");
            plusLore.add(canEnhance ? "&e▸ Nhấp chuột để cường hóa ngay!" : "&c✖ Thiếu Đá Cường Hóa & Điểm Kỹ Năng!");
        }

        inv.setItem(UPGRADE_PLUS_SLOT, createGuiItem(
                Material.LIME_CONCRETE,
                isMax ? "&6&l[MAX] ĐÃ TỐI ĐA" : "&a&l[+] CƯỜNG HÓA (+1 CẤP)",
                plusLore
        ));

        inv.setItem(GUI_CLOSE_SLOT, createGuiItem(Material.BARRIER, "&c&lĐÓNG BẢNG", List.of("&7Nhấp để thoát")));
        player.openInventory(inv);
    }

    /**
     * Menu chinh /shop 27 o chia lam 3 khu vuc ro rang.
     */
    public void openShopMainGui(Player player) {
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.SHOP_MAIN);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.toComponent("&6&lCỬA HÀNG & GIAO DỊCH RPG"));
        holder.setInventory(inv);

        fillBackground(inv);

        // Vach ngan giua 3 khu vuc (cot 3 va cot 6)
        ItemStack divider = createGuiItem(Material.BLACK_STAINED_GLASS_PANE, "&8|", List.of());
        for (int row = 0; row < 3; row++) {
            inv.setItem(row * 9 + 3, divider);
            inv.setItem(row * 9 + 6, divider);
        }

        CurrencyManager cm = plugin.getCurrencyManager();
        int copper = cm.countCoins(player, CurrencyManager.CoinType.COPPER);
        int silver = cm.countCoins(player, CurrencyManager.CoinType.SILVER);
        int gold = cm.countCoins(player, CurrencyManager.CoinType.GOLD);

        // Hien thi so du xu o o 0
        inv.setItem(0, createGlowingGuiItem(
                Material.SUNFLOWER,
                "&e&lTÚI TIỀN CỦA BẠN",
                List.of(
                        "&8&m─────────────────────",
                        "&7• &6Xu Đồng: &f" + copper,
                        "&7• &fXu Bạc: &f" + silver,
                        "&7• &e&lXu Vàng: &f" + gold,
                        "&8&m─────────────────────"
                )
        ));

        // === KHU VUC 1: DOI TIEN TE (Cot 0, 1, 2) ===
        inv.setItem(SHOP_EXCHANGE_COPPER_TO_SILVER, createGlowingGuiItem(
                Material.IRON_NUGGET,
                "&a&lĐỔI: &610 Xu Đồng &7➔ &f5 Xu Bạc",
                List.of(
                        "&7Đưa: &610 Xu Đồng",
                        "&7Nhận: &f5 Xu Bạc",
                        "",
                        copper >= 10 ? "&e▸ Nhấp để quy đổi!" : "&c✖ Bạn chưa đủ 10 Xu Đồng!"
                )
        ));

        inv.setItem(SHOP_EXCHANGE_SILVER_TO_GOLD, createGlowingGuiItem(
                Material.GOLD_INGOT,
                "&a&lĐỔI: &f5 Xu Bạc &7➔ &e&l1 Xu Vàng",
                List.of(
                        "&7Đưa: &f5 Xu Bạc",
                        "&7Nhận: &e&l1 Xu Vàng",
                        "",
                        silver >= 5 ? "&e▸ Nhấp để quy đổi!" : "&c✖ Bạn chưa đủ 5 Xu Bạc!"
                )
        ));

        inv.setItem(SHOP_EXCHANGE_GOLD_TO_SILVER, createGuiItem(
                Material.IRON_INGOT,
                "&b&lTHỐI TIỀN: &e&l1 Xu Vàng &7➔ &f5 Xu Bạc",
                List.of(
                        "&7Đưa: &e&l1 Xu Vàng",
                        "&7Nhận: &f5 Xu Bạc",
                        "",
                        gold >= 1 ? "&e▸ Nhấp để đổi tiền lẻ!" : "&c✖ Bạn chưa có Xu Vàng!"
                )
        ));

        inv.setItem(SHOP_EXCHANGE_SILVER_TO_COPPER, createGuiItem(
                Material.COPPER_INGOT,
                "&b&lTHỐI TIỀN: &f5 Xu Bạc &7➔ &610 Xu Đồng",
                List.of(
                        "&7Đưa: &f5 Xu Bạc",
                        "&7Nhận: &610 Xu Đồng",
                        "",
                        silver >= 5 ? "&e▸ Nhấp để đổi tiền lẻ!" : "&c✖ Bạn chưa đủ 5 Xu Bạc!"
                )
        ));

        // === KHU VUC 2: BAN TRANG BI ROI TU BOSS/QUAI (Cot 4, 5) ===
        inv.setItem(SHOP_OPEN_SELL_SLOT, createGlowingGuiItem(
                Material.CHEST,
                "&6&lBÁN TRANG BỊ RPG",
                List.of(
                        "&8&m─────────────────────",
                        "&7Mở kho thu mua trang bị rơi từ",
                        "&7Quái Tinh Nhuệ & Chúa Tể Cánh Cổng.",
                        "&8&m─────────────────────",
                        "&eBảng giá thu mua:",
                        "&7• &9Hiếm &7= &65 Xu Đồng",
                        "&7• &5Sử Thi &7= &f3 Xu Bạc",
                        "&7• &6&lTruyền Thuyết &7= &e&l1 Xu Vàng",
                        "&8&m─────────────────────",
                        "&a▸ Nhấp để mở rương bán đồ!"
                )
        ));

        // === KHU VUC 3: CUA HANG TRANG BI & VAT PHAM HO TRO (Cot 7, 8) ===
        inv.setItem(SHOP_OPEN_GEAR_SLOT, createGlowingGuiItem(
                Material.NETHERITE_SWORD,
                "&b&lCỬA HÀNG SĂN BOSS",
                List.of(
                        "&8&m─────────────────────",
                        "&7Mua vật phẩm hồi phục, bùa tăng sức",
                        "&7mạnh, Đá Cường Hóa, Giáp Chiến Binh",
                        "&7Hư Không & Kiếm Săn Boss.",
                        "&8&m─────────────────────",
                        "&a▸ Nhấp để vào cửa hàng!"
                )
        ));

        inv.setItem(25, createGuiItem(Material.BARRIER, "&c&lĐÓNG CỬA HÀNG", List.of("&7Nhấp để thoát")));
        player.openInventory(inv);
    }

    /**
     * Khu vuc 2: Ruong 27 o ban trang bi RPG (0..17 la khu vuc tha do, 18..26 la thanh xac nhan).
     */
    public void openShopSellGui(Player player) {
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.SHOP_SELL);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.toComponent("&6&lBÁN TRANG BỊ RPG (THẢ ĐỒ VÀO)"));
        holder.setInventory(inv);

        ItemStack barFiller = createGuiItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 18; i < 27; i++) {
            inv.setItem(i, barFiller);
        }

        inv.setItem(SELL_BACK_SLOT, createGuiItem(Material.ARROW, "&e&l◀ QUAY LẠI MENU", List.of("&7Trả lại đồ đang đặt & về /shop")));
        inv.setItem(SELL_CONFIRM_SLOT, createGlowingGuiItem(
                Material.LIME_CONCRETE,
                "&a&l✔ XÁC NHẬN BÁN TRANG BỊ",
                List.of(
                        "&8&m─────────────────────",
                        "&7Bỏ trang bị RPG vào 18 ô phía trên",
                        "&7rồi bấm nút này để nhận Xu:",
                        "&7• &9Hiếm &7= &65 Xu Đồng",
                        "&7• &5Sử Thi &7= &f3 Xu Bạc",
                        "&7• &6&lTruyền Thuyết &7= &e&l1 Xu Vàng",
                        "&8&m─────────────────────",
                        "&7(Đồ thường hoặc đồ Tân Binh sẽ tự động",
                        "&7trả lại vào túi, không bị mất)"
                )
        ));
        inv.setItem(SELL_CLOSE_SLOT, createGuiItem(Material.BARRIER, "&c&lĐÓNG RƯƠNG", List.of("&7Nhấp để thoát")));

        player.openInventory(inv);
    }

    /**
     * Khu vuc 3: Cua hang trang bi & vat pham ho tro di cong.
     */
    public void openShopGearGui(Player player) {
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.SHOP_GEAR);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.toComponent("&b&lCỬA HÀNG TRANG BỊ & HỖ TRỢ"));
        holder.setInventory(inv);

        fillBackground(inv);

        CurrencyManager cm = plugin.getCurrencyManager();
        LootManager loot = plugin.getLootManager();

        inv.setItem(4, createGlowingGuiItem(
                Material.SUNFLOWER,
                "&e&lTÚI TIỀN CỦA BẠN",
                List.of(
                        "&7• &6Xu Đồng: &f" + cm.countCoins(player, CurrencyManager.CoinType.COPPER),
                        "&7• &fXu Bạc: &f" + cm.countCoins(player, CurrencyManager.CoinType.SILVER),
                        "&7• &e&lXu Vàng: &f" + cm.countCoins(player, CurrencyManager.CoinType.GOLD)
                )
        ));

        // 3 vat pham ho tro
        inv.setItem(GEAR_BUY_POTION_SLOT, appendShopPrice(
                loot.createHealPotion(1),
                "&62 Xu Đồng"
        ));
        inv.setItem(GEAR_BUY_CHARM_SLOT, appendShopPrice(
                loot.createAttackCharm(1),
                "&f3 Xu Bạc"
        ));
        inv.setItem(GEAR_BUY_STONE_SLOT, appendShopPrice(
                loot.createEnhanceStone(1),
                "&f5 Xu Bạc"
        ));

        // Bo giap Chien Binh Hu Khong (2 - 5 Xu Vang)
        inv.setItem(GEAR_BUY_VOID_HELMET_SLOT, appendShopPrice(
                loot.createVoidWarriorHelmet(),
                "&e&l2 Xu Vàng"
        ));
        inv.setItem(GEAR_BUY_VOID_CHEST_SLOT, appendShopPrice(
                loot.createVoidWarriorChestplate(),
                "&e&l5 Xu Vàng"
        ));
        inv.setItem(GEAR_BUY_VOID_LEGS_SLOT, appendShopPrice(
                loot.createVoidWarriorLeggings(),
                "&e&l4 Xu Vàng"
        ));
        inv.setItem(GEAR_BUY_VOID_BOOTS_SLOT, appendShopPrice(
                loot.createVoidWarriorBoots(),
                "&e&l2 Xu Vàng"
        ));

        // Kiem San Boss (8 Xu Vang)
        inv.setItem(GEAR_BUY_BOSS_SWORD_SLOT, appendShopPrice(
                loot.createBossSlayerSword(),
                "&e&l8 Xu Vàng"
        ));

        inv.setItem(GEAR_BACK_SLOT, createGuiItem(Material.ARROW, "&e&l◀ QUAY LẠI MENU", List.of("&7Về menu /shop")));
        inv.setItem(26, createGuiItem(Material.BARRIER, "&c&lĐÓNG CỬA HÀNG", List.of("&7Nhấp để thoát")));

        player.openInventory(inv);
    }

    private ItemStack appendShopPrice(ItemStack item, String priceText) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            List<Component> lore = meta.hasLore() && meta.lore() != null
                    ? new ArrayList<>(meta.lore())
                    : new ArrayList<>();
            lore.add(ColorUtil.toItemComponent("&a&lGIÁ MUA: " + priceText));
            lore.add(ColorUtil.toItemComponent("&e▸ Nhấp chuột để mua ngay!"));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private void fillBackground(Inventory inv) {
        ItemStack filler = createGuiItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, filler);
        }
    }

    private ItemStack createGuiItem(Material material, String name, List<String> loreLines) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(ColorUtil.toItemComponent(name));
            if (!loreLines.isEmpty()) {
                List<Component> lore = new ArrayList<>(loreLines.size());
                for (String line : loreLines) {
                    lore.add(ColorUtil.toItemComponent(line));
                }
                meta.lore(lore);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack createGlowingGuiItem(Material material, String name, List<String> loreLines) {
        ItemStack item = createGuiItem(material, name, loreLines);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            CompatUtil.addGlow(meta);
            item.setItemMeta(meta);
        }
        return item;
    }

    private String formatClean(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.001) {
            return String.valueOf((long) Math.rint(value));
        }
        return String.format(Locale.US, "%.1f", value);
    }
}
