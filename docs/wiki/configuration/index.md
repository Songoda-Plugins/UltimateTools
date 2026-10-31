---
title: "Configuration"
description: "Reference for UltimateTools config.yml and lang.yml."
order: 0
hidden: false
categoryOrder: 3
---

# Configuration

UltimateTools reads its settings from <Text color="#38bdf8"><code>plugins/UltimateTools/config.yml</code></Text>. Keep setting names, spaces, and capitalization exactly as shown.

<Callout variant="info">
  You can edit the config while the server is stopped, then start it again. On a running server, use <Text color="#fbbf24"><code>/uto reload</code></Text>.
</Callout>

## Shipped defaults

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

| Setting | Effect |
| --- | --- |
| <Text color="#38bdf8"><code>Main.Sync Touch Blacklist</code></Text> | Blocks whose drops are never sent to a Remote Loot chest. They drop normally. |
| <Text color="#38bdf8"><code>Main.Blast Blacklist</code></Text> | Blocks a Blast tool never breaks as part of its cube. |

Both lists take Minecraft block names such as <Text color="#8b5cf6"><code>SPAWNER</code></Text>. Add blocks that other plugins store data in, so that data is not lost. An unknown name is skipped with a warning in the console.

## Messages

All messages are in <Text color="#38bdf8"><code>plugins/UltimateTools/lang.yml</code></Text> and use MiniMessage formatting. The file also holds the enchant book name and the lore line added to enchanted tools:

```yaml
Item:
  Book Name: "<!italic><yellow>Enchanted Book"
  Enchant Lore: "<!italic><gray><enchant>"
```

Changing these affects books and tools enchanted afterwards. Existing items keep their text.
