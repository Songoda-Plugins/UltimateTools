---
title: "Commands & Permissions"
description: "Learn UltimateTools commands and the permission nodes that control them."
order: 1
hidden: false
---

# Commands and permissions

Use <Text color="#fbbf24"><code>/ultimatetools</code></Text> or its alias <Text color="#fbbf24"><code>/uto</code></Text> to manage UltimateTools. The permission column shows the node required for each command.

## Commands

| Command | What it does | Permission |
| --- | --- | --- |
| <Text color="#fbbf24"><code>/uto</code></Text> | Shows command help. | No command-specific permission. |
| <Text color="#fbbf24"><code>/uto givebook &lt;enchant&gt;</code></Text> | Gives you an enchant book. Players only. | <Text color="#a78bfa"><code>ultimatetools.givebook</code></Text> |
| <Text color="#fbbf24"><code>/uto givebook &lt;enchant&gt; &lt;player&gt;</code></Text> | Gives an enchant book to an online player. Works from the console. | <Text color="#a78bfa"><code>ultimatetools.givebook</code></Text> |
| <Text color="#fbbf24"><code>/uto reload</code></Text> | Reloads the plugin configuration and language files. | <Text color="#a78bfa"><code>ultimatetools.reload</code></Text> |

Enchant names are <Text color="#38bdf8"><code>MULTI_TOOL</code></Text>, <Text color="#38bdf8"><code>REMOTE_LOOT</code></Text>, <Text color="#38bdf8"><code>BLAST</code></Text>, and <Text color="#38bdf8"><code>VEIN_MINER</code></Text>. They are not case sensitive.

If the target's inventory is full, the book drops at their feet.

## Using enchants

Applying a book and using an enchanted tool need no permission. Control access by controlling who receives books.

Command and event messages are in <Text color="#38bdf8"><code>plugins/UltimateTools/lang.yml</code></Text>. The reload command reloads language and configuration files.
