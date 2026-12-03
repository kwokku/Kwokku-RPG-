package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.managers.CooldownManager;
import com.kwokku.rpg.managers.WeaponManager;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class SwordSkillListener implements Listener {

    private final KwokkuRPG plugin;
    private final Set<UUID> applyingSkillDamage = new HashSet<>();

    public SwordSkillListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public boolean isApplyingSkillDamage(UUID playerUuid) {
        return applyingSkillDamage.contains(playerUuid);
    }

    /**
     * Chuyen nut kich hoat Ky nang Kiem sang CHUOT PHAI (RIGHT_CLICK_AIR / RIGHT_CLICK_BLOCK).
     */
    @EventHandler
    public void onSwordRightClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack heldItem = player.getInventory().getItemInMainHand();
        WeaponManager weapons = plugin.getWeaponManager();

        if (!weapons.isRpgSword(heldItem)) {
            return;
        }

        event.setCancelled(true);

        CooldownManager cooldowns = plugin.getCooldownManager();
        if (cooldowns.isOnCooldown(player.getUniqueId())) {
            cooldowns.sendCooldownActionBar(player);
            return;
        }

        double manaCost = plugin.getConfig().getDouble("weapon.skill-mana-cost", 15.0);
        if (!plugin.getManaManager().consumeMana(player, manaCost)) {
            player.sendActionBar(ColorUtil.toComponent(
                    "&c✖ Không đủ Mana để tung Skill Kiếm (Cần &b" + (int) manaCost + " Mana&c)!"
            ));
            return;
        }

        double baseSkillDamage = weapons.getSkillDamage(heldItem);
        double damageMultiplier = plugin.getPlayerDataManager().getTotalDamageMultiplier(player);
        double finalMagicDamage = baseSkillDamage * damageMultiplier;

        double baseCooldown = weapons.getSkillCooldown(heldItem);
        double cdrPercent = plugin.getPlayerDataManager().getTotalCooldownReductionPercent(player);
        double finalCooldown = Math.max(0.8, baseCooldown * (1.0 - (cdrPercent / 100.0)));

        String particleName = weapons.getSkillBeamParticle(heldItem);
        double hitRadius = weapons.getSkillHitRadius(heldItem);

        castSwordBeam(player, finalMagicDamage, particleName, hitRadius);
        cooldowns.startCooldown(player, finalCooldown);
    }

    private void castSwordBeam(Player player, double magicDamage, String beamParticleName, double hitRadius) {
        World world = player.getWorld();
        Location eyeLocation = player.getEyeLocation();
        Vector direction = eyeLocation.getDirection().normalize();

        double range = plugin.getConfig().getDouble("weapon.skill-range", 10.0);
        double step = Math.max(0.2, plugin.getConfig().getDouble("weapon.skill-step", 0.4));
        boolean stopOnSolid = plugin.getConfig().getBoolean("weapon.stop-on-solid-block", true);

        Particle beamParticle = CompatUtil.resolveParticle(beamParticleName, Particle.FLAME);
        Particle hitParticle = CompatUtil.resolveParticle(
                plugin.getConfig().getString("weapon.hit-particle", "SWEEP_ATTACK"),
                Particle.SWEEP_ATTACK
        );

        Set<UUID> damagedTargets = new HashSet<>();
        world.playSound(eyeLocation, "entity.player.attack.sweep", 1.0f, 1.25f);

        for (double dist = 0.6; dist <= range; dist += step) {
            Location point = eyeLocation.clone().add(direction.clone().multiply(dist));

            if (stopOnSolid && !point.getBlock().isPassable()) {
                world.spawnParticle(Particle.CRIT, point, 5, 0.1, 0.1, 0.1, 0.05);
                break;
            }

            world.spawnParticle(beamParticle, point, 2, 0.04, 0.04, 0.04, 0.01);

            Collection<Entity> nearby = world.getNearbyEntities(point, hitRadius, hitRadius, hitRadius);
            for (Entity entity : nearby) {
                if (!(entity instanceof LivingEntity target)) {
                    continue;
                }
                if (entity.getUniqueId().equals(player.getUniqueId())
                        || entity instanceof Player
                        || entity instanceof ArmorStand) {
                    continue;
                }
                if (!(entity instanceof Enemy) && !plugin.getPortalManager().isPortalMob(entity.getUniqueId())) {
                    continue;
                }
                if (!damagedTargets.add(entity.getUniqueId())) {
                    continue;
                }

                if (plugin.getPortalManager().isPortalMob(entity.getUniqueId())) {
                    plugin.getPortalManager().recordParticipant(player, magicDamage);
                }

                applyingSkillDamage.add(player.getUniqueId());
                try {
                    target.damage(magicDamage, player);
                } finally {
                    applyingSkillDamage.remove(player.getUniqueId());
                }

                Location hitLoc = target.getLocation().add(0.0, target.getHeight() * 0.5, 0.0);
                world.spawnParticle(hitParticle, hitLoc, 1, 0.0, 0.0, 0.0, 0.0);
                world.playSound(hitLoc, "entity.player.attack.crit", 0.9f, 1.15f);
            }
        }
    }
}
