package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import org.bukkit.Bukkit;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;

public final class MobSpawnListener implements Listener {

    private final KwokkuRPG plugin;

    public MobSpawnListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (!(event.getEntity() instanceof Enemy)) {
            return;
        }
        // Bo qua quai duoc trieu hoi bang plugin (CUSTOM) de PortalManager tu gan cap do rieng
        if (event.getSpawnReason() == CreatureSpawnEvent.SpawnReason.CUSTOM) {
            return;
        }

        LivingEntity mob = event.getEntity();
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (mob.isValid() && !mob.isDead()) {
                plugin.getMobManager().setupWildMob(mob);
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMobDamaged(EntityDamageEvent event) {
        if (event.getEntity() instanceof LivingEntity mob && plugin.getMobManager().isManagedMob(mob)) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (mob.isValid() && !mob.isDead()) {
                    plugin.getMobManager().updateMobHealthBar(mob);
                }
            });
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMobRegain(EntityRegainHealthEvent event) {
        if (event.getEntity() instanceof LivingEntity mob && plugin.getMobManager().isManagedMob(mob)) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (mob.isValid() && !mob.isDead()) {
                    plugin.getMobManager().updateMobHealthBar(mob);
                }
            });
        }
    }
}
