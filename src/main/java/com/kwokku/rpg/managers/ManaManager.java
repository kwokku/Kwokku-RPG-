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
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ManaManager {

    private final KwokkuRPG plugin;
    private final Map<UUID, Double> currentManaMap = new HashMap<>();
    private final Map<UUID, Long> dashCooldownMap = new HashMap<>();
    private BukkitTask manaTask;

    public ManaManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public void startScheduler() {
        // Chay moi 5 ticks (0.25 giay) de tru mana khi chay nhanh va hoi mana muot ma
        this.manaTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            double sprintDrainPerSec = plugin.getConfig().getDouble("mana.sprint-drain-per-second", 7.0);
            double drainPerTick = sprintDrainPerSec * 0.25;

            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.isDead() || player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
                    continue;
                }

                UUID uuid = player.getUniqueId();
                double maxMana = getMaxMana(player);
                double cur = currentManaMap.getOrDefault(uuid, maxMana);

                if (player.isSprinting()) {
                    cur -= drainPerTick;
                    if (cur <= 0.0) {
                        cur = 0.0;
                        player.setSprinting(false);
                        applyFatigue(player);
                    }
                } else {
                    double regenPerSec = getManaRegenPerSecond(player);
                    cur = Math.min(maxMana, cur + (regenPerSec * 0.25));
                }

                currentManaMap.put(uuid, cur);

                // Cap nhat quyen bay tam de kich hoat Double Jump Dash trong Survival
                double dashCost = plugin.getConfig().getDouble("mana.dash-mana-cost", 20.0);
                boolean canDoubleJump = cur >= dashCost && !isDashOnCooldown(uuid);
                if (player.getAllowFlight() != canDoubleJump) {
                    player.setAllowFlight(canDoubleJump);
                }
            }
        }, 5L, 5L);
    }

    private void applyFatigue(Player player) {
        PotionEffectType slowness = CompatUtil.resolvePotionEffect("slowness", "SLOW");
        if (slowness != null) {
            player.addPotionEffect(new PotionEffect(slowness, 40, 0, true, false, true));
        }
        player.sendActionBar(ColorUtil.toComponent("&c⚠ Bạn đã cạn thể lực (Mana)! Hãy nghỉ ngơi để hồi phục."));
    }

    public void initPlayer(Player player) {
        double max = getMaxMana(player);
        currentManaMap.put(player.getUniqueId(), max);
        if (player.getGameMode() == GameMode.SURVIVAL || player.getGameMode() == GameMode.ADVENTURE) {
            player.setAllowFlight(true);
        }
    }

    public void removePlayer(UUID uuid) {
        currentManaMap.remove(uuid);
        dashCooldownMap.remove(uuid);
    }

    public double getMaxMana(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player.getUniqueId());
        double base = plugin.getConfig().getDouble("mana.base-max-mana", 100.0);
        double statBonus = plugin.getPlayerDataManager().getBonusMana(profile);
        double gearBonus = plugin.getPlayerDataManager().getEquippedManaBonus(player);
        return Math.max(20.0, base + statBonus + gearBonus);
    }

    public double getManaRegenPerSecond(Player player) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player.getUniqueId());
        double base = plugin.getConfig().getDouble("mana.base-regen-per-second", 6.0);
        double statBonus = plugin.getPlayerDataManager().getBonusManaRegen(profile);
        double gearBonus = plugin.getPlayerDataManager().getEquippedManaRegenBonus(player);
        return Math.max(1.0, base + statBonus + gearBonus);
    }

    public double getCurrentMana(Player player) {
        double max = getMaxMana(player);
        return Math.min(max, currentManaMap.getOrDefault(player.getUniqueId(), max));
    }

    public void clampMana(Player player) {
        double max = getMaxMana(player);
        double cur = currentManaMap.getOrDefault(player.getUniqueId(), max);
        if (cur > max) {
            currentManaMap.put(player.getUniqueId(), max);
        }
    }

    public void refillFull(Player player) {
        currentManaMap.put(player.getUniqueId(), getMaxMana(player));
        plugin.getScoreboardManager().updatePlayer(player);
    }

    public void restoreManaPercent(Player player, double percent) {
        double max = getMaxMana(player);
        double cur = getCurrentMana(player);
        double next = Math.min(max, cur + (max * (percent / 100.0)));
        currentManaMap.put(player.getUniqueId(), next);
        plugin.getScoreboardManager().updatePlayer(player);
    }

    public boolean consumeMana(Player player, double amount) {
        if (player.getGameMode() == GameMode.CREATIVE) {
            return true;
        }
        double cur = getCurrentMana(player);
        if (cur < amount) {
            return false;
        }
        currentManaMap.put(player.getUniqueId(), Math.max(0.0, cur - amount));
        plugin.getScoreboardManager().updatePlayer(player);
        return true;
    }

    public boolean isDashOnCooldown(UUID uuid) {
        Long expiry = dashCooldownMap.get(uuid);
        if (expiry == null) {
            return false;
        }
        if (System.currentTimeMillis() >= expiry) {
            dashCooldownMap.remove(uuid);
            return false;
        }
        return true;
    }

    public long getDashRemainingMillis(UUID uuid) {
        Long expiry = dashCooldownMap.get(uuid);
        if (expiry == null) {
            return 0L;
        }
        return Math.max(0L, expiry - System.currentTimeMillis());
    }

    public void startDashCooldown(UUID uuid, double seconds) {
        long millis = Math.max(500L, Math.round(seconds * 1000.0));
        dashCooldownMap.put(uuid, System.currentTimeMillis() + millis);
    }

    public void shutdown() {
        if (manaTask != null && !manaTask.isCancelled()) {
            manaTask.cancel();
        }
        currentManaMap.clear();
        dashCooldownMap.clear();
    }
}
