package com.kwokku.rpg.commands;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PortalTier;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class SpawnGateCommand implements CommandExecutor, TabCompleter {

    private final KwokkuRPG plugin;

    public SpawnGateCommand(KwokkuRPG plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cChỉ Admin trong game mới có thể sử dụng lệnh này!"
            ));
            return true;
        }

        if (!player.isOp() && !player.hasPermission("kwokkurpg.admin")) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cBạn không có quyền thực hiện lệnh quản trị này!"
            ));
            return true;
        }

        PortalTier forcedTier = null;
        if (args.length >= 1) {
            try {
                int tierNum = Integer.parseInt(args[0]);
                forcedTier = PortalTier.fromNumber(tierNum);
            } catch (NumberFormatException ignored) {
                forcedTier = null;
            }

            if (forcedTier == null) {
                player.sendMessage(ColorUtil.toComponent(
                        plugin.getPrefix() + "&cTầng không hợp lệ! Dùng: &e/spawngate [1-5] &7(1: Rừng Rậm, 2: Hầm Mộ, 3: Núi Lửa, 4: Đỉnh Tuyết, 5: Vực Thẳm)"
                ));
                return true;
            }
        }

        plugin.getPortalManager().spawnGateImmediateForAdmin(player, forcedTier);
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String alias,
            @NotNull String[] args
    ) {
        if (args.length == 1) {
            return List.of("1", "2", "3", "4", "5");
        }
        return List.of();
    }
}
