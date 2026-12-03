package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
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

        // Tranh nhan doi sat thuong neu dang gay sat thuong tu Skill Kiem Khi
        if (plugin.getSwordSkillListener().isApplyingSkillDamage(attacker.getUniqueId())) {
            return;
        }

        double multiplier = plugin.getPlayerDataManager().getDamageMultiplier(attacker.getUniqueId());
        if (multiplier > 1.0) {
            event.setDamage(event.getDamage() * multiplier);
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        boolean wasBoss = plugin.getPortalManager().isBoss(entity.getUniqueId());
        boolean wasPortalMob = plugin.getPortalManager().isPortalMob(entity.getUniqueId());

        plugin.getPortalManager().handleEntityDeath(entity);

        if (wasBoss) {
            return;
        }

        Player killer = entity.getKiller();
        if (killer == null) {
            return;
        }

        if (wasPortalMob) {
            int eliteExp = plugin.getConfig().getInt("leveling.elite-kill-exp", 60);
            plugin.getPlayerDataManager().addExp(killer, eliteExp);
            return;
        }

        if (entity instanceof Enemy) {
            int mobExp = plugin.getConfig().getInt("leveling.mob-kill-exp", 25);
            plugin.getPlayerDataManager().addExp(killer, mobExp);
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
