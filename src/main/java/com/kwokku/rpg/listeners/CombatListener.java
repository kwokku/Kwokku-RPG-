package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.managers.CurrencyManager;
import com.kwokku.rpg.managers.LootManager;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Location;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

public final class CombatListener implements Listener {

    private final KwokkuRPG plugin;

    public CombatListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        Player attacker = resolveAttacker(event.getDamager());
        if (attacker == null) {
            return;
        }

        if (plugin.getPortalManager().isPortalMob(event.getEntity().getUniqueId())) {
            plugin.getPortalManager().recordParticipant(attacker);
        }

        if (!plugin.getSwordSkillListener().isApplyingSkillDamage(attacker.getUniqueId())) {
            double multiplier = plugin.getPlayerDataManager().getTotalDamageMultiplier(attacker);
            if (multiplier > 1.0) {
                event.setDamage(event.getDamage() * multiplier);
            }
        }

        // Ap dung hieu ung Hut Mau khi danh quai
        if (event.getEntity() instanceof LivingEntity && !(event.getEntity() instanceof Player)) {
            double lifestealPct = plugin.getPlayerDataManager().getEquippedLifestealPercent(attacker);
            if (lifestealPct > 0.0 && !attacker.isDead()) {
                double healAmount = event.getFinalDamage() * (lifestealPct / 100.0);
                if (healAmount > 0.05) {
                    double maxHp = CompatUtil.getMaxHealth(attacker);
                    attacker.setHealth(Math.min(maxHp, attacker.getHealth() + healAmount));
                }
            }
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        Location dropLoc = entity.getLocation();
        boolean wasBoss = plugin.getPortalManager().isBoss(entity.getUniqueId());
        boolean wasWaveMob = plugin.getPortalManager().isWaveMob(entity.getUniqueId());

        if (wasBoss) {
            dropBossLoot(dropLoc);
        } else if (wasWaveMob) {
            dropEliteLoot(dropLoc);
        }

        plugin.getPortalManager().handleEntityDeath(entity);

        if (wasBoss) {
            return;
        }

        Player killer = entity.getKiller();
        if (killer == null) {
            return;
        }

        if (wasWaveMob) {
            int eliteExp = plugin.getConfig().getInt("leveling.elite-kill-exp", 60);
            plugin.getPlayerDataManager().addExp(killer, eliteExp);
            return;
        }

        if (entity instanceof Enemy) {
            int mobExp = plugin.getConfig().getInt("leveling.mob-kill-exp", 25);
            plugin.getPlayerDataManager().addExp(killer, mobExp);
        }
    }

    private void dropEliteLoot(Location loc) {
        if (loc.getWorld() == null) {
            return;
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        CurrencyManager cm = plugin.getCurrencyManager();
        LootManager loot = plugin.getLootManager();

        double copperChance = plugin.getConfig().getDouble("drops.elite-copper-chance", 0.75);
        if (random.nextDouble() < copperChance) {
            int min = plugin.getConfig().getInt("drops.elite-copper-min", 1);
            int max = plugin.getConfig().getInt("drops.elite-copper-max", 3);
            int count = random.nextInt(min, max + 1);
            loc.getWorld().dropItemNaturally(loc, cm.createCoin(CurrencyManager.CoinType.COPPER, count));
        }

        double gearChance = plugin.getConfig().getDouble("drops.elite-gear-chance", 0.12);
        if (random.nextDouble() < gearChance) {
            ItemStack gear = loot.rollRandomGearDrop(false);
            loc.getWorld().dropItemNaturally(loc, gear);
            for (Player near : loc.getWorld().getPlayers()) {
                if (near.getLocation().distanceSquared(loc) <= 1600.0) {
                    near.sendMessage(ColorUtil.toComponent(
                            plugin.getPrefix() + "&d✦ Quái Tinh Nhuệ vừa đánh rơi trang bị RPG quý hiếm!"
                    ));
                }
            }
        }
    }

    private void dropBossLoot(Location loc) {
        if (loc.getWorld() == null) {
            return;
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        CurrencyManager cm = plugin.getCurrencyManager();
        LootManager loot = plugin.getLootManager();

        int copperMin = plugin.getConfig().getInt("drops.boss-copper-min", 5);
        int copperMax = plugin.getConfig().getInt("drops.boss-copper-max", 10);
        int copperCount = random.nextInt(copperMin, copperMax + 1);
        loc.getWorld().dropItemNaturally(loc, cm.createCoin(CurrencyManager.CoinType.COPPER, copperCount));

        int silverMin = plugin.getConfig().getInt("drops.boss-silver-min", 1);
        int silverMax = plugin.getConfig().getInt("drops.boss-silver-max", 3);
        int silverCount = random.nextInt(silverMin, silverMax + 1);
        loc.getWorld().dropItemNaturally(loc, cm.createCoin(CurrencyManager.CoinType.SILVER, silverCount));

        double goldChance = plugin.getConfig().getDouble("drops.boss-gold-chance", 0.25);
        if (random.nextDouble() < goldChance) {
            loc.getWorld().dropItemNaturally(loc, cm.createCoin(CurrencyManager.CoinType.GOLD, 1));
        }

        double gearChance = plugin.getConfig().getDouble("drops.boss-gear-chance", 0.85);
        if (random.nextDouble() < gearChance) {
            ItemStack bossGear = loot.rollRandomGearDrop(true);
            loc.getWorld().dropItemNaturally(loc, bossGear);
        }
    }

    private Player resolveAttacker(Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        return null;
    }
}
