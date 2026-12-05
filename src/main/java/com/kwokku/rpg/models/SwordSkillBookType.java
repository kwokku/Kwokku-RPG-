package com.kwokku.rpg.models;

import org.bukkit.Particle;

import java.util.Optional;

public enum SwordSkillBookType {
    CRIMSON_SLASH(
            "sword_crimson_slash",
            "&c&l⚔ Sách Trảm Huyết Kiếm",
            "&c&l⚔ Crimson Slash Skill Book",
            16.0,
            3.5,
            1.35,
            Particle.DAMAGE_INDICATOR,
            "Chém kiếm khí huyết sắc xuyên mục tiêu & hút nhẹ 2 Máu khi trúng.",
            "Unleashes a crimson slash dealing high damage and leeching 2 HP on hit."
    ),
    WHIRLWIND_CLEAVE(
            "sword_whirlwind_cleave",
            "&f&l🌀 Sách Toàn Phong Trảm",
            "&f&l🌀 Whirlwind Cleave Skill Book",
            18.0,
            4.0,
            1.25,
            Particle.SWEEP_ATTACK,
            "Xoay kiếm 360 độ chém toàn bộ quái trong bán kính 4.5 block.",
            "Spins 360 degrees cleaving all enemies within a 4.5-block radius."
    ),
    THUNDER_DASH(
            "sword_thunder_dash",
            "&e&l⚡ Sách Lôi Ảnh Đột Kích",
            "&e&l⚡ Thunder Dash Skill Book",
            20.0,
            4.5,
            1.30,
            Particle.ELECTRIC_SPARK,
            "Lao vụt tới trước kèm tia sét giật mọi kẻ địch trên đường lướt.",
            "Dashes forward in a burst of lightning, shocking all enemies along the path."
    ),
    FROST_PIERCE(
            "sword_frost_pierce",
            "&b&l❄ Sách Băng Thương Xuyên Phá",
            "&b&l❄ Frost Pierce Skill Book",
            16.0,
            3.5,
            1.20,
            Particle.SNOWFLAKE,
            "Phóng mũi kiếm băng xuyên thẳng 12 block làm chậm nặng mục tiêu.",
            "Pierces 12 blocks ahead with a lance of ice, heavily slowing targets."
    ),
    FLAME_CRESCENT(
            "sword_flame_crescent",
            "&6&l🔥 Sách Hỏa Nguyệt Kiếm Khí",
            "&6&l🔥 Flame Crescent Skill Book",
            18.0,
            3.8,
            1.30,
            Particle.FLAME,
            "Bắn sóng lưỡi liềm lửa rộng 3 tia thiêu đốt nhiều quái cùng lúc.",
            "Fires a wide triple-arc flame wave that ignites multiple enemies."
    ),
    VOID_EXECUTION(
            "sword_void_execution",
            "&5&l☠ Sách Hư Không Trảm",
            "&5&l☠ Void Execution Skill Book",
            22.0,
            5.0,
            1.45,
            Particle.WITCH,
            "Chém năng lượng hư không gây +40% sát thương lên mục tiêu dưới 50% máu.",
            "Void strike dealing +40% bonus execution damage to enemies below 50% HP."
    );

    private final String id;
    private final String viName;
    private final String enName;
    private final double manaCost;
    private final double cooldownSeconds;
    private final double damageMultiplier;
    private final Particle particle;
    private final String viDesc;
    private final String enDesc;

    SwordSkillBookType(
            String id,
            String viName,
            String enName,
            double manaCost,
            double cooldownSeconds,
            double damageMultiplier,
            Particle particle,
            String viDesc,
            String enDesc
    ) {
        this.id = id;
        this.viName = viName;
        this.enName = enName;
        this.manaCost = manaCost;
        this.cooldownSeconds = cooldownSeconds;
        this.damageMultiplier = damageMultiplier;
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

    public double getDamageMultiplier() {
        return damageMultiplier;
    }

    public Particle getParticle() {
        return particle;
    }

    public String getDescription(boolean english) {
        return english ? enDesc : viDesc;
    }

    public static Optional<SwordSkillBookType> fromId(String id) {
        if (id == null) {
            return Optional.empty();
        }
        for (SwordSkillBookType type : values()) {
            if (type.id.equalsIgnoreCase(id) || type.name().equalsIgnoreCase(id)) {
                return Optional.of(type);
            }
        }
        return switch (id.trim().toLowerCase()) {
            case "kiem_khi_chem_gio" -> Optional.of(FLAME_CRESCENT);
            case "tram_kich_loi_dinh" -> Optional.of(THUNDER_DASH);
            case "loc_xoay_hac_am" -> Optional.of(WHIRLWIND_CLEAVE);
            case "boc_phat_cuong_no" -> Optional.of(CRIMSON_SLASH);
            case "anh_sat_thuat" -> Optional.of(VOID_EXECUTION);
            case "van_kiem_quy_tong" -> Optional.of(FROST_PIERCE);
            default -> Optional.empty();
        };
    }
}
