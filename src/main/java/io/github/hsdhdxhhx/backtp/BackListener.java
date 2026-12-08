package io.github.hsdhdxhhx.backtp;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;

public final class BackListener implements Listener {

    private final BackTPPlugin plugin;
    private final BackManager manager;

    public BackListener(BackTPPlugin plugin, BackManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        if (manager.shouldTrackTeleport(event)) {
            manager.setLastLocation(event.getPlayer().getUniqueId(), event.getFrom());
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (!manager.isSaveOnDeath()) {
            return;
        }
        Player player = event.getEntity();
        if (!player.hasPermission("backtp.death")) {
            return;
        }
        if (manager.isWorldDisabled(player.getWorld())) {
            return;
        }
        manager.setLastLocation(player.getUniqueId(), player.getLocation());
        plugin.sendMessage(player, "death-saved");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!manager.hasPendingWarmup(player.getUniqueId())) {
            return;
        }
        if (event.hasChangedBlock()) {
            manager.cancelWarmup(player, "warmup-cancelled-move");
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (manager.hasPendingWarmup(player.getUniqueId())) {
            manager.cancelWarmup(player, "warmup-cancelled-damage");
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        manager.cancelWarmupSilent(event.getPlayer().getUniqueId());
    }
}
