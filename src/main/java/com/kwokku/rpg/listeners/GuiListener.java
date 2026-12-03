package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.gui.RpgGuiHolder;
import com.kwokku.rpg.gui.RpgGuiManager;
import com.kwokku.rpg.managers.PlayerDataManager;
import com.kwokku.rpg.managers.WeaponManager;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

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

        // Khoa tuyet doi lay do ra/vao GUI
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getClickedInventory() == null
                || !event.getClickedInventory().equals(event.getView().getTopInventory())) {
            return;
        }

        int slot = event.getRawSlot();
        if (slot == RpgGuiManager.GUI_CLOSE_SLOT) {
            player.closeInventory();
            player.playSound(player.getLocation(), "ui.button.click", 0.8f, 1.0f);
            return;
        }

        if (holder.getGuiType() == RpgGuiHolder.GuiType.SKILL) {
            handleSkillGuiClick(player, slot);
        } else if (holder.getGuiType() == RpgGuiHolder.GuiType.UPGRADE) {
            handleUpgradeGuiClick(player, slot);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof RpgGuiHolder) {
            event.setCancelled(true);
        }
    }

    private void handleSkillGuiClick(Player player, int slot) {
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

    private void handleUpgradeGuiClick(Player player, int slot) {
        if (slot != RpgGuiManager.UPGRADE_PLUS_SLOT) {
            return;
        }

        WeaponManager weapons = plugin.getWeaponManager();
        ItemStack heldSword = player.getInventory().getItemInMainHand();

        if (!weapons.isRpgSword(heldSword)) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cKhông tìm thấy vũ khí RPG trên tay chính của bạn!"
            ));
            player.closeInventory();
            return;
        }

        int currentLevel = weapons.getEnhanceLevel(heldSword);
        int maxLevel = weapons.getMaxEnhanceLevel();
        if (currentLevel >= maxLevel) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&eThanh kiếm này đã đạt cấp cường hóa tối đa &6[+" + maxLevel + "]&e!"
            ));
            player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
            return;
        }

        PlayerDataManager data = plugin.getPlayerDataManager();
        PlayerProfile profile = data.getProfile(player.getUniqueId());
        if (!profile.consumeSkillPoints(1)) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cBạn cần &b1 Điểm Kỹ Năng &cđể cường hóa vũ khí!"
            ));
            player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
            return;
        }

        if (weapons.enhanceWeapon(heldSword)) {
            player.getInventory().setItemInMainHand(heldSword);
            data.saveProfile(profile);
            plugin.getScoreboardManager().updatePlayer(player);

            int newLevel = weapons.getEnhanceLevel(heldSword);
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&a&lCƯỜNG HÓA THÀNH CÔNG! &6Kiếm Tân Binh &e[+" + newLevel
                            + "] &7(Vật lý: &c" + weapons.formatNumber(weapons.getBaseDamage(heldSword))
                            + " &7| Kỹ năng: &d" + weapons.formatNumber(weapons.getSkillDamage(heldSword)) + "&7)"
            ));
            player.playSound(player.getLocation(), "block.anvil.use", 1.0f, 1.1f);
            plugin.getGuiManager().openUpgradeGui(player);
        } else {
            profile.addSkillPoints(1);
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&cKhông thể cường hóa vũ khí lúc này!"));
        }
    }
}
