package com.kwokku.rpg.models;

import com.kwokku.rpg.managers.CurrencyManager;
import org.bukkit.Color;
import org.bukkit.Particle;

import java.util.List;
import java.util.Optional;

public enum ElementalBowType {
    SPORE(
            "bow_spore",
            "&2&l🏹 Cung Bào Tử",
            "&2Độc (Bào Tử)",
            "&a",
            Color.fromRGB(60, 195, 75),
            Particle.SPORE_BLOSSOM_AIR,
            25.0,
            6.0,
            7.5,
            10.0,
            RpgRarity.EPIC,
            CurrencyManager.CoinType.GOLD,
            4,
            List.of(
                    "&7• &fChiêu thức: &aĐám Mây Bào Tử Độc",
                    "&7• &fTạo vùng bào tử xanh gây &2Poison II",
                    "&7  &fvà &8Weakness &fdiện rộng trong 5 giây."
            )
    ),
    FIRE(
            "bow_fire",
            "&c&l🏹 Cung Lửa",
            "&cHỏa (Lửa)",
            "&c",
            Color.fromRGB(255, 95, 25),
            Particle.FLAME,
            25.0,
            6.0,
            8.5,
            11.0,
            RpgRarity.EPIC,
            CurrencyManager.CoinType.GOLD,
            4,
            List.of(
                    "&7• &fChiêu thức: &6Vòng Lửa Thiêu Đốt",
                    "&7• &fTạo vòng lửa rực cháy thiêu đốt mục tiêu",
                    "&7  &fvà quái xung quanh trong &64 giây&f."
            )
    ),
    ICE(
            "bow_ice",
            "&b&l🏹 Cung Băng",
            "&bBăng Giá",
            "&b",
            Color.fromRGB(115, 225, 255),
            Particle.SNOWFLAKE,
            28.0,
            7.0,
            9.0,
            13.0,
            RpgRarity.EPIC,
            CurrencyManager.CoinType.GOLD,
            5,
            List.of(
                    "&7• &fChiêu thức: &bVỡ Băng Hàn Khí",
                    "&7• &fHiệu ứng tuyết/vỡ băng, làm chậm &bSlowness IV",
                    "&7  &ftrong &b3 giây &fvà gây thêm sát thương phép."
            )
    ),
    NATURE(
            "bow_nature",
            "&a&l🏹 Cung Mộc Linh",
            "&aMộc (Lá)",
            "&2",
            Color.fromRGB(70, 165, 55),
            Particle.HAPPY_VILLAGER,
            26.0,
            6.5,
            8.0,
            11.5,
            RpgRarity.EPIC,
            CurrencyManager.CoinType.GOLD,
            4,
            List.of(
                    "&7• &fChiêu thức: &aBão Lá Sồi Công Phá",
                    "&7• &fPhóng các khối lá bay xung quanh điểm rơi,",
                    "&7  &fgây sát thương phép và làm chậm nhẹ kẻ địch."
            )
    ),
    EARTH(
            "bow_earth",
            "&6&l🏹 Cung Thổ Địa",
            "&6Thổ (Đất)",
            "&6",
            Color.fromRGB(145, 95, 45),
            Particle.CRIT,
            32.0,
            8.0,
            10.5,
            16.5,
            RpgRarity.LEGENDARY,
            CurrencyManager.CoinType.GOLD,
            6,
            List.of(
                    "&7• &fChiêu thức: &6Địa Chấn Hất Tung",
                    "&7• &fHất tung đất đá diện rộng, gây &6Slowness&f,",
                    "&7  &5Nausea &fvà sát thương phép cực lớn."
            )
    ),
    WIND(
            "bow_wind",
            "&f&l🏹 Cung Cuồng Phong",
            "&fPhong (Gió)",
            "&f",
            Color.fromRGB(220, 245, 255),
            Particle.CLOUD,
            28.0,
            7.0,
            8.5,
            11.0,
            RpgRarity.LEGENDARY,
            CurrencyManager.CoinType.GOLD,
            6,
            List.of(
                    "&7• &fChiêu thức: &fLốc Xoáy Wind Charge",
                    "&7• &fBắn kèm cầu gió &fWind Charge &fvà tạo luồng",
                    "&7  &fgió đẩy lùi cực mạnh toàn bộ quái xung quanh."
            )
    );

    private final String id;
    private final String displayName;
    private final String elementLabel;
    private final String colorCode;
    private final Color dustColor;
    private final Particle primaryParticle;
    private final double manaCost;
    private final double cooldownSeconds;
    private final double baseDamage;
    private final double bonusMagicDamage;
    private final RpgRarity rarity;
    private final CurrencyManager.CoinType shopCoinType;
    private final int shopPrice;
    private final List<String> skillLoreLines;

    ElementalBowType(
            String id,
            String displayName,
            String elementLabel,
            String colorCode,
            Color dustColor,
            Particle primaryParticle,
            double manaCost,
            double cooldownSeconds,
            double baseDamage,
            double bonusMagicDamage,
            RpgRarity rarity,
            CurrencyManager.CoinType shopCoinType,
            int shopPrice,
            List<String> skillLoreLines
    ) {
        this.id = id;
        this.displayName = displayName;
        this.elementLabel = elementLabel;
        this.colorCode = colorCode;
        this.dustColor = dustColor;
        this.primaryParticle = primaryParticle;
        this.manaCost = manaCost;
        this.cooldownSeconds = cooldownSeconds;
        this.baseDamage = baseDamage;
        this.bonusMagicDamage = bonusMagicDamage;
        this.rarity = rarity;
        this.shopCoinType = shopCoinType;
        this.shopPrice = shopPrice;
        this.skillLoreLines = skillLoreLines;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getElementLabel() {
        return elementLabel;
    }

    public String getColorCode() {
        return colorCode;
    }

    public Color getDustColor() {
        return dustColor;
    }

    public Particle getPrimaryParticle() {
        return primaryParticle;
    }

    public double getManaCost() {
        return manaCost;
    }

    public double getCooldownSeconds() {
        return cooldownSeconds;
    }

    public double getBaseDamage() {
        return baseDamage;
    }

    public double getBonusMagicDamage() {
        return bonusMagicDamage;
    }

    public RpgRarity getRarity() {
        return rarity;
    }

    public CurrencyManager.CoinType getShopCoinType() {
        return shopCoinType;
    }

    public int getShopPrice() {
        return shopPrice;
    }

    public String getFormattedShopPrice() {
        String prefix = shopCoinType == CurrencyManager.CoinType.GOLD ? "&e&l" : "&f";
        return prefix + shopPrice + " " + shopCoinType.getDisplayName();
    }

    public List<String> getSkillLoreLines() {
        return skillLoreLines;
    }

    public static Optional<ElementalBowType> fromId(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }
        for (ElementalBowType type : values()) {
            if (type.id.equalsIgnoreCase(id)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
