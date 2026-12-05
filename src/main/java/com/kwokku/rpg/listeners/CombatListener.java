package com.kwokku.rpg.listeners;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.GuildQuestType;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class CombatListener implements Listener {

    private final KwokkuRPG plugin;
    private final Map<UUID, Long> wildSkillCooldowns = new ConcurrentHashMap<>();
    private final Set<UUID> applyingWildSkill = ConcurrentHashMap.newKeySet();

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

            // Reactive wild mob counter-skill when player engages a higher-level vanilla hostile mob
            if (isWildHostile(target) && !applyingWildSkill.contains(attacker.getUniqueId())) {
                Integer wildLv = target.getPersistentDataContainer().get(plugin.getKeys().wildMobLevel, PersistentDataType.INTEGER);
                if (wildLv != null && wildLv >= 8) {
                    tryTriggerWildMobSkill(target, attacker, wildLv, true);
                }
            }
        }

        if (event.getEntity() instanceof Player victim) {
            // Scale ranged/explosion/non-attribute wild mob damage by mob level
            LivingEntity wildAttacker = resolveWildMobDamager(damager);
            if (wildAttacker != null && !applyingWildSkill.contains(victim.getUniqueId())) {
                Integer wildLv = wildAttacker.getPersistentDataContainer().get(plugin.getKeys().wildMobLevel, PersistentDataType.INTEGER);
                if (wildLv != null && wildLv > 1) {
                    if (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) {
                        double expMult = Math.min(2.0, 1.0 + (wildLv - 1) * 0.025);
                        event.setDamage(event.getDamage() * expMult);
                    } else if (damager instanceof Projectile || !hasBaseAttackAttribute(wildAttacker)) {
                        event.setDamage(event.getDamage() * MobSpawnListener.getWildDamageMultiplier(wildLv));
                    }
                }
            }

            PlayerProfile profile = plugin.getPlayerDataManager().getProfile(victim);
            double reduction = plugin.getPlayerDataManager().getDefenseReductionRatio(profile);
            double reduced = Math.max(0.5, event.getDamage() * (1.0 - reduction));
            event.setDamage(reduced);
            plugin.getPlayerDataManager().tryTriggerGuardianPendant(victim, reduced);

            // Trigger wild vanilla mob custom skill on attack
            if (wildAttacker != null && !applyingWildSkill.contains(victim.getUniqueId())) {
                Integer wildLv = wildAttacker.getPersistentDataContainer().get(plugin.getKeys().wildMobLevel, PersistentDataType.INTEGER);
                if (wildLv != null && wildLv >= 5) {
                    tryTriggerWildMobSkill(wildAttacker, victim, wildLv, false);
                }
            }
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

    private boolean isWildHostile(LivingEntity entity) {
        if (entity == null || !entity.isValid() || entity.isDead()) {
            return false;
        }
        if (plugin.getMobManager().getMobRole(entity) != null) {
            return false;
        }
        if (entity.getPersistentDataContainer().has(plugin.getKeys().emergencyBounty, PersistentDataType.BYTE)) {
            return false;
        }
        return entity.getPersistentDataContainer().has(plugin.getKeys().wildMobLevel, PersistentDataType.INTEGER);
    }

    private LivingEntity resolveWildMobDamager(Entity damager) {
        LivingEntity candidate = null;
        if (damager instanceof LivingEntity living && !(living instanceof Player)) {
            candidate = living;
        } else if (damager instanceof Projectile proj && proj.getShooter() instanceof LivingEntity living && !(living instanceof Player)) {
            candidate = living;
        }
        return isWildHostile(candidate) ? candidate : null;
    }

    private boolean hasBaseAttackAttribute(LivingEntity mob) {
        Attribute atk = CompatUtil.attackDamageAttribute();
        if (atk == null) {
            return false;
        }
        AttributeInstance inst = mob.getAttribute(atk);
        return inst != null && inst.getBaseValue() > 0.0;
    }

    private void tryTriggerWildMobSkill(LivingEntity mob, Player target, int level, boolean reactive) {
        if (mob == null || !mob.isValid() || mob.isDead() || target == null || !target.isOnline() || target.isDead()) {
            return;
        }
        if (!mob.getWorld().equals(target.getWorld()) || mob.getLocation().distanceSquared(target.getLocation()) > 256.0) {
            return;
        }

        long now = System.currentTimeMillis();
        long readyAt = wildSkillCooldowns.getOrDefault(mob.getUniqueId(), 0L);
        if (now < readyAt) {
            return;
        }

        // Higher-level mobs trigger skills more reliably and with shorter cooldowns
        double chance = Math.min(0.70, 0.22 + (level - 5) * 0.011);
        if (reactive) {
            chance *= 0.60;
        }
        if (ThreadLocalRandom.current().nextDouble() > chance) {
            return;
        }

        long cdMillis = Math.max(5200L, 9500L - level * 85L);
        wildSkillCooldowns.put(mob.getUniqueId(), now + cdMillis);
        if (wildSkillCooldowns.size() > 600) {
            wildSkillCooldowns.entrySet().removeIf(e -> e.getValue() < now);
        }

        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(target);
        boolean en = profile.isEnglish();
        double skillBonusDmg = 1.5 + level * 0.16;
        EntityType type = mob.getType();
        World world = mob.getWorld();

        applyingWildSkill.add(target.getUniqueId());
        try {
            switch (type) {
                case ZOMBIE, HUSK, DROWNED, ZOMBIFIED_PIGLIN, ZOMBIE_VILLAGER -> {
                    Vector lunge = target.getLocation().toVector().subtract(mob.getLocation().toVector());
                    if (lunge.lengthSquared() > 0.01) {
                        lunge.normalize().multiply(0.55).setY(0.22);
                        mob.setVelocity(lunge);
                    }
                    world.spawnParticle(Particle.CRIT, target.getLocation().add(0, 1.0, 0), 12, 0.35, 0.4, 0.35, 0.08);
                    world.playSound(mob.getLocation(), Sound.ENTITY_ZOMBIE_ATTACK_IRON_DOOR, 0.65f, 1.1f);
                    if (type == EntityType.HUSK) {
                        applyPotion(target, "hunger", 80 + level * 2, level >= 20 ? 1 : 0);
                    } else if (type == EntityType.DROWNED) {
                        applyPotion(target, "mining_fatigue", 60 + level, 0);
                    } else {
                        applyPotion(target, "slowness", 40 + level, 0);
                    }
                    if (level >= 15) {
                        applyWildSkillDamage(mob, target, profile, skillBonusDmg);
                        Vector kb = target.getLocation().toVector().subtract(mob.getLocation().toVector());
                        if (kb.lengthSquared() > 0.01) {
                            target.setVelocity(kb.normalize().multiply(0.55).setY(0.28));
                        }
                        sendSkillWarn(target, en, "&c⚔ [Lv." + level + "] Undead Slam!", "&c⚔ [Lv." + level + "] Vồ Đập Xác Sống!");
                    }
                }
                case SKELETON, STRAY, BOGGED -> {
                    int extraArrows = level >= 20 ? 2 : 1;
                    Vector baseDir = target.getEyeLocation().toVector().subtract(mob.getEyeLocation().toVector());
                    if (baseDir.lengthSquared() > 0.01) {
                        baseDir.normalize();
                        for (int i = 0; i < extraArrows; i++) {
                            double spread = (i == 0 ? 0.10 : -0.10);
                            Vector dir = baseDir.clone().add(new Vector(spread, 0.04, -spread)).normalize();
                            Arrow arrow = mob.launchProjectile(Arrow.class, dir.multiply(1.65));
                            arrow.setPickupStatus(Arrow.PickupStatus.DISALLOWED);
                        }
                    }
                    world.playSound(mob.getLocation(), Sound.ENTITY_SKELETON_SHOOT, 0.9f, 1.35f);
                    if (type == EntityType.STRAY) {
                        applyPotion(target, "slowness", 60 + level, 1);
                        world.spawnParticle(Particle.SNOWFLAKE, target.getLocation().add(0, 1.0, 0), 14, 0.4, 0.5, 0.4, 0.04);
                        sendSkillWarn(target, en, "&b❄ [Lv." + level + "] Frost Volley!", "&b❄ [Lv." + level + "] Mưa Tiễn Băng Giá!");
                    } else if (type == EntityType.BOGGED) {
                        applyPotion(target, "poison", 60 + level, level >= 25 ? 1 : 0);
                        world.spawnParticle(Particle.ITEM_SLIME, target.getLocation().add(0, 1.0, 0), 12, 0.4, 0.4, 0.4, 0.05);
                        sendSkillWarn(target, en, "&2☠ [Lv." + level + "] Venom Volley!", "&2☠ [Lv." + level + "] Loạt Tiễn Độc!");
                    } else {
                        world.spawnParticle(Particle.CRIT, mob.getEyeLocation(), 10, 0.3, 0.3, 0.3, 0.08);
                        sendSkillWarn(target, en, "&e🏹 [Lv." + level + "] Rapid Shot!", "&e🏹 [Lv." + level + "] Liên Hoàn Tiễn!");
                    }
                }
                case CREEPER -> {
                    if (level >= 8) {
                        Vector surge = target.getLocation().toVector().subtract(mob.getLocation().toVector());
                        if (surge.lengthSquared() > 0.01) {
                            mob.setVelocity(surge.normalize().multiply(0.65).setY(0.24));
                        }
                        applyPotion(mob, "speed", 50, level >= 25 ? 1 : 0);
                        world.spawnParticle(Particle.ELECTRIC_SPARK, mob.getLocation().add(0, 1.0, 0), 18, 0.5, 0.6, 0.5, 0.12);
                        world.playSound(mob.getLocation(), Sound.ENTITY_CREEPER_PRIMED, 0.8f, 1.4f);
                        if (mob.getLocation().distanceSquared(target.getLocation()) <= 16.0) {
                            applyWildSkillDamage(mob, target, profile, skillBonusDmg * 0.85);
                        }
                        sendSkillWarn(target, en, "&a⚡ [Lv." + level + "] Static Surge!", "&a⚡ [Lv." + level + "] Xung Điện Tích Năng!");
                    }
                }
                case SPIDER, CAVE_SPIDER -> {
                    Vector pounce = target.getLocation().toVector().subtract(mob.getLocation().toVector());
                    if (pounce.lengthSquared() > 0.01) {
                        mob.setVelocity(pounce.normalize().multiply(0.75).setY(0.32));
                    }
                    applyPotion(target, "slowness", 50 + level, level >= 20 ? 2 : 1);
                    if (type == EntityType.CAVE_SPIDER || level >= 12) {
                        applyPotion(target, "poison", 55 + level, level >= 30 ? 1 : 0);
                    }
                    world.spawnParticle(Particle.CLOUD, target.getLocation().add(0, 0.8, 0), 14, 0.45, 0.35, 0.45, 0.04);
                    world.playSound(target.getLocation(), Sound.ENTITY_SPIDER_AMBIENT, 0.9f, 1.4f);
                    applyWildSkillDamage(mob, target, profile, skillBonusDmg * 0.75);
                    sendSkillWarn(target, en, "&7🕸 [Lv." + level + "] Web Snare!", "&7🕸 [Lv." + level + "] Bắn Tơ Trói Chân!");
                }
                case ENDERMAN -> {
                    Location behind = target.getLocation().clone()
                            .subtract(target.getLocation().getDirection().setY(0).normalize().multiply(2.0));
                    behind.setY(target.getLocation().getY());
                    if (behind.getBlock().isPassable() && behind.clone().add(0, 1, 0).getBlock().isPassable()) {
                        mob.teleport(behind);
                    }
                    world.spawnParticle(Particle.PORTAL, target.getLocation().add(0, 1.0, 0), 25, 0.5, 0.7, 0.5, 0.25);
                    world.playSound(target.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 0.9f, 1.1f);
                    applyWildSkillDamage(mob, target, profile, skillBonusDmg * 1.15);
                    if (level >= 15) {
                        applyPotion(target, "blindness", 35, 0);
                    }
                    sendSkillWarn(target, en, "&5✦ [Lv." + level + "] Void Blink Strike!", "&5✦ [Lv." + level + "] Chớp Biến Hư Không!");
                }
                case WITCH -> {
                    world.spawnParticle(Particle.WITCH, target.getLocation().add(0, 1.1, 0), 22, 0.6, 0.6, 0.6, 0.08);
                    world.playSound(target.getLocation(), Sound.ENTITY_WITCH_CELEBRATE, 0.85f, 1.2f);
                    applyPotion(target, "weakness", 80 + level * 2, level >= 25 ? 1 : 0);
                    applyPotion(target, "poison", 60 + level, 0);
                    applyWildSkillDamage(mob, target, profile, skillBonusDmg);
                    sendSkillWarn(target, en, "&d☠ [Lv." + level + "] Dark Hex Curse!", "&d☠ [Lv." + level + "] Lời Nguyền Hắc Ám!");
                }
                case PILLAGER, VINDICATOR, EVOKER, RAVAGER, PIGLIN, PIGLIN_BRUTE -> {
                    if (type == EntityType.PILLAGER && level >= 10) {
                        Vector dir = target.getEyeLocation().toVector().subtract(mob.getEyeLocation().toVector());
                        if (dir.lengthSquared() > 0.01) {
                            dir.normalize();
                            for (double offset : new double[]{-0.12, 0.12}) {
                                Arrow bolt = mob.launchProjectile(Arrow.class, dir.clone().add(new Vector(offset, 0.03, -offset)).normalize().multiply(1.85));
                                bolt.setPickupStatus(Arrow.PickupStatus.DISALLOWED);
                            }
                        }
                        world.playSound(mob.getLocation(), Sound.ITEM_CROSSBOW_SHOOT, 0.9f, 1.15f);
                        sendSkillWarn(target, en, "&6🏹 [Lv." + level + "] Triple Crossbow Burst!", "&6🏹 [Lv." + level + "] Nỏ Liên Thanh!");
                    } else {
                        world.spawnParticle(Particle.SWEEP_ATTACK, target.getLocation().add(0, 1.0, 0), 5, 0.4, 0.3, 0.4, 0.0);
                        world.playSound(mob.getLocation(), Sound.ENTITY_PLAYER_ATTACK_SWEEP, 0.9f, 0.85f);
                        applyWildSkillDamage(mob, target, profile, skillBonusDmg * 1.15);
                        applyPotion(target, "weakness", 60, 0);
                        sendSkillWarn(target, en, "&c⚔ [Lv." + level + "] Armor-Shatter Cleave!", "&c⚔ [Lv." + level + "] Trảm Phá Giáp!");
                    }
                }
                case BLAZE, GHAST -> {
                    for (int i = 0; i < 16; i++) {
                        double angle = (Math.PI * 2.0 * i) / 16.0;
                        world.spawnParticle(Particle.FLAME, target.getLocation().add(Math.cos(angle) * 1.5, 0.8, Math.sin(angle) * 1.5), 2, 0.05, 0.05, 0.05, 0.02);
                    }
                    world.playSound(target.getLocation(), Sound.ENTITY_BLAZE_SHOOT, 0.9f, 1.0f);
                    target.setFireTicks(Math.max(target.getFireTicks(), 60 + level * 2));
                    applyWildSkillDamage(mob, target, profile, skillBonusDmg);
                    sendSkillWarn(target, en, "&6🔥 [Lv." + level + "] Flame Nova!", "&6🔥 [Lv." + level + "] Vòng Lửa Thiêu Đốt!");
                }
                case WITHER_SKELETON -> {
                    world.spawnParticle(Particle.SOUL_FIRE_FLAME, target.getLocation().add(0, 1.0, 0), 18, 0.45, 0.5, 0.45, 0.06);
                    world.playSound(mob.getLocation(), Sound.ENTITY_WITHER_SKELETON_HURT, 0.85f, 0.75f);
                    applyPotion(target, "wither", 80 + level * 2, level >= 25 ? 1 : 0);
                    applyWildSkillDamage(mob, target, profile, skillBonusDmg * 1.2);
                    sendSkillWarn(target, en, "&8☠ [Lv." + level + "] Wither Cleave!", "&8☠ [Lv." + level + "] Hắc Kiếm Héo Úa!");
                }
                case PHANTOM -> {
                    world.spawnParticle(Particle.CLOUD, target.getLocation().add(0, 1.0, 0), 16, 0.4, 0.3, 0.4, 0.08);
                    world.playSound(mob.getLocation(), Sound.ENTITY_PHANTOM_BITE, 0.9f, 1.2f);
                    target.setVelocity(target.getVelocity().add(new Vector(0, 0.38, 0)));
                    applyWildSkillDamage(mob, target, profile, skillBonusDmg);
                    sendSkillWarn(target, en, "&3💨 [Lv." + level + "] Sky Dive Slash!", "&3💨 [Lv." + level + "] Lao Xé Gió!");
                }
                case SLIME, MAGMA_CUBE -> {
                    boolean magma = (type == EntityType.MAGMA_CUBE);
                    world.spawnParticle(magma ? Particle.FLAME : Particle.ITEM_SLIME, target.getLocation().add(0, 0.6, 0), 18, 0.5, 0.3, 0.5, 0.08);
                    world.playSound(mob.getLocation(), magma ? Sound.ENTITY_MAGMA_CUBE_SQUISH : Sound.ENTITY_SLIME_SQUISH, 0.9f, 0.9f);
                    if (magma) {
                        target.setFireTicks(Math.max(target.getFireTicks(), 50 + level));
                    } else {
                        applyPotion(target, "slowness", 50 + level, 1);
                    }
                    applyWildSkillDamage(mob, target, profile, skillBonusDmg * 0.85);
                    sendSkillWarn(target, en,
                            magma ? "&6🔥 [Lv." + level + "] Magma Slam!" : "&a🟢 [Lv." + level + "] Slime Shockwave!",
                            magma ? "&6🔥 [Lv." + level + "] Nảy Đập Dung Nham!" : "&a🟢 [Lv." + level + "] Nảy Đập Chấn Động!");
                }
                case HOGLIN, ZOGLIN -> {
                    world.spawnParticle(Particle.CRIT, target.getLocation().add(0, 0.9, 0), 16, 0.4, 0.4, 0.4, 0.1);
                    world.playSound(mob.getLocation(), Sound.ENTITY_HOGLIN_ATTACK, 0.9f, 0.9f);
                    Vector gore = target.getLocation().toVector().subtract(mob.getLocation().toVector());
                    if (gore.lengthSquared() > 0.01) {
                        target.setVelocity(gore.normalize().multiply(0.75).setY(0.55));
                    }
                    applyWildSkillDamage(mob, target, profile, skillBonusDmg * 1.1);
                    sendSkillWarn(target, en, "&c🐗 [Lv." + level + "] Frenzy Gore!", "&c🐗 [Lv." + level + "] Húc Điên Cuồng!");
                }
                case GUARDIAN, ELDER_GUARDIAN -> {
                    world.spawnParticle(Particle.BUBBLE_POP, target.getLocation().add(0, 1.0, 0), 20, 0.5, 0.5, 0.5, 0.1);
                    world.playSound(target.getLocation(), Sound.ENTITY_GUARDIAN_ATTACK, 0.9f, 1.1f);
                    applyWildSkillDamage(mob, target, profile, skillBonusDmg * 1.05);
                    sendSkillWarn(target, en, "&b🌊 [Lv." + level + "] Hydro Pulse!", "&b🌊 [Lv." + level + "] Tia Năng Lượng Nước!");
                }
                default -> {
                    world.spawnParticle(Particle.CRIT, target.getLocation().add(0, 1.0, 0), 12, 0.4, 0.4, 0.4, 0.08);
                    applyWildSkillDamage(mob, target, profile, skillBonusDmg * 0.8);
                }
            }
        } finally {
            applyingWildSkill.remove(target.getUniqueId());
        }
    }

    private void applyWildSkillDamage(LivingEntity mob, Player target, PlayerProfile profile, double rawDamage) {
        double reduction = plugin.getPlayerDataManager().getDefenseReductionRatio(profile);
        double finalDmg = Math.max(0.5, rawDamage * (1.0 - reduction));
        target.damage(finalDmg, mob);
    }

    private void applyPotion(LivingEntity entity, String key, int ticks, int amp) {
        PotionEffectType effect = CompatUtil.resolvePotionEffect(key);
        if (effect != null) {
            entity.addPotionEffect(new PotionEffect(effect, ticks, amp, true, true, true));
        }
    }

    private void sendSkillWarn(Player target, boolean en, String enMsg, String viMsg) {
        target.sendActionBar(ColorUtil.toComponent(en ? enMsg : viMsg));
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity mob = event.getEntity();
        wildSkillCooldowns.remove(mob.getUniqueId());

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
            } else if (MobSpawnListener.isVanillaHostileMob(mob)) {
                Integer wildLvObj = mob.getPersistentDataContainer().get(plugin.getKeys().wildMobLevel, PersistentDataType.INTEGER);
                int wildLv = wildLvObj != null ? Math.max(1, wildLvObj) : 1;

                double baseExp = plugin.getConfig().getDouble("leveling.wild-mob-exp-base", 2.0);
                double perLvExp = plugin.getConfig().getDouble("leveling.wild-mob-exp-per-level", 0.75);
                double maxCap = plugin.getConfig().getDouble("leveling.wild-mob-exp-max-cap", 36.0);

                // Always keep wild mob EXP strictly below Portal Tier 1 Elite EXP so Portals stay top priority
                double portalTier1Elite = plugin.getConfig().getDouble("leveling.portal-elite-exp-base", 18.0)
                        + PortalTier.TIER_1.getDifficultyLevel() * plugin.getConfig().getDouble("leveling.portal-elite-exp-per-level", 2.5);
                double effectiveCap = Math.min(maxCap, Math.max(5.0, portalTier1Elite - 4.0));

                double scaledExp = (baseExp + (wildLv - 1) * perLvExp) * ThreadLocalRandom.current().nextDouble(0.92, 1.08);
                double exp = Math.min(effectiveCap, Math.max(0.5, Math.round(scaledExp * 10.0) / 10.0));

                plugin.getPlayerDataManager().addExp(killer, exp);
                killer.sendActionBar(ColorUtil.toComponent(String.format("&a+%.1f EXP &7([Lv.%d])", exp, wildLv)));

                plugin.getLootManager().dropWildLoot(mob.getLocation(), luck, en);
                profile.setMobKillQuestProgress(profile.getMobKillQuestProgress() + 1);
                plugin.getGuildManager().onProgress(killer, GuildQuestType.KILL_MOB, mob.getType().name(), 1);
                plugin.getGuildManager().onProgress(killer, GuildQuestType.KILL_MOB, "ANY_WILD", 1);
                if (wildLv >= 8) {
                    plugin.getGuildManager().onProgress(killer, GuildQuestType.SKILL_COMBAT, "HIGH_WILD", 1);
                }
            }
        }

        if ("BOSS".equals(role) || "ELITE".equals(role)) {
            plugin.getPortalManager().handleEntityDeath(mob, killer);
        }
    }
}
