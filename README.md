# SlEnchanterDisable

A lightweight Paper/Folia plugin that lets server admins disable specific enchantments. Players won't be able to obtain disabled enchantments from enchanting tables, villager trades, or any other source.

## Features

- Toggle any enchantment on/off via in-game GUI (`/ed`)
- Automatically replaces blocked enchantments in the enchanting table with allowed ones
- Optionally purge existing disabled enchantments from player inventories
- Supports enchanted books (stored enchants are also stripped)
- Bypass permission for admins/VIPs
- Hot-reload config without server restart
- Folia compatible (thread-safe)

## Requirements

- Paper 1.21.x or any Paper/Folia fork
- Java 21+

## Installation

1. Download `SlEnchanterDisable-1.0.0.jar` from [Releases](../../releases)
2. Drop it into your server's `plugins/` folder
3. Restart the server
4. Use `/ed` to open the enchantment toggle GUI

## Commands

| Command | Description | Permission |
|---------|-------------|------------|
| `/ed` | Open enchantment toggle GUI | `slenchanterdisable.admin` |
| `/ed reload` | Reload config from disk | `slenchanterdisable.reload` |

## Permissions

| Permission | Description | Default |
|------------|-------------|---------|
| `slenchanterdisable.admin` | Access to `/ed` GUI | op |
| `slenchanterdisable.reload` | Reload plugin config | op |
| `slenchanterdisable.bypass` | Items won't be stripped of disabled enchants | op |

## Configuration

`config.yml` is generated on first run. Each enchantment can be set to `true` (disabled/blocked) or `false` (allowed).

```yaml
PurgeExistingDisabledEnchantedItemsToo: true
enchants:
  sharpness: false
  mending: false
  protection: false
  # ... all enchantments listed
```

Set `PurgeExistingDisabledEnchantedItemsToo` to `true` to automatically strip disabled enchantments from items in player inventories on join, inventory open, item pickup, and item consume.

## How it works

- When a player uses an enchanting table, blocked enchantments are replaced with random allowed ones
- Villager trades offering blocked enchantments are cancelled
- If purge mode is enabled, existing items with blocked enchantments get those enchantments removed
- Players with the bypass permission are exempt from purging
- Config changes are saved when the server stops or when you run `/ed reload`

## Building from source

```
mvn clean package
```

Output JAR: `target/SlEnchanterDisable-1.0.0.jar`

## License

MIT
