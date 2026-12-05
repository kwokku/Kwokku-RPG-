package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.ElementalBowType;
import com.kwokku.rpg.models.GuildRank;
import com.kwokku.rpg.models.GuildReward;
import com.kwokku.rpg.models.ItemRarity;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.RingRelicType;
import com.kwokku.rpg.models.SpellBookType;
import com.kwokku.rpg.models.StaffType;
import com.kwokku.rpg.models.SwordSkillBookType;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiConsumer;

public final class GuildRewardCatalog {

    private final KwokkuRPG plugin;
    private final Map<String, GuildReward> rewards = new LinkedHashMap<>();

    public GuildRewardCatalog(KwokkuRPG plugin) {
        this.plugin = plugin;
        registerAllRewards();
    }

    private void reg(String id, GuildRank minRank, String viLabel, String enLabel, BiConsumer<Player, Boolean> granter) {
        rewards.put(id, new GuildReward(id, minRank, viLabel, enLabel, granter));
    }

    private void give(Player p, ItemStack item) {
        if (p == null || item == null || item.getType().isAir()) return;
        var left = p.getInventory().addItem(item);
        for (ItemStack drop : left.values()) {
            p.getWorld().dropItemNaturally(p.getLocation(), drop);
        }
    }

    private void giveCoins(Player p, String type, int amount, boolean en) {
        plugin.getCurrencyManager().giveCurrency(p, type, amount, en);
    }

    private void giveStatPoints(Player p, int points) {
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(p);
        profile.setSkillPoints(profile.getSkillPoints() + points);
        plugin.getPlayerDataManager().saveProfile(profile);
    }

