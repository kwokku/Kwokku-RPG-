package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.ElementalBowType;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.WindCharge;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDropItemEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class ElementalBowListener implements Listener {

    private final KwokkuRPG plugin;
    private final Map<UUID, Long> drawStartTimes = new ConcurrentHashMap<>();
    private BukkitTask chargeVisualTask;

    public ElementalBowListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public void startScheduler() {
        shutdown();
        chargeVisualTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            long now = System.currentTimeMillis();
            for (UUID pid : new ArrayList<>(drawStartTimes.keySet())) {
                Player p = Bukkit.getPlayer(pid);
                if (p == null || !p.isOnline() || !p.isHandRaised()) {
                    drawStartTimes.remove(pid);
                    continue;
                }
                Optional<ElementalBowType> bowOpt = plugin.getWeaponManager().getElementalBow(p.getInventory().getItemInMainHand());
                if (bowOpt.isEmpty()) {
                    drawStartTimes.remove(pid);
                    continue;
                }
                ElementalBowType bow = bowOpt.get();
                long elapsed = now - drawStartTimes.getOrDefault(pid, now);
                double pct = Math.min(100.0, (elapsed / 1000.0) * 100.0);
                spawnSwirlAroundBow(p, bow, elapsed * 0.01);
                sendChargeActionBar(p, bow, pct);
            }
        }, 4L, 4L);
    }

    public void shutdown() {
        if (chargeVisualTask != null && !chargeVisualTask.isCancelled()) {
            chargeVisualTask.cancel();
            chargeVisualTask = null;
        }
        drawStartTimes.clear();
    }

    @EventHandler
    public void onDrawStart(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        if (plugin.getWeaponManager().getElementalBow(player.getInventory().getItemInMainHand()).isPresent()) {
            drawStartTimes.put(player.getUniqueId(), System.currentTimeMillis());
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        drawStartTimes.remove(event.getPlayer().getUniqueId());
    }

    private void spawnSwirlAroundBow(Player player, ElementalBowType bow, double angle) {
        Location base = player.getEyeLocation().add(player.getLocation().getDirection().normalize().multiply(0.8));
        Particle.DustOptions dust = new Particle.DustOptions(bow.getDustColor(), 1.1f);
        for (int i = 0; i < 3; i++) {
            double theta = angle + i * (2.0 * Math.PI / 3.0);
            double ox = Math.cos(theta) * 0.45;
            double oy = Math.sin(theta) * 0.45;
            player.getWorld().spawnParticle(Particle.DUST, base.getX() + ox, base.getY() + oy, base.getZ() + ox * 0.3, 1, 0, 0, 0, 0, dust);
        }
    }

    private void sendChargeActionBar(Player player, ElementalBowType bow, double pct) {
        boolean en = plugin.getPlayerDataManager().getProfile(player).isEnglish();
        int filled = (int) Math.round(pct / 10.0);
        String bar = "&a" + "■".repeat(Math.max(0, Math.min(10, filled))) + "&7" + "□".repeat(Math.max(0, 10 - Math.min(10, filled)));
        player.sendActionBar(ColorUtil.toComponent(bow.getName(en) + " &8[" + bar + "&8] &e" + (int) pct + "%"));
    }

    @EventHandler(ignoreCancelled = true)
    public void onBowShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        drawStartTimes.remove(player.getUniqueId());
        double minForce = plugin.getConfig().getDouble("bows.min-draw-force", 0.5);
        if (event.getForce() < minForce) {
            return;
        }
        ItemStack bowItem = event.getBow();
        Optional<ElementalBowType> bowOpt = plugin.getWeaponManager().getElementalBow(bowItem);
        if (bowOpt.isEmpty() || !(event.getProjectile() instanceof Arrow arrow)) {
            return;
        }

        ElementalBowType bow = bowOpt.get();
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();

        if (plugin.getCooldownManager().isOnCooldown(player.getUniqueId(), "bow_skill")) {
            double rem = plugin.getCooldownManager().getRemainingSeconds(player.getUniqueId(), "bow_skill");
            player.sendActionBar(ColorUtil.toComponent(String.format(en ? "&cBow Skill CD: &e%.1fs" : "&cChiêu Cung đang hồi: &e%.1fs", rem)));
            return;
        }

        if (!plugin.getManaManager().consumeMana(player, bow.getManaCost())) {
            return;
        }

        double cdr = plugin.getPlayerDataManager().getCooldownReductionRatio(profile, true);
        plugin.getCooldownManager().setCooldown(player.getUniqueId(), "bow_skill", Math.max(1.5, bow.getCooldownSeconds() * (1.0 - cdr)));

        arrow.getPersistentDataContainer().set(plugin.getKeys().bowType, PersistentDataType.STRING, bow.getId());
        startArrowTrailTask(arrow, bow);
        plugin.getGuildManager().onProgress(player, com.kwokku.rpg.models.GuildQuestType.SKILL_COMBAT, "BOW_SKILL", 1);

        if (bow == ElementalBowType.WIND) {
            spawnBonusWindCharge(player);
        }
    }

    private void startArrowTrailTask(Arrow arrow, ElementalBowType bow) {
        final Particle trail = bow.getTrailParticle();
        final Particle.DustOptions dust = new Particle.DustOptions(bow.getDustColor(), 1.2f);
        new BukkitRunnable() {
            private int ticks = 0;

            @Override
            public void run() {
                if (!arrow.isValid() || arrow.isDead() || arrow.isInBlock() || ticks++ > 80) {
                    cancel();
                    return;
                }
                Location loc = arrow.getLocation();
                arrow.getWorld().spawnParticle(trail, loc, 2, 0.08, 0.08, 0.08, 0.01);
                arrow.getWorld().spawnParticle(Particle.DUST, loc, 1, 0, 0, 0, 0, dust);
            }
        }.runTaskTimer(plugin, 1L, 1L);
    }

    @EventHandler
    public void onProjectileHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Arrow arrow)) {
            return;
        }
        if (!(arrow.getShooter() instanceof Player shooter)) {
            return;
        }
        String bowId = arrow.getPersistentDataContainer().get(plugin.getKeys().bowType, PersistentDataType.STRING);
        if (bowId == null) {
            return;
        }
        Optional<ElementalBowType> bowOpt = ElementalBowType.fromId(bowId);
        if (bowOpt.isEmpty()) {
            return;
        }
        ElementalBowType bow = bowOpt.get();
        Location impact = event.getHitEntity() != null ? event.getHitEntity().getLocation().add(0, 0.6, 0) : arrow.getLocation();
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(shooter);
        double dmg = bow.getBonusMagicDamage() * plugin.getPlayerDataManager().getDamageMultiplier(profile, true);

        switch (bow) {
            case SPORE -> triggerSporeSkill(shooter, impact, dmg);
            case FIRE -> triggerFireSkill(shooter, impact, dmg);
            case ICE -> triggerIceSkill(shooter, impact, dmg);
            case NATURE -> triggerNatureSkill(shooter, impact, dmg);
            case EARTH -> triggerEarthSkill(shooter, impact, dmg);
            case WIND -> triggerWindSkill(shooter, impact, dmg);
        }
        arrow.getPersistentDataContainer().remove(plugin.getKeys().bowType);
    }

    private void triggerSporeSkill(Player shooter, Location center, double dmg) {
        final World world = center.getWorld();
        if (world == null) {
            return;
        }
        final Location origin = center.clone();
        final PotionEffectType poison = CompatUtil.resolvePotionEffect("poison");
        final PotionEffectType weak = CompatUtil.resolvePotionEffect("weakness");
        world.playSound(origin, Sound.ENTITY_GENERIC_EXPLODE, 0.6f, 1.5f);

        new BukkitRunnable() {
            private int step = 0;

            @Override
            public void run() {
                if (step >= 5) {
                    cancel();
                    return;
                }
                world.spawnParticle(Particle.SPORE_BLOSSOM_AIR, origin.clone().add(0, 1.0, 0), 30, 2.5, 0.8, 2.5, 0.05);
                world.spawnParticle(Particle.HAPPY_VILLAGER, origin.clone().add(0, 0.6, 0), 16, 2.2, 0.5, 2.2, 0.02);
                for (LivingEntity target : getNearbyHostiles(shooter, origin, 4.0)) {
                    if (step == 0) {
                        target.damage(dmg * 0.65, shooter);
                    }
                    if (poison != null) {
                        target.addPotionEffect(new PotionEffect(poison, 100, 1));
                    }
                    if (weak != null) {
                        target.addPotionEffect(new PotionEffect(weak, 100, 0));
                    }
                }
                step++;
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private void triggerFireSkill(Player shooter, Location center, double dmg) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }
        world.playSound(center, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 0.9f);
        for (int i = 0; i < 28; i++) {
            double theta = (2.0 * Math.PI * i) / 28.0;
            world.spawnParticle(Particle.FLAME, center.getX() + Math.cos(theta) * 3.5, center.getY() + 0.4, center.getZ() + Math.sin(theta) * 3.5, 2, 0.1, 0.2, 0.1, 0.03);
        }
        world.spawnParticle(Particle.LAVA, center.clone().add(0, 0.5, 0), 14, 1.8, 0.5, 1.8, 0.05);
        for (LivingEntity target : getNearbyHostiles(shooter, center, 4.2)) {
            target.setFireTicks(80);
            target.damage(dmg, shooter);
        }
    }

    private void triggerIceSkill(Player shooter, Location center, double dmg) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }
        world.playSound(center, Sound.BLOCK_GLASS_BREAK, 1.0f, 1.2f);
        world.spawnParticle(Particle.SNOWFLAKE, center.clone().add(0, 0.8, 0), 50, 2.6, 1.0, 2.6, 0.05);
        PotionEffectType slow = CompatUtil.resolvePotionEffect("slowness");
        for (LivingEntity target : getNearbyHostiles(shooter, center, 4.5)) {
            target.damage(dmg, shooter);
            if (slow != null) {
                target.addPotionEffect(new PotionEffect(slow, 60, 3));
            }
        }
    }

    private void triggerNatureSkill(Player shooter, Location center, double dmg) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }
        world.playSound(center, Sound.ENTITY_ENDER_DRAGON_FLAP, 0.9f, 1.4f);
        world.spawnParticle(Particle.HAPPY_VILLAGER, center.clone().add(0, 0.9, 0), 35, 2.5, 1.0, 2.5, 0.05);
        for (int i = 0; i < 5; i++) {
            spawnTemporaryFallingBlock(center, Material.OAK_LEAVES);
        }
        PotionEffectType slow = CompatUtil.resolvePotionEffect("slowness");
        for (LivingEntity target : getNearbyHostiles(shooter, center, 4.5)) {
            target.damage(dmg, shooter);
            if (slow != null) {
                target.addPotionEffect(new PotionEffect(slow, 50, 1));
            }
        }
    }

    private void triggerEarthSkill(Player shooter, Location center, double dmg) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }
        world.playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 0.9f, 0.7f);
        world.spawnParticle(Particle.CAMPFIRE_COSY_SMOKE, center.clone().add(0, 0.5, 0), 30, 2.5, 0.5, 2.5, 0.04);
        for (int i = 0; i < 6; i++) {
            spawnTemporaryFallingBlock(center, i % 2 == 0 ? Material.DIRT : Material.COBBLESTONE);
        }
        PotionEffectType slow = CompatUtil.resolvePotionEffect("slowness");
        PotionEffectType nausea = CompatUtil.resolvePotionEffect("nausea");
        for (LivingEntity target : getNearbyHostiles(shooter, center, 4.8)) {
            target.damage(dmg * 1.15, shooter);
            target.setVelocity(new Vector(0, 0.65, 0));
            if (slow != null) {
                target.addPotionEffect(new PotionEffect(slow, 70, 2));
            }
            if (nausea != null) {
                target.addPotionEffect(new PotionEffect(nausea, 80, 0));
            }
        }
    }

    private void triggerWindSkill(Player shooter, Location center, double dmg) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }
        world.playSound(center, Sound.ENTITY_ENDER_DRAGON_FLAP, 1.1f, 1.6f);
        world.spawnParticle(Particle.CLOUD, center.clone().add(0, 0.8, 0), 40, 2.8, 0.9, 2.8, 0.12);
        for (LivingEntity target : getNearbyHostiles(shooter, center, 5.0)) {
            target.damage(dmg, shooter);
            Vector push = target.getLocation().toVector().subtract(center.toVector());
            if (push.lengthSquared() < 0.01) {
                push = new Vector(0.5, 0.5, 0.5);
            }
            push.normalize().multiply(1.35).setY(0.55);
            target.setVelocity(push);
        }
    }

    private void spawnBonusWindCharge(Player shooter) {
        try {
            Vector vel = shooter.getLocation().getDirection().normalize().multiply(1.5);
            shooter.launchProjectile(WindCharge.class, vel);
        } catch (Throwable ignored) {
        }
    }

    private void spawnTemporaryFallingBlock(Location center, Material mat) {
        World world = center.getWorld();
        if (world == null) {
            return;
        }
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        Location spawnLoc = center.clone().add(rng.nextDouble(-1.2, 1.2), 0.6, rng.nextDouble(-1.2, 1.2));
        final Vector velocity = new Vector(rng.nextDouble(-0.35, 0.35), rng.nextDouble(0.45, 0.75), rng.nextDouble(-0.35, 0.35));
        FallingBlock fb = world.spawn(spawnLoc, FallingBlock.class, block -> {
            block.setBlockData(mat.createBlockData());
            block.setDropItem(false);
            block.setHurtEntities(false);
            block.setVelocity(velocity);
            block.getPersistentDataContainer().set(plugin.getKeys().tempFallingBlock, PersistentDataType.BYTE, (byte) 1);
        });
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (fb.isValid()) {
                fb.remove();
            }
        }, 28L);
    }

    @EventHandler(ignoreCancelled = true)
    public void onTempBlockLand(EntityChangeBlockEvent event) {
        if (event.getEntity().getPersistentDataContainer().has(plugin.getKeys().tempFallingBlock, PersistentDataType.BYTE)) {
            event.setCancelled(true);
            event.getEntity().remove();
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onTempBlockDrop(EntityDropItemEvent event) {
        if (event.getEntity().getPersistentDataContainer().has(plugin.getKeys().tempFallingBlock, PersistentDataType.BYTE)) {
            event.setCancelled(true);
            event.getEntity().remove();
        }
    }

    private List<LivingEntity> getNearbyHostiles(Player shooter, Location center, double radius) {
        List<LivingEntity> list = new ArrayList<>();
        if (center.getWorld() == null) {
            return list;
        }
        for (Entity e : center.getWorld().getNearbyEntities(center, radius, radius, radius)) {
            if (e instanceof LivingEntity target && !(target instanceof Player) && !target.isDead()) {
                if (target.getUniqueId().equals(shooter.getUniqueId())) {
                    continue;
                }
                list.add(target);
            }
        }
        return list;
    }
}
