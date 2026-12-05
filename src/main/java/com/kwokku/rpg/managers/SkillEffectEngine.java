package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class SkillEffectEngine {

    private static final Particle.DustOptions CRIMSON_PHASE2_DUST =
            new Particle.DustOptions(Color.fromRGB(225, 18, 18), 1.65f);
    private static final Particle.DustOptions RED_WARNING_DUST =
            new Particle.DustOptions(Color.fromRGB(255, 35, 35), 1.4f);

    // Parametric wing silhouette offsets (horizontal span, vertical offset)
    private static final double[][] WING_SHAPE = {
            {0.45, 0.20}, {0.85, 0.55}, {1.25, 0.90}, {1.65, 1.15}, {2.05, 1.30},
            {2.35, 1.05}, {2.10, 0.65}, {1.75, 0.35}, {1.35, 0.10}, {0.95, -0.10},
            {1.55, 0.70}, {1.95, 0.85}, {1.15, 0.45}, {0.65, 0.05}, {1.60, -0.15}
    };

    private final KwokkuRPG plugin;
    private final Map<UUID, BukkitTask> bossAuraTasks = new ConcurrentHashMap<>();

    public SkillEffectEngine(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    // =========================================================================
    // 1. BOSS SCALE (1.5x - 1.8x) & 4-TICK PARTICLE WINGS / AURA ENGINE
    // =========================================================================

    public void attachBossVisuals(LivingEntity boss, PortalTier tier) {
        if (boss == null || tier == null) {
            return;
        }
        // Scale boss to 1.5x - 1.8x via Attribute.GENERIC_SCALE / Registry
        CompatUtil.setEntityScale(boss, tier.getBossScale());
        detachBossVisuals(boss.getUniqueId());

        BukkitTask task = new BukkitRunnable() {
            private int step = 0;

            @Override
            public void run() {
                if (!boss.isValid() || boss.isDead()) {
                    bossAuraTasks.remove(boss.getUniqueId());
                    cancel();
                    return;
                }
                World world = boss.getWorld();
                Location base = boss.getLocation();
                double angle = step * 0.28;

                switch (tier) {
                    case TIER_1 -> drawMagicCircle(world, base, 2.2, angle, Particle.HAPPY_VILLAGER, Particle.WITCH);
                    case TIER_2 -> drawMagicCircle(world, base, 2.5, angle, Particle.WITCH, Particle.HAPPY_VILLAGER);
                    case TIER_3 -> drawLavaEmberAura(world, base, angle);
                    case TIER_4 -> drawParticleWings(world, base, 1.35, 1.0, step,
                            Particle.SNOWFLAKE, Particle.SOUL_FIRE_FLAME, false);
                    case TIER_5 -> {
                        boolean phase2 = isBossPhase2(boss);
                        drawParticleWings(world, base, 1.65, 1.25, step,
                                Particle.FLAME, Particle.DRAGON_BREATH, phase2);
                        if (phase2) {
                            drawCrimsonPhase2Ring(world, base, angle);
                        }
                    }
                }
                step++;
            }
        }.runTaskTimer(plugin, 0L, 4L);

        bossAuraTasks.put(boss.getUniqueId(), task);
    }

    public void detachBossVisuals(UUID bossUuid) {
        BukkitTask existing = bossAuraTasks.remove(bossUuid);
        if (existing != null && !existing.isCancelled()) {
            existing.cancel();
        }
    }

    public void clearAllBossVisuals() {
        for (BukkitTask task : bossAuraTasks.values()) {
            if (task != null && !task.isCancelled()) {
                task.cancel();
            }
        }
        bossAuraTasks.clear();
    }

    public boolean isBossPhase2(LivingEntity boss) {
        if (boss == null) {
            return false;
        }
        Integer phase = boss.getPersistentDataContainer().get(plugin.getKeys().bossPhase, PersistentDataType.INTEGER);
        if (phase != null && phase >= 2) {
            return true;
        }
        double maxHp = CompatUtil.getMaxHealth(boss);
        return maxHp > 0 && boss.getHealth() <= maxHp * 0.5;
    }

    private void drawMagicCircle(World world, Location center, double radius, double angleOffset, Particle primary, Particle secondary) {
        int points = 20;
        for (int i = 0; i < points; i++) {
            double theta = angleOffset + (2.0 * Math.PI * i / points);
            double x = center.getX() + Math.cos(theta) * radius;
            double z = center.getZ() + Math.sin(theta) * radius;
            world.spawnParticle(primary, x, center.getY() + 0.12, z, 1, 0, 0, 0, 0);
            if (i % 4 == 0) {
                double innerX = center.getX() + Math.cos(-theta) * (radius * 0.6);
                double innerZ = center.getZ() + Math.sin(-theta) * (radius * 0.6);
                world.spawnParticle(secondary, innerX, center.getY() + 0.25, innerZ, 1, 0, 0, 0, 0);
            }
        }
    }

    private void drawLavaEmberAura(World world, Location center, double angle) {
        for (int i = 0; i < 6; i++) {
            double theta = angle + (Math.PI * 2.0 * i / 6.0);
            double r = 1.15 + Math.sin(angle * 1.5 + i) * 0.35;
            double yOff = ((angle * 0.6 + i * 0.45) % 2.8);
            double x = center.getX() + Math.cos(theta) * r;
            double z = center.getZ() + Math.sin(theta) * r;
            world.spawnParticle(Particle.FLAME, x, center.getY() + 0.3 + yOff, z, 1, 0.02, 0.05, 0.02, 0.01);
            if (i % 2 == 0) {
                world.spawnParticle(Particle.LAVA, x, center.getY() + 0.4 + yOff * 0.8, z, 1, 0, 0, 0, 0);
            }
        }
        world.spawnParticle(Particle.ASH, center.getX(), center.getY() + 1.4, center.getZ(), 6, 0.9, 0.9, 0.9, 0.01);
    }

    private void drawParticleWings(
            World world,
            Location center,
            double heightOffset,
            double wingScale,
            int step,
            Particle mainParticle,
            Particle edgeParticle,
            boolean crimsonPhase2
    ) {
        double yawRad = Math.toRadians(center.getYaw());
        // Forward vector on XZ plane: (-sin(yaw), cos(yaw))
        double forwardX = -Math.sin(yawRad);
        double forwardZ = Math.cos(yawRad);
        // Right vector perpendicular to forward: (cos(yaw), sin(yaw))
        double rightX = Math.cos(yawRad);
        double rightZ = Math.sin(yawRad);

        // Sinusoidal flapping angle
        double flap = Math.sin(step * 0.55) * 0.38;
        double backBase = -0.45;

        for (int side : new int[]{-1, 1}) {
            for (int i = 0; i < WING_SHAPE.length; i++) {
                double sx = WING_SHAPE[i][0] * wingScale;
                double sy = WING_SHAPE[i][1] * wingScale;

                double lateral = sx * Math.cos(flap) * side;
                double depth = backBase - Math.abs(sx) * Math.sin(flap) * 0.65;

                double px = center.getX() + rightX * lateral + forwardX * depth;
                double py = center.getY() + heightOffset + sy;
                double pz = center.getZ() + rightZ * lateral + forwardZ * depth;

                if (crimsonPhase2) {
                    world.spawnParticle(Particle.DUST, px, py, pz, 1, 0.02, 0.02, 0.02, 0, CRIMSON_PHASE2_DUST);
                    if (i % 3 == 0) {
                        world.spawnParticle(Particle.FLAME, px, py, pz, 1, 0.02, 0.02, 0.02, 0.01);
                    }
                    if (i % 5 == 0) {
                        world.spawnParticle(Particle.LAVA, px, py, pz, 1, 0, 0, 0, 0);
                    }
                } else {
                    Particle chosen = (i % 3 == 0) ? edgeParticle : mainParticle;
                    world.spawnParticle(chosen, px, py, pz, 1, 0.01, 0.01, 0.01, 0.005);
                }
            }
        }
    }

    private void drawCrimsonPhase2Ring(World world, Location center, double angle) {
        for (int i = 0; i < 14; i++) {
            double theta = angle + (2.0 * Math.PI * i / 14.0);
            double x = center.getX() + Math.cos(theta) * 2.8;
            double z = center.getZ() + Math.sin(theta) * 2.8;
            world.spawnParticle(Particle.DUST, x, center.getY() + 0.15, z, 1, 0, 0, 0, 0, CRIMSON_PHASE2_DUST);
            if (i % 3 == 0) {
                world.spawnParticle(Particle.CRIMSON_SPORE, x, center.getY() + 0.6, z, 2, 0.15, 0.25, 0.15, 0.01);
            }
        }
    }

    // =========================================================================
    // 2. FOUR MATHEMATICAL PARTICLE SKILLS (FOR BOSSES & SPELLBOOKS)
    // =========================================================================

    /**
     * Skill 1: Curved Fireball (Parabolic arc from elevated start -> targetLoc, AoE fire explosion).
     */
    public void castCurvedFireball(LivingEntity caster, Location targetLoc, double damage, boolean hurtPlayers) {
        if (caster == null || targetLoc == null || targetLoc.getWorld() == null) {
            return;
        }
        World world = targetLoc.getWorld();
        Location start = caster.getEyeLocation().clone().add(0, 1.2, 0);
        Location end = targetLoc.clone();
        double distance = start.distance(end);
        double arcHeight = Math.max(4.5, Math.min(11.0, distance * 0.45));
        int totalTicks = Math.max(14, Math.min(34, (int) Math.round(distance * 1.4)));

        world.playSound(start, Sound.ENTITY_BLAZE_SHOOT, 1.2f, 0.85f);

        new BukkitRunnable() {
            private int tick = 0;

            @Override
            public void run() {
                if (tick > totalTicks) {
                    explodeFireball(caster, end, damage, hurtPlayers);
                    cancel();
                    return;
                }
                double t = (double) tick / totalTicks;
                double x = start.getX() + (end.getX() - start.getX()) * t;
                double z = start.getZ() + (end.getZ() - start.getZ()) * t;
                double linearY = start.getY() + (end.getY() - start.getY()) * t;
                double parabolicOffset = 4.0 * arcHeight * t * (1.0 - t);
                double y = linearY + parabolicOffset;

                Location point = new Location(world, x, y, z);
                world.spawnParticle(Particle.FLAME, point, 10, 0.22, 0.22, 0.22, 0.02);
                world.spawnParticle(Particle.LAVA, point, 4, 0.15, 0.15, 0.15, 0.01);
                world.spawnParticle(Particle.LARGE_SMOKE, point, 2, 0.1, 0.1, 0.1, 0.01);
                tick++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void explodeFireball(LivingEntity caster, Location center, double damage, boolean hurtPlayers) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }
        world.spawnParticle(Particle.EXPLOSION, center, 3, 0.6, 0.4, 0.6, 0.05);
        world.spawnParticle(Particle.FLAME, center, 45, 1.8, 0.8, 1.8, 0.12);
        world.spawnParticle(Particle.LAVA, center, 22, 1.4, 0.6, 1.4, 0.05);
        world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.3f, 0.9f);

        applySkillDamage(caster, center, 4.2, damage, hurtPlayers, target -> target.setFireTicks(60));
    }

    /**
     * Skill 2: Meteor Shower (1.5s red ground warning ring -> 5 to 7 diagonal meteors from +15 blocks).
     */
    public void castMeteorShower(LivingEntity caster, Location center, double damagePerMeteor, boolean hurtPlayers) {
        if (caster == null || center == null || center.getWorld() == null) {
            return;
        }
        World world = center.getWorld();
        Location groundCenter = center.clone();
        double areaRadius = 5.5;
        int meteorCount = ThreadLocalRandom.current().nextInt(5, 8); // 5 to 7 meteors

        world.playSound(groundCenter, Sound.ENTITY_WITHER_SPAWN, 0.8f, 1.6f);

        // Phase 1: 1.5s (30 ticks) red warning circle on ground
        new BukkitRunnable() {
            private int ticks = 0;

            @Override
            public void run() {
                if (ticks >= 30) {
                    launchMeteors(caster, groundCenter, areaRadius, meteorCount, damagePerMeteor, hurtPlayers);
                    cancel();
                    return;
                }
                int pts = 32;
                for (int i = 0; i < pts; i++) {
                    double theta = (2.0 * Math.PI * i / pts) + ticks * 0.08;
                    double rx = groundCenter.getX() + Math.cos(theta) * areaRadius;
                    double rz = groundCenter.getZ() + Math.sin(theta) * areaRadius;
                    world.spawnParticle(Particle.DUST, rx, groundCenter.getY() + 0.15, rz, 1, 0, 0, 0, 0, RED_WARNING_DUST);
                }
                // Inner crosshair warning
                if (ticks % 4 == 0) {
                    for (double r = -areaRadius; r <= areaRadius; r += 1.1) {
                        world.spawnParticle(Particle.DUST, groundCenter.getX() + r, groundCenter.getY() + 0.15, groundCenter.getZ(), 1, 0, 0, 0, 0, RED_WARNING_DUST);
                        world.spawnParticle(Particle.DUST, groundCenter.getX(), groundCenter.getY() + 0.15, groundCenter.getZ() + r, 1, 0, 0, 0, 0, RED_WARNING_DUST);
                    }
                }
                ticks += 2;
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }

    private void launchMeteors(
            LivingEntity caster,
            Location groundCenter,
            double areaRadius,
            int meteorCount,
            double damagePerMeteor,
            boolean hurtPlayers
    ) {
        World world = groundCenter.getWorld();
        if (world == null) {
            return;
        }
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int m = 0; m < meteorCount; m++) {
            long delay = m * 6L;
            double angle = rng.nextDouble(0, Math.PI * 2.0);
            double dist = Math.sqrt(rng.nextDouble()) * (areaRadius - 0.5);
            Location impact = groundCenter.clone().add(Math.cos(angle) * dist, 0, Math.sin(angle) * dist);
            Location skyStart = impact.clone().add(rng.nextDouble(-6.0, 6.0), 15.0, rng.nextDouble(-6.0, 6.0));

            Bukkit.getScheduler().runTaskLater(plugin, () -> animateSingleMeteor(caster, skyStart, impact, damagePerMeteor, hurtPlayers), delay);
        }
    }

    private void animateSingleMeteor(
            LivingEntity caster,
            Location start,
            Location impact,
            double damage,
            boolean hurtPlayers
    ) {
        World world = impact.getWorld();
        if (world == null) {
            return;
        }
        int steps = 12;
        world.playSound(start, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.6f);

        new BukkitRunnable() {
            private int s = 0;

            @Override
            public void run() {
                if (s > steps) {
                    world.spawnParticle(Particle.EXPLOSION, impact, 2, 0.5, 0.3, 0.5, 0.05);
                    world.spawnParticle(Particle.FLAME, impact, 36, 1.5, 0.7, 1.5, 0.14);
                    world.spawnParticle(Particle.LAVA, impact, 18, 1.2, 0.5, 1.2, 0.05);
                    world.playSound(impact, Sound.ENTITY_GENERIC_EXPLODE, 1.15f, 0.85f);
                    applySkillDamage(caster, impact, 3.6, damage, hurtPlayers, target -> target.setFireTicks(50));
                    cancel();
                    return;
                }
                double t = (double) s / steps;
                double x = start.getX() + (impact.getX() - start.getX()) * t;
                double y = start.getY() + (impact.getY() - start.getY()) * t;
                double z = start.getZ() + (impact.getZ() - start.getZ()) * t;
                Location p = new Location(world, x, y, z);
                world.spawnParticle(Particle.FLAME, p, 14, 0.35, 0.35, 0.35, 0.02);
                world.spawnParticle(Particle.LAVA, p, 8, 0.25, 0.25, 0.25, 0.01);
                world.spawnParticle(Particle.LARGE_SMOKE, p, 5, 0.2, 0.2, 0.2, 0.01);
                s++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    /**
     * Skill 3: Chain Lightning (ELECTRIC_SPARK beam to first target, then auto-jumps up to 3 nearby targets within 6 blocks).
     */
    public void castChainLightning(
            LivingEntity caster,
            Location startLoc,
            LivingEntity firstTarget,
            double damage,
            boolean hurtPlayers
    ) {
        if (caster == null || startLoc == null || firstTarget == null || !firstTarget.isValid()) {
            return;
        }
        Set<UUID> hitIds = new HashSet<>();
        hitIds.add(caster.getUniqueId());

        Location currentFrom = startLoc.clone();
        LivingEntity currentTarget = firstTarget;
        int maxJumps = 4; // 1st target + up to 3 chained targets

        for (int jump = 0; jump < maxJumps && currentTarget != null && currentTarget.isValid() && !currentTarget.isDead(); jump++) {
            Location targetMid = currentTarget.getLocation().clone().add(0, Math.max(0.9, currentTarget.getHeight() * 0.55), 0);
            drawLightningLine(currentFrom, targetMid);

            World world = targetMid.getWorld();
            if (world != null) {
                world.spawnParticle(Particle.ELECTRIC_SPARK, targetMid, 18, 0.45, 0.55, 0.45, 0.15);
                world.playSound(targetMid, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.9f, 1.25f);
                if (jump == 0) {
                    world.playSound(targetMid, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 0.7f, 1.4f);
                }
            }

            double jumpDamage = damage * Math.pow(0.88, jump);
            damageSingleTarget(caster, currentTarget, jumpDamage, hurtPlayers);
            hitIds.add(currentTarget.getUniqueId());

            currentFrom = targetMid;
            currentTarget = findNearestChainTarget(caster, currentFrom, 6.0, hitIds, hurtPlayers);
        }
    }

    private void drawLightningLine(Location from, Location to) {
        World world = from.getWorld();
        if (world == null || to.getWorld() == null || !world.equals(to.getWorld())) {
            return;
        }
        double dist = from.distance(to);
        int steps = Math.max(8, (int) Math.ceil(dist * 4.5));
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int i = 0; i <= steps; i++) {
            double t = (double) i / steps;
            double jitter = (i == 0 || i == steps) ? 0.0 : 0.14;
            double x = from.getX() + (to.getX() - from.getX()) * t + rng.nextDouble(-jitter, jitter);
            double y = from.getY() + (to.getY() - from.getY()) * t + rng.nextDouble(-jitter, jitter);
            double z = from.getZ() + (to.getZ() - from.getZ()) * t + rng.nextDouble(-jitter, jitter);
            world.spawnParticle(Particle.ELECTRIC_SPARK, x, y, z, 2, 0.02, 0.02, 0.02, 0.01);
        }
    }

    private LivingEntity findNearestChainTarget(
            LivingEntity caster,
            Location center,
            double radius,
            Set<UUID> excluded,
            boolean hurtPlayers
    ) {
        World world = center.getWorld();
        if (world == null) {
            return null;
        }
        LivingEntity nearest = null;
        double bestDistSq = radius * radius;
        for (Entity entity : world.getNearbyEntities(center, radius, radius, radius)) {
            if (!(entity instanceof LivingEntity living) || living.isDead() || excluded.contains(living.getUniqueId())) {
                continue;
            }
            if (!isValidSkillTarget(caster, living, hurtPlayers)) {
                continue;
            }
            double dSq = living.getLocation().distanceSquared(center);
            if (dSq < bestDistSq) {
                bestDistSq = dSq;
                nearest = living;
            }
        }
        return nearest;
    }

    /**
     * Skill 4: Tornado Vortex (Inverted 6-block tall cone of CLOUD / SWEEP_ATTACK moving slowly for 4s, pulling & launching targets).
     */
    public void castTornadoVortex(
            LivingEntity caster,
            Location startLoc,
            Vector direction,
            double damagePerPulse,
            boolean hurtPlayers
    ) {
        if (caster == null || startLoc == null || startLoc.getWorld() == null) {
            return;
        }
        World world = startLoc.getWorld();
        Vector computedMove = direction.clone().setY(0);
        if (computedMove.lengthSquared() < 0.001) {
            computedMove = new Vector(1, 0, 0);
        } else {
            computedMove.normalize().multiply(0.18);
        }
        final Vector moveVector = computedMove;

        Location vortexBase = startLoc.clone();
        world.playSound(vortexBase, Sound.ENTITY_ENDER_DRAGON_FLAP, 1.2f, 1.3f);

        // 4 seconds = 80 ticks, step every 2 ticks => 40 iterations
        new BukkitRunnable() {
            private final Location currentBase = vortexBase.clone();
            private int step = 0;

            @Override
            public void run() {
                if (step >= 40) {
                    cancel();
                    return;
                }
                currentBase.add(moveVector);
                int groundY = world.getHighestBlockYAt(currentBase.getBlockX(), currentBase.getBlockZ());
                if (Math.abs(groundY - currentBase.getY()) <= 4.0) {
                    currentBase.setY(groundY + 0.5);
                }

                // Draw inverted 6-block tall cone helix
                double spinOffset = step * 0.65;
                for (double y = 0.0; y <= 6.0; y += 0.45) {
                    double radius = 0.55 + (y / 6.0) * 2.25;
                    for (int arm = 0; arm < 2; arm++) {
                        double theta = spinOffset + y * 1.15 + arm * Math.PI;
                        double px = currentBase.getX() + Math.cos(theta) * radius;
                        double py = currentBase.getY() + y;
                        double pz = currentBase.getZ() + Math.sin(theta) * radius;
                        world.spawnParticle(Particle.CLOUD, px, py, pz, 1, 0.05, 0.05, 0.05, 0.01);
                    }
                    if (((int) Math.round(y * 10)) % 15 == 0 && step % 2 == 0) {
                        world.spawnParticle(Particle.SWEEP_ATTACK,
                                currentBase.getX(), currentBase.getY() + y, currentBase.getZ(),
                                1, radius * 0.4, 0.1, radius * 0.4, 0);
                    }
                }

                if (step % 5 == 0) {
                    world.playSound(currentBase, Sound.ENTITY_ENDER_DRAGON_FLAP, 0.7f, 1.5f);
                }

                // Pull targets inward & launch upward
                for (Entity entity : world.getNearbyEntities(currentBase.clone().add(0, 2.5, 0), 3.6, 3.8, 3.6)) {
                    if (!(entity instanceof LivingEntity target) || !isValidSkillTarget(caster, target, hurtPlayers)) {
                        continue;
                    }
                    Vector pull = currentBase.toVector().subtract(target.getLocation().toVector());
                    pull.setY(0);
                    if (pull.lengthSquared() > 0.01) {
                        pull.normalize().multiply(0.32);
                    }
                    // Launch up periodically
                    if (step % 6 == 0) {
                        pull.setY(0.82);
                        damageSingleTarget(caster, target, damagePerPulse, hurtPlayers);
                    } else {
                        pull.setY(0.22);
                    }
                    target.setVelocity(pull);
                }
                step++;
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }

    /**
     * Extra SpellBook Skill: Frost Nova (Slowness V + Snowflake Ring).
     */
    public void castFrostNova(LivingEntity caster, Location center, double damage, boolean hurtPlayers) {
        if (caster == null || center == null || center.getWorld() == null) {
            return;
        }
        World world = center.getWorld();
        world.playSound(center, Sound.BLOCK_GLASS_BREAK, 1.2f, 0.7f);
        for (int i = 0; i < 40; i++) {
            double theta = 2.0 * Math.PI * i / 40.0;
            for (double r = 1.5; r <= 6.0; r += 1.5) {
                world.spawnParticle(Particle.SNOWFLAKE,
                        center.getX() + Math.cos(theta) * r,
                        center.getY() + 0.5,
                        center.getZ() + Math.sin(theta) * r,
                        2, 0.1, 0.25, 0.1, 0.02);
            }
        }
        PotionEffectType slow = CompatUtil.resolvePotionEffect("slowness");
        applySkillDamage(caster, center, 6.0, damage, hurtPlayers, target -> {
            if (slow != null) {
                target.addPotionEffect(new PotionEffect(slow, 80, 4));
            }
        });
    }

    /**
     * Extra SpellBook Skill: Healing Aura (5s Heart Ring restoring HP to caster and nearby players).
     */
    public void castHealingAura(Player caster, double healPerSecond) {
        if (caster == null || !caster.isOnline()) {
            return;
        }
        Location anchor = caster.getLocation().clone();
        World world = anchor.getWorld();
        if (world == null) {
            return;
        }
        new BukkitRunnable() {
            private int sec = 0;

            @Override
            public void run() {
                if (sec >= 5 || !caster.isOnline()) {
                    cancel();
                    return;
                }
                for (int i = 0; i < 24; i++) {
                    double theta = 2.0 * Math.PI * i / 24.0;
                    world.spawnParticle(Particle.HEART,
                            anchor.getX() + Math.cos(theta) * 3.5,
                            anchor.getY() + 0.5,
                            anchor.getZ() + Math.sin(theta) * 3.5,
                            1, 0, 0.1, 0, 0);
                }
                world.playSound(anchor, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.7f, 1.4f);
                for (Entity entity : world.getNearbyEntities(anchor, 4.0, 3.0, 4.0)) {
                    if (entity instanceof Player ally && ally.isValid() && !ally.isDead()) {
                        double maxHp = CompatUtil.getMaxHealth(ally);
                        ally.setHealth(Math.min(maxHp, ally.getHealth() + healPerSecond));
                    }
                }
                sec++;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    // =========================================================================
    // SHARED TARGETING & DAMAGE HELPERS
    // =========================================================================

    private boolean isValidSkillTarget(LivingEntity caster, LivingEntity target, boolean hurtPlayers) {
        if (target == null || target.isDead() || target.getUniqueId().equals(caster.getUniqueId())) {
            return false;
        }
        if (hurtPlayers) {
            return target instanceof Player;
        }
        return !(target instanceof Player);
    }

    private void applySkillDamage(
            LivingEntity caster,
            Location center,
            double radius,
            double damage,
            boolean hurtPlayers,
            java.util.function.Consumer<LivingEntity> extraEffect
    ) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }
        for (Entity entity : world.getNearbyEntities(center, radius, radius, radius)) {
            if (!(entity instanceof LivingEntity target) || !isValidSkillTarget(caster, target, hurtPlayers)) {
                continue;
            }
            damageSingleTarget(caster, target, damage, hurtPlayers);
            if (extraEffect != null) {
                extraEffect.accept(target);
            }
        }
    }

    private void damageSingleTarget(LivingEntity caster, LivingEntity target, double damage, boolean hurtPlayers) {
        if (target == null || target.isDead()) {
            return;
        }
        double finalDamage = Math.max(1.0, damage);
        if (hurtPlayers && target instanceof Player p) {
            double reduction = plugin.getPlayerDataManager().getDefenseReductionRatio(plugin.getPlayerDataManager().getProfile(p));
            finalDamage *= (1.0 - reduction);
        }
        target.damage(finalDamage, caster);
    }

    public void announceBossPhase2(LivingEntity boss, Location arenaCenter) {
        boss.getPersistentDataContainer().set(plugin.getKeys().bossPhase, PersistentDataType.INTEGER, 2);
        World world = boss.getWorld();
        world.playSound(boss.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.5f, 0.65f);
        world.spawnParticle(Particle.EXPLOSION, boss.getLocation().add(0, 1.5, 0), 4, 1.0, 1.0, 1.0, 0.1);
        for (Player p : world.getPlayers()) {
            if (p.getLocation().distanceSquared(arenaCenter) <= 60.0 * 60.0) {
                boolean en = plugin.getPlayerDataManager().getProfile(p).isEnglish();
                p.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                        ? "&4&l☠ ABYSSAL SOVEREIGN ENTERED PHASE 2! &cIts Demon Wings ignite in crimson fury!"
                        : "&4&l☠ CHÚA TỂ VỰC THẲM BƯỚC VÀO PHA 2! &cĐôi cánh Ác Quỷ rực cháy sắc đỏ hủy diệt!")));
            }
        }
    }
}
