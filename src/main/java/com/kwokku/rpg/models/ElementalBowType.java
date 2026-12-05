package com.kwokku.rpg.models;

import org.bukkit.Particle;

import java.util.Optional;

public enum ElementalBowType {
    FLAME("bow_flame", "&c&l🏹 Cung Hỏa Diễm", "&c&l🏹 Flame Bow", Particle.FLAME, "Đốt cháy mục tiêu và nổ lửa nhỏ.", "Ignites targets with a small fire burst."),
    FROST("bow_frost", "&b&l🏹 Cung Băng Tuyết", "&b&l🏹 Frost Bow", Particle.SNOWFLAKE, "Làm chậm mục tiêu bằng băng giá.", "Chills and slows enemies on hit."),
    STORM("bow_storm", "&e&l🏹 Cung Lôi Đình", "&e&l🏹 Storm Bow", Particle.ELECTRIC_SPARK, "Giật tia sét ngắn khi bắn trúng.", "Calls a spark of lightning on hit."),
    VENOM("bow_venom", "&2&l🏹 Cung Độc Xà", "&2&l🏹 Venom Bow", Particle.HAPPY_VILLAGER, "Gây hiệu ứng trúng độc theo thời gian.", "Inflicts venom poison over time."),
    SHADOW("bow_shadow", "&5&l🏹 Cung Bóng Đêm", "&5&l🏹 Shadow Bow", Particle.WITCH, "Gây suy yếu & héo úa mục tiêu.", "Afflicts enemies with wither and weakness."),
    SOLAR("bow_solar", "&6&l🏹 Cung Thái Dương", "&6&l🏹 Solar Bow", Particle.END_ROD, "Gây sát thương chuẩn ánh sáng cực mạnh.", "Deals blazing radiant bonus damage.");

    private final String id;
    private final String viName;
    private final String enName;
    private final Particle trailParticle;
    private final String viDesc;
    private final String enDesc;

    ElementalBowType(String id, String viName, String enName, Particle trailParticle, String viDesc, String enDesc) {
        this.id = id;
        this.viName = viName;
        this.enName = enName;
        this.trailParticle = trailParticle;
        this.viDesc = viDesc;
        this.enDesc = enDesc;
    }

    public String getId() {
        return id;
    }

    public String getName(boolean english) {
        return english ? enName : viName;
    }

    public Particle getTrailParticle() {
        return trailParticle;
    }

    public String getDescription(boolean english) {
        return english ? enDesc : viDesc;
    }

    public static Optional<ElementalBowType> fromId(String id) {
        if (id == null) {
            return Optional.empty();
        }
        for (ElementalBowType type : values()) {
            if (type.id.equalsIgnoreCase(id) || type.name().equalsIgnoreCase(id)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
