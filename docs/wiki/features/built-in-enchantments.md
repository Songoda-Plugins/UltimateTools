---
title: Built-in Enchantments
description: Learn how UltimateTools Minecraft Multi Tool, Remote Loot, Blast, and Vein Miner enchantments work.
order: 1
categoryOrder: 2
---

# Built-in tool enchantments

UltimateTools ships four enchantments. The book must match a supported tool type, and the effect runs only while the enchanted tool is held.

| Enchantment | Applicable tools | Effect |
| --- | --- | --- |
| `MULTI_TOOL` | Pickaxe, axe, shovel | Selects the corresponding tool type for the block being mined while preserving the item's metadata. |
| `REMOTE_LOOT` | Sword, axe, pickaxe, shovel | Left-click a chest while holding the enchanted tool to link or unlink it. Routable block drops and mob drops are sent to the linked chest. |
| `BLAST` | Pickaxe, shovel | Breaking a block also checks a 3 by 3 by 3 area one block ahead in the player's digging direction. Air, liquids, unbreakable blocks, and configured blacklisted blocks are skipped. |
| `VEIN_MINER` | Pickaxe | Breaking an ore also checks nearby blocks of the same ore within a radius of three blocks. |

## Remote Loot chest links

Hold an enchanted Remote Loot tool and left-click a chest to toggle its link. Do not sneak while clicking. The plugin checks whether the player may interact with the chest before creating the link. Use the tool with the link active to route supported drops. The `Sync Touch Blacklist` prevents the enchantment from routing blocks listed there.

## Protect storage and plugin blocks

Blast can break nearby blocks, so review `Blast Blacklist` before enabling it for players. The defaults exclude portal blocks, hoppers, chests, and furnaces. Add blocks used by other plugins to the relevant list when those blocks should not be processed by these enchantments.
