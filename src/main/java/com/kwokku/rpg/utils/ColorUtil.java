package com.kwokku.rpg.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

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
}
