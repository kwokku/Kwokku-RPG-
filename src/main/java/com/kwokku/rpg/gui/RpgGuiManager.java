package com.kwokku.rpg.gui;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.managers.CurrencyManager;
import com.kwokku.rpg.managers.LootManager;
import com.kwokku.rpg.managers.PlayerDataManager;
import com.kwokku.rpg.managers.QuestManager;
import com.kwokku.rpg.managers.WeaponManager;
import com.kwokku.rpg.models.ElementalBowType;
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

    // /skill (27 o - 4 nhanh can doi 2 ben)
    public static final int SKILL_HEALTH_PLUS_SLOT = 10;
    public static final int SKILL_MANA_PLUS_SLOT = 12;
    public static final int SKILL_CDR_PLUS_SLOT = 14;
    public static final int SKILL_DAMAGE_LUCK_PLUS_SLOT = 16;
    public static final int GUI_CLOSE_SLOT = 22;

    // /nangcap (27 o - cho phep dat trang bi & nguyen lieu vao o)
    public static final int UPGRADE_GEAR_INPUT_SLOT = 11;
    public static final int UPGRADE_MATERIAL_INPUT_SLOT = 13;
    public static final int UPGRADE_CONFIRM_SLOT = 15;

    // /shop Main Menu (27 o)
    public static final int SHOP_EXCHANGE_COPPER_TO_SILVER = 1;
    public static final int SHOP_EXCHANGE_SILVER_TO_GOLD = 10;
    public static final int SHOP_EXCHANGE_GOLD_TO_SILVER = 19;
    public static final int SHOP_EXCHANGE_SILVER_TO_COPPER = 20;
    public static final int SHOP_OPEN_SELL_SLOT = 13;
    public static final int SHOP_OPEN_GEAR_SLOT = 16;

    // /shop Sell GUI (27 o: 0..17 la o bo do, 18..26 la thanh dieu khien)
    public static final int SELL_BACK_SLOT = 18;
    public static final int SELL_ROTTEN_FLESH_SLOT = 20;
    public static final int SELL_CONFIRM_SLOT = 22;
    public static final int SELL_CLOSE_SLOT = 26;

    // /shop Gear & Consumables GUI (54 o - 6 hang)
    public static final int GEAR_POTION_HP_SLOT = 10;
    public static final int GEAR_POTION_MANA_SLOT = 11;
    public static final int GEAR_CHARM_ATK_SLOT = 12;
    public static final int GEAR_STONE_ENHANCE_SLOT = 14;
    public static final int GEAR_CHARM_PROTECT_SLOT = 15;

    public static final int GEAR_GUARDIAN_HELMET_SLOT = 20;
    public static final int GEAR_GUARDIAN_CHEST_SLOT = 21;
    public static final int GEAR_GUARDIAN_LEGS_SLOT = 22;
    public static final int GEAR_SWIFT_BOOTS_SLOT = 23;

    public static final int GEAR_THUNDER_SWORD_SLOT = 29;
    public static final int GEAR_BOSS_SWORD_SLOT = 31;
    public static final int GEAR_MANA_RING_SLOT = 33;
    public static final int GEAR_FORTUNE_TALISMAN_SLOT = 34;

    public static final int GEAR_BOW_SPORE_SLOT = 37;
    public static final int GEAR_BOW_FIRE_SLOT = 38;
    public static final int GEAR_BOW_ICE_SLOT = 39;
    public static final int GEAR_BOW_NATURE_SLOT = 40;
    public static final int GEAR_BOW_EARTH_SLOT = 41;
    public static final int GEAR_BOW_WIND_SLOT = 42;

    public static final int GEAR_BACK_54_SLOT = 45;
    public static final int GEAR_CLOSE_54_SLOT = 53;

    // /quest (27 o: 3 nhiem vu ngay + 2 nhiem vu tuan)
    public static final int QUEST_DAILY_1_SLOT = 10;
    public static final int QUEST_DAILY_2_SLOT = 11;
    public static final int QUEST_DAILY_3_SLOT = 12;
    public static final int QUEST_WEEKLY_1_SLOT = 15;
    public static final int QUEST_WEEKLY_2_SLOT = 16;

    private final KwokkuRPG plugin;

    public RpgGuiManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    // ==================== 1. /skill (27 O CAN DOI 4 NHANH) ====================

    public void openSkillGui(Player player) {
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.SKILL);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.toComponent("&6&lBẢNG NÂNG CẤP KỸ NĂNG"));
        holder.setInventory(inv);

        fillBackground(inv);

        PlayerDataManager data = plugin.getPlayerDataManager();
        PlayerProfile profile = data.getProfile(player.getUniqueId());
        int points = profile.getSkillPoints();
        int maxStatLv = plugin.getConfig().getInt("leveling.max-stat-level", 25);

        double hpPerLv = plugin.getConfig().getDouble("leveling.health-per-stat-level", 2.0);
        double manaPerLv = plugin.getConfig().getDouble("mana.bonus-mana-per-level", 15.0);
        double regenPerLv = plugin.getConfig().getDouble("mana.bonus-regen-per-level", 1.5);
        double cdrPerLv = plugin.getConfig().getDouble("leveling.cdr-percent-per-stat-level", 2.0);
        double dmgPerLv = plugin.getConfig().getDouble("leveling.damage-percent-per-stat-level", 3.0);
        double luckPerLv = plugin.getConfig().getDouble("leveling.luck-percent-per-stat-level", 2.0);

        inv.setItem(4, createGlowingGuiItem(
                Material.NETHER_STAR,
                "&e&lHỒ SƠ CHIẾN BINH",
                List.of(
                        "&8&m─────────────────────",
                        "&7• &fCấp độ: &aLv." + profile.getLevel() + "/" + data.getMaxLevel(),
                        "&7• &fĐiểm kỹ năng hiện có: &b" + points,
                        "&8&m─────────────────────"
                )
        ));

        // Nhanh 1 (O 10): Tang Mau Toi Da
        inv.setItem(SKILL_HEALTH_PLUS_SLOT, buildSkillBranchItem(
                Material.GOLDEN_APPLE,
                "&c&l[1] THỂ LỰC (MÁU TỐI ĐA)",
                profile.getHealthStatLevel(), maxStatLv, points,
                List.of(
                        "&7• &fHiệu quả mỗi cấp: &c+" + formatClean(hpPerLv) + " Máu tối đa",
                        "&7• &fTổng đang cộng: &c+" + formatClean(data.getBonusHealth(profile)) + " HP"
                )
        ));

        // Nhanh 2 (O 12): Tang Mana Toi Da & Hoi Mana
        inv.setItem(SKILL_MANA_PLUS_SLOT, buildSkillBranchItem(
                Material.LAPIS_LAZULI,
                "&b&l[2] NỘI LỰC (MANA & HỒI MANA)",
                profile.getManaStatLevel(), maxStatLv, points,
                List.of(
                        "&7• &fHiệu quả mỗi cấp: &b+" + formatClean(manaPerLv) + " Mana &3(+" + formatClean(regenPerLv) + "/s)",
                        "&7• &fTổng đang cộng: &b+" + formatClean(data.getBonusMana(profile)) + " Mana &3(+" + formatClean(data.getBonusManaRegen(profile)) + "/s)"
                )
        ));

        // Nhanh 3 (O 14): Giam Thoi Gian Hoi Chieu
        inv.setItem(SKILL_CDR_PLUS_SLOT, buildSkillBranchItem(
                Material.CLOCK,
                "&e&l[3] THẦN TỐC (GIẢM HỒI CHIÊU)",
                profile.getCdrStatLevel(), maxStatLv, points,
                List.of(
                        "&7• &fHiệu quả mỗi cấp: &e-" + formatClean(cdrPerLv) + "% hồi chiêu Skill",
                        "&7• &fTổng đang giảm: &e-" + formatClean(data.getStatCdrPercent(profile)) + "%"
                )
        ));

        // Nhanh 4 (O 16): Tang Sat Thuong & May Man Roi Do
        inv.setItem(SKILL_DAMAGE_LUCK_PLUS_SLOT, buildSkillBranchItem(
                Material.BLAZE_POWDER,
                "&6&l[4] SỨC MẠNH & MAY MẮN",
                profile.getDamageLuckStatLevel(), maxStatLv, points,
                List.of(
                        "&7• &fHiệu quả mỗi cấp: &6+" + formatClean(dmgPerLv) + "% Sát thương &a+" + formatClean(luckPerLv) + "% May mắn",
                        "&7• &fTổng đang cộng: &6+" + formatClean(data.getStatDamagePercent(profile)) + "% ST &a+" + formatClean(data.getStatLuckPercent(profile)) + "% MM"
                )
        ));

        inv.setItem(GUI_CLOSE_SLOT, createGuiItem(Material.BARRIER, "&c&lĐÓNG BẢNG", List.of("&7Nhấp để thoát")));
        player.openInventory(inv);
    }

    private ItemStack buildSkillBranchItem(
            Material icon,
            String title,
            int curLevel,
            int maxLevel,
            int availablePoints,
            List<String> statDetails
    ) {
        boolean isMax = curLevel >= maxLevel;
        List<String> lore = new ArrayList<>();
        lore.add("&8&m─────────────────────");
        lore.add("&7Cấp hiện tại: &e" + curLevel + "/" + maxLevel);
        lore.addAll(statDetails);
        lore.add("&8&m─────────────────────");
        if (isMax) {
            lore.add("&6&l✔ ĐÃ ĐẠT CẤP TỐI ĐA");
        } else {
            lore.add("&7Chi phí: &b1 Điểm Kỹ Năng");
            lore.add(availablePoints > 0 ? "&a▸ Nhấp chuột để cộng +1 cấp!" : "&c✖ Bạn chưa đủ Điểm Kỹ Năng!");
        }
        return createGuiItem(isMax ? Material.GOLD_BLOCK : icon, title, lore);
    }

    // ==================== 2. /nangcap (27 O DAT DO & BUA) ====================

    public void openUpgradeGui(Player player) {
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.UPGRADE);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.toComponent("&6&lLÒ RÈN CƯỜNG HÓA TRANG BỊ"));
        holder.setInventory(inv);

        fillBackground(inv);

        // O 2: Huong dan o Trang Bi
        inv.setItem(2, createGuiItem(
                Material.ANVIL,
                "&e&lÔ TRANG BỊ (BÊN DƯỚI)",
                List.of(
                        "&7Đặt &6Kiếm &7hoặc &bGiáp RPG &7từ túi đồ",
                        "&7vào ô trống ngay phía dưới."
                )
        ));

        // O 4: Huong dan o Nguyen Lieu & Bua
        inv.setItem(4, createGuiItem(
                Material.AMETHYST_SHARD,
                "&d&lÔ NGUYÊN LIỆU / BÙA (BÊN DƯỚI)",
                List.of(
                        "&7Có thể đặt vào ô trống phía dưới:",
                        "&7• &dĐá Cường Hóa Vũ Khí &7(thay Điểm Kỹ Năng)",
                        "&7• &eBùa Bảo Hộ Cường Hóa &7(chống vỡ đồ khi xịt)"
                )
        ));

        // O 6: Thong tin ti le vo & pham chat
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player.getUniqueId());
        inv.setItem(6, createGuiItem(
                Material.BOOK,
                "&c&lQUY TẮC CƯỜNG HÓA",
                List.of(
                        "&8&m─────────────────────",
                        "&7• &fĐiểm kỹ năng của bạn: &b" + profile.getSkillPoints(),
                        "&7• &fMỗi lần cường hóa thành công:",
                        "&7  &a+Tăng mạnh chỉ số & thăng bậc Phẩm chất",
                        "&7  &7(Thường ➔ Hiếm ➔ Sử Thi ➔ Truyền Thuyết)",
                        "&7• &cTỉ lệ vỡ nát khi thất bại:",
                        "&7  &f+0➔+1: &e1% &7| +1➔+2: &e5% &7| +2➔+3: &e10%...",
                        "&7• &eDùng Bùa Bảo Hộ để chống vỡ 100%!",
                        "&8&m─────────────────────"
                )
        ));

        // De trong 2 o dat do cho nguoi choi
        inv.setItem(UPGRADE_GEAR_INPUT_SLOT, null);
        inv.setItem(UPGRADE_MATERIAL_INPUT_SLOT, null);

        // Nut xac nhan cuong hoa [+]
        inv.setItem(UPGRADE_CONFIRM_SLOT, createGlowingGuiItem(
                Material.LIME_CONCRETE,
                "&a&l[+] TIẾN HÀNH CƯỜNG HÓA",
                List.of(
                        "&7Đặt trang bị vào ô trái và nguyên liệu/bùa",
                        "&7vào ô giữa, sau đó bấm nút này!",
                        "",
                        "&e▸ Nhấp chuột để rèn trang bị!"
                )
        ));

        inv.setItem(GUI_CLOSE_SLOT, createGuiItem(Material.BARRIER, "&c&lĐÓNG LÒ RÈN", List.of("&7Trả lại đồ đang đặt & thoát")));
        player.openInventory(inv);
    }

    // ==================== 3. /shop MAIN (27 O) ====================

    public void openShopMainGui(Player player) {
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.SHOP_MAIN);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.toComponent("&6&lCỬA HÀNG & GIAO DỊCH RPG"));
        holder.setInventory(inv);

        fillBackground(inv);

        ItemStack divider = createGuiItem(Material.BLACK_STAINED_GLASS_PANE, "&8|", List.of());
        for (int row = 0; row < 3; row++) {
            inv.setItem(row * 9 + 3, divider);
            inv.setItem(row * 9 + 6, divider);
        }

        CurrencyManager cm = plugin.getCurrencyManager();
        int copper = cm.countCoins(player, CurrencyManager.CoinType.COPPER);
        int silver = cm.countCoins(player, CurrencyManager.CoinType.SILVER);
        int gold = cm.countCoins(player, CurrencyManager.CoinType.GOLD);

        inv.setItem(0, createGlowingGuiItem(
                Material.SUNFLOWER,
                "&e&lTÚI TIỀN CỦA BẠN",
                List.of(
                        "&8&m─────────────────────",
                        "&7• &6Hạt Đồng: &f" + copper,
                        "&7• &fHạt Bạc: &f" + silver,
                        "&7• &e&lVàng: &f" + gold,
                        "&8&m─────────────────────"
                )
        ));

        // Khu vuc 1: Quy doi 2 chieu
        inv.setItem(SHOP_EXCHANGE_COPPER_TO_SILVER, createGlowingGuiItem(
                Material.IRON_NUGGET,
                "&a&lĐỔI: &610 Hạt Đồng &7➔ &f5 Hạt Bạc",
                List.of(
                        "&7Đưa: &610 Hạt Đồng",
                        "&7Nhận: &f5 Hạt Bạc",
                        "",
                        copper >= 10 ? "&e▸ Nhấp để quy đổi!" : "&c✖ Bạn chưa đủ 10 Hạt Đồng!"
                )
        ));

        inv.setItem(SHOP_EXCHANGE_SILVER_TO_GOLD, createGlowingGuiItem(
                Material.GOLD_INGOT,
                "&a&lĐỔI: &f5 Hạt Bạc &7➔ &e&l1 Vàng",
                List.of(
                        "&7Đưa: &f5 Hạt Bạc",
                        "&7Nhận: &e&l1 Vàng",
                        "",
                        silver >= 5 ? "&e▸ Nhấp để quy đổi!" : "&c✖ Bạn chưa đủ 5 Hạt Bạc!"
                )
        ));

        inv.setItem(SHOP_EXCHANGE_GOLD_TO_SILVER, createGuiItem(
                Material.IRON_INGOT,
                "&b&lTHỐI TIỀN: &e&l1 Vàng &7➔ &f5 Hạt Bạc",
                List.of(
                        "&7Đưa: &e&l1 Vàng",
                        "&7Nhận: &f5 Hạt Bạc",
                        "",
                        gold >= 1 ? "&e▸ Nhấp để đổi tiền lẻ!" : "&c✖ Bạn chưa có Vàng!"
                )
        ));

        inv.setItem(SHOP_EXCHANGE_SILVER_TO_COPPER, createGuiItem(
                Material.RAW_COPPER,
                "&b&lTHỐI TIỀN: &f5 Hạt Bạc &7➔ &610 Hạt Đồng",
                List.of(
                        "&7Đưa: &f5 Hạt Bạc",
                        "&7Nhận: &610 Hạt Đồng",
                        "",
                        silver >= 5 ? "&e▸ Nhấp để đổi tiền lẻ!" : "&c✖ Bạn chưa đủ 5 Hạt Bạc!"
                )
        ));

        // Khu vuc 2: Khu thu mua do & Thit thoi
        inv.setItem(SHOP_OPEN_SELL_SLOT, createGlowingGuiItem(
                Material.CHEST,
                "&6&lKHU THU MUA & BÁN THỊT THỐI",
                List.of(
                        "&8&m─────────────────────",
                        "&7Bán trang bị rơi từ quái/Boss hoặc bán",
                        "&7nhanh Thịt Thối kiếm tiền tệ.",
                        "&8&m─────────────────────",
                        "&eBảng giá thu mua:",
                        "&7• &7Thường &7= &62 Hạt Đồng &8| &aKhá Hiếm &7= &64 Hạt Đồng",
                        "&7• &9Hiếm &7= &66 Hạt Đồng &8| &5Sử Thi &7= &f3 Hạt Bạc",
                        "&7• &6&lTruyền Thuyết &7= &e&l1 Vàng &8| &4&lThần Thoại &7= &e&l5 Vàng",
                        "&7• &220 Thịt Thối &7= &61 Hạt Đồng",
                        "&8&m─────────────────────",
                        "&a▸ Nhấp để mở khu thu mua!"
                )
        ));

        // Khu vuc 3: Cua hang trang bi doc quyen 54 o
        inv.setItem(SHOP_OPEN_GEAR_SLOT, createGlowingGuiItem(
                Material.NETHERITE_SWORD,
                "&b&lCỬA HÀNG TRANG BỊ ĐỘC QUYỀN",
                List.of(
                        "&8&m─────────────────────",
                        "&7Kho trang bị & vật phẩm hỗ trợ đặc biệt",
                        "&c(Đi săn quái & Boss không bao giờ rơi)",
                        "&7• &bBộ Giáp Hộ Mệnh & Giày Tốc Hành",
                        "&7• &eKiếm Lôi Điện &6&lKiếm Săn Boss",
                        "&7• &3Nhẫn Hồi Mana &aBùa May Mắn",
                        "&7• &dĐá Cường Hóa, Bùa Bảo Hộ, Bình Máu/Mana",
                        "&8&m─────────────────────",
                        "&a▸ Nhấp để mở cửa hàng 54 ô!"
                )
        ));

        inv.setItem(25, createGuiItem(Material.BARRIER, "&c&lĐÓNG CỬA HÀNG", List.of("&7Nhấp để thoát")));
        player.openInventory(inv);
    }

    // ==================== 4. /shop SELL (27 O) ====================

    public void openShopSellGui(Player player) {
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.SHOP_SELL);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.toComponent("&6&lTHU MUA TRANG BỊ & THỊT THỐI"));
        holder.setInventory(inv);

        ItemStack barFiller = createGuiItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 18; i < 27; i++) {
            inv.setItem(i, barFiller);
        }

        int rottenCount = plugin.getLootManager().countAllRottenFlesh(player);
        int batches = rottenCount / 20;

        inv.setItem(SELL_BACK_SLOT, createGuiItem(Material.ARROW, "&e&l◀ QUAY LẠI MENU", List.of("&7Trả lại đồ đang đặt & về /shop")));

        inv.setItem(SELL_ROTTEN_FLESH_SLOT, createGlowingGuiItem(
                Material.ROTTEN_FLESH,
                "&2&lBÁN NHANH THỊT THỐI",
                List.of(
                        "&8&m─────────────────────",
                        "&7Tỉ giá: &220 Thịt Thối &7= &61 Hạt Đồng",
                        "&7Trong túi bạn đang có: &f" + rottenCount + " Thịt Thối",
                        "&7Quy đổi tối đa: &6+" + batches + " Hạt Đồng",
                        "&8&m─────────────────────",
                        batches > 0 ? "&a▸ Nhấp để bán toàn bộ bội số 20 Thịt Thối!" : "&c✖ Cần ít nhất 20 Thịt Thối trong túi!"
                )
        ));

        inv.setItem(SELL_CONFIRM_SLOT, createGlowingGuiItem(
                Material.LIME_CONCRETE,
                "&a&l✔ XÁC NHẬN BÁN TRANG BỊ",
                List.of(
                        "&8&m─────────────────────",
                        "&7Bỏ trang bị RPG vào 18 ô phía trên",
                        "&7rồi bấm nút này để nhận tiền:",
                        "&7• &7Thường &7= &62 Hạt Đồng &8| &aKhá Hiếm &7= &64 Hạt Đồng",
                        "&7• &9Hiếm &7= &66 Hạt Đồng &8| &5Sử Thi &7= &f3 Hạt Bạc",
                        "&7• &6&lTruyền Thuyết &7= &e&l1 Vàng &8| &4&lThần Thoại &7= &e&l5 Vàng",
                        "&8&m─────────────────────",
                        "&7(Vật phẩm thường sẽ được trả lại an toàn)"
                )
        ));

        inv.setItem(SELL_CLOSE_SLOT, createGuiItem(Material.BARRIER, "&c&lĐÓNG RƯƠNG", List.of("&7Trả lại đồ đang đặt & thoát")));
        player.openInventory(inv);
    }

    // ==================== 5. /shop GEAR (54 O - 6 HANG) ====================

    public void openShopGearGui(Player player) {
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.SHOP_GEAR);
        Inventory inv = Bukkit.createInventory(holder, 54, ColorUtil.toComponent("&b&lCỬA HÀNG ĐỘC QUYỀN (54 Ô)"));
        holder.setInventory(inv);

        ItemStack border = createGuiItem(Material.BLACK_STAINED_GLASS_PANE, " ", List.of());
        ItemStack inner = createGuiItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int i = 0; i < 54; i++) {
            int row = i / 9;
            int col = i % 9;
            if (row == 0 || row == 5 || col == 0 || col == 8) {
                inv.setItem(i, border);
            } else {
                inv.setItem(i, inner);
            }
        }

        CurrencyManager cm = plugin.getCurrencyManager();
        LootManager loot = plugin.getLootManager();

        inv.setItem(4, createGlowingGuiItem(
                Material.SUNFLOWER,
                "&e&lTÚI TIỀN HIỆN CÓ",
                List.of(
                        "&7• &6Hạt Đồng: &f" + cm.countCoins(player, CurrencyManager.CoinType.COPPER),
                        "&7• &fHạt Bạc: &f" + cm.countCoins(player, CurrencyManager.CoinType.SILVER),
                        "&7• &e&lVàng: &f" + cm.countCoins(player, CurrencyManager.CoinType.GOLD)
                )
        ));

        // Hang 2: Vat pham ho tro & bua cuong hoa
        inv.setItem(GEAR_POTION_HP_SLOT, appendShopPrice(loot.createHealPotion(1), "&62 Hạt Đồng"));
        inv.setItem(GEAR_POTION_MANA_SLOT, appendShopPrice(loot.createManaPotion(1), "&62 Hạt Đồng"));
        inv.setItem(GEAR_CHARM_ATK_SLOT, appendShopPrice(loot.createAttackCharm(1), "&f3 Hạt Bạc"));
        inv.setItem(GEAR_STONE_ENHANCE_SLOT, appendShopPrice(loot.createEnhanceStone(1), "&f5 Hạt Bạc"));
        inv.setItem(GEAR_CHARM_PROTECT_SLOT, appendShopPrice(loot.createProtectionCharm(1), "&e&l1 Vàng"));

        // Hang 3: Bo Giap Ho Menh & Giay Toc Hanh (doc quyen)
        inv.setItem(GEAR_GUARDIAN_HELMET_SLOT, appendShopPrice(loot.createGuardianHelmet(), "&e&l2 Vàng"));
        inv.setItem(GEAR_GUARDIAN_CHEST_SLOT, appendShopPrice(loot.createGuardianChestplate(), "&e&l5 Vàng"));
        inv.setItem(GEAR_GUARDIAN_LEGS_SLOT, appendShopPrice(loot.createGuardianLeggings(), "&e&l4 Vàng"));
        inv.setItem(GEAR_SWIFT_BOOTS_SLOT, appendShopPrice(loot.createSwiftBoots(), "&e&l3 Vàng"));

        // Hang 4: Vu khi & Phu kien doc quyen
        inv.setItem(GEAR_THUNDER_SWORD_SLOT, appendShopPrice(loot.createThunderSword(), "&e&l5 Vàng"));
        inv.setItem(GEAR_BOSS_SWORD_SLOT, appendShopPrice(loot.createBossSlayerSword(), "&e&l8 Vàng"));
        inv.setItem(GEAR_MANA_RING_SLOT, appendShopPrice(loot.createManaRegenRing(), "&e&l3 Vàng"));
        inv.setItem(GEAR_FORTUNE_TALISMAN_SLOT, appendShopPrice(loot.createFortuneTalisman(), "&f8 Hạt Bạc"));

        // Hang 5: 6 Cung Nguyen To doc quyen
        WeaponManager wm = plugin.getWeaponManager();
        inv.setItem(GEAR_BOW_SPORE_SLOT, appendShopPrice(wm.createElementalBow(ElementalBowType.SPORE), ElementalBowType.SPORE.getFormattedShopPrice()));
        inv.setItem(GEAR_BOW_FIRE_SLOT, appendShopPrice(wm.createElementalBow(ElementalBowType.FIRE), ElementalBowType.FIRE.getFormattedShopPrice()));
        inv.setItem(GEAR_BOW_ICE_SLOT, appendShopPrice(wm.createElementalBow(ElementalBowType.ICE), ElementalBowType.ICE.getFormattedShopPrice()));
        inv.setItem(GEAR_BOW_NATURE_SLOT, appendShopPrice(wm.createElementalBow(ElementalBowType.NATURE), ElementalBowType.NATURE.getFormattedShopPrice()));
        inv.setItem(GEAR_BOW_EARTH_SLOT, appendShopPrice(wm.createElementalBow(ElementalBowType.EARTH), ElementalBowType.EARTH.getFormattedShopPrice()));
        inv.setItem(GEAR_BOW_WIND_SLOT, appendShopPrice(wm.createElementalBow(ElementalBowType.WIND), ElementalBowType.WIND.getFormattedShopPrice()));

        inv.setItem(GEAR_BACK_54_SLOT, createGuiItem(Material.ARROW, "&e&l◀ QUAY LẠI MENU", List.of("&7Về menu /shop")));
        inv.setItem(GEAR_CLOSE_54_SLOT, createGuiItem(Material.BARRIER, "&c&lĐÓNG CỬA HÀNG", List.of("&7Nhấp để thoát")));

        player.openInventory(inv);
    }

    // ==================== 6. /quest (27 O NHIEM VU NGAY & TUAN) ====================

    public void openQuestGui(Player player) {
        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.QUEST);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.toComponent("&6&lBẢNG NHIỆM VỤ NGÀY & TUẦN"));
        holder.setInventory(inv);

        fillBackground(inv);

        ItemStack divider = createGuiItem(Material.BLACK_STAINED_GLASS_PANE, "&8|", List.of());
        inv.setItem(4, divider);
        inv.setItem(13, divider);

        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player.getUniqueId());
        QuestManager qm = plugin.getQuestManager();
        qm.checkAndResetTimers(profile);

        String dailyTimer = qm.getDailyRemainingFormatted(profile);
        String weeklyTimer = qm.getWeeklyRemainingFormatted(profile);

        // Tieu de cot Ngay & Tuan
        inv.setItem(2, createGlowingGuiItem(
                Material.SUNFLOWER,
                "&e&lNHIỆM VỤ HẰNG NGÀY",
                List.of(
                        "&7Làm mới tự động sau mỗi 24 giờ.",
                        "&7Thời gian reset còn: &c" + dailyTimer
                )
        ));

        inv.setItem(6, createGlowingGuiItem(
                Material.NETHER_STAR,
                "&d&lNHIỆM VỤ HẰNG TUẦN",
                List.of(
                        "&7Làm mới tự động sau mỗi 7 ngày.",
                        "&7Thời gian reset còn: &c" + weeklyTimer
                )
        ));

        // 3 Nhiem vu Ngay
        inv.setItem(QUEST_DAILY_1_SLOT, buildQuestItem(
                "&e[Ngày 1] Thợ Săn Quái Vật",
                "Tiêu diệt 15 quái vật bất kỳ.",
                profile.getDailyMobKills(), QuestManager.DAILY_1_TARGET,
                profile.isDaily1Claimed(),
                "&e+25 EXP&7, &b+1 Điểm Kỹ Năng&7, &6+8 Hạt Đồng",
                dailyTimer
        ));

        inv.setItem(QUEST_DAILY_2_SLOT, buildQuestItem(
                "&e[Ngày 2] Chinh Phục Cánh Cổng",
                "Tham gia hạ gục Boss Cánh Cổng 1 lần.",
                profile.getDailyPortalClears(), QuestManager.DAILY_2_TARGET,
                profile.isDaily2Claimed(),
                "&e+60 EXP&7, &b+1 Điểm Kỹ Năng&7, &f+3 Hạt Bạc",
                dailyTimer
        ));

        inv.setItem(QUEST_DAILY_3_SLOT, buildQuestItem(
                "&e[Ngày 3] Thợ Rèn Tập Sự",
                "Thực hiện cường hóa trang bị 1 lần.",
                profile.getDailyEnhances(), QuestManager.DAILY_3_TARGET,
                profile.isDaily3Claimed(),
                "&e+20 EXP&7, &6+6 Hạt Đồng&7, &f+1 Hạt Bạc",
                dailyTimer
        ));

        // 2 Nhiem vu Tuan
        inv.setItem(QUEST_WEEKLY_1_SLOT, buildQuestItem(
                "&d[Tuần 1] Diệt Chúa Tể Hư Không",
                "Hạ gục 3 Boss Cánh Cổng trong tuần.",
                profile.getWeeklyBossKills(), QuestManager.WEEKLY_1_TARGET,
                profile.isWeekly1Claimed(),
                "&e+220 EXP&7, &b+3 Điểm Kỹ Năng&7, &e&l+2 Vàng",
                weeklyTimer
        ));

        inv.setItem(QUEST_WEEKLY_2_SLOT, buildQuestItem(
                "&d[Tuần 2] Đại Thanh Trừng",
                "Tiêu diệt 80 quái vật trong tuần.",
                profile.getWeeklyMobKills(), QuestManager.WEEKLY_2_TARGET,
                profile.isWeekly2Claimed(),
                "&e+150 EXP&7, &b+2 Điểm Kỹ Năng&7, &f+6 Hạt Bạc&7, &e&l+1 Vàng",
                weeklyTimer
        ));

        inv.setItem(GUI_CLOSE_SLOT, createGuiItem(Material.BARRIER, "&c&lĐÓNG BẢNG NHIỆM VỤ", List.of("&7Nhấp để thoát")));
        player.openInventory(inv);
    }

    private ItemStack buildQuestItem(
            String title,
            String desc,
            int progress,
            int target,
            boolean claimed,
            String rewardText,
            String resetTimer
    ) {
        int clamped = Math.min(progress, target);
        boolean completed = clamped >= target;

        Material mat = claimed ? Material.GRAY_DYE : (completed ? Material.LIME_CONCRETE : Material.PAPER);
        List<String> lore = new ArrayList<>();
        lore.add("&8&m──────────────────────────");
        lore.add("&7Yêu cầu: &f" + desc);
        lore.add("&7Tiến độ: &e" + clamped + "/" + target);
        lore.add("&7Phần thưởng: " + rewardText);
        lore.add("&7Làm mới sau: &c" + resetTimer);
        lore.add("&8&m──────────────────────────");
        if (claimed) {
            lore.add("&8✔ Đã nhận thưởng");
        } else if (completed) {
            lore.add("&a▸ Nhấp chuột để NHẬN THƯỞNG ngay!");
        } else {
            lore.add("&e⏳ Đang thực hiện...");
        }

        return completed && !claimed
                ? createGlowingGuiItem(mat, title, lore)
                : createGuiItem(mat, title, lore);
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
