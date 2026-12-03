package com.kwokku.rpg.commands;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class SpawnGateCommand implements CommandExecutor {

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

        plugin.getPortalManager().spawnGateImmediateForAdmin(player);
        return true;
    }
}
