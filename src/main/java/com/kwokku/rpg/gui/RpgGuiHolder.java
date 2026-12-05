package com.kwokku.rpg.gui;

import com.kwokku.rpg.models.ShopCategory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public final class RpgGuiHolder implements InventoryHolder {

    public enum GuiType {
        SKILL,
        ENHANCE,
        SHOP_MAIN,
        SHOP_CATEGORY,
        SHOP_EXCHANGE,
        SELL,
        QUEST,
        RINGS,
        GUILD_RECEPTION,
        GUILD_BOARD,
        GUILD_ACTIVE
    }

    private final GuiType guiType;
    private final ShopCategory shopCategory;
    private final int page;
    private Inventory inventory;

    public RpgGuiHolder(GuiType guiType) {
        this(guiType, null, 1);
    }

    public RpgGuiHolder(GuiType guiType, ShopCategory shopCategory, int page) {
        this.guiType = guiType;
        this.shopCategory = shopCategory;
        this.page = Math.max(1, page);
    }

    public GuiType getGuiType() { return guiType; }
    public ShopCategory getShopCategory() { return shopCategory; }
    public int getPage() { return page; }
    public void setInventory(Inventory inventory) { this.inventory = inventory; }

    @Override
    public @NotNull Inventory getInventory() { return inventory; }
}
