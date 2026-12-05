package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.EntityType;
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

    public static boolean isVanillaHostileMob(LivingEntity entity) {
        if (entity == null) {
            return false;
        }
        if (entity instanceof Monster) {
            return true;
        }
        EntityType type = entity.getType();
        return type == EntityType.SLIME
                || type == EntityType.MAGMA_CUBE
                || type == EntityType.GHAST
                || type == EntityType.PHANTOM
                || type == EntityType.HOGLIN
                || type == EntityType.SHULKER;
    }

    public static double getWildDamageMultiplier(int level) {
        int lv = Math.max(1, level);
        return Math.min(3.7, 1.0 + (lv - 1) * 0.055);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        LivingEntity entity = event.getEntity();
        if (!isVanillaHostileMob(entity)) {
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
            if (entity.getPersistentDataContainer().has(plugin.getKeys().emergencyBounty, PersistentDataType.BYTE)) {
                return;
            }
            if (entity.getPersistentDataContainer().has(plugin.getKeys().wildMobLevel, PersistentDataType.INTEGER)) {
                return;
            }

            int maxWildLv = Math.max(10, plugin.getConfig().getInt("leveling.wild-mob-max-level", 50));
            Location spawn = entity.getWorld().getSpawnLocation();
            double dist = entity.getLocation().distance(spawn);
            int distLv = 1 + (int) (dist / 85.0);

            int dimBonus = 0;
            World.Environment env = entity.getWorld().getEnvironment();
            if (env == World.Environment.NETHER) {
                dimBonus = 10;
            } else if (env == World.Environment.THE_END) {
                dimBonus = 18;
            }

            int variance = ThreadLocalRandom.current().nextInt(0, 5);
            int level = Math.max(1, Math.min(maxWildLv, distLv + dimBonus + variance));

            // Scale Max Health smoothly with mob level
            double origHp = CompatUtil.getMaxHealth(entity);
            double scaledHp = Math.round(origHp * (1.0 + (level - 1) * 0.08));
            CompatUtil.setBaseAttribute(entity, CompatUtil.maxHealthAttribute(), scaledHp);
            entity.setHealth(scaledHp);

            // Scale melee Attack Damage smoothly with mob level
            Attribute atkAttr = CompatUtil.attackDamageAttribute();
            if (atkAttr != null) {
                AttributeInstance atkInst = entity.getAttribute(atkAttr);
                if (atkInst != null && atkInst.getBaseValue() > 0.0) {
                    double scaledDmg = atkInst.getBaseValue() * getWildDamageMultiplier(level);
                    atkInst.setBaseValue(scaledDmg);
                }
            }

            // Slight movement speed increase for higher-level wild mobs (max +15%)
            Attribute spdAttr = CompatUtil.movementSpeedAttribute();
            if (spdAttr != null) {
                AttributeInstance spdInst = entity.getAttribute(spdAttr);
                if (spdInst != null && spdInst.getBaseValue() > 0.0) {
                    double spdBonus = Math.min(0.15, (level - 1) * 0.003);
                    spdInst.setBaseValue(spdInst.getBaseValue() * (1.0 + spdBonus));
                }
            }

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
        String lvColor;
        if (level >= 35) {
            lvColor = "&c&l";
        } else if (level >= 20) {
            lvColor = "&6";
        } else if (level >= 10) {
            lvColor = "&e";
        } else {
            lvColor = "&a";
        }
        entity.customName(ColorUtil.toComponent(lvColor + "[Lv." + level + "] &f" + cleanType + " &c❤ " + hp + "/" + maxHp));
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
