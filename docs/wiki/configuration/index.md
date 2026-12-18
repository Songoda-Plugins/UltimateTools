---
title: "Configuration"
description: "Set separate block blacklists for Remote Loot and Blast."
order: 0
categoryOrder: 3
---

# UltimateTools configuration

Open `plugins/UltimateTools/config.yml` and look under `Main`.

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

## Enchantment display names

Edit the values under `Enchant Names` in `plugins/UltimateTools/lang.yml`. For example:

```yaml
Enchant Names:
  MULTI_TOOL: "Outil multifonction"
  REMOTE_LOOT: "Butin à distance"
  BLAST: "Explosion"
  VEIN_MINER: "Mineur de filons"
```

Keep the keys in English. They are the IDs used in commands such as `/uto givebook VEIN_MINER` and stored on items. Missing or blank names use their English defaults.

Run `/uto reload` to apply the names to new enchantment lore and give-book messages. Existing books and tools keep their saved lore and continue to work.
