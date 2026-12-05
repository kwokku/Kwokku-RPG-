package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.SwordSkillBookType;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class SwordSkillListener implements Listener {

    private final KwokkuRPG plugin;

    public SwordSkillListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack hand = player.getInventory().getItemInMainHand();
        String itemType = plugin.getWeaponManager().getItemType(hand);
        if (!"SWORD".equals(itemType) && !"SWORD_SKILL_BOOK".equals(itemType)) {
            return;
        }

        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();

        if ("SWORD_SKILL_BOOK".equals(itemType)) {
            Optional<SwordSkillBookType> bookSkill = plugin.getWeaponManager().getSwordSkillBook(hand);
            if (bookSkill.isPresent()) {
                event.setCancelled(true);
                castBoundSwordSkill(player, hand, profile, bookSkill.get(), false, en);
            }
            return;
        }

        // On RPG Sword: Shift + Right-Click casts Skill 2 (infused Sword Skill Book);
        // Normal Right-Click always casts Skill 1 (Sword Beam).
        if (player.isSneaking()) {
            Optional<SwordSkillBookType> boundSkill = plugin.getWeaponManager().getSwordBoundSkill(hand);
            if (boundSkill.isPresent()) {
                event.setCancelled(true);
                castBoundSwordSkill(player, hand, profile, boundSkill.get(), true, en);
                return;
            }
        }

        // Default Sword Beam
        if (plugin.getCooldownManager().isOnCooldown(player.getUniqueId(), "sword_skill")) {
            double rem = plugin.getCooldownManager().getRemainingSeconds(player.getUniqueId(), "sword_skill");
            player.sendActionBar(ColorUtil.toComponent(String.format(en
                    ? "&cSword Beam CD: &e%.1fs"
                    : "&cKiếm Khí đang hồi: &e%.1fs", rem)));
            return;
        }

        double manaCost = plugin.getConfig().getDouble("weapon.skill-mana-cost", 15.0);
        if (!plugin.getManaManager().consumeMana(player, manaCost)) {
            return;
        }
        plugin.getGuildManager().onProgress(player, com.kwokku.rpg.models.GuildQuestType.SKILL_COMBAT, "SWORD_SKILL", 1);

        int enhance = plugin.getWeaponManager().getEnhanceLevel(hand);
        double baseCd = plugin.getConfig().getDouble("weapon.initial-cooldown-seconds", 3.0)
                - enhance * plugin.getConfig().getDouble("weapon.cooldown-reduction-per-enhance", 0.1);
        double minCd = plugin.getConfig().getDouble("weapon.min-cooldown-seconds", 1.8);
        double cdr = plugin.getPlayerDataManager().getCooldownReductionRatio(profile, false);
        double finalCd = Math.max(minCd * 0.6, Math.max(minCd, baseCd) * (1.0 - cdr));
        plugin.getCooldownManager().setCooldown(player.getUniqueId(), "sword_skill", finalCd);

        Double storedSkillDmg = hand.getItemMeta().getPersistentDataContainer()
                .get(plugin.getKeys().skillDamage, PersistentDataType.DOUBLE);
        double skillDmg = (storedSkillDmg != null ? storedSkillDmg : 8.0)
                * plugin.getPlayerDataManager().getSkillDamageMultiplier(profile);

        fireLinearBeam(player, skillDmg,
                plugin.getConfig().getDouble("weapon.skill-range", 10.0),
                CompatUtil.resolveParticle(plugin.getConfig().getString("weapon.beam-particle", "FLAME"), Particle.FLAME),
                CompatUtil.resolveParticle(plugin.getConfig().getString("weapon.hit-particle", "SWEEP_ATTACK"), Particle.SWEEP_ATTACK),
                null);
    }

    private void castBoundSwordSkill(
            Player player,
            ItemStack hand,
            PlayerProfile profile,
            SwordSkillBookType skill,
            boolean isOnSword,
            boolean en
    ) {
        String cdKey = "sword_skill_" + skill.getId();
        if (plugin.getCooldownManager().isOnCooldown(player.getUniqueId(), cdKey)) {
            double rem = plugin.getCooldownManager().getRemainingSeconds(player.getUniqueId(), cdKey);
            player.sendActionBar(ColorUtil.toComponent(String.format(en
                    ? "&cSword Skill CD: &e%.1fs"
                    : "&cKỹ năng Kiếm đang hồi: &e%.1fs", rem)));
            return;
        }
        if (!plugin.getManaManager().consumeMana(player, skill.getManaCost())) {
            return;
        }
        plugin.getGuildManager().onProgress(player, com.kwokku.rpg.models.GuildQuestType.SKILL_COMBAT, "SWORD_SKILL", 1);

        double cdr = plugin.getPlayerDataManager().getCooldownReductionRatio(profile, false);
        plugin.getCooldownManager().setCooldown(player.getUniqueId(), cdKey, Math.max(1.2, skill.getCooldownSeconds() * (1.0 - cdr)));

        double basePower = 10.0;
        if (isOnSword && hand.hasItemMeta()) {
            Double stored = hand.getItemMeta().getPersistentDataContainer().get(plugin.getKeys().skillDamage, PersistentDataType.DOUBLE);
            if (stored != null && stored > 0) {
                basePower = stored;
            }
        }
        double finalDmg = basePower * skill.getDamageMultiplier() * plugin.getPlayerDataManager().getSkillDamageMultiplier(profile);
        World world = player.getWorld();

        switch (skill) {
            case CRIMSON_SLASH -> {
                world.playSound(player.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.2f, 0.8f);
                fireLinearBeam(player, finalDmg, 11.0, Particle.DAMAGE_INDICATOR, Particle.SWEEP_ATTACK, target -> {
                    double maxHp = CompatUtil.getMaxHealth(player);
                    player.setHealth(Math.min(maxHp, player.getHealth() + 2.0));
                });
            }
            case WHIRLWIND_CLEAVE -> {
                Location c = player.getLocation().add(0, 1.0, 0);
                world.playSound(c, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.3f, 0.9f);
                for (int i = 0; i < 24; i++) {
                    double theta = 2.0 * Math.PI * i / 24.0;
                    world.spawnParticle(Particle.SWEEP_ATTACK, c.getX() + Math.cos(theta) * 3.2, c.getY(), c.getZ() + Math.sin(theta) * 3.2, 1, 0, 0, 0, 0);
                    world.spawnParticle(Particle.CLOUD, c.getX() + Math.cos(theta) * 4.2, c.getY(), c.getZ() + Math.sin(theta) * 4.2, 1, 0.05, 0.05, 0.05, 0.01);
                }
                for (Entity e : world.getNearbyEntities(c, 4.5, 2.5, 4.5)) {
                    if (e instanceof LivingEntity target && !(target instanceof Player) && !target.isDead()) {
                        target.damage(finalDmg, player);
                    }
                }
            }
            case THUNDER_DASH -> {
                Vector dash = player.getLocation().getDirection().setY(0.15).normalize().multiply(1.65);
                player.setVelocity(dash);
                world.playSound(player.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.9f, 1.3f);
                fireLinearBeam(player, finalDmg, 8.0, Particle.ELECTRIC_SPARK, Particle.ELECTRIC_SPARK, null);
            }
            case FROST_PIERCE -> {
                world.playSound(player.getLocation(), Sound.BLOCK_GLASS_BREAK, 1.0f, 1.3f);
                PotionEffectType slow = CompatUtil.resolvePotionEffect("slowness");
                fireLinearBeam(player, finalDmg, 12.0, Particle.SNOWFLAKE, Particle.SNOWFLAKE, target -> {
                    if (slow != null) {
                        target.addPotionEffect(new PotionEffect(slow, 70, 3));
                    }
                });
            }
            case FLAME_CRESCENT -> {
                world.playSound(player.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 1.1f, 1.1f);
                Location eye = player.getEyeLocation();
                Vector centerDir = eye.getDirection().normalize();
                double[] yawOffsets = {-0.24, 0.0, 0.24};
                Set<UUID> hit = new HashSet<>();
                for (double angle : yawOffsets) {
                    Vector rotated = rotateY(centerDir, angle);
                    for (double d = 1.0; d <= 10.0; d += 0.5) {
                        Location p = eye.clone().add(rotated.clone().multiply(d));
                        if (p.getBlock().getType().isSolid()) {
                            break;
                        }
                        world.spawnParticle(Particle.FLAME, p, 2, 0.08, 0.08, 0.08, 0.01);
                        for (Entity e : world.getNearbyEntities(p, 1.0, 1.0, 1.0)) {
                            if (e instanceof LivingEntity target && !(target instanceof Player) && !target.isDead() && hit.add(target.getUniqueId())) {
                                target.damage(finalDmg, player);
                                target.setFireTicks(60);
                            }
                        }
                    }
                }
            }
            case VOID_EXECUTION -> {
                world.playSound(player.getLocation(), Sound.ENTITY_WITHER_SHOOT, 1.0f, 0.7f);
                fireLinearBeam(player, finalDmg, 10.0, Particle.WITCH, Particle.DRAGON_BREATH, target -> {
                    double maxHp = CompatUtil.getMaxHealth(target);
                    if (maxHp > 0 && target.getHealth() <= maxHp * 0.5) {
                        target.damage(finalDmg * 0.4, player);
                    }
                });
            }
        }
    }

    private void fireLinearBeam(
            Player player,
            double damage,
            double range,
            Particle beamParticle,
            Particle hitParticle,
            java.util.function.Consumer<LivingEntity> onHit
    ) {
        double step = plugin.getConfig().getDouble("weapon.skill-step", 0.4);
        double hitRadius = plugin.getConfig().getDouble("weapon.skill-hit-radius", 0.9);
        boolean stopOnSolid = plugin.getConfig().getBoolean("weapon.stop-on-solid-block", true);

        Location eye = player.getEyeLocation();
        Vector dir = eye.getDirection().normalize();
        World world = player.getWorld();
        world.playSound(eye, Sound.ENTITY_BLAZE_SHOOT, 0.9f, 1.3f);

        Set<UUID> hitEntities = new HashSet<>();
        for (double d = 0.8; d <= range; d += step) {
            Location point = eye.clone().add(dir.clone().multiply(d));
            if (stopOnSolid && point.getBlock().getType().isSolid()) {
                break;
            }
            world.spawnParticle(beamParticle, point, 2, 0.08, 0.08, 0.08, 0.01);
            for (Entity entity : world.getNearbyEntities(point, hitRadius, hitRadius, hitRadius)) {
                if (entity instanceof LivingEntity target && !(target instanceof Player)
                        && !target.isDead() && hitEntities.add(target.getUniqueId())) {
                    target.damage(damage, player);
                    world.spawnParticle(hitParticle, target.getLocation().add(0, 1.0, 0), 2, 0.15, 0.15, 0.15, 0.01);
                    if (onHit != null) {
                        onHit.accept(target);
                    }
                }
            }
        }
    }

    private Vector rotateY(Vector v, double angleRad) {
        double cos = Math.cos(angleRad);
        double sin = Math.sin(angleRad);
        double x = v.getX() * cos - v.getZ() * sin;
        double z = v.getX() * sin + v.getZ() * cos;
        return new Vector(x, v.getY(), z).normalize();
    }
}
