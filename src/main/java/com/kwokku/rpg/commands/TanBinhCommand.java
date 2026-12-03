package com.kwokku.rpg.commands;

import com.kwokku.rpg.KwokkuRPG;
import com.kwokku.rpg.models.PlayerProfile;
import com.kwokku.rpg.utils.ColorUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class TanBinhCommand implements CommandExecutor {

    private final KwokkuRPG plugin;

    public TanBinhCommand(KwokkuRPG plugin) {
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

        if (!player.hasPermission("kwokkurpg.tanbinh")) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cBạn không có quyền sử dụng lệnh này!"
            ));
            return true;
        }

        PlayerProfile profile = plugin.getPlayerDataManager().getProfile(player.getUniqueId());
        if (profile.hasClaimedTanBinh()) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&cBạn đã nhận gói Tân Binh rồi! Mỗi tài khoản chỉ được nhận &e1 lần duy nhất&c."
            ));
            player.playSound(player.getLocation(), "entity.villager.no", 1.0f, 1.0f);
            return true;
        }

        profile.setClaimedTanBinh(true);
        plugin.getPlayerDataManager().saveProfile(profile);

        List<ItemStack> items = new ArrayList<>();
        items.add(plugin.getWeaponManager().createTanBinhSword());
        items.addAll(plugin.getWeaponManager().createStarterArmor());

        boolean dropped = false;
        for (ItemStack item : items) {
            Map<Integer, ItemStack> leftover = player.getInventory().addItem(item);
            if (!leftover.isEmpty()) {
                dropped = true;
                for (ItemStack drop : leftover.values()) {
                    player.getWorld().dropItemNaturally(player.getLocation(), drop);
                }
            }
        }

        player.sendMessage(ColorUtil.toComponent(
                plugin.getPrefix() + "&aChúc mừng! Bạn đã nhận &bBộ Giáp Tân Binh &avà &6&l⚔ Kiếm Tân Binh [+0]&a!"
        ));
        if (dropped) {
            player.sendMessage(ColorUtil.toComponent(
                    plugin.getPrefix() + "&eTúi đồ đã đầy, một số vật phẩm được thả ngay dưới chân bạn!"
            ));
        }

        player.playSound(player.getLocation(), "entity.player.levelup", 1.0f, 1.1f);
        return true;
    }
}
