package com.kwokku.rpg.models;

import org.bukkit.inventory.ItemStack;

import java.util.function.Function;

public final class ShopOffer {

    private final String offerId;
    private final String currencyType;
    private final int price;
    private final Function<Boolean, ItemStack> itemFactory;

    public ShopOffer(String offerId, String currencyType, int price, Function<Boolean, ItemStack> itemFactory) {
        this.offerId = offerId;
        this.currencyType = currencyType;
        this.price = Math.max(1, price);
        this.itemFactory = itemFactory;
    }

    public String getOfferId() {
        return offerId;
    }

    public String getCurrencyType() {
        return currencyType;
    }

    public int getPrice() {
        return price;
    }

    public ItemStack createRewardItem(boolean english) {
        return itemFactory.apply(english);
    }
}
