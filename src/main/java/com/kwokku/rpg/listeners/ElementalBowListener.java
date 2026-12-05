package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.ElementalBowType;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Particle;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Optional;

public final class ElementalBowListener implements Listener {

    private final KwokkuRPG plugin;

    public ElementalBowListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        double minForce = plugin.getConfig().getDouble("bows.min-draw-force", 0.5);
        if (event.getForce() < minForce) {
            return;
        }
        ItemStack bow = event.getBow();
        Optional<ElementalBowType> bowType = plugin.getWeaponManager().getElementalBow(bow);
        if (bowType.isPresent() && event.getProjectile() instanceof Arrow arrow) {
            arrow.getPersistentDataContainer().set(plugin.getKeys().bowType, PersistentDataType.STRING, bowType.get().getId());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onArrowHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Arrow arrow) || !(event.getEntity() instanceof LivingEntity target)) {
            return;
        }
        String id = arrow.getPersistentDataContainer().get(plugin.getKeys().bowType, PersistentDataType.STRING);
        Optional<ElementalBowType> opt = ElementalBowType.fromId(id);
        if (opt.isEmpty()) {
            return;
        }
        ElementalBowType type = opt.get();
        target.getWorld().spawnParticle(type.getTrailParticle(), target.getLocation().add(0, 1.0, 0), 16, 0.4, 0.5, 0.4, 0.05);

        switch (type) {
            case FLAME -> {
                target.setFireTicks(80);
                target.getWorld().spawnParticle(Particle.LAVA, target.getLocation().add(0, 1.0, 0), 8, 0.3, 0.3, 0.3, 0.02);
            }
            case FROST -> {
                PotionEffectType slow = CompatUtil.resolvePotionEffect("slowness");
                if (slow != null) {
                    target.addPotionEffect(new PotionEffect(slow, 80, 2));
                }
            }
            case STORM -> {
                if (arrow.getShooter() instanceof LivingEntity shooter) {
                    plugin.getSkillEffectEngine().castChainLightning(shooter, target.getLocation().add(0, 1.0, 0), target, 6.0, false);
                }
            }
            case VENOM -> {
                PotionEffectType poison = CompatUtil.resolvePotionEffect("poison");
                if (poison != null) {
                    target.addPotionEffect(new PotionEffect(poison, 100, 1));
                }
            }
            case SHADOW -> {
                PotionEffectType wither = CompatUtil.resolvePotionEffect("wither");
                if (wither != null) {
                    target.addPotionEffect(new PotionEffect(wither, 80, 1));
                }
            }
            case SOLAR -> event.setDamage(event.getDamage() * 1.35);
        }
    }
}
