package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class MovementListener implements Listener {

    private static final double FALL_DISABLE_FLIGHT_THRESHOLD = 2.2;

    private final KwokkuRPG plugin;
    private final Map<UUID, Double> airbornePeakY = new ConcurrentHashMap<>();

    public MovementListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    private boolean isSurvivalOrAdventure(Player player) {
        GameMode gm = player.getGameMode();
        return gm == GameMode.SURVIVAL || gm == GameMode.ADVENTURE;
    }

    private boolean isFallCancellingBlock(Material mat) {
        return mat == Material.WATER
                || mat == Material.LAVA
                || mat == Material.COBWEB
                || mat == Material.POWDER_SNOW
                || mat == Material.SCAFFOLDING
                || mat == Material.SWEET_BERRY_BUSH
                || mat == Material.VINE
                || mat == Material.LADDER
                || mat == Material.TWISTING_VINES
                || mat == Material.WEEPING_VINES;
    }

    private boolean isSafeAirState(Player player, Location loc) {
        if (player.isInWater() || player.isSwimming() || player.isClimbing()
                || player.isGliding() || player.isInsideVehicle() || player.isFlying()) {
            return true;
        }
        PotionEffectType slowFalling = CompatUtil.resolvePotionEffect("slow_falling");
        if (slowFalling != null && player.hasPotionEffect(slowFalling)) {
            return true;
        }
        Material feetMat = loc.getBlock().getType();
        return isFallCancellingBlock(feetMat);
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!isSurvivalOrAdventure(player)) {
            airbornePeakY.remove(player.getUniqueId());
            return;
        }

        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) {
            return;
        }

        UUID uuid = player.getUniqueId();

        if (isSafeAirState(player, to)) {
            airbornePeakY.remove(uuid);
            if (player.isOnGround() && !plugin.getCooldownManager().isOnCooldown(uuid, "dash")) {
                player.setAllowFlight(true);
            }
            return;
        }

        if (player.isOnGround()) {
            Double peak = airbornePeakY.remove(uuid);
            // Safety net: if lag caused a high-speed landing while allowFlight was still true,
            // apply vanilla-equivalent fall damage so players can never be fall-immortal.
            if (peak != null && player.getAllowFlight()) {
                double drop = peak - to.getY();
                if (drop > 3.0) {
                    player.setAllowFlight(false);
                    player.setFlying(false);
                    applyFallbackFallDamage(player, to, drop);
                }
            }
            if (!plugin.getCooldownManager().isOnCooldown(uuid, "dash")) {
                if (!player.getAllowFlight()) {
                    player.setAllowFlight(true);
                }
            } else if (player.getAllowFlight()) {
                player.setAllowFlight(false);
            }
            return;
        }

        // Player is airborne: track highest Y reached during this fall
        double currentMax = Math.max(from.getY(), to.getY());
        double peak = airbornePeakY.merge(uuid, currentMax, Math::max);
        double drop = peak - to.getY();

        // Disable allowFlight before reaching vanilla 3.0-block fall damage threshold so Paper/NMS
        // calculates 100% authentic vanilla fall damage natively on landing.
        if (drop >= FALL_DISABLE_FLIGHT_THRESHOLD) {
            if (player.getAllowFlight()) {
                player.setAllowFlight(false);
                player.setFlying(false);
            }
            if (player.getFallDistance() < (float) drop) {
                player.setFallDistance((float) drop);
            }
        }
    }

    private void applyFallbackFallDamage(Player player, Location landLoc, double drop) {
        Material below = landLoc.clone().subtract(0, 0.2, 0).getBlock().getType();
        if (below == Material.SLIME_BLOCK || below == Material.WATER || below == Material.COBWEB || below == Material.POWDER_SNOW) {
            return;
        }
        double effectiveDrop = drop;
        PotionEffectType jumpBoost = CompatUtil.resolvePotionEffect("jump_boost");
        if (jumpBoost != null) {
            PotionEffect effect = player.getPotionEffect(jumpBoost);
            if (effect != null) {
                effectiveDrop -= (effect.getAmplifier() + 1);
            }
        }
        if (effectiveDrop <= 3.0) {
            return;
        }
        double dmg = Math.ceil(effectiveDrop - 3.0);
        if (below == Material.HAY_BLOCK || below == Material.HONEY_BLOCK) {
            dmg *= 0.2;
        } else if (below.name().endsWith("_BED")) {
            dmg *= 0.5;
        }

        // Account for Feather Falling & Protection enchantments
        int epf = 0;
        Enchantment ff = CompatUtil.resolveEnchantment("feather_falling");
        Enchantment prot = CompatUtil.resolveEnchantment("protection");
        ItemStack boots = player.getInventory().getBoots();
        if (boots != null && ff != null) {
            epf += boots.getEnchantmentLevel(ff) * 3;
        }
        if (prot != null) {
            for (ItemStack armor : player.getInventory().getArmorContents()) {
                if (armor != null) {
                    epf += armor.getEnchantmentLevel(prot);
                }
            }
        }
        epf = Math.min(20, epf);
        dmg *= (1.0 - epf / 25.0);

        if (dmg >= 0.5) {
            player.damage(dmg);
        }
    }

    @EventHandler
    public void onDoubleJump(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        if (!isSurvivalOrAdventure(player)) {
            return;
        }
        event.setCancelled(true);
        player.setAllowFlight(false);
        player.setFlying(false);

        if (plugin.getCooldownManager().isOnCooldown(player.getUniqueId(), "dash")) {
            return;
        }
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        double baseCost = plugin.getConfig().getDouble("mana.dash-mana-cost", 20.0);
        double manaCost = baseCost * plugin.getPlayerDataManager().getRingDashManaMultiplier(profile);
        if (!plugin.getManaManager().consumeMana(player, manaCost)) {
            return;
        }

        double cd = plugin.getConfig().getDouble("mana.dash-cooldown-seconds", 3.0);
        double power = plugin.getConfig().getDouble("mana.dash-power", 1.45);
        plugin.getCooldownManager().setCooldown(player.getUniqueId(), "dash", cd);

        Vector dash = player.getLocation().getDirection().normalize().multiply(power);
        dash.setY(Math.max(0.35, Math.min(0.75, dash.getY() + 0.25)));
        player.setVelocity(dash);

        // Reset fall tracking at dash launch point (if player dashes off a cliff, they still take fall damage afterward)
        player.setFallDistance(0.0f);
        airbornePeakY.put(player.getUniqueId(), player.getLocation().getY());

        plugin.getGuildManager().onProgress(player, com.kwokku.rpg.models.GuildQuestType.SKILL_COMBAT, "DASH", 1);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 0.8f, 1.5f);
        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 12, 0.3, 0.1, 0.3, 0.05);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTeleport(PlayerTeleportEvent event) {
        airbornePeakY.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onWorldChange(PlayerChangedWorldEvent event) {
        airbornePeakY.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        airbornePeakY.remove(player.getUniqueId());
        if (isSurvivalOrAdventure(player)) {
            player.setAllowFlight(false);
            player.setFlying(false);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        airbornePeakY.remove(event.getPlayer().getUniqueId());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        airbornePeakY.remove(event.getPlayer().getUniqueId());
        if (event.getNewGameMode() == GameMode.SURVIVAL || event.getNewGameMode() == GameMode.ADVENTURE) {
            event.getPlayer().setAllowFlight(false);
            event.getPlayer().setFlying(false);
        }
    }
}
