package com.kwokku.rpg.utils;

import com.kwokku.rpg.KwokkuRPG;
import org.bukkit.NamespacedKey;

public final class ItemKeys {

    public final NamespacedKey itemType;
    public final NamespacedKey rarity;
    public final NamespacedKey enhanceLevel;
    public final NamespacedKey baseDamage;
    public final NamespacedKey skillDamage;
    public final NamespacedKey swordBonusHp;
    public final NamespacedKey swordBonusDmgPct;
    public final NamespacedKey currencyType;
    public final NamespacedKey consumableType;
    public final NamespacedKey bowType;
    public final NamespacedKey spellBookType;
    public final NamespacedKey staffSpell;
    public final NamespacedKey staffElementId;
    public final NamespacedKey swordSkillBookType;
    public final NamespacedKey swordSkill;
    public final NamespacedKey ringId;
    public final NamespacedKey ringBonusType;
    public final NamespacedKey ringBonusValue;
    public final NamespacedKey mobRole;
    public final NamespacedKey mobTier;
    public final NamespacedKey bossPhase;
    public final NamespacedKey shopOfferId;

    // v2.6.0 legacy compatibility & dungeon/world keys
    public final NamespacedKey legacyGearType;
    public final NamespacedKey legacyConsumableId;
    public final NamespacedKey legacyElementalBowId;
    public final NamespacedKey legacyStaffId;
    public final NamespacedKey legacySpellBookId;
    public final NamespacedKey legacyInscribedSpell;
    public final NamespacedKey legacySwordSkill1;
    public final NamespacedKey legacySwordSkillBook;
    public final NamespacedKey crystalPillar;
    public final NamespacedKey wildMobLevel;
    public final NamespacedKey tempFallingBlock;

    // v2.8.0 Adventurer Guild keys
    public final NamespacedKey guildCardOwner;
    public final NamespacedKey guildCrateTier;
    public final NamespacedKey guildNpc;
    public final NamespacedKey guildQuestId;
    public final NamespacedKey emergencyBounty;

    public ItemKeys(KwokkuRPG plugin) {
        this.itemType = new NamespacedKey(plugin, "rpg_item_type");
        this.rarity = new NamespacedKey(plugin, "rpg_rarity");
        this.enhanceLevel = new NamespacedKey(plugin, "rpg_enhance_level");
        this.baseDamage = new NamespacedKey(plugin, "rpg_base_damage");
        this.skillDamage = new NamespacedKey(plugin, "rpg_skill_damage");
        this.swordBonusHp = new NamespacedKey(plugin, "rpg_sword_bonus_hp");
        this.swordBonusDmgPct = new NamespacedKey(plugin, "rpg_sword_bonus_dmg_pct");
        this.currencyType = new NamespacedKey(plugin, "rpg_currency");
        this.consumableType = new NamespacedKey(plugin, "rpg_consumable");
        this.bowType = new NamespacedKey(plugin, "rpg_bow_type");
        this.spellBookType = new NamespacedKey(plugin, "rpg_spellbook");
        this.staffSpell = new NamespacedKey(plugin, "rpg_staff_spell");
        this.staffElementId = new NamespacedKey(plugin, "rpg_staff_element");
        this.swordSkillBookType = new NamespacedKey(plugin, "rpg_sword_skill_book");
        this.swordSkill = new NamespacedKey(plugin, "rpg_sword_skill");
        this.ringId = new NamespacedKey(plugin, "rpg_ring_id");
        this.ringBonusType = new NamespacedKey(plugin, "rpg_ring_bonus_type");
        this.ringBonusValue = new NamespacedKey(plugin, "rpg_ring_bonus_value");
        this.mobRole = new NamespacedKey(plugin, "rpg_mob_role");
        this.mobTier = new NamespacedKey(plugin, "rpg_mob_tier");
        this.bossPhase = new NamespacedKey(plugin, "rpg_boss_phase");
        this.shopOfferId = new NamespacedKey(plugin, "rpg_shop_offer_id");

        this.legacyGearType = new NamespacedKey(plugin, "rpg_gear_type");
        this.legacyConsumableId = new NamespacedKey(plugin, "rpg_consumable_id");
        this.legacyElementalBowId = new NamespacedKey(plugin, "elemental_bow_id");
        this.legacyStaffId = new NamespacedKey(plugin, "rpg_staff_id");
        this.legacySpellBookId = new NamespacedKey(plugin, "rpg_spellbook_id");
        this.legacyInscribedSpell = new NamespacedKey(plugin, "staff_inscribed_spell");
        this.legacySwordSkill1 = new NamespacedKey(plugin, "sword_skill_1");
        this.legacySwordSkillBook = new NamespacedKey(plugin, "sword_skill_book");
        this.crystalPillar = new NamespacedKey(plugin, "rpg_crystal_pillar");
        this.wildMobLevel = new NamespacedKey(plugin, "rpg_wild_mob_level");
        this.tempFallingBlock = new NamespacedKey(plugin, "kwokku_temp_falling_block");

        this.guildCardOwner = new NamespacedKey(plugin, "guild_card_owner");
        this.guildCrateTier = new NamespacedKey(plugin, "guild_crate_tier");
        this.guildNpc = new NamespacedKey(plugin, "guild_npc");
        this.guildQuestId = new NamespacedKey(plugin, "guild_quest_id");
        this.emergencyBounty = new NamespacedKey(plugin, "guild_emergency_bounty");
    }
}
