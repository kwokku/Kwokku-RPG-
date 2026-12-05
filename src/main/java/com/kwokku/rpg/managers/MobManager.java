package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class MobManager {

    private final KwokkuRPG plugin;
    private final Map<UUID, BukkitTask> bossAiTasks = new ConcurrentHashMap<>();

    public MobManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public LivingEntity spawnElite(Location loc, PortalTier tier) {
        EntityType type = switch (tier) {
            case TIER_1 -> EntityType.ZOMBIE;
            case TIER_2 -> EntityType.SKELETON;
            case TIER_3 -> EntityType.PIGLIN_BRUTE;
            case TIER_4 -> EntityType.STRAY;
            case TIER_5 -> EntityType.WITHER_SKELETON;
        };
        LivingEntity mob = (LivingEntity) loc.getWorld().spawnEntity(loc, type);
        double hp = 45.0 + tier.getDifficultyLevel() * 2.5;
        CompatUtil.setBaseAttribute(mob, CompatUtil.maxHealthAttribute(), hp);
        CompatUtil.setBaseAttribute(mob, CompatUtil.attackDamageAttribute(), 5.0 + tier.getTierNumber() * 2.2);
        mob.setHealth(hp);
        mob.customName(ColorUtil.toComponent("&e⚔ Tinh Anh Tầng " + tier.getTierNumber() + " &7[Lv." + tier.getDifficultyLevel() + "]"));
        mob.setCustomNameVisible(true);
        mob.setRemoveWhenFarAway(false);

        mob.getPersistentDataContainer().set(plugin.getKeys().mobRole, PersistentDataType.STRING, "ELITE");
        mob.getPersistentDataContainer().set(plugin.getKeys().mobTier, PersistentDataType.INTEGER, tier.getTierNumber());
        equipMob(mob, tier, false);
        return mob;
    }

    public LivingEntity spawnBoss(Location loc, PortalTier tier, Location arenaCenter) {
        LivingEntity boss = (LivingEntity) loc.getWorld().spawnEntity(loc, tier.getBossEntityType());
        double hp = tier.getBossMaxHealth();
        CompatUtil.setBaseAttribute(boss, CompatUtil.maxHealthAttribute(), hp);
        CompatUtil.setBaseAttribute(boss, CompatUtil.attackDamageAttribute(), tier.getBossDamage());
        CompatUtil.setBaseAttribute(boss, CompatUtil.movementSpeedAttribute(), 0.29 + tier.getTierNumber() * 0.015);
        boss.setHealth(hp);
        boss.customName(ColorUtil.toComponent(tier.getBossDisplayName(false) + " &c[Lv." + tier.getDifficultyLevel() + "]"));
        boss.setCustomNameVisible(true);
        boss.setRemoveWhenFarAway(false);

        boss.getPersistentDataContainer().set(plugin.getKeys().mobRole, PersistentDataType.STRING, "BOSS");
        boss.getPersistentDataContainer().set(plugin.getKeys().mobTier, PersistentDataType.INTEGER, tier.getTierNumber());
        boss.getPersistentDataContainer().set(plugin.getKeys().bossPhase, PersistentDataType.INTEGER, 1);

        equipMob(boss, tier, true);
        // Apply 1.5x-1.8x scale + 4-tick Particle Wings & Aura engine
        plugin.getSkillEffectEngine().attachBossVisuals(boss, tier);
        // Start Boss AI utilizing the 4 mathematical skills
        startBossSkillLoop(boss, tier, arenaCenter);
        return boss;
    }

    private void equipMob(LivingEntity mob, PortalTier tier, boolean isBoss) {
        EntityEquipment eq = mob.getEquipment();
        if (eq == null) {
            return;
        }
        Material helmet;
        Material chest;
        Material legs;
        Material boots;
        Material weapon;

        switch (tier) {
            case TIER_1 -> {
                helmet = Material.IRON_HELMET;
                chest = Material.CHAINMAIL_CHESTPLATE;
                legs = Material.IRON_LEGGINGS;
                boots = Material.IRON_BOOTS;
                weapon = isBoss ? Material.IRON_AXE : Material.IRON_SWORD;
            }
            case TIER_2 -> {
                helmet = Material.GOLDEN_HELMET;
                chest = Material.IRON_CHESTPLATE;
                legs = Material.IRON_LEGGINGS;
                boots = Material.IRON_BOOTS;
                weapon = isBoss ? Material.BLAZE_ROD : Material.BOW;
            }
            case TIER_3 -> {
                helmet = Material.NETHERITE_HELMET;
                chest = Material.NETHERITE_CHESTPLATE;
                legs = Material.DIAMOND_LEGGINGS;
                boots = Material.NETHERITE_BOOTS;
                weapon = Material.NETHERITE_AXE;
            }
            case TIER_4 -> {
                helmet = Material.DIAMOND_HELMET;
                chest = Material.DIAMOND_CHESTPLATE;
                legs = Material.DIAMOND_LEGGINGS;
                boots = Material.DIAMOND_BOOTS;
                weapon = Material.TRIDENT;
            }
            default -> {
                helmet = Material.NETHERITE_HELMET;
                chest = Material.NETHERITE_CHESTPLATE;
                legs = Material.NETHERITE_LEGGINGS;
                boots = Material.NETHERITE_BOOTS;
                weapon = Material.NETHERITE_SWORD;
            }
        }
        eq.setHelmet(new ItemStack(helmet));
        eq.setChestplate(new ItemStack(chest));
        eq.setLeggings(new ItemStack(legs));
        eq.setBoots(new ItemStack(boots));
        eq.setItemInMainHand(new ItemStack(weapon));
        eq.setHelmetDropChance(0f);
        eq.setChestplateDropChance(0f);
        eq.setLeggingsDropChance(0f);
        eq.setBootsDropChance(0f);
        eq.setItemInMainHandDropChance(0f);
    }

    private void startBossSkillLoop(LivingEntity boss, PortalTier tier, Location arenaCenter) {
        stopBossAi(boss.getUniqueId());
        long intervalTicks = Math.max(70L, 140L - tier.getTierNumber() * 14L);

        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                if (!boss.isValid() || boss.isDead()) {
                    bossAiTasks.remove(boss.getUniqueId());
                    plugin.getSkillEffectEngine().detachBossVisuals(boss.getUniqueId());
                    cancel();
                    return;
                }
                // Check Tier 5 Phase 2 transition
                if (tier == PortalTier.TIER_5) {
                    Integer phase = boss.getPersistentDataContainer().get(plugin.getKeys().bossPhase, PersistentDataType.INTEGER);
                    if ((phase == null || phase < 2) && boss.getHealth() <= CompatUtil.getMaxHealth(boss) * 0.5) {
                        plugin.getSkillEffectEngine().announceBossPhase2(boss, arenaCenter);
                    }
                }

                List<Player> nearbyPlayers = new ArrayList<>();
                for (Entity e : boss.getWorld().getNearbyEntities(arenaCenter, 26, 14, 26)) {
                    if (e instanceof Player p && p.isValid() && !p.isDead()) {
                        nearbyPlayers.add(p);
                    }
                }
                if (nearbyPlayers.isEmpty()) {
                    return;
                }

                Player target = nearbyPlayers.get(ThreadLocalRandom.current().nextInt(nearbyPlayers.size()));
                SkillEffectEngine fx = plugin.getSkillEffectEngine();
                double skillDmg = tier.getBossDamage() * (fx.isBossPhase2(boss) ? 1.35 : 1.0);

                switch (tier) {
                    case TIER_1 -> {
                        if (ThreadLocalRandom.current().nextBoolean()) {
                            fx.castCurvedFireball(boss, target.getLocation(), skillDmg, true);
                        } else {
                            Vector dir = target.getLocation().toVector().subtract(boss.getLocation().toVector());
                            fx.castTornadoVortex(boss, boss.getLocation(), dir, skillDmg * 0.45, true);
                        }
                    }
                    case TIER_2 -> {
                        if (ThreadLocalRandom.current().nextBoolean()) {
                            fx.castChainLightning(boss, boss.getEyeLocation(), target, skillDmg, true);
                        } else {
                            fx.castCurvedFireball(boss, target.getLocation(), skillDmg, true);
                        }
                    }
                    case TIER_3 -> {
                        if (ThreadLocalRandom.current().nextBoolean()) {
                            fx.castMeteorShower(boss, target.getLocation(), skillDmg * 0.85, true);
                        } else {
                            fx.castCurvedFireball(boss, target.getLocation(), skillDmg * 1.1, true);
                        }
                    }
                    case TIER_4 -> {
                        int pick = ThreadLocalRandom.current().nextInt(3);
                        if (pick == 0) {
                            Vector dir = target.getLocation().toVector().subtract(boss.getLocation().toVector());
                            fx.castTornadoVortex(boss, boss.getLocation(), dir, skillDmg * 0.55, true);
                        } else if (pick == 1) {
                            fx.castChainLightning(boss, boss.getEyeLocation(), target, skillDmg, true);
                        } else {
                            fx.castFrostNova(boss, boss.getLocation(), skillDmg * 0.9, true);
                        }
                    }
                    case TIER_5 -> {
                        int pick = ThreadLocalRandom.current().nextInt(4);
                        switch (pick) {
                            case 0 -> fx.castMeteorShower(boss, target.getLocation(), skillDmg * 0.9, true);
                            case 1 -> fx.castChainLightning(boss, boss.getEyeLocation(), target, skillDmg * 1.05, true);
                            case 2 -> {
                                Vector dir = target.getLocation().toVector().subtract(boss.getLocation().toVector());
                                fx.castTornadoVortex(boss, boss.getLocation(), dir, skillDmg * 0.6, true);
                            }
                            default -> fx.castCurvedFireball(boss, target.getLocation(), skillDmg * 1.15, true);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 60L, intervalTicks);

        bossAiTasks.put(boss.getUniqueId(), task);
    }

    public void stopBossAi(UUID bossUuid) {
        BukkitTask task = bossAiTasks.remove(bossUuid);
        if (task != null && !task.isCancelled()) {
            task.cancel();
        }
    }

    public void stopAllBossAi() {
        for (BukkitTask task : bossAiTasks.values()) {
            if (task != null && !task.isCancelled()) {
                task.cancel();
            }
        }
        bossAiTasks.clear();
    }

    public String getMobRole(LivingEntity entity) {
        if (entity == null) {
            return null;
        }
        return entity.getPersistentDataContainer().get(plugin.getKeys().mobRole, PersistentDataType.STRING);
    }

    public PortalTier getMobTier(LivingEntity entity) {
        if (entity == null) {
            return PortalTier.TIER_1;
        }
        Integer num = entity.getPersistentDataContainer().get(plugin.getKeys().mobTier, PersistentDataType.INTEGER);
        return PortalTier.fromNumber(num == null ? 1 : num);
    }
}
