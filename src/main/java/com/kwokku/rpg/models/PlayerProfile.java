package com.kwokku.rpg.models;

import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerProfile {

    public static final int MAX_RING_SLOTS = 9;

    private final UUID uuid;
    private String lastKnownName;
    private int level;
    private double exp;
    private int skillPoints;

    // 5 branches of /k skill
    private int healthLevel;
    private int defenseLevel;
    private int swordLevel;
    private int bowLevel;
    private int luckLevel;

    private String language;
    private boolean starterClaimed;

    // Ring vault (/k nhan)
    private int unlockedRingSlots;
    private final Map<Integer, ItemStack> ringItems;

    // Runtime & quest stats
    private double currentMana;
    private int mobKillQuestProgress;
    private boolean mobKillQuestClaimed;
    private int bossKillQuestProgress;
    private boolean bossKillQuestClaimed;
    private long charmExpireAtMillis;

    public PlayerProfile(UUID uuid, String lastKnownName) {
        this.uuid = uuid;
        this.lastKnownName = lastKnownName == null ? "Unknown" : lastKnownName;
        this.level = 1;
        this.exp = 0.0;
        this.skillPoints = 0;
        this.healthLevel = 0;
        this.defenseLevel = 0;
        this.swordLevel = 0;
        this.bowLevel = 0;
        this.luckLevel = 0;
        this.language = "vi";
        this.starterClaimed = false;
        this.unlockedRingSlots = 3;
        this.ringItems = new HashMap<>();
        this.currentMana = 100.0;
        this.mobKillQuestProgress = 0;
        this.mobKillQuestClaimed = false;
        this.bossKillQuestProgress = 0;
        this.bossKillQuestClaimed = false;
        this.charmExpireAtMillis = 0L;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getLastKnownName() {
        return lastKnownName;
    }

    public void setLastKnownName(String lastKnownName) {
        if (lastKnownName != null && !lastKnownName.isBlank()) {
            this.lastKnownName = lastKnownName;
        }
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(1, level);
    }

    public double getExp() {
        return exp;
    }

    public void setExp(double exp) {
        this.exp = Math.max(0.0, exp);
    }

    public int getSkillPoints() {
        return skillPoints;
    }

    public void setSkillPoints(int skillPoints) {
        this.skillPoints = Math.max(0, skillPoints);
    }

    public int getHealthLevel() {
        return healthLevel;
    }

    public void setHealthLevel(int healthLevel) {
        this.healthLevel = Math.max(0, healthLevel);
    }

    public int getDefenseLevel() {
        return defenseLevel;
    }

    public void setDefenseLevel(int defenseLevel) {
        this.defenseLevel = Math.max(0, defenseLevel);
    }

    public int getSwordLevel() {
        return swordLevel;
    }

    public void setSwordLevel(int swordLevel) {
        this.swordLevel = Math.max(0, swordLevel);
    }

    public int getBowLevel() {
        return bowLevel;
    }

    public void setBowLevel(int bowLevel) {
        this.bowLevel = Math.max(0, bowLevel);
    }

    public int getLuckLevel() {
        return luckLevel;
    }

    public void setLuckLevel(int luckLevel) {
        this.luckLevel = Math.max(0, luckLevel);
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        if ("en".equalsIgnoreCase(language)) {
            this.language = "en";
        } else {
            this.language = "vi";
        }
    }

    public boolean isEnglish() {
        return "en".equalsIgnoreCase(this.language);
    }

    public boolean isStarterClaimed() {
        return starterClaimed;
    }

    public void setStarterClaimed(boolean starterClaimed) {
        this.starterClaimed = starterClaimed;
    }

    public int getUnlockedRingSlots() {
        return unlockedRingSlots;
    }

    public void setUnlockedRingSlots(int unlockedRingSlots) {
        this.unlockedRingSlots = Math.max(1, Math.min(MAX_RING_SLOTS, unlockedRingSlots));
    }

    public Map<Integer, ItemStack> getRingItems() {
        return ringItems;
    }

    public void setRingItem(int slot, ItemStack item) {
        if (item == null || item.getType().isAir()) {
            ringItems.remove(slot);
        } else {
            ringItems.put(slot, item.clone());
        }
    }

    public double getCurrentMana() {
        return currentMana;
    }

    public void setCurrentMana(double currentMana) {
        this.currentMana = Math.max(0.0, currentMana);
    }

    public int getMobKillQuestProgress() {
        return mobKillQuestProgress;
    }

    public void setMobKillQuestProgress(int mobKillQuestProgress) {
        this.mobKillQuestProgress = Math.max(0, mobKillQuestProgress);
    }

    public boolean isMobKillQuestClaimed() {
        return mobKillQuestClaimed;
    }

    public void setMobKillQuestClaimed(boolean mobKillQuestClaimed) {
        this.mobKillQuestClaimed = mobKillQuestClaimed;
    }

    public int getBossKillQuestProgress() {
        return bossKillQuestProgress;
    }

    public void setBossKillQuestProgress(int bossKillQuestProgress) {
        this.bossKillQuestProgress = Math.max(0, bossKillQuestProgress);
    }

    public boolean isBossKillQuestClaimed() {
        return bossKillQuestClaimed;
    }

    public void setBossKillQuestClaimed(boolean bossKillQuestClaimed) {
        this.bossKillQuestClaimed = bossKillQuestClaimed;
    }

    public long getCharmExpireAtMillis() {
        return charmExpireAtMillis;
    }

    public void setCharmExpireAtMillis(long charmExpireAtMillis) {
        this.charmExpireAtMillis = charmExpireAtMillis;
    }

    public boolean isDamageCharmActive() {
        return System.currentTimeMillis() < charmExpireAtMillis;
    }
}
