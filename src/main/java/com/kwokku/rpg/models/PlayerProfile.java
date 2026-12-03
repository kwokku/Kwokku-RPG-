package com.kwokku.rpg.models;

import java.util.UUID;

public final class PlayerProfile {

    private final UUID uuid;
    private boolean claimedTanBinh;
    private int level;
    private int exp;
    private int skillPoints;
    private int healthStatLevel;
    private int damageStatLevel;

    public PlayerProfile(
            UUID uuid,
            boolean claimedTanBinh,
            int level,
            int exp,
            int skillPoints,
            int healthStatLevel,
            int damageStatLevel
    ) {
        this.uuid = uuid;
        this.claimedTanBinh = claimedTanBinh;
        this.level = Math.max(1, level);
        this.exp = Math.max(0, exp);
        this.skillPoints = Math.max(0, skillPoints);
        this.healthStatLevel = Math.max(0, healthStatLevel);
        this.damageStatLevel = Math.max(0, damageStatLevel);
    }

    public UUID getUuid() {
        return uuid;
    }

    public boolean hasClaimedTanBinh() {
        return claimedTanBinh;
    }

    public void setClaimedTanBinh(boolean claimedTanBinh) {
        this.claimedTanBinh = claimedTanBinh;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = Math.max(1, level);
    }

    public int getExp() {
        return exp;
    }

    public void setExp(int exp) {
        this.exp = Math.max(0, exp);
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

    public void incrementHealthStatLevel() {
        this.healthStatLevel++;
    }

    public int getDamageStatLevel() {
        return damageStatLevel;
    }

    public void incrementDamageStatLevel() {
        this.damageStatLevel++;
    }
}
