package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public final class ManaManager {

    private final KwokkuRPG plugin;

    public ManaManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public void startManaTask() {
        Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            double sprintDrainPerSec = plugin.getConfig().getDouble("mana.sprint-drain-per-second", 7.0);
            PotionEffectType slowType = CompatUtil.resolvePotionEffect("slowness");
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
                    continue;
                }
                PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
                double maxMana = plugin.getPlayerDataManager().getMaxMana(profile);
                double regen = (plugin.getPlayerDataManager().getManaRegenPerSecond(profile) + plugin.getPlayerDataManager().getHeldStaffManaRegenBonus(player)) * 0.5;
                double drain = player.isSprinting() ? sprintDrainPerSec * 0.5 : 0.0;

                double next = profile.getCurrentMana() + regen - drain;
                if (next < 0.0) {
                    next = 0.0;
                    if (slowType != null) {
                        player.addPotionEffect(new PotionEffect(slowType, 30, 0, true, false, false));
                    }
                } else if (next > maxMana) {
                    next = maxMana;
                }
                profile.setCurrentMana(next);
            }
        }, 10L, 10L);
    }

    public boolean consumeMana(Player player, double cost) {
        if (player.getGameMode() == GameMode.CREATIVE) {
            return true;
        }
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        if (profile.getCurrentMana() < cost) {
            boolean en = profile.isEnglish();
            player.sendActionBar(ColorUtil.toComponent(en
                    ? "&cNot enough Mana! (" + (int) profile.getCurrentMana() + "/" + (int) cost + ")"
                    : "&cKhông đủ Mana! (" + (int) profile.getCurrentMana() + "/" + (int) cost + ")"));
            return false;
        }
        profile.setCurrentMana(profile.getCurrentMana() - cost);
        return true;
    }
}
