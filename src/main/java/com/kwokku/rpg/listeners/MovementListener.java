package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.managers.ManaManager;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.GameMode;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.util.Vector;

import java.util.Locale;

public final class MovementListener implements Listener {

    private final KwokkuRPG plugin;

    public MovementListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerGameModeChange(PlayerGameModeChangeEvent event) {
        Player player = event.getPlayer();
        if (event.getNewGameMode() == GameMode.SURVIVAL || event.getNewGameMode() == GameMode.ADVENTURE) {
            player.setAllowFlight(true);
        }
    }

    /**
     * Ky nang Luot (Double Jump Dash) khi bam Nhay 2 lan lien tiep o che do Survival.
     */
    @EventHandler
    public void onDoubleJumpDash(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() != GameMode.SURVIVAL && player.getGameMode() != GameMode.ADVENTURE) {
            return;
        }

        event.setCancelled(true);
        player.setFlying(false);
        player.setAllowFlight(false);

        ManaManager mana = plugin.getManaManager();
        if (mana.isDashOnCooldown(player.getUniqueId())) {
            double rem = mana.getDashRemainingMillis(player.getUniqueId()) / 1000.0;
            player.sendActionBar(ColorUtil.toComponent(
                    "&e⏳ Hồi chiêu Lướt: &c" + String.format(Locale.US, "%.1f", rem) + "s"
            ));
            return;
        }

        double dashCost = plugin.getConfig().getDouble("mana.dash-mana-cost", 20.0);
        if (!mana.consumeMana(player, dashCost)) {
            player.sendActionBar(ColorUtil.toComponent(
                    "&c✖ Không đủ Mana để Lướt (Cần &b" + (int) dashCost + " Mana&c)!"
            ));
            return;
        }

        double dashPower = plugin.getConfig().getDouble("mana.dash-power", 1.45);
        double dashCooldown = plugin.getConfig().getDouble("mana.dash-cooldown-seconds", 3.0);

        Vector direction = player.getLocation().getDirection().normalize().multiply(dashPower);
        direction.setY(Math.max(0.32, direction.getY() * 0.65 + 0.25));
        player.setVelocity(direction);
        player.setFallDistance(0.0f);

        mana.startDashCooldown(player.getUniqueId(), dashCooldown);

        player.getWorld().spawnParticle(Particle.CLOUD, player.getLocation().add(0, 0.4, 0), 16, 0.3, 0.2, 0.3, 0.08);
        player.getWorld().playSound(player.getLocation(), "entity.ender_dragon.flap", 0.9f, 1.4f);
        player.sendActionBar(ColorUtil.toComponent("&b💨 Lướt Nhanh! &7(-" + (int) dashCost + " Mana)"));
    }
}
