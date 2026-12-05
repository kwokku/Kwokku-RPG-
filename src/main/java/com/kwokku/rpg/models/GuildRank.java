package com.kwokku.rpg.models;

import org.bukkit.Material;

public enum GuildRank {
    F(0, "F", "&7", "Tân Binh", "Novice", 0, 100, 2, 0, Material.PAPER, "promo_f_to_e"),
    E(1, "E", "&f", "Mạo Hiểm Giả Tập Sự", "Apprentice", 100, 260, 2, 3, Material.IRON_INGOT, "promo_e_to_d"),
    D(2, "D", "&a", "Mạo Hiểm Giả Chính Thức", "Official", 260, 520, 3, 5, Material.COPPER_INGOT, "promo_d_to_c"),
    C(3, "C", "&b", "Mạo Hiểm Giả Kỳ Cựu", "Veteran", 520, 950, 3, 6, Material.LAPIS_LAZULI, "promo_c_to_b"),
    B(4, "B", "&5", "Mạo Hiểm Giả Tinh Anh", "Elite", 950, 1600, 4, 8, Material.AMETHYST_SHARD, "promo_b_to_a"),
    A(5, "A", "&6", "Bậc Thầy Mạo Hiểm", "Master", 1600, 2600, 4, 10, Material.GOLD_INGOT, "promo_a_to_s"),
    S(6, "S", "&4&l", "Huyền Thoại Hội", "Guild Legend", 2600, Integer.MAX_VALUE, 5, 15, Material.NETHER_STAR, null);

    private final int tier;
    private final String code;
    private final String color;
    private final String viTitle;
    private final String enTitle;
    private final int minFame;
    private final int nextRankFame;
    private final int maxActiveQuests;
    private final int shopDiscountPercent;
    private final Material cardMaterial;
    private final String promotionQuestId;

    GuildRank(int tier, String code, String color, String viTitle, String enTitle,
              int minFame, int nextRankFame, int maxActiveQuests, int shopDiscountPercent,
              Material cardMaterial, String promotionQuestId) {
        this.tier = tier;
        this.code = code;
        this.color = color;
        this.viTitle = viTitle;
        this.enTitle = enTitle;
        this.minFame = minFame;
        this.nextRankFame = nextRankFame;
        this.maxActiveQuests = maxActiveQuests;
        this.shopDiscountPercent = shopDiscountPercent;
        this.cardMaterial = cardMaterial;
        this.promotionQuestId = promotionQuestId;
    }

    public int getTier() { return tier; }
    public String getCode() { return code; }
    public String getColor() { return color; }
    public String getBadge() { return color + "[" + code + "]"; }
    public String getTitle(boolean english) { return english ? enTitle : viTitle; }
    public String getFullDisplay(boolean english) { return color + "[" + code + "] " + getTitle(english); }
    public int getMinFame() { return minFame; }
    public int getNextRankFame() { return nextRankFame; }
    public int getMaxActiveQuests() { return maxActiveQuests; }
    public int getShopDiscountPercent() { return shopDiscountPercent; }
    public Material getCardMaterial() { return cardMaterial; }
    public String getPromotionQuestId() { return promotionQuestId; }
    public boolean hasFreeDailyReroll() { return tier >= A.tier; }
    public GuildRank next() {
        GuildRank[] all = values();
        return ordinal() + 1 < all.length ? all[ordinal() + 1] : null;
    }
    public static GuildRank fromCode(String code) {
        if (code == null) return F;
        for (GuildRank r : values()) {
            if (r.code.equalsIgnoreCase(code) || r.name().equalsIgnoreCase(code)) return r;
        }
        return F;
    }
}
