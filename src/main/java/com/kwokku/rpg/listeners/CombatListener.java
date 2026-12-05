package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.GuildQuestType;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.concurrent.ThreadLocalRandom;

public final class CombatListener implements Listener {

    private final KwokkuRPG plugin;

    public CombatListener(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        Player attacker = null;
        boolean isBow = false;
        Entity damager = event.getDamager();
        if (damager instanceof Player p) {
            attacker = p;
        } else if (damager instanceof Projectile proj && proj.getShooter() instanceof Player p) {
            attacker = p;
            isBow = true;
        }

        if (attacker != null && event.getEntity() instanceof LivingEntity target) {
            PlayerProfile profile = plugin.getPlayerDataManager().getProfile(attacker);
            double damage = event.getDamage();
            if (!isBow) {
                ItemStack hand = attacker.getInventory().getItemInMainHand();
                if (hand.hasItemMeta()) {
                    Double rpgBase = hand.getItemMeta().getPersistentDataContainer()
                            .get(plugin.getKeys().baseDamage, PersistentDataType.DOUBLE);
                    if (rpgBase != null && rpgBase > 0) {
                        damage = rpgBase;
                    }
                    double swordBonusPct = plugin.getWeaponManager().getSwordBonusDmgPercent(hand);
                    if (swordBonusPct > 0.0) {
                        damage *= (1.0 + swordBonusPct / 100.0);
                    }
                }
            }
            damage *= plugin.getPlayerDataManager().getDamageMultiplier(profile, isBow);

            if (plugin.getPortalManager().shouldReduceBossDamage(target)) {
                damage *= 0.10;
                boolean en = profile.isEnglish();
                attacker.sendActionBar(ColorUtil.toComponent(en
                        ? "&d💎 Crystal Shield active (-90% DMG)! Destroy the Crystal Pillars!"
                        : "&d💎 Lá chắn Trụ Tinh Thể (-90% ST)! Hãy đập vỡ 3 trụ quanh sân!"));
            }

            event.setDamage(damage);
            plugin.getPortalManager().recordBossDamage(attacker, target, damage);
        }

        if (event.getEntity() instanceof Player victim) {
            PlayerProfile profile = plugin.getPlayerDataManager().getProfile(victim);
            double reduction = plugin.getPlayerDataManager().getDefenseReductionRatio(profile);
            double reduced = Math.max(0.5, event.getDamage() * (1.0 - reduction));
            event.setDamage(reduced);
            plugin.getPlayerDataManager().tryTriggerGuardianPendant(victim, reduced);
        }

        if (event.getEntity() instanceof LivingEntity living) {
            String role = plugin.getMobManager().getMobRole(living);
            if ("BOSS".equals(role) && plugin.getMobManager().getMobTier(living) == PortalTier.TIER_5) {
                Integer phase = living.getPersistentDataContainer().get(plugin.getKeys().bossPhase, PersistentDataType.INTEGER);
                double maxHp = CompatUtil.getMaxHealth(living);
                if ((phase == null || phase < 2) && (living.getHealth() - event.getFinalDamage()) <= maxHp * 0.5) {
                    var center = plugin.getDungeonArenaManager().getBossArenaCenter();
                    plugin.getSkillEffectEngine().announceBossPhase2(living, center != null ? center : living.getLocation());
                }
            }
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity mob = event.getEntity();
        Player killer = mob.getKiller();
        String role = plugin.getMobManager().getMobRole(mob);

        if (plugin.getGuildManager().handleEmergencyBossDeath(mob, killer)) {
            return;
        }

        if ("BOSS".equals(role)) {
            plugin.getMobManager().stopBossAi(mob.getUniqueId());
            plugin.getSkillEffectEngine().detachBossVisuals(mob.getUniqueId());
        }

        if (killer != null) {
            PlayerProfile profile = plugin.getPlayerDataManager().getProfile(killer);
            boolean en = profile.isEnglish();
            double luck = plugin.getPlayerDataManager().getLuckMultiplier(profile);

            plugin.getPlayerDataManager().onMobKilledByPlayer(killer);

            if ("BOSS".equals(role)) {
                PortalTier tier = plugin.getMobManager().getMobTier(mob);
                double base = plugin.getConfig().getDouble("leveling.portal-boss-exp-base", 30.0);
                double perLvl = plugin.getConfig().getDouble("leveling.portal-boss-exp-per-level", 5.5);
                double mult = plugin.getConfig().getDouble("leveling.portal-boss-exp-multiplier", 1.30);
                double exp = (base + tier.getDifficultyLevel() * perLvl) * mult;
                plugin.getPlayerDataManager().addExp(killer, exp);
                plugin.getLootManager().dropBossLoot(mob.getLocation(), tier, luck, en);
                plugin.getGuildManager().onProgress(killer, GuildQuestType.GATE_COMBAT, "GATE_BOSS", 1);
                if (tier == PortalTier.TIER_5) {
                    plugin.getGuildManager().onProgress(killer, GuildQuestType.GATE_COMBAT, "TIER5_BOSS", 1);
                }
            } else if ("ELITE".equals(role)) {
                PortalTier tier = plugin.getMobManager().getMobTier(mob);
                double base = plugin.getConfig().getDouble("leveling.portal-elite-exp-base", 18.0);
                double perLvl = plugin.getConfig().getDouble("leveling.portal-elite-exp-per-level", 2.5);
                plugin.getPlayerDataManager().addExp(killer, base + tier.getDifficultyLevel() * perLvl);
                plugin.getLootManager().dropEliteLoot(mob.getLocation(), tier, luck, en);
                profile.setMobKillQuestProgress(profile.getMobKillQuestProgress() + 1);
                plugin.getGuildManager().onProgress(killer, GuildQuestType.GATE_COMBAT, "GATE_ELITE", 1);
                plugin.getGuildManager().onProgress(killer, GuildQuestType.KILL_MOB, mob.getType().name(), 1);
            } else if (mob instanceof Monster || mob.getType().name().equals("SLIME") || mob.getType().name().equals("MAGMA_CUBE") || mob.getType().name().equals("GHAST") || mob.getType().name().equals("PHANTOM") || mob.getType().name().equals("HOGLIN")) {
                double minExp = plugin.getConfig().getDouble("leveling.wild-mob-exp-min", 0.1);
                double maxExp = plugin.getConfig().getDouble("leveling.wild-mob-exp-max", 0.3);
                double exp = ThreadLocalRandom.current().nextDouble(minExp, Math.max(minExp + 0.01, maxExp));
                plugin.getPlayerDataManager().addExp(killer, exp);
                plugin.getLootManager().dropWildLoot(mob.getLocation(), luck, en);
                profile.setMobKillQuestProgress(profile.getMobKillQuestProgress() + 1);
                plugin.getGuildManager().onProgress(killer, GuildQuestType.KILL_MOB, mob.getType().name(), 1);
                plugin.getGuildManager().onProgress(killer, GuildQuestType.KILL_MOB, "ANY_WILD", 1);
                Integer wildLv = mob.getPersistentDataContainer().get(plugin.getKeys().wildMobLevel, PersistentDataType.INTEGER);
                if (wildLv != null && wildLv >= 8) {
                    plugin.getGuildManager().onProgress(killer, GuildQuestType.SKILL_COMBAT, "HIGH_WILD", 1);
                }
            }
        }

        if ("BOSS".equals(role) || "ELITE".equals(role)) {
            plugin.getPortalManager().handleEntityDeath(mob, killer);
        }
    }
}
