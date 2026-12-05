package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.ElementalBowType;
import com.kwokku.rpg.models.ItemRarity;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.models.RingRelicType;
import com.kwokku.rpg.models.StaffType;
import com.kwokku.rpg.models.SpellBookType;
import com.kwokku.rpg.models.SwordSkillBookType;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

public final class LootManager {

    private final KwokkuRPG plugin;

    public LootManager(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    public void dropWildLoot(Location loc, double luckMult, boolean english) {
        if (loc == null || loc.getWorld() == null) {
            return;
        }
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        if (rng.nextDouble() < plugin.getConfig().getDouble("drops.wild-rotten-flesh-chance", 0.70)) {
            loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createMutatedRottenFlesh(1, english));
        }
        if (rng.nextDouble() < plugin.getConfig().getDouble("drops.wild-gear-base-chance", 0.03) * luckMult) {
            ItemRarity rarity = rng.nextDouble() < 0.25 ? ItemRarity.UNCOMMON : ItemRarity.COMMON;
            loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createRpgSword(rarity, 0, english, null));
        }
        if (rng.nextDouble() < plugin.getConfig().getDouble("bows.wild-bow-drop-chance", 0.015) * luckMult) {
            ElementalBowType[] bows = ElementalBowType.values();
            loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createElementalBow(
                    bows[rng.nextInt(bows.length)], ItemRarity.UNCOMMON, english));
        }
    }

    public void dropEliteLoot(Location loc, PortalTier tier, double luckMult, boolean english) {
        if (loc == null || loc.getWorld() == null) {
            return;
        }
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
        if (loc == null || loc.getWorld() == null) {
            return;
        }
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        loc.getWorld().dropItemNaturally(loc, plugin.getCurrencyManager().createCurrency(CurrencyManager.SILVER, 2 + tier.getTierNumber() * 2, english));
        loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createEnhanceStone(1 + tier.getTierNumber() / 2, english));

        if (rng.nextDouble() < plugin.getConfig().getDouble("drops.boss-gear-base-chance", 0.90)) {
            ItemRarity rarity = rng.nextDouble() < 0.45 * luckMult ? tier.getMaxRarity() : tier.getMinRarity();
            ItemStack dropped = rollTierGear(tier, rarity, english);
            loc.getWorld().dropItemNaturally(loc, dropped);
            if (rarity == ItemRarity.MYTHIC) {
                broadcastRareDrop(
                        "&4&l★ KỲ TÍCH VỰC THẲM! &fBoss " + tier.getBossDisplayName(false) + " &fvừa đánh rơi trang bị bậc &4&lTHẦN THOẠI (MYTHIC)&f!",
                        "&4&l★ ABYSSAL MIRACLE! &fBoss " + tier.getBossDisplayName(true) + " &fdropped a &4&lMYTHIC &fpiece of gear!"
                );
            }
        }

        if (rng.nextDouble() < 0.20 * luckMult) {
            RingRelicType[] relics = RingRelicType.values();
            loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createRingRelic(
                    relics[rng.nextInt(relics.length)], english));
        }

        if (tier.getTierNumber() >= 3 && rng.nextDouble() < (0.12 + tier.getTierNumber() * 0.04) * luckMult) {
            String specialId = switch (tier) {
                case TIER_3 -> "boss_blood_moon_blade";
                case TIER_4 -> "boss_godslayer_blade";
                default -> "boss_abyss_sovereign_blade";
            };
            loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createBossSpecialSword(specialId, english));
        }

        if (rng.nextDouble() < plugin.getConfig().getDouble("bows.boss-bow-drop-chance", 0.25) * luckMult) {
            ElementalBowType[] bows = ElementalBowType.values();
            ElementalBowType chosen = bows[rng.nextInt(bows.length)];
            loc.getWorld().dropItemNaturally(loc, plugin.getWeaponManager().createElementalBow(chosen, tier.getMaxRarity(), english));
            broadcastRareDrop(
                    "&6&l★ BOSS CÁNH CỔNG vừa đánh rơi &e&lCung Nguyên Tố: " + chosen.getName(false) + "&6&l!",
                    "&6&l★ GATE BOSS dropped an &e&lElemental Bow: " + chosen.getName(true) + "&6&l!"
            );
        }
    }

    public ItemStack rollTierGear(PortalTier tier, ItemRarity rarity, boolean english) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        int roll = rng.nextInt(7);
        return switch (roll) {
            case 0 -> plugin.getWeaponManager().createRpgSword(rarity, tier.getTierNumber(), english, null);
            case 1 -> plugin.getWeaponManager().createRing(rarity, english);
            case 2 -> {
                SpellBookType[] books = SpellBookType.values();
                yield plugin.getWeaponManager().createSpellBook(books[rng.nextInt(books.length)], english);
            }
            case 3 -> {
                SwordSkillBookType[] swordBooks = SwordSkillBookType.values();
                yield plugin.getWeaponManager().createSwordSkillBook(swordBooks[rng.nextInt(swordBooks.length)], english);
            }
            case 4 -> {
                StaffType[] staffs = StaffType.values();
                yield plugin.getWeaponManager().createElementalStaff(staffs[rng.nextInt(staffs.length)], null, english);
            }
            case 5 -> switch (rng.nextInt(8)) {
                case 0 -> plugin.getWeaponManager().createGuardianHelmet(english);
                case 1 -> plugin.getWeaponManager().createGuardianChestplate(english);
                case 2 -> plugin.getWeaponManager().createGuardianLeggings(english);
                case 3 -> plugin.getWeaponManager().createSwiftBoots(english);
                case 4 -> plugin.getWeaponManager().createThunderSword(english);
                case 5 -> plugin.getWeaponManager().createManaRegenRing(english);
                case 6 -> plugin.getWeaponManager().createFortuneTalisman(english);
                default -> plugin.getWeaponManager().createBossSlayerSword(english);
            };
            default -> plugin.getWeaponManager().createMagicStaff(rarity, null, english);
        };
    }

    public ItemStack rollSkillOrSpellBook(boolean english) {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        if (rng.nextBoolean()) {
            SpellBookType[] books = SpellBookType.values();
            return plugin.getWeaponManager().createSpellBook(books[rng.nextInt(books.length)], english);
        }
        SwordSkillBookType[] swordBooks = SwordSkillBookType.values();
        return plugin.getWeaponManager().createSwordSkillBook(swordBooks[rng.nextInt(swordBooks.length)], english);
    }

    private void broadcastRareDrop(String vi, String en) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            boolean isEn = plugin.getPlayerDataManager().getProfile(p).isEnglish();
            p.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (isEn ? en : vi)));
        }
    }
}