    private ItemStack createEnchantedBook(String enchKey, int level) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        if (book.getItemMeta() instanceof EnchantmentStorageMeta meta) {
            Enchantment ench = CompatUtil.resolveEnchantment(enchKey);
            if (ench != null) meta.addStoredEnchant(ench, level, true);
            book.setItemMeta(meta);
        }
        return book;
    }

    private void registerAllRewards() {
        // === A. CURRENCY, EXP & STAT POINT PACKS (20) ===
        reg("rew_c_01", GuildRank.F, "&c4 Hạt Đồng", "&c4 Copper Coins", (p, en) -> giveCoins(p, CurrencyManager.COPPER, 4, en));
        reg("rew_c_02", GuildRank.F, "&c6 Hạt Đồng", "&c6 Copper Coins", (p, en) -> giveCoins(p, CurrencyManager.COPPER, 6, en));
        reg("rew_c_03", GuildRank.F, "&c8 Hạt Đồng", "&c8 Copper Coins", (p, en) -> giveCoins(p, CurrencyManager.COPPER, 8, en));
        reg("rew_c_04", GuildRank.F, "&c10 Hạt Đồng", "&c10 Copper Coins", (p, en) -> giveCoins(p, CurrencyManager.COPPER, 10, en));
        reg("rew_c_05", GuildRank.E, "&f2 Hạt Bạc", "&f2 Silver Coins", (p, en) -> giveCoins(p, CurrencyManager.SILVER, 2, en));
        reg("rew_c_06", GuildRank.E, "&f3 Hạt Bạc", "&f3 Silver Coins", (p, en) -> giveCoins(p, CurrencyManager.SILVER, 3, en));
        reg("rew_c_07", GuildRank.D, "&f4 Hạt Bạc", "&f4 Silver Coins", (p, en) -> giveCoins(p, CurrencyManager.SILVER, 4, en));
        reg("rew_c_08", GuildRank.D, "&f6 Hạt Bạc", "&f6 Silver Coins", (p, en) -> giveCoins(p, CurrencyManager.SILVER, 6, en));
        reg("rew_c_09", GuildRank.C, "&f8 Hạt Bạc", "&f8 Silver Coins", (p, en) -> giveCoins(p, CurrencyManager.SILVER, 8, en));
        reg("rew_c_10", GuildRank.C, "&61 Hạt Vàng", "&61 Gold Coin", (p, en) -> giveCoins(p, CurrencyManager.GOLD, 1, en));
        reg("rew_c_11", GuildRank.B, "&62 Hạt Vàng", "&62 Gold Coins", (p, en) -> giveCoins(p, CurrencyManager.GOLD, 2, en));
        reg("rew_c_12", GuildRank.B, "&63 Hạt Vàng", "&63 Gold Coins", (p, en) -> giveCoins(p, CurrencyManager.GOLD, 3, en));
        reg("rew_c_13", GuildRank.A, "&64 Hạt Vàng", "&64 Gold Coins", (p, en) -> giveCoins(p, CurrencyManager.GOLD, 4, en));
        reg("rew_c_14", GuildRank.S, "&66 Hạt Vàng", "&66 Gold Coins", (p, en) -> giveCoins(p, CurrencyManager.GOLD, 6, en));
        reg("rew_c_15", GuildRank.E, "&b+1 Điểm Kỹ Năng & &f2 Hạt Bạc", "&b+1 Stat Point & &f2 Silver", (p, en) -> { giveStatPoints(p, 1); giveCoins(p, CurrencyManager.SILVER, 2, en); });
        reg("rew_c_16", GuildRank.D, "&b+2 Điểm Kỹ Năng & &f4 Hạt Bạc", "&b+2 Stat Points & &f4 Silver", (p, en) -> { giveStatPoints(p, 2); giveCoins(p, CurrencyManager.SILVER, 4, en); });
        reg("rew_c_17", GuildRank.C, "&b+2 Điểm Kỹ Năng & &61 Hạt Vàng", "&b+2 Stat Points & &61 Gold", (p, en) -> { giveStatPoints(p, 2); giveCoins(p, CurrencyManager.GOLD, 1, en); });
        reg("rew_c_18", GuildRank.B, "&b+3 Điểm Kỹ Năng & &62 Hạt Vàng", "&b+3 Stat Points & &62 Gold", (p, en) -> { giveStatPoints(p, 3); giveCoins(p, CurrencyManager.GOLD, 2, en); });
        reg("rew_c_19", GuildRank.A, "&b+4 Điểm Kỹ Năng & &63 Hạt Vàng", "&b+4 Stat Points & &63 Gold", (p, en) -> { giveStatPoints(p, 4); giveCoins(p, CurrencyManager.GOLD, 3, en); });
        reg("rew_c_20", GuildRank.S, "&b+5 Điểm Kỹ Năng & &65 Hạt Vàng", "&b+5 Stat Points & &65 Gold", (p, en) -> { giveStatPoints(p, 5); giveCoins(p, CurrencyManager.GOLD, 5, en); });

        // === B. RPG WEAPONS, ARMOR, 3 STAFFS, 6 BOWS, 3 BOSS SWORDS & 8 NAMED 2.6.0 GEAR (26) ===
        reg("rew_g_01", GuildRank.F, "&fKiếm RPG [Thường +1]", "&fRPG Blade [Common +1]", (p, en) -> give(p, plugin.getWeaponManager().createRpgSword(ItemRarity.COMMON, 1, en, null)));
        reg("rew_g_02", GuildRank.E, "&aKiếm RPG [Khá Hiếm +2]", "&aRPG Blade [Uncommon +2]", (p, en) -> give(p, plugin.getWeaponManager().createRpgSword(ItemRarity.UNCOMMON, 2, en, null)));
        reg("rew_g_03", GuildRank.D, "&9Kiếm RPG [Hiếm +3]", "&9RPG Blade [Rare +3]", (p, en) -> give(p, plugin.getWeaponManager().createRpgSword(ItemRarity.RARE, 3, en, null)));
        reg("rew_g_04", GuildRank.C, "&5Kiếm RPG [Sử Thi +4]", "&5RPG Blade [Epic +4]", (p, en) -> give(p, plugin.getWeaponManager().createRpgSword(ItemRarity.EPIC, 4, en, null)));
        reg("rew_g_05", GuildRank.A, "&6Kiếm RPG [Truyền Thuyết +5]", "&6RPG Blade [Legendary +5]", (p, en) -> give(p, plugin.getWeaponManager().createRpgSword(ItemRarity.LEGENDARY, 5, en, null)));
        reg("rew_g_06", GuildRank.E, "&aGiáp Ngực Sắt RPG [+1]", "&aRPG Iron Chestplate [+1]", (p, en) -> give(p, plugin.getWeaponManager().createRpgArmor(Material.IRON_CHESTPLATE, ItemRarity.UNCOMMON, 1, en)));
        reg("rew_g_07", GuildRank.C, "&9Giáp Ngực Kim Cương RPG [+2]", "&9RPG Diamond Chestplate [+2]", (p, en) -> give(p, plugin.getWeaponManager().createRpgArmor(Material.DIAMOND_CHESTPLATE, ItemRarity.RARE, 2, en)));
        reg("rew_g_08", GuildRank.A, "&5Giáp Ngực Netherite RPG [+3]", "&5RPG Netherite Chestplate [+3]", (p, en) -> give(p, plugin.getWeaponManager().createRpgArmor(Material.NETHERITE_CHESTPLATE, ItemRarity.EPIC, 3, en)));
        reg("rew_g_09", GuildRank.D, "&a🌿 Pháp Trượng Sinh Mệnh", "&a🌿 Lifebloom Staff", (p, en) -> give(p, plugin.getWeaponManager().createElementalStaff(StaffType.LIFE_STAFF, null, en)));
        reg("rew_g_10", GuildRank.C, "&b❄ Pháp Trượng Băng Tinh", "&b❄ Frost Crystal Staff", (p, en) -> give(p, plugin.getWeaponManager().createElementalStaff(StaffType.FROST_STAFF, null, en)));
        reg("rew_g_11", GuildRank.B, "&c🔥 Pháp Trượng Hỏa Ngục", "&c🔥 Inferno Staff", (p, en) -> give(p, plugin.getWeaponManager().createElementalStaff(StaffType.INFERNO_STAFF, null, en)));
        reg("rew_g_12", GuildRank.D, "&2🏹 Cung Bào Tử [Hiếm]", "&2🏹 Spore Bow [Rare]", (p, en) -> give(p, plugin.getWeaponManager().createElementalBow(ElementalBowType.SPORE, ItemRarity.RARE, en)));
        reg("rew_g_13", GuildRank.D, "&c🏹 Cung Lửa [Hiếm]", "&c🏹 Fire Bow [Rare]", (p, en) -> give(p, plugin.getWeaponManager().createElementalBow(ElementalBowType.FIRE, ItemRarity.RARE, en)));
        reg("rew_g_14", GuildRank.C, "&b🏹 Cung Băng [Sử Thi]", "&b🏹 Ice Bow [Epic]", (p, en) -> give(p, plugin.getWeaponManager().createElementalBow(ElementalBowType.ICE, ItemRarity.EPIC, en)));
        reg("rew_g_15", GuildRank.C, "&a🏹 Cung Mộc Linh [Sử Thi]", "&a🏹 Nature Bow [Epic]", (p, en) -> give(p, plugin.getWeaponManager().createElementalBow(ElementalBowType.NATURE, ItemRarity.EPIC, en)));
        reg("rew_g_16", GuildRank.B, "&6🏹 Cung Thổ Địa [Sử Thi]", "&6🏹 Earth Bow [Epic]", (p, en) -> give(p, plugin.getWeaponManager().createElementalBow(ElementalBowType.EARTH, ItemRarity.EPIC, en)));
        reg("rew_g_17", GuildRank.B, "&f🏹 Cung Cuồng Phong [Truyền Thuyết]", "&f🏹 Wind Bow [Legendary]", (p, en) -> give(p, plugin.getWeaponManager().createElementalBow(ElementalBowType.WIND, ItemRarity.LEGENDARY, en)));
        reg("rew_g_18", GuildRank.D, "&b🛡 Mũ Hộ Vệ Cổ Đại", "&b🛡 Guardian Helmet", (p, en) -> give(p, plugin.getWeaponManager().createGuardianHelmet(en)));
        reg("rew_g_19", GuildRank.C, "&b🛡 Giáp Ngực Hộ Vệ", "&b🛡 Guardian Chestplate", (p, en) -> give(p, plugin.getWeaponManager().createGuardianChestplate(en)));
        reg("rew_g_20", GuildRank.D, "&b🛡 Quần Giáp Hộ Vệ", "&b🛡 Guardian Leggings", (p, en) -> give(p, plugin.getWeaponManager().createGuardianLeggings(en)));
        reg("rew_g_21", GuildRank.D, "&a👟 Giày Thần Tốc", "&a👟 Swift Gale Boots", (p, en) -> give(p, plugin.getWeaponManager().createSwiftBoots(en)));
        reg("rew_g_22", GuildRank.C, "&e⚡ Lôi Đình Kiếm", "&e⚡ Thunderstrike Blade", (p, en) -> give(p, plugin.getWeaponManager().createThunderSword(en)));
        reg("rew_g_23", GuildRank.B, "&6⚔ Kiếm Săn Boss", "&6⚔ Boss Slayer Blade", (p, en) -> give(p, plugin.getWeaponManager().createBossSlayerSword(en)));
        reg("rew_g_24", GuildRank.B, "&c⚔ Huyết Nguyệt Ma Kiếm", "&c⚔ Blood Moon Blade", (p, en) -> give(p, plugin.getWeaponManager().createBossSpecialSword("boss_blood_moon_blade", en)));
        reg("rew_g_25", GuildRank.A, "&6⚔ Thần Sát Đại Kiếm", "&6⚔ Godslayer Greatsword", (p, en) -> give(p, plugin.getWeaponManager().createBossSpecialSword("boss_godslayer_blade", en)));
        reg("rew_g_26", GuildRank.S, "&4⚔ Kiếm Chúa Tể Vực Thẳm", "&4⚔ Abyssal Sovereign Blade", (p, en) -> give(p, plugin.getWeaponManager().createBossSpecialSword("boss_abyss_sovereign_blade", en)));

        // === C. RINGS, RELICS, SPELLBOOKS & SWORD SKILL BOOKS (21) ===
        reg("rew_r_01", GuildRank.E, "&a💍 Nhẫn Sinh Mệnh [Khá Hiếm]", "&a💍 Vitality Ring [Uncommon]", (p, en) -> give(p, plugin.getWeaponManager().createSpecificRing("HEALTH", ItemRarity.UNCOMMON, en)));
        reg("rew_r_02", GuildRank.D, "&9💍 Nhẫn Ma Lực [Hiếm]", "&9💍 Arcane Mana Ring [Rare]", (p, en) -> give(p, plugin.getWeaponManager().createSpecificRing("MANA", ItemRarity.RARE, en)));
        reg("rew_r_03", GuildRank.C, "&5💍 Nhẫn Cuồng Sát [Sử Thi]", "&5💍 Berserker Ring [Epic]", (p, en) -> give(p, plugin.getWeaponManager().createSpecificRing("DAMAGE", ItemRarity.EPIC, en)));
        reg("rew_r_04", GuildRank.C, "&5💍 Nhẫn Thiết Giáp [Sử Thi]", "&5💍 Bastion Ring [Epic]", (p, en) -> give(p, plugin.getWeaponManager().createSpecificRing("DEFENSE", ItemRarity.EPIC, en)));
        reg("rew_r_05", GuildRank.D, "&9💍 Nhẫn Tài Lộc [Hiếm]", "&9💍 Fortune Ring [Rare]", (p, en) -> give(p, plugin.getWeaponManager().createSpecificRing("LUCK", ItemRarity.RARE, en)));
        reg("rew_r_06", GuildRank.C, "&3💍 Nhẫn Hồi Mana Cổ Đại", "&3💍 Ancient Mana Ring", (p, en) -> give(p, plugin.getWeaponManager().createManaRegenRing(en)));
        reg("rew_r_07", GuildRank.A, "&e🍀 Bùa May Mắn Cổ Xưa", "&e🍀 Fortune Talisman", (p, en) -> give(p, plugin.getWeaponManager().createFortuneTalisman(en)));
        reg("rew_r_08", GuildRank.B, "&b🛡 Ngọc Bội Hộ Thân", "&b🛡 Guardian Pendant", (p, en) -> give(p, plugin.getWeaponManager().createRingRelic(RingRelicType.GUARDIAN_PENDANT, en)));
        reg("rew_r_09", GuildRank.C, "&a🪶 Lông Vũ Thần Tốc", "&a🪶 Swift Gale Feather", (p, en) -> give(p, plugin.getWeaponManager().createRingRelic(RingRelicType.SWIFT_FEATHER, en)));
        reg("rew_r_10", GuildRank.B, "&5💍 Nhẫn Hút Linh Hồn", "&5💍 Soul Leech Ring", (p, en) -> give(p, plugin.getWeaponManager().createRingRelic(RingRelicType.SOUL_RING, en)));
        reg("rew_r_11", GuildRank.A, "&6💍 Nhẫn Nguyên Tố", "&6💍 Elemental Resonance Ring", (p, en) -> give(p, plugin.getWeaponManager().createRingRelic(RingRelicType.ELEMENTAL_RING, en)));
        reg("rew_r_12", GuildRank.D, "&c🔥 Sách Cầu Lửa Parabol", "&c🔥 Curved Fireball Book", (p, en) -> give(p, plugin.getWeaponManager().createSpellBook(SpellBookType.CURVED_FIREBALL, en)));
        reg("rew_r_13", GuildRank.B, "&6☄ Sách Mưa Thiên Thạch", "&6☄ Meteor Shower Book", (p, en) -> give(p, plugin.getWeaponManager().createSpellBook(SpellBookType.METEOR, en)));
        reg("rew_r_14", GuildRank.C, "&e⚡ Sách Sét Giật Chuỗi", "&e⚡ Chain Lightning Book", (p, en) -> give(p, plugin.getWeaponManager().createSpellBook(SpellBookType.CHAIN_LIGHTNING, en)));
        reg("rew_r_15", GuildRank.B, "&f🌪 Sách Cơn Lốc Xoáy", "&f🌪 Tornado Vortex Book", (p, en) -> give(p, plugin.getWeaponManager().createSpellBook(SpellBookType.TORNADO, en)));
        reg("rew_r_16", GuildRank.D, "&b❄ Sách Băng Phong", "&b❄ Frost Nova Book", (p, en) -> give(p, plugin.getWeaponManager().createSpellBook(SpellBookType.FREEZE, en)));
        reg("rew_r_17", GuildRank.D, "&a💚 Sách Hồi Sinh / Trị Liệu", "&a💚 Healing Aura Book", (p, en) -> give(p, plugin.getWeaponManager().createSpellBook(SpellBookType.HEALING, en)));
        reg("rew_r_18", GuildRank.D, "&c⚔ Sách Trảm Huyết Kiếm", "&c⚔ Crimson Slash Book", (p, en) -> give(p, plugin.getWeaponManager().createSwordSkillBook(SwordSkillBookType.CRIMSON_SLASH, en)));
        reg("rew_r_19", GuildRank.C, "&f🌀 Sách Toàn Phong Trảm", "&f🌀 Whirlwind Cleave Book", (p, en) -> give(p, plugin.getWeaponManager().createSwordSkillBook(SwordSkillBookType.WHIRLWIND_CLEAVE, en)));
        reg("rew_r_20", GuildRank.C, "&e⚡ Sách Lôi Ảnh Đột Kích", "&e⚡ Thunder Dash Book", (p, en) -> give(p, plugin.getWeaponManager().createSwordSkillBook(SwordSkillBookType.THUNDER_DASH, en)));
        reg("rew_r_21", GuildRank.B, "&5☠ Sách Hư Không Trảm", "&5☠ Void Execution Book", (p, en) -> give(p, plugin.getWeaponManager().createSwordSkillBook(SwordSkillBookType.VOID_EXECUTION, en)));

        // === D. CONSUMABLES, FORGE MATERIALS, RPG FOODS & GUILD CRATES (15) ===
        reg("rew_m_01", GuildRank.F, "&c❤ Bình Hồi Máu RPG x3", "&c❤ Health Potion x3", (p, en) -> give(p, plugin.getWeaponManager().createConsumable("HEALTH_POTION", 3, en)));
        reg("rew_m_02", GuildRank.F, "&b🧪 Bình Hồi Mana x3", "&b🧪 Mana Elixir x3", (p, en) -> give(p, plugin.getWeaponManager().createConsumable("MANA_POTION", 3, en)));
        reg("rew_m_03", GuildRank.E, "&c🔥 Bùa Cuồng Nộ x2", "&c🔥 Berserker Charm x2", (p, en) -> give(p, plugin.getWeaponManager().createConsumable("DAMAGE_CHARM", 2, en)));
        reg("rew_m_04", GuildRank.E, "&b✦ Đá Cường Hóa x2", "&b✦ Enhance Stone x2", (p, en) -> give(p, plugin.getWeaponManager().createEnhanceStone(2, en)));
        reg("rew_m_05", GuildRank.C, "&b✦ Đá Cường Hóa x5", "&b✦ Enhance Stone x5", (p, en) -> give(p, plugin.getWeaponManager().createEnhanceStone(5, en)));
        reg("rew_m_06", GuildRank.D, "&e📜 Bùa Bảo Hộ x1", "&e📜 Protection Charm x1", (p, en) -> give(p, plugin.getWeaponManager().createProtectionCharm(1, en)));
        reg("rew_m_07", GuildRank.B, "&e📜 Bùa Bảo Hộ x3", "&e📜 Protection Charm x3", (p, en) -> give(p, plugin.getWeaponManager().createProtectionCharm(3, en)));
        reg("rew_m_08", GuildRank.F, "&6🍞 Bánh Mì Nướng Giòn x6", "&6🍞 Crispy Hearth Bread x6", (p, en) -> give(p, plugin.getWeaponManager().createRpgFood("rpg_food_bread", 6, en)));
        reg("rew_m_09", GuildRank.E, "&c🥩 Bít Tết Thượng Hạng x5", "&c🥩 Prime RPG Steak x5", (p, en) -> give(p, plugin.getWeaponManager().createRpgFood("rpg_food_steak", 5, en)));
        reg("rew_m_10", GuildRank.D, "&d🍲 Súp Nấm Thảo Dược x4", "&d🍲 Herbal Mushroom Stew x4", (p, en) -> give(p, plugin.getWeaponManager().createRpgFood("rpg_food_mushroom_stew", 4, en)));
        reg("rew_m_11", GuildRank.C, "&e🍎 Táo Vàng Tinh Luyện x3", "&e🍎 Refined Golden Apple x3", (p, en) -> give(p, plugin.getWeaponManager().createRpgFood("rpg_food_golden_apple", 3, en)));
        reg("rew_m_12", GuildRank.F, "&7🎁 Rương Thưởng Hội [F]", "&7🎁 Guild Crate [F]", (p, en) -> give(p, plugin.getWeaponManager().createGuildCrate(GuildRank.F, 1, en)));
        reg("rew_m_13", GuildRank.D, "&a🎁 Rương Thưởng Hội [D]", "&a🎁 Guild Crate [D]", (p, en) -> give(p, plugin.getWeaponManager().createGuildCrate(GuildRank.D, 1, en)));
        reg("rew_m_14", GuildRank.B, "&5🎁 Rương Thưởng Hội [B]", "&5🎁 Guild Crate [B]", (p, en) -> give(p, plugin.getWeaponManager().createGuildCrate(GuildRank.B, 1, en)));
        reg("rew_m_15", GuildRank.S, "&4🎁 Rương Thưởng Hội [S]", "&4🎁 Guild Crate [S]", (p, en) -> give(p, plugin.getWeaponManager().createGuildCrate(GuildRank.S, 1, en)));

        // === E. ISEKAI SURVIVAL TREASURES & RARE ENCHANTED BOOKS (22) ===
        reg("rew_t_01", GuildRank.F, "&fPhôi Sắt x12", "&fIron Ingot x12", (p, en) -> give(p, new ItemStack(Material.IRON_INGOT, 12)));
        reg("rew_t_02", GuildRank.F, "&6Phôi Vàng x8", "&6Gold Ingot x8", (p, en) -> give(p, new ItemStack(Material.GOLD_INGOT, 8)));
        reg("rew_t_03", GuildRank.F, "&6Cà Rốt Vàng x12", "&6Golden Carrot x12", (p, en) -> give(p, new ItemStack(Material.GOLDEN_CARROT, 12)));
        reg("rew_t_04", GuildRank.E, "&aNgọc Lục Bảo x8", "&aEmerald x8", (p, en) -> give(p, new ItemStack(Material.EMERALD, 8)));
        reg("rew_t_05", GuildRank.E, "&3Ngọc Ender x6", "&3Ender Pearl x6", (p, en) -> give(p, new ItemStack(Material.ENDER_PEARL, 6)));
        reg("rew_t_06", GuildRank.E, "&eLọ Kinh Nghiệm x16", "&eBottle o' Enchanting x16", (p, en) -> give(p, new ItemStack(Material.EXPERIENCE_BOTTLE, 16)));
        reg("rew_t_07", GuildRank.D, "&bKim Cương x5", "&bDiamond x5", (p, en) -> give(p, new ItemStack(Material.DIAMOND, 5)));
        reg("rew_t_08", GuildRank.D, "&6Que Quỷ Lửa x8", "&6Blaze Rod x8", (p, en) -> give(p, new ItemStack(Material.BLAZE_ROD, 8)));
        reg("rew_t_09", GuildRank.D, "&fPháo Hoa Tên Lửa x32", "&fFirework Rockets x32", (p, en) -> give(p, new ItemStack(Material.FIREWORK_ROCKET, 32)));
        reg("rew_t_10", GuildRank.C, "&bKim Cương x12", "&bDiamond x12", (p, en) -> give(p, new ItemStack(Material.DIAMOND, 12)));
        reg("rew_t_11", GuildRank.C, "&dMảnh Thạch Anh Tím x24", "&dAmethyst Shard x24", (p, en) -> give(p, new ItemStack(Material.AMETHYST_SHARD, 24)));
        reg("rew_t_12", GuildRank.B, "&eVật Tổ Bất Tử x1", "&eTotem of Undying x1", (p, en) -> give(p, new ItemStack(Material.TOTEM_OF_UNDYING, 1)));
        reg("rew_t_13", GuildRank.B, "&dTáo Vàng Phù Phép x1", "&dEnchanted Golden Apple x1", (p, en) -> give(p, new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 1)));
        reg("rew_t_14", GuildRank.B, "&5Vỏ Shulker x2", "&5Shulker Shell x2", (p, en) -> give(p, new ItemStack(Material.SHULKER_SHELL, 2)));
        reg("rew_t_15", GuildRank.A, "&bTrái Tim Biển Cả x1", "&bHeart of the Sea x1", (p, en) -> give(p, new ItemStack(Material.HEART_OF_THE_SEA, 1)));
        reg("rew_t_16", GuildRank.A, "&8Phôi Netherite x1", "&8Netherite Ingot x1", (p, en) -> give(p, new ItemStack(Material.NETHERITE_INGOT, 1)));
        reg("rew_t_17", GuildRank.S, "&8Phôi Netherite x2 & &dTáo Vàng Phù Phép", "&8Netherite Ingot x2 & &dEnchanted Gapple", (p, en) -> { give(p, new ItemStack(Material.NETHERITE_INGOT, 2)); give(p, new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 1)); });
        reg("rew_t_18", GuildRank.C, "&dSách Phù Phép: Unbreaking III", "&dEnchanted Book: Unbreaking III", (p, en) -> give(p, createEnchantedBook("unbreaking", 3)));
        reg("rew_t_19", GuildRank.C, "&dSách Phù Phép: Efficiency V", "&dEnchanted Book: Efficiency V", (p, en) -> give(p, createEnchantedBook("efficiency", 5)));
        reg("rew_t_20", GuildRank.B, "&dSách Phù Phép: Fortune III", "&dEnchanted Book: Fortune III", (p, en) -> give(p, createEnchantedBook("fortune", 3)));
        reg("rew_t_21", GuildRank.A, "&dSách Phù Phép: Sharpness V", "&dEnchanted Book: Sharpness V", (p, en) -> give(p, createEnchantedBook("sharpness", 5)));
        reg("rew_t_22", GuildRank.A, "&dSách Phù Phép: Mending I", "&dEnchanted Book: Mending I", (p, en) -> give(p, createEnchantedBook("mending", 1)));
    }

    public GuildReward getById(String id) { return rewards.get(id); }
    public int size() { return rewards.size(); }

    public GuildReward rollRewardForRank(GuildRank rank) {
        GuildRank r = rank == null ? GuildRank.F : rank;
        List<GuildReward> standardPool = new ArrayList<>();
        List<GuildReward> jackpotPool = new ArrayList<>();
        for (GuildReward rew : rewards.values()) {
            int tier = rew.getMinRank().getTier();
            if (tier > r.getTier() || tier < Math.max(0, r.getTier() - 2)) {
                continue;
            }
            // High-tier gear/relics/netherite/totem go into jackpot pool (20% roll weight)
            boolean isJackpot = tier >= GuildRank.B.getTier()
                    && (rew.getId().startsWith("rew_g_") || rew.getId().equals("rew_r_07")
                    || rew.getId().equals("rew_r_08") || rew.getId().equals("rew_r_10")
                    || rew.getId().equals("rew_r_11") || rew.getId().equals("rew_t_12")
                    || rew.getId().equals("rew_t_13") || rew.getId().equals("rew_t_16")
                    || rew.getId().equals("rew_t_17"));
            if (isJackpot) {
                jackpotPool.add(rew);
            } else {
                standardPool.add(rew);
            }
        }
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        if (!jackpotPool.isEmpty() && rng.nextDouble() < 0.20) {
            return jackpotPool.get(rng.nextInt(jackpotPool.size()));
        }
        if (!standardPool.isEmpty()) {
            return standardPool.get(rng.nextInt(standardPool.size()));
        }
        List<GuildReward> fallback = new ArrayList<>(rewards.values());
        return fallback.get(rng.nextInt(fallback.size()));
    }
}
