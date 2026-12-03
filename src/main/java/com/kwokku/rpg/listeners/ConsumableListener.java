package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.managers.CooldownManager;
import com.kwokku.rpg.managers.LootManager;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.Locale;

public final class ConsumableListener implements Listener {

    private final KwokkuRPG plugin;

    public ConsumableListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onConsumableUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack held = player.getInventory().getItemInMainHand();
        String consumableId = plugin.getLootManager().getConsumableId(held);
        if (consumableId == null) {
            return;
        }

        if (LootManager.CONSUMABLE_HEAL_POTION.equals(consumableId)) {
            event.setCancelled(true);
            handleHealPotion(player, held);
        } else if (LootManager.CONSUMABLE_ATTACK_CHARM.equals(consumableId)) {
            event.setCancelled(true);
            handleAttackCharm(player, held);
        }
    }

    private void handleHealPotion(Player player, ItemStack item) {
        CooldownManager cd = plugin.getCooldownManager();
        if (cd.isPotionOnCooldown(player.getUniqueId())) {
            double rem = cd.getPotionRemainingMillis(player.getUniqueId()) / 1000.0;
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cBình máu đang hồi chiêu! Chờ thêm &e"
                            + String.format(Locale.US, "%.1f", rem) + "s&c."
            ));
            return;
        }

        double maxHp = CompatUtil.getMaxHealth(player);
        if (player.getHealth() >= maxHp - 0.1) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&eMáu của bạn đã đầy!"));
            return;
        }

        double healPercent = plugin.getConfig().getDouble("consumables.potion-heal-percent", 50.0);
        double healAmount = maxHp * (healPercent / 100.0);
        double newHp = Math.min(maxHp, player.getHealth() + healAmount);
        player.setHealth(newHp);

        consumeOne(player, item);
        double cooldownSec = plugin.getConfig().getDouble("consumables.potion-cooldown-seconds", 10.0);
        cd.startPotionCooldown(player.getUniqueId(), cooldownSec);

        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1.2, 0), 8, 0.4, 0.3, 0.4, 0.05);
        player.playSound(player.getLocation(), "entity.generic.drink", 1.0f, 1.2f);
        player.sendMessage(ColorUtil.toComponent(
                plugin.getPrefix() + "&aĐã dùng &cBình Máu Hồi Phục&a, hồi &c+" + (int) Math.round(healAmount) + " HP&a!"
        ));
    }

    private void handleAttackCharm(Player player, ItemStack item) {
        int duration = plugin.getConfig().getInt("consumables.charm-duration-seconds", 180);
        double bonus = plugin.getConfig().getDouble("consumables.charm-damage-percent", 25.0);

        plugin.getPlayerDataManager().activateAttackCharm(player.getUniqueId(), duration);
        consumeOne(player, item);

        player.getWorld().spawnParticle(Particle.FLAME, player.getLocation().add(0, 1.0, 0), 18, 0.4, 0.5, 0.4, 0.04);
        player.playSound(player.getLocation(), "entity.blaze.shoot", 1.0f, 1.3f);
        player.sendMessage(ColorUtil.toComponent(
                plugin.getPrefix() + "&6&lKÍCH HOẠT BÙA CƯỜNG HÓA! &fSát thương tăng &c+" + (int) bonus
                        + "% &ftrong &e" + (duration / 60) + " phút&f!"
        ));
    }

    private void consumeOne(Player player, ItemStack item) {
        if (item.getAmount() <= 1) {
            player.getInventory().setItemInMainHand(null);
        } else {
            item.setAmount(item.getAmount() - 1);
        }
    }
}
