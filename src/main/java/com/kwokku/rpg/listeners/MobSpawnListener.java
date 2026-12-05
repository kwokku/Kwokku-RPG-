package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.persistence.PersistentDataType;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class MobSpawnListener implements Listener {

    private final KwokkuRPG plugin;

    public MobSpawnListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Monster)) {
            return;
        }
        if (plugin.getDungeonArenaManager().isDungeonWorld(entity.getWorld())) {
            return;
        }
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!entity.isValid() || entity.isDead()) {
                return;
            }
            if (plugin.getMobManager().getMobRole(entity) != null) {
                return;
            }
            if (entity.getPersistentDataContainer().has(plugin.getKeys().wildMobLevel, PersistentDataType.INTEGER)) {
                return;
            }
            Location spawn = entity.getWorld().getSpawnLocation();
            double dist = entity.getLocation().distance(spawn);
            int baseLv = Math.max(1, Math.min(20, 1 + (int) (dist / 120.0)));
            int level = Math.max(1, Math.min(25, baseLv + ThreadLocalRandom.current().nextInt(0, 5)));

            double origHp = CompatUtil.getMaxHealth(entity);
            double scaledHp = Math.round(origHp * (1.0 + level * 0.04));
            CompatUtil.setBaseAttribute(entity, CompatUtil.maxHealthAttribute(), scaledHp);
            entity.setHealth(scaledHp);
            entity.getPersistentDataContainer().set(plugin.getKeys().wildMobLevel, PersistentDataType.INTEGER, level);
            updateWildName(entity, level);
        }, 1L);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMobDamaged(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }
        Integer level = entity.getPersistentDataContainer().get(plugin.getKeys().wildMobLevel, PersistentDataType.INTEGER);
        if (level == null) {
            return;
        }
        final int lv = level;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (entity.isValid() && !entity.isDead()) {
                updateWildName(entity, lv);
            }
        }, 1L);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMobRegain(EntityRegainHealthEvent event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) {
            return;
        }
        Integer level = entity.getPersistentDataContainer().get(plugin.getKeys().wildMobLevel, PersistentDataType.INTEGER);
        if (level == null) {
            return;
        }
        final int lv = level;
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (entity.isValid() && !entity.isDead()) {
                updateWildName(entity, lv);
            }
        }, 1L);
    }

    private void updateWildName(LivingEntity entity, int level) {
        int hp = (int) Math.max(0, Math.ceil(entity.getHealth()));
        int maxHp = (int) Math.max(1, Math.ceil(CompatUtil.getMaxHealth(entity)));
        String cleanType = formatEntityType(entity.getType().name());
        entity.customName(ColorUtil.toComponent("&7[Lv." + level + "] &f" + cleanType + " &c❤ " + hp + "/" + maxHp));
        entity.setCustomNameVisible(true);
    }

    private String formatEntityType(String raw) {
        String[] parts = raw.toLowerCase(Locale.ROOT).split("_");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].isEmpty()) {
                continue;
            }
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(parts[i].charAt(0))).append(parts[i].substring(1));
        }
        return sb.toString();
    }
}
