package com.kwokku.rpg.models;

import org.bukkit.Material;

import java.util.List;
import java.util.Optional;

public enum RingRelicType {
    GUARDIAN_PENDANT(
            "guardian_pendant",
            Material.HEART_OF_THE_SEA,
            "&b&l🛡 Ngọc Bội Hộ Thân",
            "&b&l🛡 Guardian Pendant",
            ItemRarity.EPIC,
            10,
            List.of(
                    "&7• &fNội tại: &bKhiên Hộ Mệnh Khẩn Cấp",
                    "&7• &fMáu dưới &c30% &ftự tạo &bAbsorption II &f(10s)",
                    "&7• &fHồi chiêu nội tại: &e45 giây"
            ),
            List.of(
                    "&7• &fPassive: &bEmergency Aegis",
                    "&7• &fBelow &c30% HP&f, grants &bAbsorption II &f(10s)",
                    "&7• &fInternal cooldown: &e45s"
            )
    ),
    SWIFT_FEATHER(
            "swift_feather",
            Material.FEATHER,
            "&a&l🪶 Lông Vũ Thần Tốc",
            "&a&l🪶 Swift Gale Feather",
            ItemRarity.RARE,
            8,
            List.of(
                    "&7• &fNội tại: &aThần Hành Ngự Phong",
                    "&7• &fTăng &a+15% tốc độ chạy",
                    "&7• &fGiảm &b50% Mana &ftiêu hao khi &bLướt (Nhảy 2 lần)"
            ),
            List.of(
                    "&7• &fPassive: &aGale Stride",
                    "&7• &fGrants &a+15% movement speed",
                    "&7• &fReduces &bDash Mana cost &fby &b50%"
            )
    ),
    SOUL_RING(
            "soul_ring",
            Material.ECHO_SHARD,
            "&5&l💍 Nhẫn Hút Linh Hồn",
            "&5&l💍 Soul Leech Ring",
            ItemRarity.EPIC,
            10,
            List.of(
                    "&7• &fNội tại: &dThôn Phệ Linh Hồn",
                    "&7• &fHạ gục quái hồi ngay &b+15 Mana &fvà &c+2 HP"
            ),
            List.of(
                    "&7• &fPassive: &dSoul Devour",
                    "&7• &fSlaying a mob restores &b+15 Mana &fand &c+2 HP"
            )
    ),
    ELEMENTAL_RING(
            "elemental_ring",
            Material.NETHER_STAR,
            "&6&l💍 Nhẫn Nguyên Tố",
            "&6&l💍 Elemental Resonance Ring",
            ItemRarity.LEGENDARY,
            14,
            List.of(
                    "&7• &fNội tại: &6Cộng Hưởng Nguyên Tố",
                    "&7• &fTăng &6+15% sát thương &fkỹ năng phép thuật & kiếm khí"
            ),
            List.of(
                    "&7• &fPassive: &6Elemental Resonance",
                    "&7• &fIncreases &6spell & sword skill damage &fby &6+15%"
            )
    );

    private final String id;
    private final Material material;
    private final String viName;
    private final String enName;
    private final ItemRarity rarity;
    private final int goldPrice;
    private final List<String> viLore;
    private final List<String> enLore;

    RingRelicType(
            String id,
            Material material,
            String viName,
            String enName,
            ItemRarity rarity,
            int goldPrice,
            List<String> viLore,
            List<String> enLore
    ) {
        this.id = id;
        this.material = material;
        this.viName = viName;
        this.enName = enName;
        this.rarity = rarity;
        this.goldPrice = goldPrice;
        this.viLore = viLore;
        this.enLore = enLore;
    }

    public String getId() {
        return id;
    }

    public Material getMaterial() {
        return material;
    }

    public String getDisplayName(boolean english) {
        return english ? enName : viName;
    }

    public ItemRarity getRarity() {
        return rarity;
    }

    public int getGoldPrice() {
        return goldPrice;
    }

    public List<String> getPassiveLore(boolean english) {
        return english ? enLore : viLore;
    }

    public static Optional<RingRelicType> fromId(String id) {
        if (id == null) {
            return Optional.empty();
        }
        for (RingRelicType type : values()) {
            if (type.id.equalsIgnoreCase(id) || type.name().equalsIgnoreCase(id)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
