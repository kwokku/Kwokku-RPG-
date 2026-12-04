package com.kwokku.rpg.models;

import com.kwokku.rpg.managers.CurrencyManager;

public enum RpgRarity {
    COMMON("COMMON", "&7Thường", true, CurrencyManager.CoinType.COPPER, 2),
    UNCOMMON("UNCOMMON", "&aKhá Hiếm", true, CurrencyManager.CoinType.COPPER, 4),
    RARE("RARE", "&9Hiếm", true, CurrencyManager.CoinType.COPPER, 6),
    EPIC("EPIC", "&5Sử Thi", true, CurrencyManager.CoinType.SILVER, 3),
    LEGENDARY("LEGENDARY", "&6&lTruyền Thuyết", true, CurrencyManager.CoinType.GOLD, 1),
    MYTHIC("MYTHIC", "&4&lThần Thoại", true, CurrencyManager.CoinType.GOLD, 5);

    private final String id;
    private final String displayName;
    private final boolean sellable;
    private final CurrencyManager.CoinType sellCoinType;
    private final int sellPrice;

    RpgRarity(
            String id,
            String displayName,
            boolean sellable,
            CurrencyManager.CoinType sellCoinType,
            int sellPrice
    ) {
        this.id = id;
        this.displayName = displayName;
        this.sellable = sellable;
        this.sellCoinType = sellCoinType;
        this.sellPrice = sellPrice;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isSellable() {
        return sellable;
    }

    public CurrencyManager.CoinType getSellCoinType() {
        return sellCoinType;
    }

    public int getSellPrice() {
        return sellPrice;
    }

    /**
     * Cuong hoa thang bac toi da toi LEGENDARY; bac MYTHIC (&4&lThan Thoai) danh rieng cho Boss Endgame Lv 81-100.
     */
    public RpgRarity nextTier() {
        return switch (this) {
            case COMMON -> UNCOMMON;
            case UNCOMMON -> RARE;
            case RARE -> EPIC;
            case EPIC, LEGENDARY -> LEGENDARY;
            case MYTHIC -> MYTHIC;
        };
    }

    public String getFormattedSellPrice() {
        if (!sellable || sellPrice <= 0) {
            return "&7Không thể bán";
        }
        return sellPrice + " " + sellCoinType.getDisplayName();
    }

    public static RpgRarity fromId(String id) {
        if (id == null) {
            return COMMON;
        }
        for (RpgRarity rarity : values()) {
            if (rarity.id.equalsIgnoreCase(id)) {
                return rarity;
            }
        }
        return COMMON;
    }
}
