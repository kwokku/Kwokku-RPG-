package com.kwokku.rpg.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import java.util.ArrayList;
import java.util.List;

public final class ColorUtil {

    private static final LegacyComponentSerializer AMPERSAND = LegacyComponentSerializer.legacyAmpersand();

    private ColorUtil() {
    }

    public static Component toComponent(String text) {
        if (text == null || text.isEmpty()) {
            return Component.empty();
        }
        return AMPERSAND.deserialize(text).decoration(TextDecoration.ITALIC, false);
    }

    public static List<Component> toLore(List<String> lines) {
        List<Component> result = new ArrayList<>();
        if (lines == null) {
            return result;
        }
        for (String line : lines) {
            result.add(toComponent(line));
        }
        return result;
    }

    public static Component clickableCommand(String text, String command, String hoverText) {
        Component comp = toComponent(text)
                .clickEvent(ClickEvent.runCommand(command));
        if (hoverText != null && !hoverText.isEmpty()) {
            comp = comp.hoverEvent(HoverEvent.showText(toComponent(hoverText)));
        }
        return comp;
    }

    public static String plainText(Component component) {
        if (component == null) {
            return "";
        }
        return PlainTextComponentSerializer.plainText().serialize(component);
    }
}
