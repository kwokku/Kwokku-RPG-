package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import org.bukkit.GameMode;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.util.Vector;

public final class MovementListener implements Listener {

    private final KwokkuRPG plugin;

    public MovementListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() != GameMode.SURVIVAL && player.getGameMode() != GameMode.ADVENTURE) {
            return;
        }
        if (player.isOnGround() && !plugin.getCooldownManager().isOnCooldown(player.getUniqueId(), "dash")) {
            player.setAllowFlight(true);
        }
    }

    @EventHandler
    public void onDoubleJump(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() != GameMode.SURVIVAL && player.getGameMode() != GameMode.ADVENTURE) {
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
        plugin.getGuildManager().onProgress(player, com.kwokku.rpg.models.GuildQuestType.SKILL_COMBAT, "DASH", 1);
        player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_FLAP, 0.8f, 1.5f);
        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation(), 12, 0.3, 0.1, 0.3, 0.05);
    }
}
