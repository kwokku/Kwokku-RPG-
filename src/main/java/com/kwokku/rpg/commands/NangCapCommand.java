package com.kwokku.rpg.commands;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class NangCapCommand implements CommandExecutor {

    private final KwokkuRPG plugin;

    public NangCapCommand(KwokkuRPG plugin) {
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
                    plugin.getPrefix() + "&cChỉ người chơi trong game mới có thể dùng lệnh này!"
            ));
            return true;
        }

        if (!player.hasPermission("kwokkurpg.nangcap")) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cBạn không có quyền sử dụng lệnh này!"
            ));
            return true;
        }

        plugin.getGuiManager().openUpgradeGui(player);
        return true;
    }
}
