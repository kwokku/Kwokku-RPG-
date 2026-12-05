package com.kwokku.rpg.models;

import org.bukkit.Material;

public final class GuildQuest {

    private final String id;
    private final GuildRank minRank;
    private final GuildQuestType type;
    private final String targetKey;
    private final int requiredAmount;
    private final String viName;
    private final String enName;
    private final String viDesc;
    private final String enDesc;
    private final int fameReward;
    private final double expReward;
    private final String rewardId;
    private final Material icon;
    private final boolean promotionExam;

    public GuildQuest(String id, GuildRank minRank, GuildQuestType type, String targetKey, int requiredAmount,
                      String viName, String enName, String viDesc, String enDesc,
                      int fameReward, double expReward, String rewardId, Material icon, boolean promotionExam) {
        this.id = id;
        this.minRank = minRank;
        this.type = type;
        this.targetKey = targetKey;
        this.requiredAmount = Math.max(1, requiredAmount);
        this.viName = viName;
        this.enName = enName;
        this.viDesc = viDesc;
        this.enDesc = enDesc;
        this.fameReward = Math.max(0, fameReward);
        this.expReward = Math.max(0.0, expReward);
        this.rewardId = rewardId;
        this.icon = icon == null ? Material.PAPER : icon;
        this.promotionExam = promotionExam;
    }

    public String getId() { return id; }
    public GuildRank getMinRank() { return minRank; }
    public GuildQuestType getType() { return type; }
    public String getTargetKey() { return targetKey; }
    public int getRequiredAmount() { return requiredAmount; }
    public String getName(boolean english) { return english ? enName : viName; }
    public String getDescription(boolean english) { return english ? enDesc : viDesc; }
    public int getFameReward() { return fameReward; }
    public double getExpReward() { return expReward; }
    public String getRewardId() { return rewardId; }
    public Material getIcon() { return icon; }
    public boolean isPromotionExam() { return promotionExam; }
}
