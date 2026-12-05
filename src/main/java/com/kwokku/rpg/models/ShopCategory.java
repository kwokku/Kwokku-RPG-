package com.kwokku.rpg.models;

import org.bukkit.Material;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public enum ShopCategory {
    FOOD(
            "doan",
            "food",
            List.of("doan", "food"),
            Material.GOLDEN_APPLE,
            "&6&l🍎 ĐỒ ĂN & LƯƠNG THỰC",
            "&6&l🍎 FOOD & RATIONS",
            "&6&l🍎 SHOP ĐỒ ĂN",
            "&6&l🍎 FOOD SHOP",
            "Thức ăn sinh tồn, Táo Vàng & Khẩu Phần Hầm Ngục.",
            "Survival food, Golden Apples & Dungeon Rations."
    ),
    WEAPON(
            "vukhi",
            "weapon",
            List.of("vukhi", "weapon", "weapons", "gear"),
            Material.DIAMOND_SWORD,
            "&c&l⚔ VŨ KHÍ & GIÁP",
            "&c&l⚔ WEAPONS & ARMOR",
            "&c&l⚔ SHOP VŨ KHÍ & GIÁP",
            "&c&l⚔ WEAPONS & ARMOR SHOP",
            "Kiếm RPG, Bộ Giáp, 6 Cung Nguyên Tố & Pháp Trượng.",
            "RPG Swords, Armor Sets, 6 Elemental Bows & Staffs."
    ),
    RING(
            "nhan",
            "ring",
            List.of("nhan", "ring", "rings", "relic", "relics"),
            Material.EMERALD,
            "&a&l💍 NHẪN & CỔ KHÍ",
            "&a&l💍 RINGS & RELICS",
            "&a&l💍 SHOP NHẪN & CỔ KHÍ",
            "&a&l💍 RINGS & RELICS SHOP",
            "Nhẫn Cổ Khí tăng Máu, Mana, Sát Thương, Thủ & May Mắn.",
            "Ancient Rings boosting HP, Mana, Damage, Defense & Luck."
    ),
    POTION(
            "thuoc",
            "potion",
            List.of("thuoc", "potion", "potions", "material", "materials"),
            Material.POTION,
            "&b&l🧪 THUỐC & NGUYÊN LIỆU",
            "&b&l🧪 POTIONS & MATERIALS",
            "&b&l🧪 SHOP THUỐC & NGUYÊN LIỆU",
            "&b&l🧪 POTIONS & MATERIALS SHOP",
            "Bình Máu/Mana, Bùa Cuồng Nộ, Đá Cường Hóa & Bùa Bảo Hộ.",
            "HP/Mana Elixirs, Damage Charms, Enhance Stones & Charms."
    ),
    BOOK(
            "sach",
            "book",
            List.of("sach", "book", "books", "spell", "spells"),
            Material.ENCHANTED_BOOK,
            "&d&l📖 SÁCH PHÉP & KỸ NĂNG",
            "&d&l📖 SPELLBOOKS & SKILL BOOKS",
            "&d&l📖 SHOP SÁCH PHÉP & KỸ NĂNG",
            "&d&l📖 SPELL & SKILL BOOKS SHOP",
            "Đầy đủ Sách Phép & Sách Kỹ Năng Kiếm (Đồng giá 10 Bạc).",
            "All Ancient Spellbooks & Sword Skill Books (Flat 10 Silver)."
    );

    private final String viCommand;
    private final String enCommand;
    private final List<String> acceptedAliases;
    private final Material icon;
    private final String viMenuName;
    private final String enMenuName;
    private final String viGuiTitle;
    private final String enGuiTitle;
    private final String viDescription;
    private final String enDescription;

    ShopCategory(
            String viCommand,
            String enCommand,
            List<String> acceptedAliases,
            Material icon,
            String viMenuName,
            String enMenuName,
            String viGuiTitle,
            String enGuiTitle,
            String viDescription,
            String enDescription
    ) {
        this.viCommand = viCommand;
        this.enCommand = enCommand;
        this.acceptedAliases = acceptedAliases;
        this.icon = icon;
        this.viMenuName = viMenuName;
        this.enMenuName = enMenuName;
        this.viGuiTitle = viGuiTitle;
        this.enGuiTitle = enGuiTitle;
        this.viDescription = viDescription;
        this.enDescription = enDescription;
    }

    public String getCommandKey(boolean english) {
        return english ? enCommand : viCommand;
    }

    public Material getIcon() {
        return icon;
    }

    public String getMenuName(boolean english) {
        return english ? enMenuName : viMenuName;
    }

    public String getGuiTitle(boolean english) {
        return english ? enGuiTitle : viGuiTitle;
    }

    public String getDescription(boolean english) {
        return english ? enDescription : viDescription;
    }

    public static Optional<ShopCategory> fromKeyword(String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        for (ShopCategory cat : values()) {
            if (cat.acceptedAliases.contains(lower)) {
                return Optional.of(cat);
            }
        }
        return Optional.empty();
    }

    public static List<String> getTabSuggestions(boolean english) {
        return english
                ? List.of("food", "weapon", "ring", "potion", "book")
                : List.of("doan", "vukhi", "nhan", "thuoc", "sach");
    }
}
