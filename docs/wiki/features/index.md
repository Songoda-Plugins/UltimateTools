---
title: "Enchants"
description: "How the four UltimateTools enchantments work with tools, block drops, and chest links."
order: 0
hidden: false
categoryOrder: 2
---

# UltimateTools enchants

You can put more than one enchant on a compatible tool. For the book IDs and tool types, see [built-in enchantments](built-in-enchantments.md).

## Multi Tool

Start mining with the tool. It switches between pickaxe, axe, and shovel when another type mines that block faster. It keeps its tier, enchantments, damage, and name.

## Remote Loot

1. Hold the enchanted tool and left-click a regular chest without sneaking. You need permission to interact with the chest.
2. Mine with that tool to send eligible item drops to the chest. For mobs, the plugin records the linked chest at the melee hit. It only routes the drops if the server still credits that attacker with the kill. Switching tools after a hit won't change the link, and projectile kills don't count.
3. Left-click a chest again to unlink.

If the chest is full, gone, or unavailable, undelivered items drop where you mined the block or killed the mob. XP stays at the source. Drops suppressed by another plugin aren't recreated. Chests, shulker boxes, spawners, and blocks on the [Remote Loot blacklist](../configuration/index.md) keep their normal drops.

## Blast and Vein Miner

- **Blast** clears a 3 x 3 x 3 area centered one block farther in the direction you're digging. It skips air, liquids, unbreakable blocks, and the [Blast blacklist](../configuration/index.md).
- **Vein Miner** breaks matching ore in a cube extending three blocks in each direction from the starting ore. Regular and deepslate variants are separate. Ancient debris counts too.

Extra breaks use the normal server rules for tool wear, item drops, and XP. Protection and custom-drop plugins can still change or cancel each extra break. Near-worn tools stop doing extra work before their last durability point. Creative extra breaks don't drop items or wear the tool. With Remote Loot linked, eligible extra drops go to the chest too.

On a region-threaded server, extra breaks don't cross into blocks owned by another region.
