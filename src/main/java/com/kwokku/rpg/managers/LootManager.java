package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.ElementalBowType;
import com.kwokku.rpg.models.ItemRarity;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.models.SpellBookType;
import com.kwokku.rpg.models.SwordSkillBookType;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

public final class LootManager {

    private final KwokkuRPG plugin;

    public LootManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public void dropWildLoot(Location loc, double luckMult, boolean english) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        if (rng.nextDouble() < plugin.getConfig().getDouble("drops.wild-rotten-flesh-chance", 0.70)) {
            loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.ROTTEN_FLESH, 1));
        }
        if (rng.nextDouble() < plugin.getConfig().getDouble("drops.wild-gear-base-chance", 0.03) * luckMult) {
            ItemRarity rarity = rng.nextDouble() < 0.2 ? ItemRarity.UNCOMMON : ItemRarity.COMMON;
            loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createRpgSword(rarity, 0, english, null));
        }
        if (rng.nextDouble() < plugin.getConfig().getDouble("bows.wild-bow-drop-chance", 0.015) * luckMult) {
            ElementalBowType[] bows = ElementalBowType.values();
            loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createElementalBow(
                    bows[rng.nextInt(bows.length)], ItemRarity.UNCOMMON, english));
        }
    }

    public void dropEliteLoot(Location loc, PortalTier tier, double luckMult, boolean english) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        loc.getWorld().dropItemNaturally(loc, plugin.getCurrencyManager().createCurrency(CurrencyManager.COPPER, 2 + tier.getTierNumber(), english));
        if (rng.nextDouble() < plugin.getConfig().getDouble("drops.elite-gear-base-chance", 0.14) * luckMult) {
            loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createEnhanceStone(1, english));
        }
        if (rng.nextDouble() < plugin.getConfig().getDouble("bows.elite-bow-drop-chance", 0.06) * luckMult) {
            ElementalBowType[] bows = ElementalBowType.values();
            loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createElementalBow(
                    bows[rng.nextInt(bows.length)], tier.getMinRarity(), english));
        }
        if (rng.nextDouble() < 0.09 * luckMult) {
            if (rng.nextBoolean()) {
                SpellBookType[] books = SpellBookType.values();
                loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createSpellBook(
                        books[rng.nextInt(books.length)], english));
            } else {
                SwordSkillBookType[] swordBooks = SwordSkillBookType.values();
                loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createSwordSkillBook(
                        swordBooks[rng.nextInt(swordBooks.length)], english));
            }
        }
    }

    public void dropBossLoot(Location loc, PortalTier tier, double luckMult, boolean english) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        loc.getWorld().dropItemNaturally(loc, plugin.getCurrencyManager().createCurrency(CurrencyManager.SILVER, 2 + tier.getTierNumber() * 2, english));
        loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createEnhanceStone(1 + tier.getTierNumber() / 2, english));

        if (rng.nextDouble() < plugin.getConfig().getDouble("drops.boss-gear-base-chance", 0.90)) {
            ItemRarity rarity = rng.nextDouble() < 0.45 * luckMult ? tier.getMaxRarity() : tier.getMinRarity();
            int roll = rng.nextInt(5);
            if (roll == 0) {
                loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createRpgSword(rarity, tier.getTierNumber(), english, null));
            } else if (roll == 1) {
                loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createRing(rarity, english));
            } else if (roll == 2) {
                SpellBookType[] books = SpellBookType.values();
                loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createSpellBook(books[rng.nextInt(books.length)], english));
            } else if (roll == 3) {
                SwordSkillBookType[] swordBooks = SwordSkillBookType.values();
                loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createSwordSkillBook(swordBooks[rng.nextInt(swordBooks.length)], english));
            } else {
                loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createMagicStaff(rarity, null, english));
            }
        }
        if (rng.nextDouble() < plugin.getConfig().getDouble("bows.boss-bow-drop-chance", 0.25) * luckMult) {
            ElementalBowType[] bows = ElementalBowType.values();
            loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createElementalBow(
                    bows[rng.nextInt(bows.length)], tier.getMaxRarity(), english));
        }
    }
}
