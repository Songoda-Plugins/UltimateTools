---
title: "Troubleshooting"
description: "Fix common UltimateTools book, chest link, and mining problems."
order: 0
categoryOrder: 5
---

# Troubleshooting

## The book doesn't apply

Use a normal inventory and click a [compatible tool](../features/built-in-enchantments.md) with the book on your cursor. If the tool already has that enchant, the book won't be used.

## Drops don't reach the chest

Left-click a regular chest without sneaking while holding a tool with Remote Loot to link or unlink it. You must be able to interact with the chest. If drops land at the source, check for a full or missing chest or a [blacklisted block](../configuration/index.md). Mob drops need a hit from a linked melee tool and kill credit; projectiles don't route drops.

## Blast or Vein Miner skips blocks

Check for protection, a nearly worn-out tool, or an unloaded chunk. Blast also skips blacklisted blocks; Vein Miner only breaks matching ore. The [enchant guide](../features/index.md) explains the rest.

## A command is denied

Check [commands and permissions](../getting-started/commands-and-permissions.md) for the node your permissions plugin needs.
