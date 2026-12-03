package com.kwokku.rpg.gui;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.managers.PlayerDataManager;
import com.kwokku.rpg.managers.WeaponManager;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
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

    public static final int SKILL_HEALTH_PLUS_SLOT = 12;
    public static final int SKILL_DAMAGE_PLUS_SLOT = 15;
    public static final int GUI_CLOSE_SLOT = 22;

    public static final int UPGRADE_SWORD_SLOT = 13;
    public static final int UPGRADE_PLUS_SLOT = 15;

    private final KwokkuRPG plugin;

    public RpgGuiManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    /**
     * Mo GUI 27 o cho lenh /skill.
     */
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

        // O 4: Thong tin tong quan nguoi choi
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

        // O 11: Bieu tuong Mau toi da
        inv.setItem(11, createGuiItem(
                Material.GOLDEN_APPLE,
                "&c&lTHỂ LỰC (MÁU TỐI ĐA)",
                List.of(
                        "&7Cấp hiện tại: &e" + profile.getHealthStatLevel() + "/" + maxHealthLv,
                        "&7Hiệu quả mỗi cấp: &a+" + formatClean(healthPerLv) + " máu tối đa",
                        "&7Tổng cộng thêm: &c+" + formatClean(data.getBonusHealth(profile)) + " HP"
                )
        ));

        // O 12: Nut [+] nang cap Mau toi da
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

        // O 14: Bieu tuong Sat thuong cong them
        inv.setItem(14, createGuiItem(
                Material.BLAZE_POWDER,
                "&6&lSỨC MẠNH (SÁT THƯƠNG)",
                List.of(
                        "&7Cấp hiện tại: &e" + profile.getDamageStatLevel() + "/" + maxDamageLv,
                        "&7Hiệu quả mỗi cấp: &a+" + formatClean(damagePerLv) + "% sát thương",
                        "&7Tổng cộng thêm: &6+" + formatClean(data.getBonusDamagePercent(profile)) + "%"
                )
        ));

        // O 15: Nut [+] nang cap Sat thuong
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

        // O 22: Nut dong
        inv.setItem(GUI_CLOSE_SLOT, createGuiItem(Material.BARRIER, "&c&lĐÓNG BẢNG", List.of("&7Nhấp để thoát")));

        player.openInventory(inv);
    }

    /**
     * Mo GUI 27 o cho lenh /nangcap: Kiem o giua (o 13), nut [+] mau xanh la o ben phai (o 15).
     */
    public void openUpgradeGui(Player player) {
        WeaponManager weapons = plugin.getWeaponManager();
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        if (!weapons.isRpgSword(mainHand)) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cBạn phải cầm &6Vũ Khí RPG &ctrên tay chính để mở bảng cường hóa!"
            ));
            return;
        }

        RpgGuiHolder holder = new RpgGuiHolder(RpgGuiHolder.GuiType.UPGRADE);
        Inventory inv = Bukkit.createInventory(holder, 27, ColorUtil.toComponent("&6&lCƯỜNG HÓA VŨ KHÍ RPG"));
        holder.setInventory(inv);

        fillBackground(inv);

        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player.getUniqueId());
        int currentLevel = weapons.getEnhanceLevel(mainHand);
        int maxLevel = weapons.getMaxEnhanceLevel();
        double addDamage = plugin.getConfig().getDouble("weapon.damage-per-enhance", 1.5);
        double addSkillDamage = plugin.getConfig().getDouble("weapon.skill-damage-per-enhance", 2.0);
        boolean isMax = currentLevel >= maxLevel;
        boolean hasPoint = profile.getSkillPoints() >= 1;

        // O 11: Thong tin diem ky nang & chi so du kien
        inv.setItem(11, createGuiItem(
                Material.ANVIL,
                "&e&lTHÔNG TIN CƯỜNG HÓA",
                List.of(
                        "&8&m─────────────────────",
                        "&7• &fCấp hiện tại: &e[+" + currentLevel + "/" + maxLevel + "]",
                        "&7• &fĐiểm kỹ năng của bạn: &b" + profile.getSkillPoints(),
                        "&7• &fChi phí mỗi cấp: &b1 Điểm Kỹ Năng",
                        "&8&m─────────────────────",
                        "&aMỗi cấp cường hóa tăng:",
                        "&7▸ &fSát thương vật lý: &c+" + weapons.formatNumber(addDamage),
                        "&7▸ &fSát thương kỹ năng: &d+" + weapons.formatNumber(addSkillDamage)
                )
        ));

        // O 13 (o giua): Hien thi thanh kiem RPG dang cam
        inv.setItem(UPGRADE_SWORD_SLOT, mainHand.clone());

        // O 15 (o ben phai): Nut [+] mau xanh la de cuong hoa
        List<String> plusLore = new ArrayList<>();
        if (isMax) {
            plusLore.add("&7Thanh kiếm này đã đạt cấp cường hóa tối đa!");
        } else {
            plusLore.add("&7Tiêu tốn: &b1 Điểm Kỹ Năng");
            plusLore.add("&7Cấp tiếp theo: &e[+" + (currentLevel + 1) + "/" + maxLevel + "]");
            plusLore.add("");
            plusLore.add(hasPoint ? "&e▸ Nhấp chuột để cường hóa ngay!" : "&c✖ Bạn không đủ Điểm Kỹ Năng!");
        }

        inv.setItem(UPGRADE_PLUS_SLOT, createGuiItem(
                Material.LIME_CONCRETE,
                isMax ? "&6&l[MAX] ĐÃ TỐI ĐA" : "&a&l[+] CƯỜNG HÓA (+1 CẤP)",
                plusLore
        ));

        // O 22: Nut dong
        inv.setItem(GUI_CLOSE_SLOT, createGuiItem(Material.BARRIER, "&c&lĐÓNG BẢNG", List.of("&7Nhấp để thoát")));

        player.openInventory(inv);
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

    private String formatClean(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.001) {
            return String.valueOf((long) Math.rint(value));
        }
        return String.format(Locale.US, "%.1f", value);
    }
}
