package com.kwokku.rpg.commands;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.GuildQuestType;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.models.ShopCategory;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class MainCommand implements CommandExecutor, TabCompleter {

    private final KwokkuRPG plugin;

    public MainCommand(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + "&cChỉ người chơi trong game mới có thể dùng lệnh này!"));
            return true;
        }
        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player);
        boolean en = profile.isEnglish();

        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sendHelp(player, en);
            return true;
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "lang" -> handleLang(player, profile, args);
            case "tanthu" -> handleStarter(player, profile, en);
            case "skill" -> plugin.getGuiManager().openSkillGui(player);
            case "nangcap" -> plugin.getGuiManager().openEnhanceGui(player);
            case "suado" -> handleRepair(player, en);
            case "shop" -> handleShop(player, args, en);
            case "quest", "guild" -> handleGuild(player, args, en);
            case "nhan" -> plugin.getGuiManager().openRingVaultGui(player);
            case "leave" -> {
                if (!plugin.getDungeonArenaManager().leaveDungeon(player)) {
                    player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                            ? "&cYou are not inside a Gate Dungeon."
                            : "&cBạn hiện không ở trong Phó Bản Cánh Cổng.")));
                }
            }
            case "tpgate" -> plugin.getPortalManager().teleportNearGate(player);
            case "spawngate" -> handleSpawnGate(player, args, en);
            default -> sendHelp(player, en);
        }
        return true;
    }

    private void handleGuild(Player player, String[] args, boolean en) {
        String sub = args.length >= 2 ? args[1].toLowerCase(Locale.ROOT) : "";

        if ("spawn".equals(sub)) {
            if (!checkAdmin(player, en)) return;
            plugin.getGuildManager().spawnGuildHallStructure(player);
            return;
        }
        if ("undo".equals(sub)) {
            if (!checkAdmin(player, en)) return;
            plugin.getGuildManager().undoLastGuildHallSpawn(player);
            return;
        }
        if ("setreception".equals(sub)) {
            if (!checkAdmin(player, en)) return;
            plugin.getGuildManager().spawnReceptionistNpc(player.getLocation());
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&aPlaced Adventurer's Guild Receptionist NPC at your location!"
                    : "&aĐã đặt NPC Tiếp Tân Hội Mạo Hiểm Giả tại vị trí của bạn!")));
            return;
        }
        if ("setboard".equals(sub)) {
            if (!checkAdmin(player, en)) return;
            Block target = player.getTargetBlockExact(6);
            if (target == null || target.getType().isAir()) {
                player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                        ? "&cLook at a block (Lectern / Sign / Planks) within 6 blocks!"
                        : "&cHãy nhìn vào một khối (Bục Sách / Biển Gỗ / Gỗ) trong tầm 6 block!")));
                return;
            }
            plugin.getGuildManager().registerQuestBoardBlock(target);
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&aRegistered block as an Adventurer's Guild Quest Board!"
                    : "&aĐã gắn khối đang nhìn thành Bảng Ủy Thác Hội Mạo Hiểm Giả!")));
            return;
        }
        if ("emergency".equals(sub)) {
            if (!checkAdmin(player, en)) return;
            plugin.getGuildManager().spawnEmergencyBounty(player);
            return;
        }
        if ("tpbounty".equals(sub)) {
            plugin.getGuildManager().teleportNearEmergency(player);
            return;
        }

        if (plugin.getGuildManager().isRequireVisitHall() && !"active".equals(sub) && !"card".equals(sub) && !player.hasPermission("kwokkurpg.admin")) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&eVisit the &6Adventurer's Guild Hall &ein the world to register, accept, or report quests! (Right-click your Card to view progress)"
                    : "&eHãy tới &6Hội Quán Mạo Hiểm Giả &etrong thế giới để gặp Tiếp Tân hoặc xem Bảng Ủy Thác! (Chuột phải Thẻ để xem tiến độ)")));
            return;
        }

        switch (sub) {
            case "register" -> plugin.getGuildManager().registerAdventurer(player);
            case "card" -> plugin.getGuildManager().reissueCard(player);
            case "board" -> plugin.getGuiManager().openGuildBoardGui(player, 1);
            case "active" -> plugin.getGuiManager().openGuildActiveGui(player);
            default -> plugin.getGuiManager().openGuildReceptionGui(player);
        }
    }

    private boolean checkAdmin(Player player, boolean en) {
        if (!player.hasPermission("kwokkurpg.admin")) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&cYou lack permission (kwokkurpg.admin)."
                    : "&cBạn không có quyền quản trị (kwokkurpg.admin).")));
            return false;
        }
        return true;
    }

    private void handleShop(Player player, String[] args, boolean en) {
        if (args.length < 2) { plugin.getGuiManager().openShopMainGui(player); return; }
        Optional<ShopCategory> cat = ShopCategory.fromKeyword(args[1]);
        if (cat.isPresent()) { plugin.getGuiManager().openShopCategoryGui(player, cat.get(), 1); return; }
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&cInvalid shop category! Use: &e/k shop <food|weapon|ring|potion|book>"
                : "&cDanh mục cửa hàng không hợp lệ! Dùng: &e/k shop <doan|vukhi|nhan|thuoc|sach>")));
    }

    private void handleLang(Player player, PlayerProfile profile, String[] args) {
        if (args.length >= 2 && ("en".equalsIgnoreCase(args[1]) || "vi".equalsIgnoreCase(args[1]))) {
            profile.setLanguage(args[1].toLowerCase(Locale.ROOT));
        } else {
            profile.setLanguage(profile.isEnglish() ? "vi" : "en");
        }
        plugin.getPlayerDataManager().saveProfile(profile);
        plugin.getScoreboardManager().updateScoreboard(player);
        boolean en = profile.isEnglish();
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&aLanguage switched to &eEnglish (EN)&a!"
                : "&aĐã chuyển ngôn ngữ sang &eTiếng Việt (VI)&a!")));
    }

    private void handleStarter(Player player, PlayerProfile profile, boolean en) {
        if (profile.isStarterClaimed()) {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&cYou have already claimed your Starter Kit!"
                    : "&cBạn đã nhận gói Tân Thủ trước đó rồi!")));
            return;
        }
        profile.setStarterClaimed(true);
        plugin.getPlayerDataManager().saveProfile(profile);
        giveOrDrop(player, plugin.getWeaponManager().createStarterSword(en));
        for (ItemStack armor : plugin.getWeaponManager().createStarterArmor(en)) giveOrDrop(player, armor);
        player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                ? "&aClaimed Starter Sword & Starter Armor Set!"
                : "&aĐã nhận bộ Giáp Tân Thủ và ⚔ Kiếm Tân Thủ [+0]!")));
    }

    private void handleRepair(Player player, boolean en) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (plugin.getWeaponManager().repairItem(hand)) {
            plugin.getGuildManager().onProgress(player, GuildQuestType.FORGE_ACTION, "REPAIR", 1);
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&aRepaired the item in your hand!"
                    : "&aĐã sửa chữa bền bỉ lại trang bị đang cầm trên tay!")));
        } else {
            player.sendMessage(ColorUtil.toComponent(plugin.getPrefix() + (en
                    ? "&eHold a damaged item to repair, or use /k nangcap to enhance!"
                    : "&eHãy cầm một trang bị bị hao mòn trên tay để sửa, hoặc dùng /k nangcap để cường hóa!")));
        }
    }

    private void handleSpawnGate(Player player, String[] args, boolean en) {
        if (!checkAdmin(player, en)) return;
        PortalTier tier = PortalTier.TIER_1;
        if (args.length >= 2) {
            try { tier = PortalTier.fromNumber(Integer.parseInt(args[1])); } catch (NumberFormatException ignored) { tier = PortalTier.TIER_1; }
        }
        plugin.getPortalManager().spawnGate(player, tier);
    }

    private void giveOrDrop(Player player, ItemStack item) {
        var leftover = player.getInventory().addItem(item);
        for (ItemStack drop : leftover.values()) player.getWorld().dropItemNaturally(player.getLocation(), drop);
    }

    private void sendHelp(Player player, boolean en) {
        player.sendMessage(ColorUtil.toComponent("&8&m=========================================="));
        player.sendMessage(ColorUtil.toComponent(en ? "&6&l⚔ KwokkuRPG v2.8.2 — Commands" : "&6&l⚔ KwokkuRPG v2.8.2 — Danh Sách Lệnh"));
        player.sendMessage(ColorUtil.toComponent(en ? "&e/k lang [vi|en] &7- Switch language" : "&e/k lang [vi|en] &7- Chuyển đổi Tiếng Việt / Tiếng Anh"));
        player.sendMessage(ColorUtil.toComponent(en ? "&e/k tanthu &7- Claim Starter Kit" : "&e/k tanthu &7- Nhận gói Kiếm & Giáp Tân Thủ"));
        player.sendMessage(ColorUtil.toComponent(en ? "&e/k guild [register|board|active|card|tpbounty] &7- Adventurer's Guild (100+ Quests)" : "&e/k guild [register|board|active|card|tpbounty] &7- Hội Mạo Hiểm Giả (100+ Nhiệm Vụ)"));
        player.sendMessage(ColorUtil.toComponent(en ? "&e/k quest &7- Shortcut to Guild Reception" : "&e/k quest &7- Lối tắt mở Hội Mạo Hiểm Giả"));
        player.sendMessage(ColorUtil.toComponent(en ? "&e/k skill &7- Upgrade 5 stat branches" : "&e/k skill &7- Nâng cấp 5 nhánh chỉ số nhân vật"));
        player.sendMessage(ColorUtil.toComponent(en ? "&e/k nangcap &7- Enhance gear & infuse Books" : "&e/k nangcap &7- Lò rèn cường hóa & ép Sách Phép / Kỹ Năng"));
        player.sendMessage(ColorUtil.toComponent(en ? "&e/k suado &7- Repair held item" : "&e/k suado &7- Sửa chữa trang bị đang cầm"));
        player.sendMessage(ColorUtil.toComponent(en
                ? "&e/k shop [food|weapon|ring|potion|book] &7- Open 5-Category RPG Shop"
                : "&e/k shop [doan|vukhi|nhan|thuoc|sach] &7- Mở Menu Tổng 5 Cửa Hàng RPG"));
        player.sendMessage(ColorUtil.toComponent(en ? "&e/k nhan &7- Open Ring & Relic Vault" : "&e/k nhan &7- Mở kho Nhẫn & Cổ Khí"));
        player.sendMessage(ColorUtil.toComponent(en ? "&e/k tpgate &7- Teleport near active Gate (10s CD)" : "&e/k tpgate &7- Dịch chuyển an toàn tới gần Cánh Cổng (10s CD)"));
        player.sendMessage(ColorUtil.toComponent(en ? "&e/k leave &7- Retreat from Gate Dungeon" : "&e/k leave &7- Rút lui an toàn khỏi Phó Bản Cánh Cổng"));
        if (player.hasPermission("kwokkurpg.admin")) {
            player.sendMessage(ColorUtil.toComponent(en
                    ? "&c/k guild <spawn|undo|setreception|setboard|emergency> &7- Manage Guild Hall & World Bounty"
                    : "&c/k guild <spawn|undo|setreception|setboard|emergency> &7- Dựng Hội Quán, đặt Tiếp Tân/Bảng & Truy Nã"));
            player.sendMessage(ColorUtil.toComponent(en ? "&c/k spawngate [1-5] &7- Admin summon Gate" : "&c/k spawngate [1-5] &7- Admin triệu hồi Cánh Cổng ngay lập tức"));
        }
        player.sendMessage(ColorUtil.toComponent("&8&m=========================================="));
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        List<String> result = new ArrayList<>();
        boolean en = (sender instanceof Player p) && plugin.getPlayerDataManager().getProfile(p).isEnglish();

        if (args.length == 1) {
            List<String> subs = new ArrayList<>(List.of("help", "lang", "tanthu", "guild", "quest", "skill", "nangcap", "suado", "shop", "nhan", "tpgate", "leave"));
            if (sender.hasPermission("kwokkurpg.admin")) subs.add("spawngate");
            String prefix = args[0].toLowerCase(Locale.ROOT);
            for (String s : subs) if (s.startsWith(prefix)) result.add(s);
        } else if (args.length == 2) {
            String first = args[0].toLowerCase(Locale.ROOT);
            String typed = args[1].toLowerCase(Locale.ROOT);
            if ("shop".equals(first)) {
                for (String subKey : ShopCategory.getTabSuggestions(en)) if (subKey.startsWith(typed)) result.add(subKey);
            } else if ("guild".equals(first) || "quest".equals(first)) {
                List<String> gSubs = new ArrayList<>(List.of("register", "board", "active", "card", "tpbounty"));
                if (sender.hasPermission("kwokkurpg.admin")) gSubs.addAll(List.of("spawn", "undo", "setreception", "setboard", "emergency"));
                for (String s : gSubs) if (s.startsWith(typed)) result.add(s);
            } else if ("lang".equals(first)) {
                for (String l : List.of("vi", "en")) if (l.startsWith(typed)) result.add(l);
            } else if ("spawngate".equals(first) && sender.hasPermission("kwokkurpg.admin")) {
                for (String t : List.of("1", "2", "3", "4", "5")) if (t.startsWith(typed)) result.add(t);
            }
        }
        return result;
    }
}
