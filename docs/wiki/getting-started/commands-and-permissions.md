---
title: "Commands and Permissions"
description: "Give UltimateTools enchantment books and reload the plugin configuration."
order: 1
---

# Commands and permissions

Use `/ultimatetools` or its short alias `/uto`.

| Command | What it does | Permission |
| --- | --- | --- |
| `/uto` | Shows the help you can use. | None |
| `/uto givebook <enchant>` | Gives you an enchantment book. Players only. | `ultimatetools.givebook` |
| `/uto givebook <enchant> <player>` | Gives a book to an online player. Works from console too. | `ultimatetools.givebook` |
| `/uto reload` | Reloads the plugin settings. | `ultimatetools.reload` |

Use tab completion to find [enchantment IDs](../features/built-in-enchantments.md) and online player names. Enter the full player name. If their inventory is full, the book drops at their feet.

Players don't need a separate permission to apply a book or use the enchanted tool. Edit `plugins/UltimateTools/lang.yml` to change plugin messages.
