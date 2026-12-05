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
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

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
        String id = plugin.getWeaponManager().getConsumableId(hand);
        if (id == null || "mutated_rotten_flesh".equalsIgnoreCase(id)) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();

        switch (id.toUpperCase()) {
            case "HEALTH_POTION", "HEAL_POTION_50" -> {
                event.setCancelled(true);
                handleHealPotion(player, hand, en);
            }
            case "MANA_POTION", "MANA_POTION_60" -> {
                event.setCancelled(true);
                handleManaPotion(player, profile, hand, en);
            }
            case "DAMAGE_CHARM", "ATTACK_CHARM_25" -> {
                event.setCancelled(true);
                handleAttackCharm(player, profile, hand, en);
            }
            case "RPG_FOOD_BREAD", "RPG_FOOD_STEAK", "RPG_FOOD_GOLDEN_APPLE", "RPG_FOOD_MUSHROOM_STEW" -> {
                event.setCancelled(true);
                handleRpgFood(player, profile, hand, id.toLowerCase(), en);
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onEatMutatedFlesh(PlayerItemConsumeEvent event) {
        String id = plugin.getWeaponManager().getConsumableId(event.getItem());
        if (!"mutated_rotten_flesh".equalsIgnoreCase(id)) {
            return;
        }
        Player player = event.getPlayer();
        PotionEffectType poison = CompatUtil.resolvePotionEffect("poison");
        PotionEffectType weak = CompatUtil.resolvePotionEffect("weakness");
        if (poison != null) {
            player.addPotionEffect(new PotionEffect(poison, 120, 1));
        }
        if (weak != null) {
            player.addPotionEffect(new PotionEffect(weak, 160, 0));
        }
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&2☣ You ate Mutated Rotten Flesh and got poisoned! Sell it in /k shop instead."
                : "&2☣ Bạn đã ăn Thịt Thối Đột Biến và bị trúng độc! Hãy đem bán trong /k shop.")));
    }

    private void handleHealPotion(Player player, ItemStack hand, boolean en) {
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
        player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_DRINK, 1.0f, 1.1f);
        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1.2, 0), 8, 0.4, 0.4, 0.4, 0);
    }

    private void handleManaPotion(Player player, PlayerProfile profile, ItemStack hand, boolean en) {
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

    private void handleAttackCharm(Player player, PlayerProfile profile, ItemStack hand, boolean en) {
        int dur = plugin.getConfig().getInt("consumables.charm-duration-seconds", 180);
        profile.setCharmExpireAtMillis(System.currentTimeMillis() + dur * 1000L);
        consumeOne(player, hand);
        player.playSound(player.getLocation(), Sound.ITEM_TOTEM_USE, 0.8f, 1.3f);
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&c🔥 Berserker Charm activated! (+25% Damage for " + dur + "s)"
                : "&c🔥 Đã kích hoạt Bùa Cuồng Nộ! (+25% Sát thương trong " + dur + "s)")));
    }

    private void handleRpgFood(Player player, PlayerProfile profile, ItemStack hand, String foodId, boolean en) {
        if (plugin.getCooldownManager().isOnCooldown(player.getUniqueId(), "rpg_food")) {
            double rem = plugin.getCooldownManager().getRemainingSeconds(player.getUniqueId(), "rpg_food");
            player.sendActionBar(ColorUtil.toComponent(String.format(en ? "&cFood CD: %.1fs" : "&cThức ăn đang hồi: %.1fs", rem)));
            return;
        }
        double hpGain;
        double manaGain;
        int foodGain;
        boolean grantRegen = false;
        switch (foodId) {
            case "rpg_food_steak" -> {
                hpGain = 8.0;
                manaGain = 25.0;
                foodGain = 8;
            }
            case "rpg_food_golden_apple" -> {
                hpGain = 14.0;
                manaGain = 45.0;
                foodGain = 10;
                grantRegen = true;
            }
            case "rpg_food_mushroom_stew" -> {
                hpGain = 6.0;
                manaGain = 40.0;
                foodGain = 6;
            }
            default -> {
                hpGain = 4.0;
                manaGain = 15.0;
                foodGain = 5;
            }
        }
        double maxHp = CompatUtil.getMaxHealth(player);
        player.setHealth(Math.min(maxHp, player.getHealth() + hpGain));
        double maxMana = plugin.getPlayerDataManager().getMaxMana(profile);
        profile.setCurrentMana(Math.min(maxMana, profile.getCurrentMana() + manaGain));
        player.setFoodLevel(Math.min(20, player.getFoodLevel() + foodGain));
        if (grantRegen) {
            PotionEffectType regen = CompatUtil.resolvePotionEffect("regeneration");
            if (regen != null) {
                player.addPotionEffect(new PotionEffect(regen, 100, 1));
            }
        }
        plugin.getCooldownManager().setCooldown(player.getUniqueId(), "rpg_food", 2.0);
        consumeOne(player, hand);
        player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EAT, 1.0f, 1.1f);
        player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1.1, 0), 4, 0.3, 0.3, 0.3, 0);
        player.sendActionBar(ColorUtil.toComponent(String.format(en
                ? "&a+%.0f HP &b+%.0f Mana"
                : "&aHồi +%.0f Máu &b+%.0f Mana", hpGain, manaGain)));
    }

    private void consumeOne(Player player, ItemStack hand) {
        plugin.getGuildManager().onProgress(player, com.kwokku.rpg.models.GuildQuestType.SKILL_COMBAT, "USE_FOOD", 1);
        if (hand.getAmount() <= 1) {
            player.getInventory().setItemInMainHand(null);
        } else {
            hand.setAmount(hand.getAmount() - 1);
        }
    }
}
