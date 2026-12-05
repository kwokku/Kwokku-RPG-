package com.kwokku.rpg.models;

import org.bukkit.Color;
import org.bukkit.Particle;

import java.util.Optional;

public enum ElementalBowType {
    SPORE(
            "bow_spore",
            "&2&l🏹 Cung Bào Tử",
            "&2&l🏹 Spore Bow",
            "&2Độc (Bào Tử)",
            "&2Poison (Spore)",
            Color.fromRGB(70, 200, 60),
            Particle.SPORE_BLOSSOM_AIR,
            18.0,
            4.5,
            8.0,
            "Tạo vùng bào tử xanh gây Poison II & Weakness diện rộng trong 5s.",
            "Releases a toxic spore cloud inflicting Poison II & Weakness AoE for 5s."
    ),
    FIRE(
            "bow_fire",
            "&c&l🏹 Cung Lửa",
            "&c&l🏹 Inferno Fire Bow",
            "&cHỏa (Lửa)",
            "&cFire (Inferno)",
            Color.fromRGB(255, 95, 25),
            Particle.FLAME,
            18.0,
            4.5,
            9.5,
            "Tạo vòng lửa rực cháy thiêu đốt mục tiêu và quái xung quanh trong 4s.",
            "Ignites a blazing ring of fire burning targets and nearby mobs for 4s."
    ),
    ICE(
            "bow_ice",
            "&b&l🏹 Cung Băng",
            "&b&l🏹 Glacial Frost Bow",
            "&bBăng Giá",
            "&bFrost (Ice)",
            Color.fromRGB(115, 225, 255),
            Particle.SNOWFLAKE,
            18.0,
            4.5,
            9.0,
            "Vỡ băng hàn khí làm chậm Slowness IV trong 3s và gây thêm sát thương phép.",
            "Triggers glacial shatter dealing magic damage and Slowness IV for 3s."
    ),
    NATURE(
            "bow_nature",
            "&a&l🏹 Cung Mộc Linh",
            "&a&l🏹 Nature Leaf Bow",
            "&aMộc (Lá)",
            "&aNature (Leaf)",
            Color.fromRGB(85, 195, 75),
            Particle.HAPPY_VILLAGER,
            20.0,
            5.0,
            10.0,
            "Bão Lá Sồi phóng các khối lá bay xung quanh điểm rơi, gây sát thương phép & làm chậm.",
            "Unleashes an Oak Leaf Storm tossing leaf blocks for AoE magic damage & slow."
    ),
    EARTH(
            "bow_earth",
            "&6&l🏹 Cung Thổ Địa",
            "&6&l🏹 Earth Quake Bow",
            "&6Thổ (Đất)",
            "&6Earth (Quake)",
            Color.fromRGB(175, 125, 65),
            Particle.CAMPFIRE_COSY_SMOKE,
            22.0,
            5.5,
            12.0,
            "Địa Chấn hất tung đất đá diện rộng, gây Slowness, Nausea và sát thương phép cực lớn.",
            "Seismic tremor launching earth blocks upward with heavy magic damage, Slowness & Nausea."
    ),
    WIND(
            "bow_wind",
            "&f&l🏹 Cung Cuồng Phong",
            "&f&l🏹 Gale Wind Bow",
            "&fPhong (Gió)",
            "&fWind (Gale)",
            Color.fromRGB(235, 248, 255),
            Particle.CLOUD,
            20.0,
            5.0,
            10.5,
            "Lốc Xoáy Wind Charge bắn kèm cầu gió và tạo luồng gió đẩy lùi cực mạnh toàn bộ quái.",
            "Fires a bonus Wind Charge and gale shockwave knocking back all nearby enemies."
    );

    private final String id;
    private final String viName;
    private final String enName;
    private final String viElement;
    private final String enElement;
    private final Color dustColor;
    private final Particle trailParticle;
    private final double manaCost;
    private final double cooldownSeconds;
    private final double bonusMagicDamage;
    private final String viDesc;
    private final String enDesc;

    ElementalBowType(
            String id,
            String viName,
            String enName,
            String viElement,
            String enElement,
            Color dustColor,
            Particle trailParticle,
            double manaCost,
            double cooldownSeconds,
            double bonusMagicDamage,
            String viDesc,
            String enDesc
    ) {
        this.id = id;
        this.viName = viName;
        this.enName = enName;
        this.viElement = viElement;
        this.enElement = enElement;
        this.dustColor = dustColor;
        this.trailParticle = trailParticle;
        this.manaCost = manaCost;
        this.cooldownSeconds = cooldownSeconds;
        this.bonusMagicDamage = bonusMagicDamage;
        this.viDesc = viDesc;
        this.enDesc = enDesc;
    }

    public String getId() {
        return id;
    }

    public String getName(boolean english) {
        return english ? enName : viName;
    }

    public String getElementLabel(boolean english) {
        return english ? enElement : viElement;
    }

    public Color getDustColor() {
        return dustColor;
    }

    public Particle getTrailParticle() {
        return trailParticle;
    }

    public double getManaCost() {
        return manaCost;
    }

    public double getCooldownSeconds() {
        return cooldownSeconds;
    }

    public double getBonusMagicDamage() {
        return bonusMagicDamage;
    }

    public String getDescription(boolean english) {
        return english ? enDesc : viDesc;
    }

    public static Optional<ElementalBowType> fromId(String id) {
        if (id == null) {
            return Optional.empty();
        }
        String norm = id.trim().toLowerCase();
        for (ElementalBowType type : values()) {
            if (type.id.equalsIgnoreCase(norm) || type.name().equalsIgnoreCase(norm)) {
                return Optional.of(type);
            }
        }
        return switch (norm) {
            case "bow_flame", "flame" -> Optional.of(FIRE);
            case "bow_frost", "frost" -> Optional.of(ICE);
            case "bow_venom", "venom" -> Optional.of(SPORE);
            case "bow_storm", "storm" -> Optional.of(WIND);
            case "bow_shadow", "shadow" -> Optional.of(EARTH);
            case "bow_solar", "solar" -> Optional.of(NATURE);
            default -> Optional.empty();
        };
    }
}
