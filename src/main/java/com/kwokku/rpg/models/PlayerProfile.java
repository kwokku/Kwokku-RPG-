package com.kwokku.rpg.models;

import java.util.UUID;

public final class PlayerProfile {

    private final UUID uuid;
    private boolean claimedTanThu;
    private int level;
    private double exp;
    private int skillPoints;

    // 4 nhanh nang cap trong /skill
    private int healthStatLevel;
    private int manaStatLevel;
    private int cdrStatLevel;
    private int damageLuckStatLevel;

    // Tien do nhiem vu Ngay (24h) & Tuan (7 ngay)
    private long dailyResetTimestamp;
    private int dailyMobKills;
    private int dailyPortalClears;
    private int dailyEnhances;
    private boolean daily1Claimed;
    private boolean daily2Claimed;
    private boolean daily3Claimed;

    private long weeklyResetTimestamp;
    private int weeklyBossKills;
    private int weeklyMobKills;
    private boolean weekly1Claimed;
    private boolean weekly2Claimed;

    public PlayerProfile(UUID uuid) {
        this.uuid = uuid;
        this.claimedTanThu = false;
        this.level = 1;
        this.exp = 0.0;
        this.skillPoints = 0;
        this.healthStatLevel = 0;
        this.manaStatLevel = 0;
        this.cdrStatLevel = 0;
        this.damageLuckStatLevel = 0;
    }

    public UUID getUuid() {
        return uuid;
    }

    public boolean hasClaimedTanThu() {
        return claimedTanThu;
    }

    public void setClaimedTanThu(boolean claimedTanThu) {
        this.claimedTanThu = claimedTanThu;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(1, Math.min(100, level));
    }

    public double getExp() {
        return exp;
    }

    public void setExp(double exp) {
        this.exp = Math.max(0.0, Math.round(exp * 100.0) / 100.0);
    }

    public int getSkillPoints() {
        return skillPoints;
    }

    public void setSkillPoints(int skillPoints) {
        this.skillPoints = Math.max(0, skillPoints);
    }

    public void addSkillPoints(int amount) {
        this.skillPoints = Math.max(0, this.skillPoints + amount);
    }

    public boolean consumeSkillPoints(int amount) {
        if (this.skillPoints < amount) {
            return false;
        }
        this.skillPoints -= amount;
        return true;
    }

    public int getHealthStatLevel() {
        return healthStatLevel;
    }

    public void setHealthStatLevel(int healthStatLevel) {
        this.healthStatLevel = Math.max(0, healthStatLevel);
    }

    public void incrementHealthStatLevel() {
        this.healthStatLevel++;
    }

    public int getManaStatLevel() {
        return manaStatLevel;
    }

    public void setManaStatLevel(int manaStatLevel) {
        this.manaStatLevel = Math.max(0, manaStatLevel);
    }

    public void incrementManaStatLevel() {
        this.manaStatLevel++;
    }

    public int getCdrStatLevel() {
        return cdrStatLevel;
    }

    public void setCdrStatLevel(int cdrStatLevel) {
        this.cdrStatLevel = Math.max(0, cdrStatLevel);
    }

    public void incrementCdrStatLevel() {
        this.cdrStatLevel++;
    }

    public int getDamageLuckStatLevel() {
        return damageLuckStatLevel;
    }

    public void setDamageLuckStatLevel(int damageLuckStatLevel) {
        this.damageLuckStatLevel = Math.max(0, damageLuckStatLevel);
    }

    public void incrementDamageLuckStatLevel() {
        this.damageLuckStatLevel++;
    }

    public long getDailyResetTimestamp() {
        return dailyResetTimestamp;
    }

    public void setDailyResetTimestamp(long dailyResetTimestamp) {
        this.dailyResetTimestamp = dailyResetTimestamp;
    }

    public int getDailyMobKills() {
        return dailyMobKills;
    }

    public void setDailyMobKills(int dailyMobKills) {
        this.dailyMobKills = Math.max(0, dailyMobKills);
    }

    public int getDailyPortalClears() {
        return dailyPortalClears;
    }

    public void setDailyPortalClears(int dailyPortalClears) {
        this.dailyPortalClears = Math.max(0, dailyPortalClears);
    }

    public int getDailyEnhances() {
        return dailyEnhances;
    }

    public void setDailyEnhances(int dailyEnhances) {
        this.dailyEnhances = Math.max(0, dailyEnhances);
    }

    public boolean isDaily1Claimed() {
        return daily1Claimed;
    }

    public void setDaily1Claimed(boolean daily1Claimed) {
        this.daily1Claimed = daily1Claimed;
    }

    public boolean isDaily2Claimed() {
        return daily2Claimed;
    }

    public void setDaily2Claimed(boolean daily2Claimed) {
        this.daily2Claimed = daily2Claimed;
    }

    public boolean isDaily3Claimed() {
        return daily3Claimed;
    }

    public void setDaily3Claimed(boolean daily3Claimed) {
        this.daily3Claimed = daily3Claimed;
    }

    public long getWeeklyResetTimestamp() {
        return weeklyResetTimestamp;
    }

    public void setWeeklyResetTimestamp(long weeklyResetTimestamp) {
        this.weeklyResetTimestamp = weeklyResetTimestamp;
    }

    public int getWeeklyBossKills() {
        return weeklyBossKills;
    }

    public void setWeeklyBossKills(int weeklyBossKills) {
        this.weeklyBossKills = Math.max(0, weeklyBossKills);
    }

    public int getWeeklyMobKills() {
        return weeklyMobKills;
    }

    public void setWeeklyMobKills(int weeklyMobKills) {
        this.weeklyMobKills = Math.max(0, weeklyMobKills);
    }

    public boolean isWeekly1Claimed() {
        return weekly1Claimed;
    }

    public void setWeekly1Claimed(boolean weekly1Claimed) {
        this.weekly1Claimed = weekly1Claimed;
    }

    public boolean isWeekly2Claimed() {
        return weekly2Claimed;
    }

    public void setWeekly2Claimed(boolean weekly2Claimed) {
        this.weekly2Claimed = weekly2Claimed;
    }
}
