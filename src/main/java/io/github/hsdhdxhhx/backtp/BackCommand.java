package io.github.hsdhdxhhx.backtp;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public final class BackCommand implements CommandExecutor, TabCompleter {

    private final BackTPPlugin plugin;
    private final BackManager manager;

    public BackCommand(BackTPPlugin plugin, BackManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            plugin.sendMessage(sender, "players-only");
            return true;
        }
        if (!player.hasPermission("backtp.back")) {
            plugin.sendMessage(player, "no-permission");
            return true;
        }
        manager.startBackTeleport(player);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        return Collections.emptyList();
    }
}
