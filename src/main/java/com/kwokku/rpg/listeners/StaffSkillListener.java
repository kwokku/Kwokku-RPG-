package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.SpellBookType;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;

import java.util.Optional;

public final class StaffSkillListener implements Listener {

    private final KwokkuRPG plugin;

    public StaffSkillListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onCastSpell(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        Player player = event.getPlayer();
        ItemStack hand = player.getInventory().getItemInMainHand();
        String itemType = plugin.getWeaponManager().getItemType(hand);
        if (itemType == null) {
            return;
        }

        Optional<SpellBookType> spellOpt;
        double staffMultiplier = 1.0;
        if ("STAFF".equals(itemType)) {
            spellOpt = plugin.getWeaponManager().getStaffSpell(hand);
            double elemBonus = 1.0 + (plugin.getPlayerDataManager().getHeldStaffMagicBonusPercent(player) / 100.0);
            staffMultiplier = 1.25 * plugin.getWeaponManager().getRarity(hand).getStatMultiplier() * elemBonus;
        } else if ("SPELLBOOK".equals(itemType)) {
            spellOpt = plugin.getWeaponManager().getSpellBook(hand);
        } else {
            return;
        }

        if (spellOpt.isEmpty()) {
            return;
        }

        event.setCancelled(true);
        SpellBookType spell = spellOpt.get();
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();
        String cdKey = "spell_" + spell.getId();

        if (plugin.getCooldownManager().isOnCooldown(player.getUniqueId(), cdKey)) {
            double rem = plugin.getCooldownManager().getRemainingSeconds(player.getUniqueId(), cdKey);
            player.sendActionBar(ColorUtil.toComponent(String.format(en
                    ? "&cSpell CD: &e%.1fs"
                    : "&cPhép đang hồi: &e%.1fs", rem)));
            return;
        }

        if (!plugin.getManaManager().consumeMana(player, spell.getManaCost())) {
            return;
        }

        double cdr = plugin.getPlayerDataManager().getCooldownReductionRatio(profile, false);
        plugin.getCooldownManager().setCooldown(player.getUniqueId(), cdKey, Math.max(1.5, spell.getCooldownSeconds() * (1.0 - cdr)));

        double power = spell.getBasePower() * staffMultiplier * plugin.getPlayerDataManager().getSkillDamageMultiplier(profile);
        plugin.getGuildManager().onProgress(player, com.kwokku.rpg.models.GuildQuestType.SKILL_COMBAT, "CAST_SPELL", 1);
        Location targetLoc = findLookTargetLocation(player, 24);

        switch (spell) {
            case CURVED_FIREBALL -> plugin.getSkillEffectEngine().castCurvedFireball(player, targetLoc, power, false);
            case METEOR -> plugin.getSkillEffectEngine().castMeteorShower(player, targetLoc, power * 0.65, false);
            case CHAIN_LIGHTNING -> {
                LivingEntity first = findTargetMobInSight(player, 20.0);
                if (first == null) {
                    player.sendActionBar(ColorUtil.toComponent(en ? "&eNo enemy in sight for Chain Lightning!" : "&eKhông có quái nào trong tầm ngắm Tia Sét!"));
                    return;
                }
                plugin.getSkillEffectEngine().castChainLightning(player, player.getEyeLocation(), first, power, false);
            }
            case TORNADO -> plugin.getSkillEffectEngine().castTornadoVortex(
                    player,
                    player.getLocation().clone().add(player.getLocation().getDirection().setY(0).normalize().multiply(2.0)),
                    player.getLocation().getDirection(),
                    power,
                    false
            );
            case FREEZE -> plugin.getSkillEffectEngine().castFrostNova(player, player.getLocation(), power, false);
            case HEALING -> plugin.getSkillEffectEngine().castHealingAura(player, Math.max(4.0, spell.getBasePower()));
        }
    }

    private Location findLookTargetLocation(Player player, int maxRange) {
        Block block = player.getTargetBlockExact(maxRange);
        if (block != null) {
            return block.getLocation().add(0.5, 1.0, 0.5);
        }
        return player.getEyeLocation().add(player.getEyeLocation().getDirection().normalize().multiply(14.0));
    }

    private LivingEntity findTargetMobInSight(Player player, double maxRange) {
        RayTraceResult ray = player.getWorld().rayTraceEntities(
                player.getEyeLocation(),
                player.getEyeLocation().getDirection(),
                maxRange,
                1.2,
                e -> e instanceof LivingEntity && !(e instanceof Player) && !e.isDead()
        );
        if (ray != null && ray.getHitEntity() instanceof LivingEntity living) {
            return living;
        }
        LivingEntity nearest = null;
        double bestSq = 14.0 * 14.0;
        for (Entity e : player.getNearbyEntities(14.0, 8.0, 14.0)) {
            if (e instanceof LivingEntity living && !(living instanceof Player) && !living.isDead()) {
                double dSq = living.getLocation().distanceSquared(player.getLocation());
                if (dSq < bestSq) {
                    bestSq = dSq;
                    nearest = living;
                }
            }
        }
        return nearest;
    }
}
