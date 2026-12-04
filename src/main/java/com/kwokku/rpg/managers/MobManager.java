package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.concurrent.ThreadLocalRandom;

public final class MobManager {

    public enum MobTier {
        WEAK("WEAK", "&7[Yếu]", 0.70, 0.70, false),
        NORMAL("NORMAL", "&f[Thường]", 1.00, 1.00, false),
        ELITE("ELITE", "&e[Tinh Nhuệ]", 1.80, 1.50, false),
        FEROCIOUS("FEROCIOUS", "&c&l[Hung Bạo]", 3.00, 2.20, true);

        private final String id;
        private final String prefix;
        private final double healthMult;
        private final double damageMult;
        private final boolean glowing;

        MobTier(String id, String prefix, double healthMult, double damageMult, boolean glowing) {
            this.id = id;
            this.prefix = prefix;
            this.healthMult = healthMult;
            this.damageMult = damageMult;
            this.glowing = glowing;
        }

        public String getId() {
            return id;
        }

        public String getPrefix() {
            return prefix;
        }

        public double getHealthMult() {
            return healthMult;
        }

        public double getDamageMult() {
            return damageMult;
        }

        public boolean isGlowing() {
            return glowing;
        }
    }

    private final KwokkuRPG plugin;
    private final NamespacedKey mobLevelKey;
    private final NamespacedKey mobTierKey;
    private final NamespacedKey mobBaseNameKey;
    private final NamespacedKey portalMobKey;

    public MobManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        this.mobLevelKey = new NamespacedKey(plugin, "rpg_mob_level");
        this.mobTierKey = new NamespacedKey(plugin, "rpg_mob_tier");
        this.mobBaseNameKey = new NamespacedKey(plugin, "rpg_mob_base_name");
        this.portalMobKey = new NamespacedKey(plugin, "rpg_portal_mob");
    }

    public void setupWildMob(LivingEntity entity) {
        if (isManagedMob(entity)) {
            return;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        int level = random.nextInt(1, 31);
        double roll = random.nextDouble();
        MobTier tier;
        if (roll < 0.25) {
            tier = MobTier.WEAK;
        } else if (roll < 0.72) {
            tier = MobTier.NORMAL;
        } else if (roll < 0.92) {
            tier = MobTier.ELITE;
        } else {
            tier = MobTier.FEROCIOUS;
        }

        String vietnameseName = getVietnameseMobName(entity.getType());
        double vanillaMaxHp = CompatUtil.getMaxHealth(entity);
        double newMaxHp = Math.max(8.0, Math.round((vanillaMaxHp * (1.0 + (level - 1) * 0.08) * tier.getHealthMult()) * 10.0) / 10.0);

        CompatUtil.setBaseAttribute(entity, CompatUtil.maxHealthAttribute(), newMaxHp);
        entity.setHealth(newMaxHp);

        if (entity.getAttribute(CompatUtil.attackDamageAttribute()) != null) {
            double baseAtk = entity.getAttribute(CompatUtil.attackDamageAttribute()).getBaseValue();
            double newAtk = baseAtk * (1.0 + (level - 1) * 0.05) * tier.getDamageMult();
            CompatUtil.setBaseAttribute(entity, CompatUtil.attackDamageAttribute(), newAtk);
        }

        entity.setGlowing(tier.isGlowing());

        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        pdc.set(mobLevelKey, PersistentDataType.INTEGER, level);
        pdc.set(mobTierKey, PersistentDataType.STRING, tier.getId());
        pdc.set(mobBaseNameKey, PersistentDataType.STRING, vietnameseName);
        pdc.set(portalMobKey, PersistentDataType.BYTE, (byte) 0);

        updateMobHealthBar(entity);
    }

    public void registerPortalMob(LivingEntity entity, int level, String customTitle, boolean glowing) {
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        pdc.set(mobLevelKey, PersistentDataType.INTEGER, level);
        pdc.set(mobTierKey, PersistentDataType.STRING, "PORTAL");
        pdc.set(mobBaseNameKey, PersistentDataType.STRING, customTitle);
        pdc.set(portalMobKey, PersistentDataType.BYTE, (byte) 1);
        entity.setGlowing(glowing);
        updateMobHealthBar(entity);
    }

    public boolean isManagedMob(LivingEntity entity) {
        return entity.getPersistentDataContainer().has(mobLevelKey, PersistentDataType.INTEGER);
    }

    public boolean isPortalTaggedMob(LivingEntity entity) {
        Byte val = entity.getPersistentDataContainer().get(portalMobKey, PersistentDataType.BYTE);
        return val != null && val == (byte) 1;
    }

    public int getMobLevel(LivingEntity entity) {
        Integer lv = entity.getPersistentDataContainer().get(mobLevelKey, PersistentDataType.INTEGER);
        return lv != null ? lv : 1;
    }

    public void updateMobHealthBar(LivingEntity entity) {
        if (!isManagedMob(entity)) {
            return;
        }
        PersistentDataContainer pdc = entity.getPersistentDataContainer();
        int level = getMobLevel(entity);
        String tierId = pdc.getOrDefault(mobTierKey, PersistentDataType.STRING, "NORMAL");
        String baseName = pdc.getOrDefault(mobBaseNameKey, PersistentDataType.STRING, getVietnameseMobName(entity.getType()));

        double maxHp = Math.max(1.0, CompatUtil.getMaxHealth(entity));
        double curHp = Math.max(0.0, entity.getHealth());

        String header;
        if ("PORTAL".equals(tierId)) {
            header = "&7[Lv." + level + "] " + baseName;
        } else {
            MobTier tier = resolveTier(tierId);
            header = "&7[Lv." + level + "] " + tier.getPrefix() + " &f" + baseName;
        }

        String fullTag = header + " &c❤ " + (int) Math.ceil(curHp) + "/" + (int) Math.ceil(maxHp);
        entity.customName(ColorUtil.toComponent(fullTag));
        entity.setCustomNameVisible(true);
    }

    private MobTier resolveTier(String id) {
        for (MobTier t : MobTier.values()) {
            if (t.getId().equalsIgnoreCase(id)) {
                return t;
            }
        }
        return MobTier.NORMAL;
    }

    public String getVietnameseMobName(EntityType type) {
        return switch (type) {
            case ZOMBIE -> "Zombie";
            case SKELETON -> "Bộ Xương";
            case CREEPER -> "Creeper";
            case SPIDER -> "Nhện Độc";
            case CAVE_SPIDER -> "Nhện Hang";
            case ENDERMAN -> "Enderman";
            case WITCH -> "Phù Thủy";
            case DROWNED -> "Thây Ma Nước";
            case HUSK -> "Xác Khô Sa Mạc";
            case STRAY -> "Bộ Xương Băng";
            case PILLAGER -> "Kẻ Cướp";
            case VINDICATOR -> "Đao Phủ";
            case RAVAGER -> "Quái Thú";
            case PHANTOM -> "Bóng Ma Đêm";
            case SLIME -> "Slime";
            case WITHER_SKELETON -> "Khô Lâu Hắc Ám";
            case BLAZE -> "Quỷ Lửa";
            case WOLF -> "Sói Xám";
            case VEX -> "Dơi Quỷ";
            case IRON_GOLEM -> "Người Đá";
            case PIGLIN_BRUTE -> "Ác Ma Hư Không";
            case MAGMA_CUBE -> "Trụ Tinh Thể";
            default -> type.name();
        };
    }
}
