package com.kwokku.rpg.models;

import org.bukkit.entity.Player;

import java.util.function.BiConsumer;

public final class GuildReward {

    private final String id;
    private final GuildRank minRank;
    private final String viLabel;
    private final String enLabel;
    private final BiConsumer<Player, Boolean> granter;

    public GuildReward(String id, GuildRank minRank, String viLabel, String enLabel, BiConsumer<Player, Boolean> granter) {
        this.id = id;
        this.minRank = minRank;
        this.viLabel = viLabel;
        this.enLabel = enLabel;
        this.granter = granter;
    }

    public String getId() { return id; }
    public GuildRank getMinRank() { return minRank; }
    public String getLabel(boolean english) { return english ? enLabel : viLabel; }
    public void grant(Player player, boolean english) {
        if (player != null && granter != null) granter.accept(player, english);
    }
}
