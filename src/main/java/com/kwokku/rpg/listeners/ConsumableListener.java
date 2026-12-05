package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public final class ConsumableListener implements Listener {

    private final KwokkuRPG plugin;

    public ConsumableListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onUseConsumable(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (!"CONSUMABLE".equals(plugin.getWeaponManager().getItemType(hand))) {
            return;
        }
        String type = hand.getItemMeta().getPersistentDataContainer().get(plugin.getKeys().consumableType, PersistentDataType.STRING);
        if (type == null) {
            return;
        }
        event.setCancelled(true);
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();

        switch (type) {
            case "HEALTH_POTION" -> {
                if (plugin.getCooldownManager().isOnCooldown(player.getUniqueId(), "hp_pot")) {
                    double rem = plugin.getCooldownManager().getRemainingSeconds(player.getUniqueId(), "hp_pot");
                    player.sendActionBar(ColorUtil.toComponent(String.format(en ? "&cHP Potion CD: %.1fs" : "&cBình Máu đang hồi: %.1fs", rem)));
                    return;
                }
                double pct = plugin.getConfig().getDouble("consumables.potion-heal-percent", 50.0);
                double maxHp = CompatUtil.getMaxHealth(player);
                player.setHealth(Math.min(maxHp, player.getHealth() + maxHp * (pct / 100.0)));
                plugin.getCooldownManager().setCooldown(player.getUniqueId(), "hp_pot",
                        plugin.getConfig().getDouble("consumables.potion-cooldown-seconds", 10.0));
                consumeOne(player, hand);
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.2f);
                player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1.2, 0), 8, 0.4, 0.4, 0.4, 0);
            }
            case "MANA_POTION" -> {
                if (plugin.getCooldownManager().isOnCooldown(player.getUniqueId(), "mana_pot")) {
                    double rem = plugin.getCooldownManager().getRemainingSeconds(player.getUniqueId(), "mana_pot");
                    player.sendActionBar(ColorUtil.toComponent(String.format(en ? "&cMana Elixir CD: %.1fs" : "&cBình Mana đang hồi: %.1fs", rem)));
                    return;
                }
                double pct = plugin.getConfig().getDouble("consumables.mana-potion-percent", 60.0);
                double maxMana = plugin.getPlayerDataManager().getMaxMana(profile);
                profile.setCurrentMana(Math.min(maxMana, profile.getCurrentMana() + maxMana * (pct / 100.0)));
                plugin.getCooldownManager().setCooldown(player.getUniqueId(), "mana_pot",
                        plugin.getConfig().getDouble("consumables.mana-potion-cooldown-seconds", 8.0));
                consumeOne(player, hand);
                player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.5f);
                player.getWorld().spawnParticle(Particle.ENCHANT, player.getLocation().add(0, 1.2, 0), 15, 0.4, 0.5, 0.4, 0.1);
            }
            case "DAMAGE_CHARM" -> {
                int dur = plugin.getConfig().getInt("consumables.charm-duration-seconds", 180);
                profile.setCharmExpireAtMillis(System.currentTimeMillis() + dur * 1000L);
                consumeOne(player, hand);
                player.playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 0.8f, 1.3f);
                player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                        ? "&c🔥 Berserker Charm activated! (+25% Damage for " + dur + "s)"
                        : "&c🔥 Đã kích hoạt Bùa Cuồng Nộ! (+25% Sát thương trong " + dur + "s)")));
            }
        }
    }

    private void consumeOne(Player player, ItemStack hand) {
        if (hand.getAmount() <= 1) {
            player.getInventory().setItemInMainHand(null);
        } else {
            hand.setAmount(hand.getAmount() - 1);
        }
    }
}
