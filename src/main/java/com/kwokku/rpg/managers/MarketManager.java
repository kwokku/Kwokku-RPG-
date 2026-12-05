package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.ShopCategory;
import com.kwokku.rpg.models.ShopOffer;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class MarketManager {

    private final KwokkuRPG plugin;
    private final File marketFile;
    private FileConfiguration marketConfig;
    private final Map<String, Double> netDemandScore = new ConcurrentHashMap<>();
    private final Map<String, Integer> sellSaturation = new ConcurrentHashMap<>();
    private BukkitTask recoveryTask;

    public MarketManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        this.marketFile = new File(new File(plugin.getDataFolder(), "data"), "market_supply.yml");
        load();
    }

    private void load() {
        File parent = marketFile.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        if (!marketFile.exists()) {
            try { marketFile.createNewFile(); } catch (IOException ignored) {}
        }
        this.marketConfig = YamlConfiguration.loadConfiguration(marketFile);
        ConfigurationSection dSec = marketConfig.getConfigurationSection("demand");
        if (dSec != null) {
            for (String k : dSec.getKeys(false)) netDemandScore.put(k, dSec.getDouble(k, 0.0));
        }
        ConfigurationSection sSec = marketConfig.getConfigurationSection("sell-saturation");
        if (sSec != null) {
            for (String k : sSec.getKeys(false)) sellSaturation.put(k, sSec.getInt(k, 0));
        }
    }

    public synchronized void save() {
        marketConfig.set("demand", null);
        for (Map.Entry<String, Double> e : netDemandScore.entrySet()) {
            if (Math.abs(e.getValue()) >= 0.05) {
                marketConfig.set("demand." + e.getKey(), Math.round(e.getValue() * 100.0) / 100.0);
            }
        }
        marketConfig.set("sell-saturation", null);
        for (Map.Entry<String, Integer> e : sellSaturation.entrySet()) {
            if (e.getValue() > 0) marketConfig.set("sell-saturation." + e.getKey(), e.getValue());
        }
        try { marketConfig.save(marketFile); } catch (IOException ignored) {}
    }

    public void startScheduler() {
        if (recoveryTask != null && !recoveryTask.isCancelled()) recoveryTask.cancel();
        int mins = Math.max(5, plugin.getConfig().getInt("market.recovery-interval-minutes", 15));
        long ticks = 20L * 60L * mins;
        recoveryTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tickMarketRecovery, ticks, ticks);
    }

    private void tickMarketRecovery() {
        double rate = Math.max(0.05, Math.min(0.90, plugin.getConfig().getDouble("market.recovery-rate", 0.25)));
        for (Map.Entry<String, Double> e : netDemandScore.entrySet()) {
            double v = e.getValue() * (1.0 - rate);
            if (Math.abs(v) < 0.1) netDemandScore.remove(e.getKey());
            else e.setValue(v);
        }
        for (Map.Entry<String, Integer> e : sellSaturation.entrySet()) {
            int next = (int) Math.floor(e.getValue() * (1.0 - rate));
            if (next <= 0) sellSaturation.remove(e.getKey());
            else e.setValue(next);
        }
        save();
    }

    public boolean isDynamicCategory(ShopCategory category) {
        return category == ShopCategory.FOOD || category == ShopCategory.POTION;
    }

    public int getMarketDeltaPercent(ShopCategory category, String offerId) {
        if (!plugin.getConfig().getBoolean("market.enabled", true) || !isDynamicCategory(category)) {
            return 0;
        }
        double score = netDemandScore.getOrDefault(offerId, 0.0);
        double maxUp = plugin.getConfig().getDouble("market.max-price-increase-percent", 50.0);
        double maxDown = plugin.getConfig().getDouble("market.max-price-discount-percent", 25.0);
        if (score >= 0) {
            return (int) Math.min(maxUp, Math.round(score * 3.0));
        } else {
            return -(int) Math.min(maxDown, Math.round(Math.abs(score) * 3.0));
        }
    }

    public int getEffectiveBuyPrice(Player player, ShopCategory category, ShopOffer offer) {
        int base = offer.getPrice();
        int deltaPct = getMarketDeltaPercent(category, offer.getOfferId());
        int afterMarket = base;
        if (deltaPct > 0) {
            double scaled = base * (1.0 + deltaPct / 100.0);
            afterMarket = (deltaPct >= 20) ? Math.max(base + 1, (int) Math.ceil(scaled - 0.0001)) : (int) Math.round(scaled);
        } else if (deltaPct < 0 && base > 1) {
            double scaled = base * (1.0 + deltaPct / 100.0);
            afterMarket = (deltaPct <= -15) ? Math.max(1, Math.min(base - 1, (int) Math.floor(scaled + 0.0001))) : Math.max(1, (int) Math.round(scaled));
        }
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        return plugin.getPlayerDataManager().applyGuildShopDiscount(profile, afterMarket);
    }

    public void recordPurchase(ShopCategory category, String offerId, Collection<String> siblingOfferIds) {
        if (!plugin.getConfig().getBoolean("market.enabled", true) || !isDynamicCategory(category)) {
            return;
        }
        double cur = netDemandScore.getOrDefault(offerId, 0.0);
        netDemandScore.put(offerId, Math.min(18.0, cur + 1.2));
        if (siblingOfferIds != null) {
            for (String sibling : siblingOfferIds) {
                if (!sibling.equals(offerId)) {
                    double prev = netDemandScore.getOrDefault(sibling, 0.0);
                    netDemandScore.put(sibling, Math.max(-9.0, prev - 0.25));
                }
            }
        }
    }

    public int getSellPenaltyPercent(String sellBucket) {
        if (!plugin.getConfig().getBoolean("market.enabled", true)) {
            return 0;
        }
        int sold = sellSaturation.getOrDefault(sellBucket, 0);
        if (sold <= 16) {
            return 0;
        }
        double maxPenalty = plugin.getConfig().getDouble("market.max-sell-penalty-percent", 40.0);
        int steps = (sold - 16) / 8;
        return (int) Math.min(maxPenalty, steps * 5);
    }

    public int applySellSupplyAdjustment(String sellBucket, int rawPayout, int unitsSold) {
        if (rawPayout <= 0 || unitsSold <= 0) {
            return 0;
        }
        int penaltyPct = getSellPenaltyPercent(sellBucket);
        int adjusted = Math.max(1, (int) Math.floor(rawPayout * (100.0 - penaltyPct) / 100.0));
        sellSaturation.merge(sellBucket, unitsSold, Integer::sum);
        return adjusted;
    }

    public void shutdown() {
        if (recoveryTask != null && !recoveryTask.isCancelled()) {
            recoveryTask.cancel();
            recoveryTask = null;
        }
        save();
    }
}
