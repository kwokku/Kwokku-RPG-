package com.kwokku.rpg.utils;

import com.kwokku.rpg.KwokkuRPG;
import org.bukkit.NamespacedKey;

public final class ItemKeys {

    public final NamespacedKey itemType;
    public final NamespacedKey rarity;
    public final NamespacedKey enhanceLevel;
    public final NamespacedKey baseDamage;
    public final NamespacedKey skillDamage;
    public final NamespacedKey currencyType;
    public final NamespacedKey consumableType;
    public final NamespacedKey bowType;
    public final NamespacedKey spellBookType;
    public final NamespacedKey staffSpell;
    public final NamespacedKey swordSkillBookType;
    public final NamespacedKey swordSkill;
    public final NamespacedKey ringId;
    public final NamespacedKey ringBonusType;
    public final NamespacedKey ringBonusValue;
    public final NamespacedKey mobRole;
    public final NamespacedKey mobTier;
    public final NamespacedKey bossPhase;
    public final NamespacedKey shopOfferId;

    public ItemKeys(KwokkuRPG plugin) {
        this.itemType = new NamespacedKey(plugin, "rpg_item_type");
        this.rarity = new NamespacedKey(plugin, "rpg_rarity");
        this.enhanceLevel = new NamespacedKey(plugin, "rpg_enhance_level");
        this.baseDamage = new NamespacedKey(plugin, "rpg_base_damage");
        this.skillDamage = new NamespacedKey(plugin, "rpg_skill_damage");
        this.currencyType = new NamespacedKey(plugin, "rpg_currency");
        this.consumableType = new NamespacedKey(plugin, "rpg_consumable");
        this.bowType = new NamespacedKey(plugin, "rpg_bow_type");
        this.spellBookType = new NamespacedKey(plugin, "rpg_spellbook");
        this.staffSpell = new NamespacedKey(plugin, "rpg_staff_spell");
        this.swordSkillBookType = new NamespacedKey(plugin, "rpg_sword_skill_book");
        this.swordSkill = new NamespacedKey(plugin, "rpg_sword_skill");
        this.ringId = new NamespacedKey(plugin, "rpg_ring_id");
        this.ringBonusType = new NamespacedKey(plugin, "rpg_ring_bonus_type");
        this.ringBonusValue = new NamespacedKey(plugin, "rpg_ring_bonus_value");
        this.mobRole = new NamespacedKey(plugin, "rpg_mob_role");
        this.mobTier = new NamespacedKey(plugin, "rpg_mob_tier");
        this.bossPhase = new NamespacedKey(plugin, "rpg_boss_phase");
        this.shopOfferId = new NamespacedKey(plugin, "rpg_shop_offer_id");
    }
}
