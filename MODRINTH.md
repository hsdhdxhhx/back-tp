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
```

## Requirements

- Paper or Purpur 1.21+
- Java 21+

## Support

If this plugin is useful to your server, you can donate via Bitcoin:
`bc1qs80pt6h38dfefuq058tmclzxmm9fmlzqqzmyqy`
