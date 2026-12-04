package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.ElementalBowType;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class ElementalBowListener implements Listener {

    private final KwokkuRPG plugin;
    private final NamespacedKey arrowElementKey;
    private final NamespacedKey tempFallingBlockKey;

    private final Map<UUID, Long> drawStartTimes = new HashMap<>();
    private final Set<UUID> applyingBowMagicDamage = new HashSet<>();
    private BukkitTask chargeVisualTask;

    public ElementalBowListener(KwokkuRPG plugin) {
        this.plugin = plugin;
        this.arrowElementKey = new NamespacedKey(plugin, "elemental_arrow_id");
        this.tempFallingBlockKey = new NamespacedKey(plugin, "kwokku_temp_falling_block");
    }

    public boolean isApplyingBowMagicDamage(UUID playerUuid) {
        return applyingBowMagicDamage.contains(playerUuid);
    }

    public void startScheduler() {
        this.chargeVisualTask = new BukkitRunnable() {
            private double angle = 0.0;

            @Override
            public void run() {
                angle += Math.PI / 4.0;
                if (angle >= Math.PI * 2.0) {
                    angle -= Math.PI * 2.0;
                }

                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (!player.isHandRaised()) {
                        drawStartTimes.remove(player.getUniqueId());
                        continue;
                    }

                    ItemStack active = player.getActiveItem();
                    Optional<ElementalBowType> bowOpt = plugin.getWeaponManager().getElementalBowType(active);
                    if (bowOpt.isEmpty()) {
                        continue;
                    }

                    ElementalBowType bow = bowOpt.get();
                    long started = drawStartTimes.computeIfAbsent(player.getUniqueId(), k -> System.currentTimeMillis());
                    double progress = Math.min(1.0, (System.currentTimeMillis() - started) / 1000.0);

                    spawnSwirlAroundBow(player, bow, angle, progress);
                    sendChargeActionBar(player, bow, progress);
                }
            }
        }.runTaskTimer(plugin, 2L, 2L);
    }

    public void shutdown() {
        if (chargeVisualTask != null && !chargeVisualTask.isCancelled()) {
            chargeVisualTask.cancel();
        }
        drawStartTimes.clear();
        applyingBowMagicDamage.clear();
    }

    @EventHandler
    public void onDrawStart(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        ItemStack item = event.getItem();
        if (plugin.getWeaponManager().getElementalBowType(item).isPresent()) {
            drawStartTimes.put(event.getPlayer().getUniqueId(), System.currentTimeMillis());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        drawStartTimes.remove(id);
        applyingBowMagicDamage.remove(id);
    }

    private void spawnSwirlAroundBow(Player player, ElementalBowType bow, double baseAngle, double progress) {
        Location eye = player.getEyeLocation();
        Vector forward = eye.getDirection().normalize();
        Vector right = forward.clone().crossProduct(new Vector(0, 1, 0));
        if (right.lengthSquared() < 0.0001) {
            right = new Vector(1, 0, 0);
        } else {
            right.normalize();
        }
        Vector up = right.clone().crossProduct(forward).normalize();

        Location bowCenter = eye.clone().add(forward.clone().multiply(0.85)).add(up.clone().multiply(-0.12));
        double radius = 0.35 + (0.25 * progress);
        Particle.DustOptions dust = new Particle.DustOptions(bow.getDustColor(), 1.05f);

        for (int i = 0; i < 2; i++) {
            double theta = baseAngle + (i * Math.PI);
            Vector offset = right.clone().multiply(Math.cos(theta) * radius)
                    .add(up.clone().multiply(Math.sin(theta) * radius));
            Location point = bowCenter.clone().add(offset);

            player.getWorld().spawnParticle(Particle.DUST, point, 1, 0, 0, 0, 0, dust);
            if (progress >= 0.65) {
                player.getWorld().spawnParticle(bow.getPrimaryParticle(), point, 1, 0.02, 0.02, 0.02, 0.01);
            }
        }
    }

    private void sendChargeActionBar(Player player, ElementalBowType bow, double progress) {
        int totalBars = 12;
        int filled = (int) Math.round(progress * totalBars);
        StringBuilder bar = new StringBuilder();
        bar.append(bow.getDisplayName()).append(" &8[");
        for (int i = 0; i < totalBars; i++) {
            bar.append(i < filled ? bow.getColorCode() + "█" : "&7░");
        }
        int percent = (int) Math.round(progress * 100.0);
        bar.append("&8] ").append(percent >= 100 ? "&a&lSẴN SÀNG!" : "&f" + percent + "%");
        player.sendActionBar(ColorUtil.toComponent(bar.toString()));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBowShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        drawStartTimes.remove(player.getUniqueId());

        Optional<ElementalBowType> bowOpt = plugin.getWeaponManager().getElementalBowType(event.getBow());
        if (bowOpt.isEmpty() || !(event.getProjectile() instanceof AbstractArrow arrow)) {
            return;
        }

        ElementalBowType bow = bowOpt.get();
        float minForce = (float) plugin.getConfig().getDouble("bows.min-draw-force", 0.5);
        if (event.getForce() < minForce) {
            player.sendActionBar(ColorUtil.toComponent(
                    "&e⚠ Kéo cung mạnh hơn để tụ lực " + bow.getDisplayName() + "&e!"
            ));
            return;
        }

        long remainMs = plugin.getCooldownManager().getBowRemainingMillis(player.getUniqueId(), bow.getId());
        if (remainMs > 0L) {
            String formatted = String.format(Locale.US, "%.1f", remainMs / 1000.0);
            player.sendActionBar(ColorUtil.toComponent(
                    "&e⏳ Hồi chiêu " + bow.getDisplayName() + "&e: &c" + formatted + "s"
            ));
            return;
        }

        double manaCost = bow.getManaCost();
        if (!plugin.getManaManager().consumeMana(player, manaCost)) {
            player.sendActionBar(ColorUtil.toComponent(
                    "&c✖ Không đủ Mana! Cần &b" + (int) manaCost + " Mana &ccho " + bow.getDisplayName()
            ));
            return;
        }

        double cdrPercent = plugin.getPlayerDataManager().getTotalCooldownReductionPercent(player);
        double finalCooldown = Math.max(1.2, bow.getCooldownSeconds() * (1.0 - (cdrPercent / 100.0)));
        plugin.getCooldownManager().startBowCooldown(player.getUniqueId(), bow.getId(), finalCooldown);

        arrow.getPersistentDataContainer().set(arrowElementKey, PersistentDataType.STRING, bow.getId());
        startArrowTrailTask(arrow, bow);

        if (bow == ElementalBowType.WIND) {
            spawnBonusWindCharge(player, arrow.getVelocity());
        }
    }

    private void startArrowTrailTask(AbstractArrow arrow, ElementalBowType bow) {
        Particle.DustOptions dust = new Particle.DustOptions(bow.getDustColor(), 1.15f);
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!arrow.isValid() || arrow.isDead() || arrow.isInBlock() || ticks++ > 160) {
                    cancel();
                    return;
                }
                Location loc = arrow.getLocation();
                World world = loc.getWorld();
                if (world == null) {
                    cancel();
                    return;
                }
                world.spawnParticle(Particle.DUST, loc, 2, 0.06, 0.06, 0.06, 0, dust);
                world.spawnParticle(bow.getPrimaryParticle(), loc, 1, 0.05, 0.05, 0.05, 0.01);
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile projectile = event.getEntity();
        PersistentDataContainer pdc = projectile.getPersistentDataContainer();
        String bowId = pdc.get(arrowElementKey, PersistentDataType.STRING);
        if (bowId == null) {
            return;
        }
        pdc.remove(arrowElementKey);

        Optional<ElementalBowType> bowOpt = ElementalBowType.fromId(bowId);
        if (bowOpt.isEmpty()) {
            return;
        }

        ElementalBowType bow = bowOpt.get();
        Player shooter = (projectile.getShooter() instanceof Player p) ? p : null;
        Location hitLoc = event.getHitEntity() != null
                ? event.getHitEntity().getLocation().add(0.0, 0.8, 0.0)
                : projectile.getLocation();

        double dmgMult = shooter != null ? plugin.getPlayerDataManager().getTotalDamageMultiplier(shooter) : 1.0;
        double magicDamage = bow.getBonusMagicDamage() * dmgMult;

        switch (bow) {
            case SPORE -> triggerSporeSkill(shooter, hitLoc, bow, magicDamage);
            case FIRE -> triggerFireSkill(shooter, hitLoc, magicDamage);
            case ICE -> triggerIceSkill(shooter, hitLoc, magicDamage);
            case NATURE -> triggerNatureSkill(shooter, hitLoc, magicDamage);
            case EARTH -> triggerEarthSkill(shooter, hitLoc, magicDamage);
            case WIND -> triggerWindSkill(shooter, hitLoc, magicDamage);
        }
    }

    // 1. Cung Bao Tu (Doc): Dam may bao tu xanh gay Poison II va Weakness dien rong
    private void triggerSporeSkill(Player shooter, Location center, ElementalBowType bow, double magicDamage) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }

        world.playSound(center, Sound.ENTITY_SPLASH_POTION_BREAK, 1.0f, 0.8f);
        world.spawnParticle(Particle.SPORE_BLOSSOM_AIR, center, 45, 2.2, 0.9, 2.2, 0.05);

        PotionEffectType poisonType = CompatUtil.resolvePotionEffect("poison", "POISON");
        PotionEffectType weaknessType = CompatUtil.resolvePotionEffect("weakness", "WEAKNESS");

        AreaEffectCloud cloud = world.spawn(center, AreaEffectCloud.class, c -> {
            c.setRadius(3.5f);
            c.setDuration(100);
            c.setRadiusPerTick(-0.01f);
            c.setColor(bow.getDustColor());
            if (poisonType != null) {
                c.addCustomEffect(new PotionEffect(poisonType, 100, 1), true);
            }
            if (weaknessType != null) {
                c.addCustomEffect(new PotionEffect(weaknessType, 100, 0), true);
            }
            if (shooter != null) {
                c.setSource(shooter);
            }
        });
        if (!cloud.isValid()) {
            cloud.remove();
        }

        for (LivingEntity target : getNearbyHostiles(shooter, center, 4.0)) {
            if (poisonType != null) {
                target.addPotionEffect(new PotionEffect(poisonType, 100, 1));
            }
            if (weaknessType != null) {
                target.addPotionEffect(new PotionEffect(weaknessType, 100, 0));
            }
            applyMagicDamage(shooter, target, magicDamage);
        }
    }

    // 2. Cung Lua: Vong lua dot muc tieu va quai xung quanh trong 4 giay
    private void triggerFireSkill(Player shooter, Location center, double magicDamage) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }

        world.playSound(center, Sound.ITEM_FIRECHARGE_USE, 1.2f, 0.9f);
        double radius = 3.8;
        for (int i = 0; i < 36; i++) {
            double rad = Math.toRadians(i * 10.0);
            Location ring = center.clone().add(Math.cos(rad) * radius, 0.25, Math.sin(rad) * radius);
            world.spawnParticle(Particle.FLAME, ring, 2, 0.08, 0.15, 0.08, 0.02);
        }
        world.spawnParticle(Particle.LAVA, center, 18, 1.2, 0.5, 1.2, 0.05);

        for (LivingEntity target : getNearbyHostiles(shooter, center, radius + 0.5)) {
            target.setFireTicks(Math.max(target.getFireTicks(), 80));
            applyMagicDamage(shooter, target, magicDamage);
        }
    }

    // 3. Cung Bang: Hieu ung tuyet/vo bang, lam cham Slowness IV trong 3 giay + sat thuong phep
    private void triggerIceSkill(Player shooter, Location center, double magicDamage) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }

        world.playSound(center, Sound.BLOCK_GLASS_BREAK, 1.2f, 0.7f);
        world.spawnParticle(Particle.SNOWFLAKE, center, 45, 2.0, 1.0, 2.0, 0.08);
        world.spawnParticle(Particle.BLOCK, center, 35, 1.6, 0.8, 1.6, 0.0, Material.PACKED_ICE.createBlockData());

        PotionEffectType slowness = CompatUtil.resolvePotionEffect("slowness", "SLOW");
        for (LivingEntity target : getNearbyHostiles(shooter, center, 3.8)) {
            if (slowness != null) {
                target.addPotionEffect(new PotionEffect(slowness, 60, 3));
            }
            applyMagicDamage(shooter, target, magicDamage);
        }
    }

    // 4. Cung Moc Linh (La): Phong khoi OAK_LEAVES (FallingBlock, dropItem=false, PDC tu huy) gay sat thuong + lam cham nhe
    private void triggerNatureSkill(Player shooter, Location center, double magicDamage) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }

        world.playSound(center, Sound.BLOCK_AZALEA_LEAVES_BREAK, 1.2f, 0.9f);
        world.spawnParticle(Particle.BLOCK, center, 30, 1.5, 0.8, 1.5, 0.0, Material.OAK_LEAVES.createBlockData());

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int i = 0; i < 6; i++) {
            double angle = (Math.PI * 2.0 / 6.0) * i;
            Vector vel = new Vector(Math.cos(angle) * 0.42, 0.35 + rng.nextDouble(0.2), Math.sin(angle) * 0.42);
            spawnTemporaryFallingBlock(center.clone().add(0, 0.5, 0), Material.OAK_LEAVES, vel);
        }

        PotionEffectType slowness = CompatUtil.resolvePotionEffect("slowness", "SLOW");
        for (LivingEntity target : getNearbyHostiles(shooter, center, 4.0)) {
            if (slowness != null) {
                target.addPotionEffect(new PotionEffect(slowness, 50, 0));
            }
            applyMagicDamage(shooter, target, magicDamage);
        }
    }

    // 5. Cung Tho Dia (Dat): Hat tung khoi DIRT & COARSE_DIRT (FallingBlock, dropItem=false, PDC tu huy) gay Slowness, Nausea va sat thuong lon
    private void triggerEarthSkill(Player shooter, Location center, double magicDamage) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }

        world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 0.9f, 0.7f);
        world.spawnParticle(Particle.BLOCK, center, 40, 2.0, 0.7, 2.0, 0.0, Material.COARSE_DIRT.createBlockData());

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int i = 0; i < 8; i++) {
            Material mat = (i % 2 == 0) ? Material.DIRT : Material.COARSE_DIRT;
            double angle = (Math.PI * 2.0 / 8.0) * i;
            Vector vel = new Vector(Math.cos(angle) * 0.35, 0.48 + rng.nextDouble(0.25), Math.sin(angle) * 0.35);
            spawnTemporaryFallingBlock(center.clone().add(0, 0.4, 0), mat, vel);
        }

        PotionEffectType slowness = CompatUtil.resolvePotionEffect("slowness", "SLOW");
        PotionEffectType nausea = CompatUtil.resolvePotionEffect("nausea", "CONFUSION");
        for (LivingEntity target : getNearbyHostiles(shooter, center, 4.2)) {
            if (slowness != null) {
                target.addPotionEffect(new PotionEffect(slowness, 80, 1));
            }
            if (nausea != null) {
                target.addPotionEffect(new PotionEffect(nausea, 100, 0));
            }
            target.setVelocity(target.getVelocity().add(new Vector(0, 0.45, 0)));
            applyMagicDamage(shooter, target, magicDamage);
        }
    }

    // 6. Cung Cuong Phong (Gio): Day lui manh quai xung quanh + hat CLOUD/SWEEP_ATTACK
    private void triggerWindSkill(Player shooter, Location center, double magicDamage) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }

        world.playSound(center, Sound.ENTITY_ENDER_DRAGON_FLAP, 1.2f, 1.3f);
        world.spawnParticle(Particle.CLOUD, center, 35, 2.0, 0.7, 2.0, 0.12);
        world.spawnParticle(Particle.SWEEP_ATTACK, center, 6, 1.4, 0.5, 1.4, 0.0);

        for (LivingEntity target : getNearbyHostiles(shooter, center, 5.0)) {
            Vector push = target.getLocation().toVector().subtract(center.toVector());
            if (push.lengthSquared() < 0.01) {
                push = new Vector(0, 1, 0);
            }
            push.normalize().multiply(1.65).setY(0.65);
            target.setVelocity(push);
            applyMagicDamage(shooter, target, magicDamage);
        }
    }

    private void spawnBonusWindCharge(Player shooter, Vector velocity) {
        try {
            EntityType windChargeType = EntityType.valueOf("WIND_CHARGE");
            Location spawnLoc = shooter.getEyeLocation().add(shooter.getEyeLocation().getDirection().multiply(1.1));
            Entity entity = shooter.getWorld().spawnEntity(spawnLoc, windChargeType);
            if (entity instanceof Projectile windProj) {
                windProj.setShooter(shooter);
                windProj.setVelocity(velocity.clone().normalize().multiply(1.55));
            }
        } catch (IllegalArgumentException ignored) {
            shooter.getWorld().spawnParticle(Particle.CLOUD, shooter.getEyeLocation(), 14, 0.4, 0.4, 0.4, 0.08);
            shooter.getWorld().spawnParticle(Particle.SWEEP_ATTACK, shooter.getEyeLocation(), 2, 0.3, 0.3, 0.3, 0.0);
        }
    }

    @SuppressWarnings("deprecation")
    private void spawnTemporaryFallingBlock(Location loc, Material material, Vector velocity) {
        World world = loc.getWorld();
        if (world == null) {
            return;
        }

        FallingBlock fb = world.spawnFallingBlock(loc, material.createBlockData());
        fb.setDropItem(false);
        fb.setHurtEntities(false);
        fb.setVelocity(velocity);
        fb.getPersistentDataContainer().set(tempFallingBlockKey, PersistentDataType.BYTE, (byte) 1);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (fb.isValid()) {
                fb.getWorld().spawnParticle(Particle.BLOCK, fb.getLocation(), 6, 0.2, 0.2, 0.2, 0.0, material.createBlockData());
                fb.remove();
            }
        }, 40L);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onTempBlockLand(EntityChangeBlockEvent event) {
        if (event.getEntity() instanceof FallingBlock fb
                && fb.getPersistentDataContainer().has(tempFallingBlockKey, PersistentDataType.BYTE)) {
            event.setCancelled(true);
            fb.getWorld().spawnParticle(Particle.BLOCK, fb.getLocation(), 8, 0.25, 0.25, 0.25, 0.0, fb.getBlockData());
            fb.remove();
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onTempBlockDrop(EntityDropItemEvent event) {
        if (event.getEntity() instanceof FallingBlock fb
                && fb.getPersistentDataContainer().has(tempFallingBlockKey, PersistentDataType.BYTE)) {
            event.setCancelled(true);
        }
    }

    private List<LivingEntity> getNearbyHostiles(Player shooter, Location center, double radius) {
        World world = center.getWorld();
        if (world == null) {
            return List.of();
        }
        List<LivingEntity> targets = new ArrayList<>();
        for (Entity entity : world.getNearbyEntities(center, radius, radius, radius)) {
            if (!(entity instanceof LivingEntity target)) {
                continue;
            }
            if ((shooter != null && entity.getUniqueId().equals(shooter.getUniqueId()))
                    || entity instanceof Player
                    || entity instanceof ArmorStand) {
                continue;
            }
            if (!(entity instanceof Enemy) && !plugin.getPortalManager().isPortalMob(entity.getUniqueId())) {
                continue;
            }
            targets.add(target);
        }
        return targets;
    }

    private void applyMagicDamage(Player shooter, LivingEntity target, double amount) {
        if (amount <= 0.0 || target.isDead()) {
            return;
        }
        if (shooter != null) {
            if (plugin.getPortalManager().isPortalMob(target.getUniqueId())) {
                plugin.getPortalManager().recordParticipant(shooter, amount);
            }
            applyingBowMagicDamage.add(shooter.getUniqueId());
            try {
                target.damage(amount, shooter);
            } finally {
                applyingBowMagicDamage.remove(shooter.getUniqueId());
            }
        } else {
            target.damage(amount);
        }
    }
}
