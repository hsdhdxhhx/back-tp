package io.github.hsdhdxhhx.backtp;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BackManager {

    private final BackTPPlugin plugin;
    private final Map<UUID, Location> lastLocations = new HashMap<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private final Map<UUID, BukkitTask> pendingWarmups = new HashMap<>();
    private final Set<UUID> internalTeleports = ConcurrentHashMap.newKeySet();

    private int warmupSeconds;
    private int cooldownSeconds;
    private boolean saveOnDeath;
    private boolean saveOnTeleport;
    private double minTeleportDistance;
    private Set<PlayerTeleportEvent.TeleportCause> allowedCauses = EnumSet.noneOf(PlayerTeleportEvent.TeleportCause.class);
    private Set<String> disabledWorlds = new HashSet<>();

    public BackManager(BackTPPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadConfig(FileConfiguration config) {
        this.warmupSeconds = Math.max(0, config.getInt("warmup-seconds", 3));
        this.cooldownSeconds = Math.max(0, config.getInt("cooldown-seconds", 15));
        this.saveOnDeath = config.getBoolean("save-on-death", true);
        this.saveOnTeleport = config.getBoolean("save-on-teleport", true);
        this.minTeleportDistance = Math.max(0.0, config.getDouble("min-teleport-distance", 5.0));

        Set<PlayerTeleportEvent.TeleportCause> causes = EnumSet.noneOf(PlayerTeleportEvent.TeleportCause.class);
        List<String> causeList = config.getStringList("teleport-causes");
        if (causeList.isEmpty()) {
            causes.add(PlayerTeleportEvent.TeleportCause.COMMAND);
            causes.add(PlayerTeleportEvent.TeleportCause.PLUGIN);
            causes.add(PlayerTeleportEvent.TeleportCause.ENDER_PEARL);
        } else {
            for (String entry : causeList) {
                try {
                    causes.add(PlayerTeleportEvent.TeleportCause.valueOf(entry.trim().toUpperCase(Locale.ROOT)));
                } catch (IllegalArgumentException ignored) {
                    plugin.getLogger().warning("Unknown teleport cause in config.yml: " + entry);
                }
            }
        }
        this.allowedCauses = causes;

        Set<String> worlds = new HashSet<>();
        for (String worldName : config.getStringList("disabled-worlds")) {
            if (worldName != null && !worldName.isBlank()) {
                worlds.add(worldName.trim().toLowerCase(Locale.ROOT));
            }
        }
        this.disabledWorlds = worlds;
    }

    public boolean isSaveOnDeath() {
        return saveOnDeath;
    }

    public boolean isWorldDisabled(World world) {
        if (world == null) {
            return true;
        }
        return disabledWorlds.contains(world.getName().toLowerCase(Locale.ROOT));
    }

    public boolean shouldTrackTeleport(PlayerTeleportEvent event) {
        if (!saveOnTeleport) {
            return false;
        }

        Player player = event.getPlayer();
        if (internalTeleports.contains(player.getUniqueId())) {
            return false;
        }

        if (player.getGameMode() == GameMode.SPECTATOR
                || event.getCause() == PlayerTeleportEvent.TeleportCause.SPECTATE) {
            return false;
        }

        if (!allowedCauses.contains(event.getCause())) {
            return false;
        }

        Location from = event.getFrom();
        Location to = event.getTo();
        if (from == null || to == null || from.getWorld() == null || to.getWorld() == null) {
            return false;
        }

        if (isWorldDisabled(from.getWorld())) {
            return false;
        }

        if (from.getWorld().equals(to.getWorld()) && minTeleportDistance > 0.0) {
            double minDistSq = minTeleportDistance * minTeleportDistance;
            if (from.distanceSquared(to) < minDistSq) {
                return false;
            }
        }

        return true;
    }

    public void setLastLocation(UUID uuid, Location location) {
        if (location == null || location.getWorld() == null) {
            return;
        }
        lastLocations.put(uuid, location.clone());
    }

    public Location getLastLocation(UUID uuid) {
        Location loc = lastLocations.get(uuid);
        return loc != null ? loc.clone() : null;
    }

    public boolean hasPendingWarmup(UUID uuid) {
        return pendingWarmups.containsKey(uuid);
    }

    public void cancelWarmup(Player player, String messageKey) {
        BukkitTask task = pendingWarmups.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
            plugin.sendMessage(player, messageKey);
        }
    }

    public void cancelWarmupSilent(UUID uuid) {
        BukkitTask task = pendingWarmups.remove(uuid);
        if (task != null) {
            task.cancel();
        }
    }

    public void cancelAllWarmups() {
        for (BukkitTask task : pendingWarmups.values()) {
            task.cancel();
        }
        pendingWarmups.clear();
        internalTeleports.clear();
    }

    public long getRemainingCooldownSeconds(Player player) {
        if (cooldownSeconds <= 0 || player.hasPermission("backtp.bypass.cooldown")) {
            return 0L;
        }
        Long lastUse = cooldowns.get(player.getUniqueId());
        if (lastUse == null) {
            return 0L;
        }
        long elapsedMillis = System.currentTimeMillis() - lastUse;
        long totalMillis = cooldownSeconds * 1000L;
        if (elapsedMillis >= totalMillis) {
            return 0L;
        }
        return (long) Math.ceil((totalMillis - elapsedMillis) / 1000.0);
    }

    public void startBackTeleport(Player player) {
        UUID uuid = player.getUniqueId();

        if (hasPendingWarmup(uuid)) {
            plugin.sendMessage(player, "already-warming-up");
            return;
        }

        Location target = getLastLocation(uuid);
        if (target == null) {
            plugin.sendMessage(player, "no-location");
            return;
        }

        if (target.getWorld() == null || Bukkit.getWorld(target.getWorld().getUID()) == null) {
            plugin.sendMessage(player, "world-unloaded");
            return;
        }

        if (isWorldDisabled(player.getWorld()) || isWorldDisabled(target.getWorld())) {
            plugin.sendMessage(player, "world-disabled");
            return;
        }

        long remaining = getRemainingCooldownSeconds(player);
        if (remaining > 0L) {
            plugin.sendMessage(player, "cooldown", "{seconds}", String.valueOf(remaining));
            return;
        }

        if (warmupSeconds <= 0 || player.hasPermission("backtp.bypass.warmup")) {
            executeTeleport(player, target);
            return;
        }

        plugin.sendMessage(player, "warmup-start", "{seconds}", String.valueOf(warmupSeconds));
        BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            pendingWarmups.remove(uuid);
            if (!player.isOnline()) {
                return;
            }
            Location latestTarget = getLastLocation(uuid);
            if (latestTarget == null) {
                plugin.sendMessage(player, "no-location");
                return;
            }
            executeTeleport(player, latestTarget);
        }, warmupSeconds * 20L);

        pendingWarmups.put(uuid, task);
    }

    private void executeTeleport(Player player, Location target) {
        if (target.getWorld() == null || Bukkit.getWorld(target.getWorld().getUID()) == null) {
            plugin.sendMessage(player, "world-unloaded");
            return;
        }

        if (isWorldDisabled(player.getWorld()) || isWorldDisabled(target.getWorld())) {
            plugin.sendMessage(player, "world-disabled");
            return;
        }

        UUID uuid = player.getUniqueId();
        Location previous = player.getLocation().clone();

        internalTeleports.add(uuid);
        player.teleportAsync(target, PlayerTeleportEvent.TeleportCause.PLUGIN).whenComplete((success, throwable) -> {
            internalTeleports.remove(uuid);
            if (throwable != null || !Boolean.TRUE.equals(success)) {
                return;
            }
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!isWorldDisabled(previous.getWorld())) {
                    setLastLocation(uuid, previous);
                }
                cooldowns.put(uuid, System.currentTimeMillis());
                if (player.isOnline()) {
                    plugin.sendMessage(player, "teleported");
                }
            });
        });
    }
}
