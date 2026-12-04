package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class CooldownManager {

    private final KwokkuRPG plugin;
    private final Map<UUID, Long> cooldownExpiry = new HashMap<>();
    private final Map<UUID, Long> potionCooldownExpiry = new HashMap<>();
    private final Map<UUID, Long> manaPotionCooldownExpiry = new HashMap<>();
    private final Map<UUID, Map<String, Long>> bowCooldownExpiry = new HashMap<>();
    private final Map<UUID, BukkitTask> actionBarTasks = new HashMap<>();

    public CooldownManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public boolean isOnCooldown(UUID uuid) {
        Long expiry = cooldownExpiry.get(uuid);
        if (expiry == null) {
            return false;
        }
        if (System.currentTimeMillis() >= expiry) {
            cooldownExpiry.remove(uuid);
            return false;
        }
        return true;
    }

    public long getRemainingMillis(UUID uuid) {
        Long expiry = cooldownExpiry.get(uuid);
        if (expiry == null) {
            return 0L;
        }
        return Math.max(0L, expiry - System.currentTimeMillis());
    }

    public boolean isPotionOnCooldown(UUID uuid) {
        Long expiry = potionCooldownExpiry.get(uuid);
        if (expiry == null) {
            return false;
        }
        if (System.currentTimeMillis() >= expiry) {
            potionCooldownExpiry.remove(uuid);
            return false;
        }
        return true;
    }

    public long getPotionRemainingMillis(UUID uuid) {
        Long expiry = potionCooldownExpiry.get(uuid);
        if (expiry == null) {
            return 0L;
        }
        return Math.max(0L, expiry - System.currentTimeMillis());
    }

    public void startPotionCooldown(UUID uuid, double seconds) {
        long millis = Math.max(500L, Math.round(seconds * 1000.0));
        potionCooldownExpiry.put(uuid, System.currentTimeMillis() + millis);
    }

    public boolean isManaPotionOnCooldown(UUID uuid) {
        Long expiry = manaPotionCooldownExpiry.get(uuid);
        if (expiry == null) {
            return false;
        }
        if (System.currentTimeMillis() >= expiry) {
            manaPotionCooldownExpiry.remove(uuid);
            return false;
        }
        return true;
    }

    public long getManaPotionRemainingMillis(UUID uuid) {
        Long expiry = manaPotionCooldownExpiry.get(uuid);
        if (expiry == null) {
            return 0L;
        }
        return Math.max(0L, expiry - System.currentTimeMillis());
    }

    public void startManaPotionCooldown(UUID uuid, double seconds) {
        long millis = Math.max(500L, Math.round(seconds * 1000.0));
        manaPotionCooldownExpiry.put(uuid, System.currentTimeMillis() + millis);
    }

    public void startCooldown(Player player, double durationSeconds) {
        UUID uuid = player.getUniqueId();
        long durationMillis = Math.max(500L, Math.round(durationSeconds * 1000.0));
        cooldownExpiry.put(uuid, System.currentTimeMillis() + durationMillis);

        cancelTask(uuid);

        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline()) {
                    clearPlayer(uuid);
                    cancel();
                    return;
                }

                long remaining = getRemainingMillis(uuid);
                if (remaining <= 0L) {
                    player.sendActionBar(ColorUtil.toComponent("&a⚡ Skill Kiếm: &lSẵn sàng"));
                    cooldownExpiry.remove(uuid);
                    actionBarTasks.remove(uuid);
                    cancel();
                    return;
                }

                sendCooldownActionBar(player);
            }
        }.runTaskTimer(plugin, 0L, 2L);

        actionBarTasks.put(uuid, task);
    }

    public void sendCooldownActionBar(Player player) {
        long remaining = getRemainingMillis(player.getUniqueId());
        if (remaining <= 0L) {
            player.sendActionBar(ColorUtil.toComponent("&a⚡ Skill Kiếm: &lSẵn sàng"));
            return;
        }
        String formatted = String.format(Locale.US, "%.1f", remaining / 1000.0);
        player.sendActionBar(ColorUtil.toComponent("&e⏳ Hồi chiêu Skill: &c" + formatted + "s"));
    }

    public void clearPlayer(UUID uuid) {
        cancelTask(uuid);
        cooldownExpiry.remove(uuid);
        potionCooldownExpiry.remove(uuid);
        manaPotionCooldownExpiry.remove(uuid);
        bowCooldownExpiry.remove(uuid);
    }

    private void cancelTask(UUID uuid) {
        BukkitTask existing = actionBarTasks.remove(uuid);
        if (existing != null && !existing.isCancelled()) {
            existing.cancel();
        }
    }

    public void shutdown() {
        for (BukkitTask task : actionBarTasks.values()) {
            if (task != null && !task.isCancelled()) {
                task.cancel();
            }
        }
        actionBarTasks.clear();
        cooldownExpiry.clear();
        potionCooldownExpiry.clear();
        manaPotionCooldownExpiry.clear();
        bowCooldownExpiry.clear();
    }

    public boolean isBowOnCooldown(UUID uuid, String bowId) {
        return getBowRemainingMillis(uuid, bowId) > 0L;
    }

    public long getBowRemainingMillis(UUID uuid, String bowId) {
        Map<String, Long> map = bowCooldownExpiry.get(uuid);
        if (map == null) {
            return 0L;
        }
        Long expiry = map.get(bowId);
        if (expiry == null) {
            return 0L;
        }
        long remain = expiry - System.currentTimeMillis();
        if (remain <= 0L) {
            map.remove(bowId);
            return 0L;
        }
        return remain;
    }

    public void startBowCooldown(UUID uuid, String bowId, double seconds) {
        long millis = Math.max(500L, Math.round(seconds * 1000.0));
        bowCooldownExpiry
                .computeIfAbsent(uuid, k -> new HashMap<>())
                .put(bowId, System.currentTimeMillis() + millis);
    }
}
