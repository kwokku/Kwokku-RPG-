package com.kwokku.rpg.managers;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import com.kwokku.rpg.utils.CompatUtil;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Skeleton;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.WitherSkeleton;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class PortalManager {

    private enum PortalState {
        NONE,
        WAITING_FOR_PLAYER,
        WAVE_COMBAT,
        BOSS_COMBAT
    }

    private final KwokkuRPG plugin;

    private BukkitTask countdownTask;
    private BukkitTask visualAndCheckTask;

    private int secondsUntilNextPortal;
    private PortalState state = PortalState.NONE;

    private Location portalLocation;
    private Chunk ticketedChunk;
    private UUID hologramUuid;
    private int portalRemainingSeconds;
    private int portalDifficultyLevel = 10;
    private double vortexAngle = 0.0;

    private final Set<UUID> activeWaveMobs = new HashSet<>();
    private final Set<UUID> activeBossIds = new HashSet<>();
    private final Set<UUID> participants = new HashSet<>();
    private final Map<UUID, Double> damageContribution = new HashMap<>();

    private BossBar bossBar;
    private final Set<UUID> bossBarViewers = new HashSet<>();
    private int bossAbilityTickCounter = 0;

    public PortalManager(KwokkuRPG plugin) {
        this.plugin = plugin;
        this.secondsUntilNextPortal = Math.max(60, plugin.getConfig().getInt("portal.interval-seconds", 1800));
    }

    public void startScheduler() {
        this.countdownTask = Bukkit.getScheduler().runTaskTimer(plugin, this::tickOneSecond, 20L, 20L);
    }

    private void tickOneSecond() {
        secondsUntilNextPortal--;
        if (secondsUntilNextPortal <= 0) {
            secondsUntilNextPortal = Math.max(60, plugin.getConfig().getInt("portal.interval-seconds", 1800));
            spawnRandomPortal();
        }

        if (state != PortalState.NONE) {
            portalRemainingSeconds--;
            if (state == PortalState.WAITING_FOR_PLAYER) {
                updateHologramText();
            }

            if (portalRemainingSeconds <= 0) {
                if (state == PortalState.WAITING_FOR_PLAYER) {
                    broadcast("&eCánh cổng hư không đã tự đóng lại sau 5 phút không có người tiến vào!");
                } else {
                    broadcast("&cThời gian chinh phục Cánh cổng đã hết! Quái vật và Boss đã rút lui.");
                }
                cleanupPortal();
            }
        }
    }

    public String getFormattedCountdown() {
        int clamped = Math.max(0, secondsUntilNextPortal);
        int minutes = clamped / 60;
        int seconds = clamped % 60;
        return String.format(Locale.US, "%02d:%02d", minutes, seconds);
    }

    public void resetCountdown() {
        this.secondsUntilNextPortal = Math.max(60, plugin.getConfig().getInt("portal.interval-seconds", 1800));
        for (Player online : Bukkit.getOnlinePlayers()) {
            plugin.getScoreboardManager().updatePlayer(online);
        }
    }

    public int getPortalDifficultyLevel() {
        return portalDifficultyLevel;
    }

    public void spawnGateImmediateForAdmin(Player admin) {
        World world = admin.getWorld();
        Location eye = admin.getEyeLocation();
        Vector flatDir = eye.getDirection().setY(0);
        if (flatDir.lengthSquared() < 0.001) {
            flatDir = new Vector(0, 0, 1);
        } else {
            flatDir.normalize();
        }

        int targetX = admin.getLocation().getBlockX() + (int) Math.round(flatDir.getX() * 5.0);
        int targetZ = admin.getLocation().getBlockZ() + (int) Math.round(flatDir.getZ() * 5.0);
        world.getChunkAt(targetX >> 4, targetZ >> 4);
        int surfaceY = world.getHighestBlockYAt(targetX, targetZ) + 1;

        Location gateLoc = new Location(world, targetX + 0.5, surfaceY, targetZ + 0.5);

        if (state != PortalState.NONE) {
            cleanupPortal();
        }

        resetCountdown();
        initializePortalAt(gateLoc);
        announcePortalToAllPlayers(gateLoc, "&5&l✦ ADMIN " + admin.getName().toUpperCase(Locale.ROOT) + " ĐÃ TRIỆU HỒI CÁNH CỔNG HƯ KHÔNG! ✦");
        triggerPortalBattle(admin);
    }

    public void spawnRandomPortal() {
        World targetWorld = resolveMainWorld();
        if (targetWorld == null) {
            return;
        }

        List<Player> candidates = new ArrayList<>();
        for (Player player : targetWorld.getPlayers()) {
            if (player.isOnline() && !player.isDead()) {
                candidates.add(player);
            }
        }

        if (candidates.isEmpty()) {
            return;
        }

        if (state != PortalState.NONE) {
            cleanupPortal();
        }

        Player anchor = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
        int minRadius = plugin.getConfig().getInt("portal.min-radius", 50);
        int maxRadius = plugin.getConfig().getInt("portal.max-radius", 150);

        Location chosen = findSafeSurfaceLocation(targetWorld, anchor.getLocation(), minRadius, maxRadius);
        if (chosen == null) {
            return;
        }

        initializePortalAt(chosen);
        announcePortalToAllPlayers(chosen, "&5&l✦ SỰ KIỆN CÁNH CỔNG HƯ KHÔNG ĐÃ XUẤT HIỆN! ✦");

        for (Player online : Bukkit.getOnlinePlayers()) {
            online.playSound(online.getLocation(), "block.end_portal.spawn", 0.8f, 1.0f);
        }
    }

    /**
     * Gui thong bao chung + thong bao ca nhan hoa theo 8 huong la ban & khoang cach toi tung nguoi choi.
     */
    private void announcePortalToAllPlayers(Location gateLoc, String headline) {
        World gateWorld = gateLoc.getWorld();
        String worldName = gateWorld != null ? gateWorld.getName() : "world";
        int gx = gateLoc.getBlockX();
        int gy = gateLoc.getBlockY();
        int gz = gateLoc.getBlockZ();

        broadcast(headline + " &7(Độ khó: &cLv." + portalDifficultyLevel + "&7)");
        broadcast("&7Hãy di chuyển tới Cánh Cổng trong vòng &c5 phút &7để khiêu chiến tinh nhuệ và Boss!");

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (gateWorld != null && player.getWorld().equals(gateWorld)) {
                String compass = ColorUtil.getCompassDirection(player, gateLoc);
                int distance = (int) Math.round(player.getLocation().distance(gateLoc));

                String personalChat = plugin.getPrefix()
                        + "&e🧭 Cánh Cổng xuất hiện ở hướng &c&l" + compass
                        + " &e(cách bạn &a" + distance + " block&e) tại tọa độ &fX: "
                        + gx + ", Y: " + gy + ", Z: " + gz + "&e!";
                player.sendMessage(ColorUtil.toComponent(personalChat));

                Title title = Title.title(
                        ColorUtil.toComponent("&5&l✦ CÁNH CỔNG HƯ KHÔNG ✦"),
                        ColorUtil.toComponent("&e🧭 Hướng &c&l" + compass + " &e- Cách &a" + distance + " block &7(Lv." + portalDifficultyLevel + ")"),
                        Title.Times.times(Duration.ofMillis(300), Duration.ofSeconds(4), Duration.ofMillis(500))
                );
                player.showTitle(title);
            } else {
                String otherWorldChat = plugin.getPrefix()
                        + "&e🧭 Cánh Cổng xuất hiện tại thế giới &b" + worldName
                        + " &etọa độ &fX: " + gx + ", Y: " + gy + ", Z: " + gz + "&e!";
                player.sendMessage(ColorUtil.toComponent(otherWorldChat));

                Title title = Title.title(
                        ColorUtil.toComponent("&5&l✦ CÁNH CỔNG HƯ KHÔNG ✦"),
                        ColorUtil.toComponent("&eMở tại thế giới &b" + worldName + " &7(" + gx + ", " + gy + ", " + gz + ")"),
                        Title.Times.times(Duration.ofMillis(300), Duration.ofSeconds(4), Duration.ofMillis(500))
                );
                player.showTitle(title);
            }
        }
    }

    private void initializePortalAt(Location location) {
        this.portalLocation = location;
        this.ticketedChunk = location.getChunk();
        this.ticketedChunk.addPluginChunkTicket(plugin);
        this.state = PortalState.WAITING_FOR_PLAYER;
        this.portalRemainingSeconds = plugin.getConfig().getInt("portal.idle-duration-seconds", 300);
        this.portalDifficultyLevel = rollPortalDifficultyLevel();
        this.vortexAngle = 0.0;
        this.bossAbilityTickCounter = 0;
        this.participants.clear();
        this.damageContribution.clear();
        this.activeWaveMobs.clear();
        this.activeBossIds.clear();

        spawnHologram(location);
        startPortalVisualAndCheckTask();
    }

    private int rollPortalDifficultyLevel() {
        int avgLevel = 10;
        int count = 0;
        int sum = 0;
        for (Player p : Bukkit.getOnlinePlayers()) {
            sum += plugin.getPlayerDataManager().getProfile(p.getUniqueId()).getLevel();
            count++;
        }
        if (count > 0) {
            avgLevel = Math.max(5, sum / count);
        }
        int minLv = Math.max(5, avgLevel - 8);
        int maxLv = Math.min(100, avgLevel + 25);
        return ThreadLocalRandom.current().nextInt(minLv, Math.max(minLv + 1, maxLv + 1));
    }

    private Location findSafeSurfaceLocation(World world, Location center, int minRadius, int maxRadius) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Location fallback = null;

        for (int attempt = 0; attempt < 20; attempt++) {
            double angle = random.nextDouble(0.0, Math.PI * 2.0);
            double distance = random.nextDouble(minRadius, maxRadius + 0.001);

            int x = center.getBlockX() + (int) Math.round(Math.cos(angle) * distance);
            int z = center.getBlockZ() + (int) Math.round(Math.sin(angle) * distance);

            world.getChunkAt(x >> 4, z >> 4);

            int highestY = world.getHighestBlockYAt(x, z);
            int surfaceY = highestY + 1;

            Block ground = world.getBlockAt(x, highestY, z);
            Location loc = new Location(world, x + 0.5, surfaceY, z + 0.5);
            fallback = loc;

            Material groundType = ground.getType();
            if (!ground.isLiquid()
                    && groundType != Material.CACTUS
                    && groundType != Material.MAGMA_BLOCK
                    && groundType != Material.POWDER_SNOW) {
                return loc;
            }
        }

        return fallback;
    }

    private void spawnHologram(Location baseLoc) {
        Location textLoc = baseLoc.clone().add(0.0, 2.8, 0.0);
        TextDisplay display = baseLoc.getWorld().spawn(textLoc, TextDisplay.class);
        display.setBillboard(Display.Billboard.CENTER);
        display.setShadowed(true);
        display.setSeeThrough(false);
        display.setPersistent(false);
        display.setBackgroundColor(Color.fromARGB(140, 20, 0, 35));
        this.hologramUuid = display.getUniqueId();
        updateHologramText();
    }

    private void updateHologramText() {
        if (hologramUuid == null || portalLocation == null) {
            return;
        }
        Entity entity = Bukkit.getEntity(hologramUuid);
        if (!(entity instanceof TextDisplay display)) {
            return;
        }

        String text;
        if (state == PortalState.WAITING_FOR_PLAYER) {
            int mins = Math.max(0, portalRemainingSeconds) / 60;
            int secs = Math.max(0, portalRemainingSeconds) % 60;
            String timeStr = String.format(Locale.US, "%02d:%02d", mins, secs);
            text = "&5&l✦ CÁNH CỔNG HƯ KHÔNG [Lv." + portalDifficultyLevel + "] ✦\n"
                    + "&eBước vào để triệu hồi Quái & Boss!\n&7Tự đóng sau: &c" + timeStr;
        } else if (state == PortalState.WAVE_COMBAT) {
            text = "&5&l✦ CÁNH CỔNG ĐANG MỞ [Lv." + portalDifficultyLevel + "] ✦\n"
                    + "&cĐợt Tinh Nhuệ còn lại: &e" + activeWaveMobs.size();
        } else {
            text = "&4&l☠ BOSS CUỐI ĐÃ XUẤT HIỆN ☠\n&cChúa Tể Cánh Cổng còn sống: &e" + activeBossIds.size();
        }
        display.text(ColorUtil.toComponent(text));
    }

    private void startPortalVisualAndCheckTask() {
        cancelVisualTask();
        this.visualAndCheckTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (state == PortalState.NONE || portalLocation == null || portalLocation.getWorld() == null) {
                cancelVisualTask();
                return;
            }

            renderPortalVortex();
            enforcePortalLeash();

            if (state == PortalState.WAITING_FOR_PLAYER) {
                checkPlayerEnterPortal();
            } else if (state == PortalState.WAVE_COMBAT) {
                validateWaveMobs();
            } else if (state == PortalState.BOSS_COMBAT) {
                validateBossesAndCastSkills();
            }
        }, 0L, 4L);
    }

    /**
     * Gioi han pham vi 18 block quanh tam Canh Cong: dich chuyen giat nguoc quai/Boss neu di qua xa.
     */
    private void enforcePortalLeash() {
        double leashRadius = plugin.getConfig().getDouble("portal.leash-radius", 18.0);
        double leashSq = leashRadius * leashRadius;
        World world = portalLocation.getWorld();
        if (world == null) {
            return;
        }

        List<UUID> allEntities = new ArrayList<>(activeWaveMobs);
        allEntities.addAll(activeBossIds);

        for (UUID id : allEntities) {
            Entity e = Bukkit.getEntity(id);
            if (!(e instanceof LivingEntity mob) || mob.isDead() || !mob.isValid()) {
                continue;
            }
            if (!mob.getWorld().equals(world) || mob.getLocation().distanceSquared(portalLocation) > leashSq) {
                world.spawnParticle(Particle.PORTAL, mob.getLocation().add(0, 1, 0), 15, 0.3, 0.5, 0.3, 0.1);
                mob.teleport(portalLocation.clone().add(0.5, 0.2, 0.5));
                world.spawnParticle(Particle.PORTAL, portalLocation.clone().add(0, 1, 0), 20, 0.4, 0.6, 0.4, 0.15);
                world.playSound(portalLocation, "entity.enderman.teleport", 0.9f, 1.1f);
            }
        }
    }

    private void renderPortalVortex() {
        World world = portalLocation.getWorld();
        if (world == null) {
            return;
        }

        vortexAngle += 0.35;
        for (int arm = 0; arm < 2; arm++) {
            double baseAngle = vortexAngle + (arm * Math.PI);
            for (int step = 0; step < 6; step++) {
                double progress = step / 6.0;
                double radius = 1.6 * (1.0 - progress * 0.55);
                double angle = baseAngle + progress * 2.2;
                double x = Math.cos(angle) * radius;
                double z = Math.sin(angle) * radius;
                double y = 0.2 + progress * 2.2;

                Location pLoc = portalLocation.clone().add(x, y, z);
                world.spawnParticle(Particle.PORTAL, pLoc, 2, 0.05, 0.05, 0.05, 0.02);
                if (step % 2 == 0) {
                    world.spawnParticle(Particle.SOUL_FIRE_FLAME, pLoc, 1, 0.02, 0.02, 0.02, 0.005);
                }
            }
        }
    }

    private void checkPlayerEnterPortal() {
        double triggerRadius = plugin.getConfig().getDouble("portal.trigger-radius", 4.5);
        double triggerRadiusSq = triggerRadius * triggerRadius;

        for (Player player : portalLocation.getWorld().getPlayers()) {
            if (player.isDead() || player.getGameMode().name().equals("SPECTATOR")) {
                continue;
            }
            if (player.getLocation().distanceSquared(portalLocation) <= triggerRadiusSq) {
                triggerPortalBattle(player);
                return;
            }
        }
    }

    private void triggerPortalBattle(Player triggerPlayer) {
        this.state = PortalState.WAVE_COMBAT;
        this.portalRemainingSeconds = plugin.getConfig().getInt("portal.combat-timeout-seconds", 600);
        this.participants.add(triggerPlayer.getUniqueId());

        for (Player nearby : portalLocation.getWorld().getPlayers()) {
            if (nearby.getLocation().distanceSquared(portalLocation) <= 900.0) {
                this.participants.add(nearby.getUniqueId());
            }
        }

        broadcast("&d&l" + triggerPlayer.getName() + " &fđã kích hoạt Cánh Cổng &c[Lv." + portalDifficultyLevel
                + "]&f! Đợt Quái Tinh Nhuệ đang tràn ra!");
        portalLocation.getWorld().playSound(portalLocation, "entity.wither.spawn", 1.0f, 1.2f);

        spawnEliteWave();
        updateHologramText();
    }

    private void spawnEliteWave() {
        World world = portalLocation.getWorld();
        if (world == null) {
            return;
        }

        int count = Math.max(1, plugin.getConfig().getInt("portal.elite-mob-count", 6));
        double scale = 1.0 + (portalDifficultyLevel * 0.04);
        double eliteHp = Math.round(plugin.getConfig().getDouble("portal.elite-health", 40.0) * scale);
        double eliteDmg = plugin.getConfig().getDouble("portal.elite-damage", 6.0) * (1.0 + portalDifficultyLevel * 0.02);
        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 / count) * i;
            double dist = random.nextDouble(2.5, 5.5);
            int mx = portalLocation.getBlockX() + (int) Math.round(Math.cos(angle) * dist);
            int mz = portalLocation.getBlockZ() + (int) Math.round(Math.sin(angle) * dist);
            int my = world.getHighestBlockYAt(mx, mz) + 1;

            Location spawnLoc = new Location(world, mx + 0.5, my, mz + 0.5);
            boolean archer = (i % 3 == 0);
            EntityType type = archer ? EntityType.SKELETON : EntityType.ZOMBIE;

            LivingEntity mob = (LivingEntity) world.spawnEntity(spawnLoc, type);
            mob.setRemoveWhenFarAway(false);

            CompatUtil.setBaseAttribute(mob, CompatUtil.maxHealthAttribute(), eliteHp);
            mob.setHealth(eliteHp);
            CompatUtil.setBaseAttribute(mob, CompatUtil.attackDamageAttribute(), eliteDmg);

            EntityEquipment eq = mob.getEquipment();
            if (eq != null) {
                eq.setHelmet(new ItemStack(Material.IRON_HELMET));
                eq.setChestplate(new ItemStack(Material.CHAINMAIL_CHESTPLATE));
                if (mob instanceof Zombie) {
                    eq.setItemInMainHand(new ItemStack(Material.IRON_SWORD));
                } else if (mob instanceof Skeleton) {
                    eq.setItemInMainHand(new ItemStack(Material.BOW));
                }
                eq.setHelmetDropChance(0.0f);
                eq.setChestplateDropChance(0.0f);
                eq.setItemInMainHandDropChance(0.0f);
            }

            String title = archer ? "&5&lCung Thủ Hư Không" : "&c&lChiến Binh Hư Không";
            plugin.getMobManager().registerPortalMob(mob, portalDifficultyLevel, title, false);
            activeWaveMobs.add(mob.getUniqueId());
        }
    }

    private void validateWaveMobs() {
        activeWaveMobs.removeIf(uuid -> {
            Entity e = Bukkit.getEntity(uuid);
            return e == null || e.isDead() || !e.isValid();
        });

        if (activeWaveMobs.isEmpty() && state == PortalState.WAVE_COMBAT) {
            spawnFinalBosses();
        }
    }

    /**
     * Trieu hoi ngau nhien 1 den 3 Boss cuoi voi cap do ngau nhien quanh do kho Canh Cong.
     */
    private void spawnFinalBosses() {
        World world = portalLocation.getWorld();
        if (world == null) {
            return;
        }

        this.state = PortalState.BOSS_COMBAT;
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int bossCount = random.nextInt(1, 4); // 1 den 3 Boss

        String baseBossName = plugin.getConfig().getString("portal.boss-name", "&4&l☠ CHÚA TỂ CÁNH CỔNG ☠");
        double baseBossHp = plugin.getConfig().getDouble("portal.boss-health", 220.0);
        double baseBossDmg = plugin.getConfig().getDouble("portal.boss-damage", 11.0);

        for (int i = 0; i < bossCount; i++) {
            int bossLevel = Math.max(5, Math.min(100, portalDifficultyLevel + random.nextInt(-5, 11)));
            double hpScale = (1.0 + bossLevel * 0.045) / (bossCount == 1 ? 1.0 : (bossCount == 2 ? 1.35 : 1.7));
            double dmgScale = 1.0 + bossLevel * 0.022;

            double bossHp = Math.round(baseBossHp * hpScale);
            double bossDmg = baseBossDmg * dmgScale;

            double angle = (Math.PI * 2.0 / bossCount) * i;
            int bx = portalLocation.getBlockX() + (int) Math.round(Math.cos(angle) * 2.5);
            int bz = portalLocation.getBlockZ() + (int) Math.round(Math.sin(angle) * 2.5);
            int by = world.getHighestBlockYAt(bx, bz) + 1;
            Location bossLoc = new Location(world, bx + 0.5, by, bz + 0.5);

            WitherSkeleton boss = (WitherSkeleton) world.spawnEntity(bossLoc, EntityType.WITHER_SKELETON);
            boss.setRemoveWhenFarAway(false);

            CompatUtil.setBaseAttribute(boss, CompatUtil.maxHealthAttribute(), bossHp);
            boss.setHealth(bossHp);
            CompatUtil.setBaseAttribute(boss, CompatUtil.attackDamageAttribute(), bossDmg);
            CompatUtil.setBaseAttribute(boss, CompatUtil.movementSpeedAttribute(), 0.31);

            EntityEquipment eq = boss.getEquipment();
            if (eq != null) {
                eq.setHelmet(new ItemStack(Material.NETHERITE_HELMET));
                eq.setChestplate(new ItemStack(Material.NETHERITE_CHESTPLATE));
                eq.setLeggings(new ItemStack(Material.DIAMOND_LEGGINGS));
                eq.setBoots(new ItemStack(Material.DIAMOND_BOOTS));
                eq.setItemInMainHand(new ItemStack(Material.NETHERITE_SWORD));
                eq.setHelmetDropChance(0.0f);
                eq.setChestplateDropChance(0.0f);
                eq.setLeggingsDropChance(0.0f);
                eq.setBootsDropChance(0.0f);
                eq.setItemInMainHandDropChance(0.0f);
            }

            plugin.getMobManager().registerPortalMob(boss, bossLevel, baseBossName, true);
            activeBossIds.add(boss.getUniqueId());
        }

        this.bossBar = BossBar.bossBar(
                ColorUtil.toComponent(baseBossName + " &7(x" + bossCount + ")"),
                1.0f,
                BossBar.Color.RED,
                BossBar.Overlay.NOTCHED_10
        );

        updateHologramText();
        updateBossBar();

        broadcast("&4&l⚠ ĐỢT QUÁI ĐÃ BỊ QUÉT SẠCH! &e" + bossCount + " " + baseBossName + " &cĐÃ GIÁNG LÂM!");
        world.playSound(portalLocation, "entity.ender_dragon.growl", 1.5f, 0.85f);

        Particle explosionParticle = CompatUtil.resolveParticle(
                "EXPLOSION_EMITTER",
                CompatUtil.resolveParticle("EXPLOSION_HUGE", Particle.FLAME)
        );
        world.spawnParticle(explosionParticle, portalLocation.clone().add(0, 1, 0), 1);
    }

    /**
     * Cap nhat BossBar va thi trien ky nang dac biet cua Boss: Keo lai gan, Hat tung/Day lui, Nem bom Doc/Cau Lua.
     */
    private void validateBossesAndCastSkills() {
        activeBossIds.removeIf(uuid -> {
            Entity e = Bukkit.getEntity(uuid);
            return e == null || e.isDead() || !e.isValid();
        });

        if (activeBossIds.isEmpty()) {
            rewardPortalCompletion();
            cleanupPortal();
            return;
        }

        updateBossBar();

        bossAbilityTickCounter++;
        // Moi 30 lan lap (30 * 4 ticks = 6 giay) Boss tung ra 1 ky nang dac biet
        if (bossAbilityTickCounter >= 30) {
            bossAbilityTickCounter = 0;
            castRandomBossAbility();
        }
    }

    private void castRandomBossAbility() {
        if (portalLocation == null || portalLocation.getWorld() == null) {
            return;
        }

        List<LivingEntity> livingBosses = new ArrayList<>();
        for (UUID id : activeBossIds) {
            Entity e = Bukkit.getEntity(id);
            if (e instanceof LivingEntity le && !le.isDead()) {
                livingBosses.add(le);
            }
        }
        if (livingBosses.isEmpty()) {
            return;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        LivingEntity boss = livingBosses.get(random.nextInt(livingBosses.size()));

        List<Player> nearbyPlayers = new ArrayList<>();
        for (Player p : boss.getWorld().getPlayers()) {
            if (!p.isDead() && p.getLocation().distanceSquared(boss.getLocation()) <= 324.0) {
                nearbyPlayers.add(p);
            }
        }
        if (nearbyPlayers.isEmpty()) {
            return;
        }

        int skillRoll = random.nextInt(3);
        switch (skillRoll) {
            case 0 -> {
                // Ky nang 1: Hu Khong Hap Luc - Keo tat ca nguoi choi xung quanh lai gan Boss
                boss.getWorld().playSound(boss.getLocation(), "entity.enderman.scream", 1.2f, 0.7f);
                boss.getWorld().spawnParticle(Particle.PORTAL, boss.getLocation().add(0, 1, 0), 35, 1.0, 1.0, 1.0, 0.2);
                for (Player target : nearbyPlayers) {
                    Vector pull = boss.getLocation().toVector().subtract(target.getLocation().toVector()).normalize().multiply(1.35);
                    pull.setY(0.35);
                    target.setVelocity(pull);
                    target.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&5☠ Boss thi triển &dHư Không Hấp Lực &5kéo bạn lại gần!"));
                }
            }
            case 1 -> {
                // Ky nang 2: Chan Dong Dia Nguc - Hat tung va day lui nguoi choi
                boss.getWorld().playSound(boss.getLocation(), "entity.ravager.roar", 1.2f, 0.8f);
                boss.getWorld().spawnParticle(Particle.CLOUD, boss.getLocation().add(0, 0.5, 0), 30, 1.5, 0.4, 1.5, 0.15);
                for (Player target : nearbyPlayers) {
                    Vector push = target.getLocation().toVector().subtract(boss.getLocation().toVector());
                    if (push.lengthSquared() < 0.01) {
                        push = new Vector(0, 0, 1);
                    }
                    push.normalize().multiply(1.45).setY(0.75);
                    target.setVelocity(push);
                    target.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&c☠ Boss thi triển &6Chấn Động Địa Ngục &chất tung bạn!"));
                }
            }
            default -> {
                // Ky nang 3: Bom Doc / Cau Lua huong vao muc tieu
                Player target = nearbyPlayers.get(random.nextInt(nearbyPlayers.size()));
                if (random.nextBoolean()) {
                    // Cau Lua
                    Vector dir = target.getEyeLocation().toVector().subtract(boss.getEyeLocation().toVector()).normalize();
                    Fireball fireball = boss.launchProjectile(Fireball.class, dir.multiply(1.2));
                    fireball.setYield(0.0f);
                    fireball.setIsIncendiary(false);
                    boss.getWorld().playSound(boss.getLocation(), "entity.blaze.shoot", 1.2f, 0.8f);
                    target.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&c☠ Boss bắn &6Cầu Lửa Hư Không &cvề phía bạn!"));
                } else {
                    // Bom Doc khu vuc
                    PotionEffectType poison = CompatUtil.resolvePotionEffect("poison", "POISON");
                    if (poison != null) {
                        target.addPotionEffect(new PotionEffect(poison, 100, 1));
                    }
                    target.getWorld().spawnParticle(Particle.WITCH, target.getLocation().add(0, 1, 0), 25, 0.6, 0.6, 0.6, 0.05);
                    target.getWorld().playSound(target.getLocation(), "entity.witch.throw", 1.1f, 0.9f);
                    target.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&2☠ Boss ném &aBom Độc Hư Không &2trúng bạn!"));
                }
            }
        }
    }

    private void updateBossBar() {
        if (bossBar == null || activeBossIds.isEmpty() || portalLocation == null) {
            return;
        }

        double totalMaxHp = 0.0;
        double totalCurHp = 0.0;
        int aliveCount = 0;

        for (UUID id : activeBossIds) {
            Entity entity = Bukkit.getEntity(id);
            if (entity instanceof LivingEntity boss && !boss.isDead() && boss.isValid()) {
                totalMaxHp += Math.max(1.0, CompatUtil.getMaxHealth(boss));
                totalCurHp += Math.max(0.0, boss.getHealth());
                aliveCount++;
            }
        }

        if (aliveCount == 0 || totalMaxHp <= 0.0) {
            return;
        }

        float progress = (float) Math.max(0.0, Math.min(1.0, totalCurHp / totalMaxHp));
        String bossName = plugin.getConfig().getString("portal.boss-name", "&4&l☠ CHÚA TỂ CÁNH CỔNG ☠");
        bossBar.name(ColorUtil.toComponent(
                bossName + " &7[x" + aliveCount + "] &7(&c" + (int) Math.ceil(totalCurHp) + "/" + (int) Math.ceil(totalMaxHp) + " HP&7)"
        ));
        bossBar.progress(progress);

        for (Player player : Bukkit.getOnlinePlayers()) {
            boolean shouldSee = player.getWorld().equals(portalLocation.getWorld())
                    && (participants.contains(player.getUniqueId())
                    || player.getLocation().distanceSquared(portalLocation) <= 6400.0);

            if (shouldSee) {
                if (bossBarViewers.add(player.getUniqueId())) {
                    player.showBossBar(bossBar);
                }
            } else if (bossBarViewers.remove(player.getUniqueId())) {
                player.hideBossBar(bossBar);
            }
        }
    }

    public boolean isPortalMob(UUID uuid) {
        return activeWaveMobs.contains(uuid) || activeBossIds.contains(uuid);
    }

    public boolean isWaveMob(UUID uuid) {
        return activeWaveMobs.contains(uuid);
    }

    public boolean isBoss(UUID uuid) {
        return activeBossIds.contains(uuid);
    }

    public void recordParticipant(Player player, double damageDealt) {
        if (state == PortalState.WAVE_COMBAT || state == PortalState.BOSS_COMBAT) {
            UUID uuid = player.getUniqueId();
            participants.add(uuid);
            if (damageDealt > 0.0) {
                damageContribution.merge(uuid, damageDealt, Double::sum);
            }
        }
    }

    public double calculateEliteExpReward(int mobLevel) {
        double base = plugin.getConfig().getDouble("leveling.portal-elite-exp-base", 18.0);
        double perLv = plugin.getConfig().getDouble("leveling.portal-elite-exp-per-level", 2.5);
        return Math.round((base + mobLevel * perLv) * 10.0) / 10.0;
    }

    public double calculateBossExpReward(int bossLevel) {
        double base = plugin.getConfig().getDouble("leveling.portal-boss-exp-base", 30.0);
        double perLv = plugin.getConfig().getDouble("leveling.portal-boss-exp-per-level", 5.5);
        return Math.round((base + bossLevel * perLv) * 10.0) / 10.0;
    }

    public void handleEntityDeath(LivingEntity entity) {
        UUID uuid = entity.getUniqueId();
        int entityLevel = plugin.getMobManager().getMobLevel(entity);

        if (activeWaveMobs.remove(uuid)) {
            if (entity.getKiller() != null) {
                participants.add(entity.getKiller().getUniqueId());
            }
            updateHologramText();
            if (activeWaveMobs.isEmpty() && state == PortalState.WAVE_COMBAT) {
                spawnFinalBosses();
            }
            return;
        }

        if (activeBossIds.remove(uuid)) {
            if (entity.getKiller() != null) {
                participants.add(entity.getKiller().getUniqueId());
            }

            // Thuong EXP lon theo Lv Boss cho nhung nguoi tham gia gay sat thuong
            double bossExp = calculateBossExpReward(entityLevel);
            distributeBossKillExp(bossExp, entityLevel);

            if (activeBossIds.isEmpty()) {
                rewardPortalCompletion();
                cleanupPortal();
            } else {
                updateHologramText();
                updateBossBar();
            }
        }
    }

    private void distributeBossKillExp(double totalBossExp, int bossLevel) {
        List<Player> onlineParticipants = new ArrayList<>();
        for (UUID id : participants) {
            Player p = Bukkit.getPlayer(id);
            if (p != null && p.isOnline()) {
                onlineParticipants.add(p);
            }
        }
        if (onlineParticipants.isEmpty()) {
            return;
        }

        // Chia deu EXP Boss (moi nguoi nhan toi thieu 65% tong EXP Boss neu di nhom)
        double share = onlineParticipants.size() == 1
                ? totalBossExp
                : Math.max(totalBossExp * 0.65, totalBossExp / onlineParticipants.size());
        share = Math.round(share * 10.0) / 10.0;

        for (Player p : onlineParticipants) {
            plugin.getPlayerDataManager().addExp(p, share);
            plugin.getQuestManager().recordPortalBossClear(p);
            p.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&aHạ gục Boss &cLv." + bossLevel + "&a! Nhận được &e+"
                            + ColorUtil.formatDecimal(share) + " EXP&a!"
            ));
        }
    }

    private void rewardPortalCompletion() {
        int rewardPoints = plugin.getConfig().getInt("portal.boss-reward-skill-points", 2);

        broadcast("&6&l★ TOÀN BỘ BOSS CÁNH CỔNG ĐÃ BỊ HẠ GỤC! ★");
        broadcast("&aTất cả chiến binh tham gia nhận thưởng &b+" + rewardPoints + " Điểm Kỹ Năng&a!");

        for (UUID participantId : participants) {
            Player player = Bukkit.getPlayer(participantId);
            if (player == null || !player.isOnline()) {
                continue;
            }
            PlayerProfile profile = plugin.getPlayerDataManager().getProfile(participantId);
            profile.addSkillPoints(rewardPoints);
            plugin.getPlayerDataManager().saveProfile(profile);
            plugin.getScoreboardManager().updatePlayer(player);

            player.playSound(player.getLocation(), "ui.toast.challenge_complete", 1.0f, 1.0f);
        }
    }

    public void cleanupPortal() {
        cancelVisualTask();

        if (hologramUuid != null) {
            Entity holo = Bukkit.getEntity(hologramUuid);
            if (holo != null) {
                holo.remove();
            }
            hologramUuid = null;
        }

        for (UUID mobId : activeWaveMobs) {
            Entity mob = Bukkit.getEntity(mobId);
            if (mob != null && !mob.isDead()) {
                mob.remove();
            }
        }
        activeWaveMobs.clear();

        for (UUID bossId : activeBossIds) {
            Entity boss = Bukkit.getEntity(bossId);
            if (boss != null && !boss.isDead()) {
                boss.remove();
            }
        }
        activeBossIds.clear();

        if (bossBar != null) {
            for (UUID viewerId : bossBarViewers) {
                Player p = Bukkit.getPlayer(viewerId);
                if (p != null) {
                    p.hideBossBar(bossBar);
                }
            }
            bossBarViewers.clear();
            bossBar = null;
        }

        if (ticketedChunk != null) {
            ticketedChunk.removePluginChunkTicket(plugin);
            ticketedChunk = null;
        }

        participants.clear();
        damageContribution.clear();
        portalLocation = null;
        state = PortalState.NONE;
    }

    private void cancelVisualTask() {
        if (visualAndCheckTask != null && !visualAndCheckTask.isCancelled()) {
            visualAndCheckTask.cancel();
            visualAndCheckTask = null;
        }
    }

    private World resolveMainWorld() {
        String configuredName = plugin.getConfig().getString("portal.world-name", "");
        if (configuredName != null && !configuredName.isBlank()) {
            World w = Bukkit.getWorld(configuredName.trim());
            if (w != null) {
                return w;
            }
        }
        for (World world : Bukkit.getWorlds()) {
            if (world.getEnvironment() == World.Environment.NORMAL) {
                return world;
            }
        }
        return Bukkit.getWorlds().isEmpty() ? null : Bukkit.getWorlds().get(0);
    }

    private void broadcast(String message) {
        Component comp = ColorUtil.toComponent(plugin.getPrefix() + message);
        Bukkit.getServer().sendMessage(comp);
    }

    public void shutdown() {
        if (countdownTask != null && !countdownTask.isCancelled()) {
            countdownTask.cancel();
        }
        cleanupPortal();
    }
}
