package com.kwokku.rpg.utils;

import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffectType;

import java.util.Locale;

public final class CompatUtil {

    private CompatUtil() {
    }

    public static Attribute resolveAttribute(String modernKey, String legacyKey) {
        Attribute attr = Registry.ATTRIBUTE.get(NamespacedKey.minecraft(modernKey));
        if (attr != null) {
            return attr;
        }
        return Registry.ATTRIBUTE.get(NamespacedKey.minecraft(legacyKey));
    }

    public static Attribute maxHealthAttribute() {
        return resolveAttribute("max_health", "generic.max_health");
    }

    public static Attribute attackDamageAttribute() {
        return resolveAttribute("attack_damage", "generic.attack_damage");
    }

    public static Attribute attackSpeedAttribute() {
        return resolveAttribute("attack_speed", "generic.attack_speed");
    }

    public static Attribute movementSpeedAttribute() {
        return resolveAttribute("movement_speed", "generic.movement_speed");
    }

    public static Attribute armorAttribute() {
        return resolveAttribute("armor", "generic.armor");
    }

    public static Attribute armorToughnessAttribute() {
        return resolveAttribute("armor_toughness", "generic.armor_toughness");
    }

    public static double getMaxHealth(LivingEntity entity) {
        Attribute attr = maxHealthAttribute();
        if (attr != null) {
            AttributeInstance instance = entity.getAttribute(attr);
            if (instance != null) {
                return instance.getValue();
            }
        }
        return 20.0;
    }

    public static void setBaseAttribute(LivingEntity entity, Attribute attribute, double value) {
        if (attribute == null) {
            return;
        }
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    @SuppressWarnings("deprecation")
    public static Enchantment resolveEnchantment(String minecraftKey) {
        return Registry.ENCHANTMENT.get(NamespacedKey.minecraft(minecraftKey));
    }

    @SuppressWarnings("deprecation")
    public static PotionEffectType resolvePotionEffect(String modernKey, String legacyName) {
        PotionEffectType type = Registry.POTION_EFFECT_TYPE.get(NamespacedKey.minecraft(modernKey));
        if (type != null) {
            return type;
        }
        return PotionEffectType.getByName(legacyName);
    }

    public static void addGlow(ItemMeta meta) {
        if (meta == null) {
            return;
        }
        Enchantment unbreaking = resolveEnchantment("unbreaking");
        if (unbreaking != null) {
            meta.addEnchant(unbreaking, 1, true);
        }
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
    }

    public static Particle resolveParticle(String name, Particle fallback) {
        if (name == null || name.isBlank()) {
            return fallback;
        }
        try {
            return Particle.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return fallback;
        }
    }
}
