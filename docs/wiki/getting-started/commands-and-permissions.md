---
title: Commands and Permissions
description: UltimateTools Minecraft commands for giving enchantment books and reloading tool enchant configuration.
order: 1
categoryOrder: 1
---

# Commands and permissions

The command root is `/ultimatetools`, with the alias `/uto`.

| Command | What it does | Permission |
| --- | --- | --- |
| `/ultimatetools` | Shows the help header and available commands. | None declared by the command handler. |
| `/ultimatetools givebook <enchant>` | Gives the sender a book for a built-in enchantment. | `ultimatetools.givebook` |
| `/ultimatetools givebook <enchant> <player>` | Gives the book to an online player. | `ultimatetools.givebook` |
| `/ultimatetools reload` | Reloads UltimateTools configuration. | `ultimatetools.reload` |

The enchantment identifiers for the shipped enchantments are `MULTI_TOOL`, `REMOTE_LOOT`, `BLAST`, and `VEIN_MINER`. Tab completion lists registered enchantment IDs.

For command access, assign the explicit permission nodes above through the server's permissions plugin. See [built-in enchantments](../features/built-in-enchantments.md) for the tool types each book can enchant.
