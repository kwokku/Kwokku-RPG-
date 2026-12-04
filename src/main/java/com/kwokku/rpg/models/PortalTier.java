package com.kwokku.rpg.models;

import java.util.concurrent.ThreadLocalRandom;

public enum PortalTier {
    TIER_1(
            1, 1, 20,
            "Rừng Rậm",
            "&a",
            "&2&l☠ GOBLIN CHIEFTAIN ☠",
            160.0, 7.0,
            30.0, 4.5,
            "Common – Uncommon"
    ),
    TIER_2(
            2, 21, 40,
            "Hầm Mộ",
            "&5",
            "&5&l☠ NECROMANCER LORD ☠",
            320.0, 10.5,
            55.0, 6.5,
            "Uncommon – Rare"
    ),
    TIER_3(
            3, 41, 60,
            "Núi Lửa",
            "&6",
            "&4&l☠ OBSIDIAN TITAN ☠",
            520.0, 14.0,
            85.0, 9.0,
            "Rare – Epic"
    ),
    TIER_4(
            4, 61, 80,
            "Đỉnh Tuyết",
            "&b",
            "&b&l☠ FROST WYRM ☠",
            720.0, 17.5,
            115.0, 11.5,
            "Epic – Legendary"
    ),
    TIER_5(
            5, 81, 100,
            "Vực Thẳm Endgame",
            "&4",
            "&4&l☠ ABYSSAL SOVEREIGN ☠",
            1050.0, 22.0,
            160.0, 14.5,
            "Legendary – Mythic"
    );

    private final int tierNumber;
    private final int minLevel;
    private final int maxLevel;
    private final String zoneName;
    private final String colorCode;
    private final String bossDisplayName;
    private final double baseBossHealth;
    private final double baseBossDamage;
    private final double baseEliteHealth;
    private final double baseEliteDamage;
    private final String dropRangeLabel;

    PortalTier(
            int tierNumber,
            int minLevel,
            int maxLevel,
            String zoneName,
            String colorCode,
            String bossDisplayName,
            double baseBossHealth,
            double baseBossDamage,
            double baseEliteHealth,
            double baseEliteDamage,
            String dropRangeLabel
    ) {
        this.tierNumber = tierNumber;
        this.minLevel = minLevel;
        this.maxLevel = maxLevel;
        this.zoneName = zoneName;
        this.colorCode = colorCode;
        this.bossDisplayName = bossDisplayName;
        this.baseBossHealth = baseBossHealth;
        this.baseBossDamage = baseBossDamage;
        this.baseEliteHealth = baseEliteHealth;
        this.baseEliteDamage = baseEliteDamage;
        this.dropRangeLabel = dropRangeLabel;
    }

    public int getTierNumber() {
        return tierNumber;
    }

    public int getMinLevel() {
        return minLevel;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public String getZoneName() {
        return zoneName;
    }

    public String getColorCode() {
        return colorCode;
    }

    public String getBossDisplayName() {
        return bossDisplayName;
    }

    public double getBaseBossHealth() {
        return baseBossHealth;
    }

    public double getBaseBossDamage() {
        return baseBossDamage;
    }

    public double getBaseEliteHealth() {
        return baseEliteHealth;
    }

    public double getBaseEliteDamage() {
        return baseEliteDamage;
    }

    public String getDropRangeLabel() {
        return dropRangeLabel;
    }

    public int rollLevelInRange() {
        return ThreadLocalRandom.current().nextInt(minLevel, maxLevel + 1);
    }

    public static PortalTier fromNumber(int number) {
        for (PortalTier tier : values()) {
            if (tier.tierNumber == number) {
                return tier;
            }
        }
        return null;
    }

    public static PortalTier fromLevel(int level) {
        if (level <= 20) {
            return TIER_1;
        }
        if (level <= 40) {
            return TIER_2;
        }
        if (level <= 60) {
            return TIER_3;
        }
        if (level <= 80) {
            return TIER_4;
        }
        return TIER_5;
    }
}
