package com.kwokku.rpg.models;

import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.Particle;

import java.util.Optional;

public enum StaffType {
    INFERNO_STAFF(
            "staff_inferno",
            Material.BLAZE_ROD,
            "&c&l🔥 Pháp Trượng Hỏa Ngục",
            "&c&l🔥 Inferno Staff",
            "&cHỏa (Inferno)",
            "&cFire (Inferno)",
            Color.fromRGB(255, 85, 25),
            Particle.FLAME,
            25.0,
            2.5,
            ItemRarity.EPIC,
            6
    ),
    FROST_STAFF(
            "staff_frost",
            Material.BREEZE_ROD,
            "&b&l❄ Pháp Trượng Băng Tinh",
            "&b&l❄ Frost Crystal Staff",
            "&bBăng (Frost)",
            "&bFrost (Ice)",
            Color.fromRGB(100, 225, 255),
            Particle.SNOWFLAKE,
            20.0,
            4.0,
            ItemRarity.EPIC,
            6
    ),
    LIFE_STAFF(
            "staff_life",
            Material.STICK,
            "&a&l🌿 Pháp Trượng Sinh Mệnh",
            "&a&l🌿 Lifebloom Staff",
            "&aSinh Mệnh (Life)",
            "&aLife (Nature)",
            Color.fromRGB(80, 235, 115),
            Particle.HAPPY_VILLAGER,
            15.0,
            6.0,
            ItemRarity.RARE,
            5
    );

    private final String id;
    private final Material material;
    private final String viName;
    private final String enName;
    private final String viElement;
    private final String enElement;
    private final Color color;
    private final Particle particle;
    private final double magicDamageBonusPct;
    private final double manaRegenBonus;
    private final ItemRarity rarity;
    private final int goldPrice;

    StaffType(
            String id,
            Material material,
            String viName,
            String enName,
            String viElement,
            String enElement,
            Color color,
            Particle particle,
            double magicDamageBonusPct,
            double manaRegenBonus,
            ItemRarity rarity,
            int goldPrice
    ) {
        this.id = id;
        this.material = material;
        this.viName = viName;
        this.enName = enName;
        this.viElement = viElement;
        this.enElement = enElement;
        this.color = color;
        this.particle = particle;
        this.magicDamageBonusPct = magicDamageBonusPct;
        this.manaRegenBonus = manaRegenBonus;
        this.rarity = rarity;
        this.goldPrice = goldPrice;
    }

    public String getId() { return id; }
    public Material getMaterial() { return material; }
    public String getDisplayName(boolean english) { return english ? enName : viName; }
    public String getElementLabel(boolean english) { return english ? enElement : viElement; }
    public Color getColor() { return color; }
    public Particle getParticle() { return particle; }
    public double getMagicDamageBonusPct() { return magicDamageBonusPct; }
    public double getManaRegenBonus() { return manaRegenBonus; }
    public ItemRarity getRarity() { return rarity; }
    public int getGoldPrice() { return goldPrice; }

    public static Optional<StaffType> fromId(String id) {
        if (id == null) return Optional.empty();
        for (StaffType t : values()) {
            if (t.id.equalsIgnoreCase(id) || t.name().equalsIgnoreCase(id)) return Optional.of(t);
        }
        return Optional.empty();
    }
}
