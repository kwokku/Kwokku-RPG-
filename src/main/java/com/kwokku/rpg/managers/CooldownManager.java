package com.kwokku.rpg.managers;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CooldownManager {

    private final Map<String, Long> cooldowns = new ConcurrentHashMap<>();

    private String key(UUID uuid, String action) {
        return uuid.toString() + ":" + action.toLowerCase();
    }

    public boolean isOnCooldown(UUID uuid, String action) {
        Long expire = cooldowns.get(key(uuid, action));
        if (expire == null) {
            return false;
        }
        if (System.currentTimeMillis() >= expire) {
            cooldowns.remove(key(uuid, action));
            return false;
        }
        return true;
    }

    public double getRemainingSeconds(UUID uuid, String action) {
        Long expire = cooldowns.get(key(uuid, action));
        if (expire == null) {
            return 0.0;
        }
        long diff = expire - System.currentTimeMillis();
        if (diff <= 0) {
            cooldowns.remove(key(uuid, action));
            return 0.0;
        }
        return diff / 1000.0;
    }

    public void setCooldown(UUID uuid, String action, double seconds) {
        if (seconds <= 0) {
            cooldowns.remove(key(uuid, action));
            return;
        }
        long expire = System.currentTimeMillis() + (long) (seconds * 1000.0);
        cooldowns.put(key(uuid, action), expire);
    }
}
