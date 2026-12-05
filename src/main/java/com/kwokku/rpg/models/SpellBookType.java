package com.kwokku.rpg.models;

import org.bukkit.Color;
import org.bukkit.Particle;

import java.util.Optional;

public enum SpellBookType {
    CURVED_FIREBALL(
            "spell_curved_fireball",
            "&c&l🔥 Sách Cầu Lửa Parabol",
            "&c&l🔥 Curved Fireball Spellbook",
            20.0,
            5.0,
            16.0,
            Color.fromRGB(255, 90, 20),
            Particle.FLAME,
            "Bắn cầu lửa bay đường cong parabol nổ hạt lớn gây sát thương lửa diện rộng.",
            "Launches a parabolic flame orb that explodes on impact for AoE fire damage."
    ),
    METEOR(
            "spell_meteor",
            "&6&l☄ Sách Mưa Thiên Thạch",
            "&6&l☄ Meteor Shower Spellbook",
            32.0,
            10.0,
            20.0,
            Color.fromRGB(255, 110, 25),
            Particle.LAVA,
            "Vẽ vòng cảnh báo đỏ 1.5s rồi triệu hồi 5-7 thiên thạch lao chéo nổ liên hoàn.",
            "Marks a red warning circle for 1.5s, then rains 5-7 fiery meteors from the sky."
    ),
    CHAIN_LIGHTNING(
            "spell_chain_lightning",
            "&e&l⚡ Sách Sét Giật Chuỗi",
            "&e&l⚡ Chain Lightning Spellbook",
            24.0,
            6.5,
            15.0,
            Color.fromRGB(255, 235, 90),
            Particle.ELECTRIC_SPARK,
            "Phóng tia sét trúng mục tiêu đầu rồi tự nhảy sang tối đa 3 quái gần đó (6 block).",
            "Strikes the first target and chains lightning to up to 3 nearby enemies within 6 blocks."
    ),
    TORNADO(
            "spell_tornado",
            "&f&l🌪 Sách Cơn Lốc Xoáy",
            "&f&l🌪 Tornado Vortex Spellbook",
            28.0,
            9.0,
            7.0,
            Color.fromRGB(220, 240, 255),
            Particle.CLOUD,
            "Tạo lốc xoáy hình nón cao 6 block di chuyển 4s, hút và hất tung quái lên trời.",
            "Summons a 6-block tall vortex moving for 4s, pulling and launching enemies upward."
    ),
    FREEZE(
            "spell_freeze",
            "&b&l❄ Sách Băng Phong",
            "&b&l❄ Frost Nova Spellbook",
            22.0,
            6.0,
            12.0,
            Color.fromRGB(120, 225, 255),
            Particle.SNOWFLAKE,
            "Đóng băng toàn bộ quái trong bán kính 6 block (Slowness V + tuyết).",
            "Freezes all enemies within 6 blocks (Slowness V + snow burst)."
    ),
    HEALING(
            "spell_healing",
            "&a&l💚 Sách Hồi Sinh / Trị Liệu",
            "&a&l💚 Healing Aura Spellbook",
            25.0,
            7.0,
            5.0,
            Color.fromRGB(80, 235, 120),
            Particle.HEART,
            "Tạo vòng sáng dưới chân hồi máu liên tục cho bản thân & đồng đội trong 5s.",
            "Creates a healing circle restoring HP to you and nearby allies for 5s."
    );

    private final String id;
    private final String viName;
    private final String enName;
    private final double manaCost;
    private final double cooldownSeconds;
    private final double basePower;
    private final Color accentColor;
    private final Particle particle;
    private final String viDesc;
    private final String enDesc;

    SpellBookType(
            String id,
            String viName,
            String enName,
            double manaCost,
            double cooldownSeconds,
            double basePower,
            Color accentColor,
            Particle particle,
            String viDesc,
            String enDesc
    ) {
        this.id = id;
        this.viName = viName;
        this.enName = enName;
        this.manaCost = manaCost;
        this.cooldownSeconds = cooldownSeconds;
        this.basePower = basePower;
        this.accentColor = accentColor;
        this.particle = particle;
        this.viDesc = viDesc;
        this.enDesc = enDesc;
    }

    public String getId() {
        return id;
    }

    public String getName(boolean english) {
        return english ? enName : viName;
    }

    public double getManaCost() {
        return manaCost;
    }

    public double getCooldownSeconds() {
        return cooldownSeconds;
    }

    public double getBasePower() {
        return basePower;
    }

    public Color getAccentColor() {
        return accentColor;
    }

    public Particle getParticle() {
        return particle;
    }

    public String getDescription(boolean english) {
        return english ? enDesc : viDesc;
    }

    public static Optional<SpellBookType> fromId(String id) {
        if (id == null) {
            return Optional.empty();
        }
        for (SpellBookType type : values()) {
            if (type.id.equalsIgnoreCase(id) || type.name().equalsIgnoreCase(id)) {
                return Optional.of(type);
            }
        }
        if ("spell_thunder".equalsIgnoreCase(id) || "THUNDER_STRIKE".equalsIgnoreCase(id)) {
            return Optional.of(CHAIN_LIGHTNING);
        }
        return Optional.empty();
    }
}
