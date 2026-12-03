package com.kwokku.rpg.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.Locale;

public final class ColorUtil {

    private static final LegacyComponentSerializer AMPERSAND_SERIALIZER =
            LegacyComponentSerializer.legacyAmpersand();

    private ColorUtil() {
    }

    public static Component toComponent(String text) {
        if (text == null || text.isEmpty()) {
            return Component.empty();
        }
        return AMPERSAND_SERIALIZER.deserialize(text);
    }

    public static Component toItemComponent(String text) {
        return toComponent(text).decoration(TextDecoration.ITALIC, false);
    }

    public static String buildProgressBar5(int percent) {
        int clamped = Math.max(0, Math.min(100, percent));
        int filled = Math.min(5, clamped / 20);
        StringBuilder sb = new StringBuilder(5);
        for (int i = 0; i < 5; i++) {
            sb.append(i < filled ? '■' : '□');
        }
        return sb.toString();
    }

    public static String formatDecimal(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.05) {
            return String.valueOf((long) Math.rint(value));
        }
        return String.format(Locale.US, "%.1f", value);
    }

    /**
     * Tinh 8 huong la ban tu vi tri nguoi choi toi toa do muc tieu (Bac, Dong Bac, Dong...).
     */
    public static String getCompassDirection(Player player, Location target) {
        Location from = player.getLocation();
        double dx = target.getX() - from.getX();
        double dz = target.getZ() - from.getZ();

        // Trong Minecraft: -Z la Bac, +X la Dong, +Z la Nam, -X la Tay
        double angleDeg = Math.toDegrees(Math.atan2(dx, -dz));
        if (angleDeg < 0) {
            angleDeg += 360.0;
        }

        if (angleDeg >= 337.5 || angleDeg < 22.5) {
            return "BẮC";
        } else if (angleDeg < 67.5) {
            return "ĐÔNG BẮC";
        } else if (angleDeg < 112.5) {
            return "ĐÔNG";
        } else if (angleDeg < 157.5) {
            return "ĐÔNG NAM";
        } else if (angleDeg < 202.5) {
            return "NAM";
        } else if (angleDeg < 247.5) {
            return "TÂY NAM";
        } else if (angleDeg < 292.5) {
            return "TÂY";
        } else {
            return "TÂY BẮC";
        }
    }
}
