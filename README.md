# BackTP

BackTP tracks a player's previous teleport and death locations and lets them return with `/back`. Using `/back` also updates the saved location to where the player left from so they can toggle between locations.

## Features

- Saves previous location on command, plugin, and ender pearl teleports, ignoring spectator and short-distance teleports.
- Saves death locations for players with `backtp.death`.
- Configurable warmup delay that cancels on block movement or damage.
- Configurable cooldown with permission bypasses for warmup and cooldown.
- Per-world disable list and MiniMessage-formatted messages.

## Commands and Permissions

| Command | Description | Permission | Default |
| --- | --- | --- | --- |
| `/back` | Teleport to your previous saved location | `backtp.back` | `true` |
| `/backtp reload` | Reload `config.yml` | `backtp.admin` | `op` |

| Permission | Description | Default |
| --- | --- | --- |
| `backtp.death` | Save death location for `/back` | `true` |
| `backtp.bypass.warmup` | Skip the `/back` warmup delay | `op` |
| `backtp.bypass.cooldown` | Skip the `/back` cooldown | `op` |

## Default Configuration

```yaml
warmup-seconds: 3
cooldown-seconds: 15
save-on-death: true
save-on-teleport: true
min-teleport-distance: 5.0
teleport-causes:
  - COMMAND
  - PLUGIN
  - ENDER_PEARL
disabled-worlds: []

messages:
  no-location: "<red>You do not have a previous location saved.</red>"
  world-disabled: "<red>You cannot use /back in or to this world.</red>"
  world-unloaded: "<red>Your previous location's world is no longer loaded.</red>"
  already-warming-up: "<yellow>You already have a pending /back teleport.</yellow>"
  warmup-start: "<gray>Teleporting in <white>{seconds}</white> seconds. Do not move or take damage.</gray>"
  warmup-cancelled-move: "<red>Teleport cancelled because you moved.</red>"
  warmup-cancelled-damage: "<red>Teleport cancelled because you took damage.</red>"
  cooldown: "<red>You must wait <white>{seconds}</white> seconds before using /back again.</red>"
  teleported: "<green>Teleported to your previous location.</green>"
  death-saved: "<gray>Death location saved. Use <white>/back</white> to return.</gray>"
  reloaded: "<green>BackTP configuration reloaded.</green>"
  no-permission: "<red>You do not have permission to do that.</red>"
  players-only: "<red>This command can only be used by players.</red>"
  admin-usage: "<yellow>Usage: /backtp reload</yellow>"
```

## Requirements

- Paper or Purpur 1.21+
- Java 21+

## Support

If this plugin is useful to your server, you can donate via Bitcoin:
`bc1qs80pt6h38dfefuq058tmclzxmm9fmlzqqzmyqy`
