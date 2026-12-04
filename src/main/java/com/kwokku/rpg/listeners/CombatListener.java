package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.managers.LootManager;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.models.RpgRarity;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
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
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

public final class CombatListener implements Listener {

    private final KwokkuRPG plugin;

    public CombatListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBossProjectileExplode(EntityExplodeEvent event) {
        if (plugin.getPortalManager().isBossProjectile(event.getEntity())) {
            event.blockList().clear();
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        Player attacker = resolveAttacker(event.getDamager());
        if (attacker == null) {
            return;
        }

        if (!plugin.getSwordSkillListener().isApplyingSkillDamage(attacker.getUniqueId())
                && !plugin.getElementalBowListener().isApplyingBowMagicDamage(attacker.getUniqueId())) {
            double multiplier = plugin.getPlayerDataManager().getTotalDamageMultiplier(attacker);
            if (multiplier > 1.0) {
                event.setDamage(event.getDamage() * multiplier);
            }
        }

        // Co che Tang 3 (Obsidian Titan): giam 90% sat thuong khi con Tru Tinh The
        if (plugin.getPortalManager().shouldReduceBossDamage(event.getEntity().getUniqueId())) {
            event.setDamage(event.getDamage() * 0.10);
            int pillars = plugin.getPortalManager().getAliveCrystalPillarCount();
            attacker.sendActionBar(ColorUtil.toComponent(
                    "&d🛡 Giáp Tinh Thể giảm 90% sát thương! Hãy phá hết Trụ Tinh Thể (&e" + pillars + "/3&d)!"
            ));
        }

        if (plugin.getPortalManager().isPortalMob(event.getEntity().getUniqueId())) {
            plugin.getPortalManager().recordParticipant(attacker, event.getFinalDamage());
        }

        // Kiem tra chuyen Pha 2 cho Abyssal Sovereign (duoi 50% mau)
        if (event.getEntity() instanceof LivingEntity living && plugin.getPortalManager().isBoss(living.getUniqueId())) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (living.isValid() && !living.isDead()) {
                    plugin.getPortalManager().checkBossPhaseTransition(living);
                }
            });
        }

        // Hieu ung Hut Mau khi danh quai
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
        Player killer = entity.getKiller();

        boolean wasCrystalPillar = plugin.getPortalManager().isCrystalPillar(entity.getUniqueId());
        boolean wasBoss = plugin.getPortalManager().isBoss(entity.getUniqueId());
        boolean wasWaveMob = plugin.getPortalManager().isWaveMob(entity.getUniqueId());
        boolean wasAnyPortalMob = plugin.getPortalManager().isPortalMob(entity.getUniqueId());
        int mobLevel = plugin.getMobManager().getMobLevel(entity);
        PortalTier activeTier = plugin.getPortalManager().getCurrentTier();

        if (wasCrystalPillar) {
            event.getDrops().clear();
            plugin.getPortalManager().handleEntityDeath(entity);
            return;
        }

        // XOA BO roi tien te truc tiep: chi roi trang bi RPG theo Tang hoac Thit Thoi Dot Bien
        if (wasBoss) {
            dropBossGearLoot(dropLoc, killer, mobLevel, activeTier);
        } else if (wasWaveMob) {
            dropEliteGearLoot(dropLoc, killer, mobLevel, activeTier);
        } else if (!wasAnyPortalMob && entity instanceof Enemy) {
            dropWildMobLoot(event, dropLoc, killer);
        }

        plugin.getPortalManager().handleEntityDeath(entity);

        if (killer != null && (entity instanceof Enemy || wasBoss || wasWaveMob)) {
            plugin.getQuestManager().recordMobKill(killer);
        }

        if (wasBoss || killer == null) {
            return;
        }

        if (wasWaveMob) {
            double eliteExp = plugin.getPortalManager().calculateEliteExpReward(mobLevel);
            plugin.getPlayerDataManager().addExp(killer, eliteExp);
            killer.sendActionBar(ColorUtil.toComponent(
                    "&a+&e" + ColorUtil.formatDecimal(eliteExp) + " EXP &7(Quái Cánh Cổng Lv." + mobLevel + ")"
            ));
            return;
        }

        if (!wasAnyPortalMob && entity instanceof Enemy) {
            double minExp = plugin.getConfig().getDouble("leveling.wild-mob-exp-min", 0.1);
            double maxExp = plugin.getConfig().getDouble("leveling.wild-mob-exp-max", 0.3);
            double raw = ThreadLocalRandom.current().nextDouble(minExp, maxExp + 0.0001);
            double wildExp = Math.round(raw * 10.0) / 10.0;
            plugin.getPlayerDataManager().addExp(killer, wildExp);
        }
    }

    private void dropWildMobLoot(EntityDeathEvent event, Location loc, Player killer) {
        if (loc.getWorld() == null) {
            return;
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        LootManager loot = plugin.getLootManager();

        event.getDrops().removeIf(item -> item != null && item.getType() == Material.ROTTEN_FLESH);
        double fleshChance = plugin.getConfig().getDouble("drops.wild-rotten-flesh-chance", 0.70);
        if (random.nextDouble() < fleshChance) {
            int qty = random.nextInt(1, 4);
            loc.getWorld().dropItemNaturally(loc, loot.createMutatedRottenFlesh(qty));
        }

        double baseGearChance = plugin.getConfig().getDouble("drops.wild-gear-base-chance", 0.03);
        double luckBonus = killer != null ? (plugin.getPlayerDataManager().getTotalLuckPercent(killer) / 100.0) : 0.0;
        double finalChance = Math.min(0.35, baseGearChance * (1.0 + luckBonus));

        if (random.nextDouble() < finalChance) {
            ItemStack lowGear = loot.rollWildLowTierGear();
            loc.getWorld().dropItemNaturally(loc, lowGear);
            if (killer != null) {
                killer.sendMessage(ColorUtil.toComponent(
                        plugin.getPrefix() + "&7Quái vật vừa đánh rơi một món trang bị cũ kỹ!"
                ));
            }
        }

        double bowBaseChance = plugin.getConfig().getDouble("bows.wild-bow-drop-chance", 0.015);
        double bowFinalChance = Math.min(0.15, bowBaseChance * (1.0 + luckBonus));
        if (random.nextDouble() < bowFinalChance) {
            ItemStack bowDrop = loot.rollElementalBowDrop();
            loc.getWorld().dropItemNaturally(loc, bowDrop);
            if (killer != null) {
                killer.sendMessage(ColorUtil.toComponent(
                        plugin.getPrefix() + "&d✦ Quái vật vừa đánh rơi một &eCung Nguyên Tố&d!"
                ));
            }
        }
    }

    private void dropEliteGearLoot(Location loc, Player killer, int portalLevel, PortalTier tier) {
        if (loc.getWorld() == null) {
            return;
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double baseChance = plugin.getConfig().getDouble("drops.elite-gear-base-chance", 0.14);
        double luckBonus = killer != null ? (plugin.getPlayerDataManager().getTotalLuckPercent(killer) / 100.0) : 0.0;
        double finalChance = Math.min(0.65, baseChance * (1.0 + luckBonus));

        if (random.nextDouble() < finalChance) {
            ItemStack gear = plugin.getLootManager().rollTierPortalGearDrop(tier, false, portalLevel);
            loc.getWorld().dropItemNaturally(loc, gear);
            for (Player near : loc.getWorld().getPlayers()) {
                if (near.getLocation().distanceSquared(loc) <= 1600.0) {
                    near.sendMessage(ColorUtil.toComponent(
                            plugin.getPrefix() + "&d✦ Quái Cánh Cổng Tầng " + tier.getTierNumber() + " vừa đánh rơi trang bị RPG!"
                    ));
                }
            }
        }

        double eliteBowChance = Math.min(0.30, plugin.getConfig().getDouble("bows.elite-bow-drop-chance", 0.06) * (1.0 + luckBonus));
        if (random.nextDouble() < eliteBowChance) {
            ItemStack bowDrop = plugin.getLootManager().rollElementalBowDrop();
            loc.getWorld().dropItemNaturally(loc, bowDrop);
            for (Player near : loc.getWorld().getPlayers()) {
                if (near.getLocation().distanceSquared(loc) <= 1600.0) {
                    near.sendMessage(ColorUtil.toComponent(
                            plugin.getPrefix() + "&6✦ Quái Tinh Nhuệ Cánh Cổng vừa đánh rơi &eCung Nguyên Tố&6!"
                    ));
                }
            }
        }
    }

    private void dropBossGearLoot(Location loc, Player killer, int bossLevel, PortalTier tier) {
        if (loc.getWorld() == null) {
            return;
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double baseChance = plugin.getConfig().getDouble("drops.boss-gear-base-chance", 0.90);
        double luckBonus = killer != null ? (plugin.getPlayerDataManager().getTotalLuckPercent(killer) / 100.0) : 0.0;
        double finalChance = Math.min(1.0, baseChance * (1.0 + luckBonus));

        if (random.nextDouble() < finalChance) {
            ItemStack bossGear = plugin.getLootManager().rollTierPortalGearDrop(tier, true, bossLevel);
            loc.getWorld().dropItemNaturally(loc, bossGear);
            if (plugin.getWeaponManager().getRarity(bossGear) == RpgRarity.MYTHIC) {
                Bukkit.getServer().sendMessage(ColorUtil.toComponent(
                        plugin.getPrefix() + "&4&l★ KỲ TÍCH VỰC THẲM! &fBoss " + tier.getBossDisplayName()
                                + " &fvừa đánh rơi trang bị bậc &4&lTHẦN THOẠI (MYTHIC)&f!"
                ));
            }
        }

        double bossBowChance = Math.min(0.75, plugin.getConfig().getDouble("bows.boss-bow-drop-chance", 0.25) * (1.0 + luckBonus));
        if (random.nextDouble() < bossBowChance) {
            ItemStack bowDrop = plugin.getLootManager().rollElementalBowDrop();
            loc.getWorld().dropItemNaturally(loc, bowDrop);
            for (Player near : loc.getWorld().getPlayers()) {
                if (near.getLocation().distanceSquared(loc) <= 2500.0) {
                    near.sendMessage(ColorUtil.toComponent(
                            plugin.getPrefix() + "&6&l★ BOSS CÁNH CỔNG vừa đánh rơi &e&lCung Nguyên Tố&6&l!"
                    ));
                }
            }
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
