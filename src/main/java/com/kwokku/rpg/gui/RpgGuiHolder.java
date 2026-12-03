package com.kwokku.rpg.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public final class RpgGuiHolder implements InventoryHolder {

    public enum GuiType {
        SKILL,
        UPGRADE,
        SHOP_MAIN,
        SHOP_SELL,
        SHOP_GEAR,
        QUEST
    }

    private final GuiType guiType;
    private Inventory inventory;

    public RpgGuiHolder(GuiType guiType) {
        this.guiType = guiType;
    }

    public GuiType getGuiType() {
        return guiType;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }
}
