package com.kwokku.rpg.models;

import com.kwokku.rpg.managers.CurrencyManager;

public enum RpgRarity {
    COMMON("COMMON", "&7Thường", true, CurrencyManager.CoinType.COPPER, 2),
    RARE("RARE", "&9Hiếm", true, CurrencyManager.CoinType.COPPER, 5),
    EPIC("EPIC", "&5Sử Thi", true, CurrencyManager.CoinType.SILVER, 3),
    LEGENDARY("LEGENDARY", "&6&lTruyền Thuyết", true, CurrencyManager.CoinType.GOLD, 1);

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

    public RpgRarity nextTier() {
        return switch (this) {
            case COMMON -> RARE;
            case RARE -> EPIC;
            case EPIC, LEGENDARY -> LEGENDARY;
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
