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
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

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
        } else if (LootManager.CONSUMABLE_MANA_POTION.equals(consumableId)) {
            event.setCancelled(true);
            handleManaPotion(player, held);
        } else if (LootManager.CONSUMABLE_ATTACK_CHARM.equals(consumableId)) {
            event.setCancelled(true);
            handleAttackCharm(player, held);
        }
    }

    /**
     * An Thit Thoi Dot Bien co ti le bi Ngo Doc hoac Suy Yeu.
     */
    @EventHandler
    public void onEatMutatedFlesh(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();
        if (!LootManager.CONSUMABLE_MUTATED_FLESH.equals(plugin.getLootManager().getConsumableId(item))) {
            return;
        }

        Player player = event.getPlayer();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (random.nextDouble() < 0.65) {
            PotionEffectType poison = CompatUtil.resolvePotionEffect("poison", "POISON");
            PotionEffectType weakness = CompatUtil.resolvePotionEffect("weakness", "WEAKNESS");
            if (random.nextBoolean() && poison != null) {
                player.addPotionEffect(new PotionEffect(poison, 120, 0));
            } else if (weakness != null) {
                player.addPotionEffect(new PotionEffect(weakness, 160, 0));
            }
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&2🤢 Bạn ăn phải Thịt Thối Đột Biến nên bị trúng độc/suy yếu! Hãy bán chúng ở &e/shop&2."
            ));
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

    private void handleManaPotion(Player player, ItemStack item) {
        CooldownManager cd = plugin.getCooldownManager();
        if (cd.isManaPotionOnCooldown(player.getUniqueId())) {
            double rem = cd.getManaPotionRemainingMillis(player.getUniqueId()) / 1000.0;
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cBình Mana đang hồi chiêu! Chờ thêm &e"
                            + String.format(Locale.US, "%.1f", rem) + "s&c."
            ));
            return;
        }

        double maxMana = plugin.getManaManager().getMaxMana(player);
        if (plugin.getManaManager().getCurrentMana(player) >= maxMana - 0.5) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&eMana của bạn đã đầy!"));
            return;
        }

        double percent = plugin.getConfig().getDouble("consumables.mana-potion-percent", 60.0);
        plugin.getManaManager().restoreManaPercent(player, percent);

        consumeOne(player, item);
        double cooldownSec = plugin.getConfig().getDouble("consumables.mana-potion-cooldown-seconds", 8.0);
        cd.startManaPotionCooldown(player.getUniqueId(), cooldownSec);

        player.getWorld().spawnParticle(Particle.ENCHANT, player.getLocation().add(0, 1.2, 0), 20, 0.4, 0.5, 0.4, 0.1);
        player.playSound(player.getLocation(), "entity.experience_orb.pickup", 1.0f, 1.4f);
        player.sendMessage(ColorUtil.toComponent(
                plugin.getPrefix() + "&aĐã uống &bBình Hồi Mana&a, hồi ngay &b+" + (int) percent + "% Mana&a!"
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
