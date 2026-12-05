package com.kwokku.rpg.models;

public enum ItemRarity {
    COMMON("Thường", "Common", "&f", 1.0, 1),
    UNCOMMON("Khá Hiếm", "Uncommon", "&a", 1.15, 2),
    RARE("Hiếm", "Rare", "&9", 1.35, 3),
    EPIC("Sử Thi", "Epic", "&5", 1.60, 4),
    LEGENDARY("Truyền Thuyết", "Legendary", "&6", 1.95, 5),
    ANCIENT("Cổ Đại", "Ancient", "&c", 2.35, 6),
    MYTHIC("Thần Thoại", "Mythic", "&d&l", 2.85, 7);

    private final String viName;
    private final String enName;
    private final String color;
    private final double statMultiplier;
    private final int rank;

    ItemRarity(String viName, String enName, String color, double statMultiplier, int rank) {
        this.viName = viName;
        this.enName = enName;
        this.color = color;
        this.statMultiplier = statMultiplier;
        this.rank = rank;
    }

    public String getDisplayName(boolean english) {
        return color + (english ? enName : viName);
    }

    public String getColor() {
        return color;
    }

    public double getStatMultiplier() {
        return statMultiplier;
    }

    public int getRank() {
        return rank;
    }

    public ItemRarity next() {
        ItemRarity[] vals = values();
        return ordinal() + 1 < vals.length ? vals[ordinal() + 1] : this;
    }

    public static ItemRarity fromName(String name) {
        if (name == null) {
            return COMMON;
        }
        try {
            return valueOf(name.toUpperCase());
        } catch (IllegalArgumentException ignored) {
            return COMMON;
        }
    }
}
