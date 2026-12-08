package io.github.hsdhdxhhx.backtp;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class BackTPPlugin extends JavaPlugin {

    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private BackManager backManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.backManager = new BackManager(this);
        this.backManager.loadConfig(getConfig());

        getServer().getPluginManager().registerEvents(new BackListener(this, backManager), this);

        PluginCommand backCmd = getCommand("back");
        if (backCmd != null) {
            BackCommand executor = new BackCommand(this, backManager);
            backCmd.setExecutor(executor);
            backCmd.setTabCompleter(executor);
        }

        PluginCommand adminCmd = getCommand("backtp");
        if (adminCmd != null) {
            BackTPCommand executor = new BackTPCommand(this);
            adminCmd.setExecutor(executor);
            adminCmd.setTabCompleter(executor);
        }
    }

    @Override
    public void onDisable() {
        if (backManager != null) {
            backManager.cancelAllWarmups();
        }
    }

    public void reloadPlugin() {
        reloadConfig();
        backManager.loadConfig(getConfig());
    }

    public void sendMessage(CommandSender sender, String key, String... replacements) {
        String raw = getConfig().getString("messages." + key, "");
        if (raw == null || raw.isEmpty()) {
            return;
        }
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            raw = raw.replace(replacements[i], replacements[i + 1]);
        }
        Component component = miniMessage.deserialize(raw);
        sender.sendMessage(component);
    }
}
