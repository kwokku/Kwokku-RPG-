package com.kwokku.rpg.models;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;

public enum PortalTier {
    TIER_1(
            1,
            "Rừng Rậm",
            "Dark Forest",
            "Goblin Chieftain",
            "&a&lTộc Trưởng Yêu Tinh (Goblin Chieftain)",
            "&a&lGoblin Chieftain",
            10,
            1.50,
            260.0,
            9.0,
            EntityType.ZOMBIE,
            Material.MOSSY_STONE_BRICKS,
            "Common - Uncommon",
            ItemRarity.COMMON,
            ItemRarity.UNCOMMON
    ),
    TIER_2(
            2,
            "Hầm Mộ Tử Linh",
            "Necromancer Crypt",
            "Necromancer Lord",
            "&5&lChúa Tể Tử Linh (Necromancer Lord)",
            "&5&lNecromancer Lord",
            25,
            1.55,
            460.0,
            13.0,
            EntityType.WITHER_SKELETON,
            Material.DEEPSLATE_BRICKS,
            "Uncommon - Rare",
            ItemRarity.UNCOMMON,
            ItemRarity.RARE
    ),
    TIER_3(
            3,
            "Núi Lửa Hắc Diện Thạch",
            "Obsidian Volcano",
            "Obsidian Titan",
            "&6&lKhổng Lồ Hắc Diện Thạch (Obsidian Titan)",
            "&6&lObsidian Titan",
            45,
            1.65,
            780.0,
            18.0,
            EntityType.ZOMBIE,
            Material.OBSIDIAN,
            "Rare - Epic",
            ItemRarity.RARE,
            ItemRarity.EPIC
    ),
    TIER_4(
            4,
            "Vực Băng Vĩnh Cửu",
            "Frozen Abyss",
            "Frost Wyrm",
            "&b&lBăng Long Cổ Đại (Frost Wyrm)",
            "&b&lFrost Wyrm",
            70,
            1.70,
            1150.0,
            24.0,
            EntityType.STRAY,
            Material.PACKED_ICE,
            "Epic - Legendary",
            ItemRarity.EPIC,
            ItemRarity.LEGENDARY
    ),
    TIER_5(
            5,
            "Ngai Vàng Vực Thẳm",
            "Abyssal Throne",
            "Abyssal Sovereign",
            "&4&lChúa Tể Vực Thẳm (Abyssal Sovereign)",
            "&4&lAbyssal Sovereign",
            100,
            1.80,
            1800.0,
            32.0,
            EntityType.WITHER_SKELETON,
            Material.BLACKSTONE,
            "Legendary - Mythic",
            ItemRarity.LEGENDARY,
            ItemRarity.MYTHIC
    );

    private final int tierNumber;
    private final String biomeVi;
    private final String biomeEn;
    private final String bossCodeName;
    private final String bossDisplayVi;
    private final String bossDisplayEn;
    private final int difficultyLevel;
    private final double bossScale;
    private final double bossMaxHealth;
    private final double bossDamage;
    private final EntityType bossEntityType;
    private final Material arenaFloorMaterial;
    private final String dropLabel;
    private final ItemRarity minRarity;
    private final ItemRarity maxRarity;

    PortalTier(
            int tierNumber,
            String biomeVi,
            String biomeEn,
            String bossCodeName,
            String bossDisplayVi,
            String bossDisplayEn,
            int difficultyLevel,
            double bossScale,
            double bossMaxHealth,
            double bossDamage,
            EntityType bossEntityType,
            Material arenaFloorMaterial,
            String dropLabel,
            ItemRarity minRarity,
            ItemRarity maxRarity
    ) {
        this.tierNumber = tierNumber;
        this.biomeVi = biomeVi;
        this.biomeEn = biomeEn;
        this.bossCodeName = bossCodeName;
        this.bossDisplayVi = bossDisplayVi;
        this.bossDisplayEn = bossDisplayEn;
        this.difficultyLevel = difficultyLevel;
        this.bossScale = bossScale;
        this.bossMaxHealth = bossMaxHealth;
        this.bossDamage = bossDamage;
        this.bossEntityType = bossEntityType;
        this.arenaFloorMaterial = arenaFloorMaterial;
        this.dropLabel = dropLabel;
        this.minRarity = minRarity;
        this.maxRarity = maxRarity;
    }

    public int getTierNumber() {
        return tierNumber;
    }

    public String getBiomeName(boolean english) {
        return english ? biomeEn : biomeVi;
    }

    public String getBossCodeName() {
        return bossCodeName;
    }

    public String getBossDisplayName(boolean english) {
        return english ? bossDisplayEn : bossDisplayVi;
    }

    public int getDifficultyLevel() {
        return difficultyLevel;
    }

    public double getBossScale() {
        return bossScale;
    }

    public double getBossMaxHealth() {
        return bossMaxHealth;
    }

    public double getBossDamage() {
        return bossDamage;
    }

    public EntityType getBossEntityType() {
        return bossEntityType;
    }

    public Material getArenaFloorMaterial() {
        return arenaFloorMaterial;
    }

    public String getDropLabel() {
        return dropLabel;
    }

    public ItemRarity getMinRarity() {
        return minRarity;
    }

    public ItemRarity getMaxRarity() {
        return maxRarity;
    }

    public PortalTier next() {
        PortalTier[] all = values();
        return ordinal() + 1 < all.length ? all[ordinal() + 1] : null;
    }

    public static PortalTier fromNumber(int num) {
        for (PortalTier t : values()) {
            if (t.tierNumber == num) {
                return t;
            }
        }
        return TIER_1;
    }
}
