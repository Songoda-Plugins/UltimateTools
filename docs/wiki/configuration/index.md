---
title: Configuration
description: Configure UltimateTools Minecraft Remote Loot and Blast block blacklists in config.yml.
order: 1
categoryOrder: 3
---

# UltimateTools configuration

UltimateTools stores its operator settings in `plugins/UltimateTools/config.yml`. The current configuration contains two material blacklists under `Main`.

| YAML key | Default blocks | Used by |
| --- | --- | --- |
| `Main.Sync Touch Blacklist` | `CHEST`, `FURNACE`, `HOPPER` | Prevents Remote Loot from operating on blocks used for stored data. |
| `Main.Blast Blacklist` | `END_PORTAL`, `END_PORTAL_FRAME`, `HOPPER`, `CHEST`, `FURNACE` | Prevents Blast from breaking these blocks. |

Example:

```yaml
Main:
  Sync Touch Blacklist:
    - CHEST
    - FURNACE
    - HOPPER
  Blast Blacklist:
    - END_PORTAL
    - END_PORTAL_FRAME
    - HOPPER
    - CHEST
    - FURNACE
```

Use Bukkit material names. Invalid names are skipped and written to the server log when configuration loads. Add blocks from storage or protection plugins if those blocks should not be handled by Remote Loot or Blast.

Run `/ultimatetools reload` with `ultimatetools.reload`, or restart the server, after changing the file.
