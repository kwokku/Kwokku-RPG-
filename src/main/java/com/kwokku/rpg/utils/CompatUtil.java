package com.kwokku.rpg.utils;

import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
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
        Attribute attr = resolveAttribute("max_health", "generic.max_health");
        return attr != null ? attr : Attribute.GENERIC_MAX_HEALTH;
    }

    public static Attribute attackDamageAttribute() {
        Attribute attr = resolveAttribute("attack_damage", "generic.attack_damage");
        return attr != null ? attr : Attribute.GENERIC_ATTACK_DAMAGE;
    }

    public static Attribute attackSpeedAttribute() {
        Attribute attr = resolveAttribute("attack_speed", "generic.attack_speed");
        return attr != null ? attr : Attribute.GENERIC_ATTACK_SPEED;
    }

    public static Attribute movementSpeedAttribute() {
        Attribute attr = resolveAttribute("movement_speed", "generic.movement_speed");
        return attr != null ? attr : Attribute.GENERIC_MOVEMENT_SPEED;
    }

    public static Attribute armorAttribute() {
        Attribute attr = resolveAttribute("armor", "generic.armor");
        return attr != null ? attr : Attribute.GENERIC_ARMOR;
    }

    public static Attribute armorToughnessAttribute() {
        Attribute attr = resolveAttribute("armor_toughness", "generic.armor_toughness");
        return attr != null ? attr : Attribute.GENERIC_ARMOR_TOUGHNESS;
    }

    public static Attribute scaleAttribute() {
        Attribute attr = resolveAttribute("scale", "generic.scale");
        return attr != null ? attr : Attribute.GENERIC_SCALE;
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
        if (entity == null || attribute == null) {
            return;
        }
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    public static void setEntityScale(LivingEntity entity, double scale) {
        setBaseAttribute(entity, scaleAttribute(), scale);
    }

    public static Enchantment resolveEnchantment(String minecraftKey) {
        return Registry.ENCHANTMENT.get(NamespacedKey.minecraft(minecraftKey.toLowerCase(Locale.ROOT)));
    }

    public static PotionEffectType resolvePotionEffect(String minecraftKey) {
        return Registry.EFFECT.get(NamespacedKey.minecraft(minecraftKey.toLowerCase(Locale.ROOT)));
    }

    public static Particle resolveParticle(String name, Particle fallback) {
        if (name == null || name.isBlank()) {
            return fallback;
        }
        try {
            return Particle.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }
}
