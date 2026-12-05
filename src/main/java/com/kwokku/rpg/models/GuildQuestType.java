package com.kwokku.rpg.models;

public enum GuildQuestType {
    KILL_MOB("Thảo Phạt Dã Ngoại", "Wild Hunting"),
    DELIVER_ITEM("Thu Thập & Giao Nộp", "Gathering & Delivery"),
    MINE_BLOCK("Khai Thác Khoáng Sản", "Mining & Quarrying"),
    EXPLORE_DISTANCE("Hành Trình Thám Hiểm", "World Exploration"),
    VISIT_BIOME("Khám Phá Vùng Đất", "Biome Discovery"),
    HARVEST_CROP("Nông Nghiệp & Thu Hoạch", "Farming & Harvest"),
    CHOP_WOOD("Khai Thác Lâm Sản", "Lumberjacking"),
    FISH_CATCH("Câu Cá Mạo Hiểm", "Fishing"),
    SHEAR_OR_BREED("Chăn Nuôi & Thảo Nguyên", "Ranching"),
    SMELT_OR_CRAFT("Chế Tác & Nung Luyện", "Crafting & Smelting"),
    FORGE_ACTION("Lò Rèn & Giao Thương", "RPG Forge & Trade"),
    SKILL_COMBAT("Thực Chiến Kỹ Năng", "RPG Skill Mastery"),
    GATE_COMBAT("Ủy Thác Cánh Cổng", "Gate Commission"),
    EMERGENCY_BOUNTY("Ủy Thác Khẩn Cấp", "Emergency Bounty");

    private final String viLabel;
    private final String enLabel;

    GuildQuestType(String viLabel, String enLabel) {
        this.viLabel = viLabel;
        this.enLabel = enLabel;
    }

    public String getLabel(boolean english) { return english ? enLabel : viLabel; }
}
