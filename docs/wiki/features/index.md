---
title: "Enchants"
description: "What Multi Tool, Remote Loot, Blast, and Vein Miner do, which tools they fit, and how they combine."
order: 0
hidden: false
categoryOrder: 2
---

# UltimateTools enchants

UltimateTools ships four enchants. A tool can carry several at once, and they work together.

## At a glance

| Enchant | Fits | What it does |
| --- | --- | --- |
| <Text color="#fbbf24"><b>Multi Tool</b></Text> | Pickaxe, axe, shovel | Turns into the right tool for the block you start mining. |
| <Text color="#34d399"><b>Remote Loot</b></Text> | Sword, axe, pickaxe, shovel | Sends block and mob drops to a linked chest. |
| <Text color="#fb7185"><b>Blast</b></Text> | Pickaxe, shovel | Clears a 3×3×3 cube behind the block you break. |
| <Text color="#38bdf8"><b>Vein Miner</b></Text> | Pickaxe | Breaks the same ore around the one you mine. |

Tool types are matched by name, so every tier is supported, including tiers added by newer Minecraft versions.

## Multi Tool

Left-click a block to start mining it. If the block is mined faster with a pickaxe, axe, or shovel than with the tool in your hand, the tool changes to that type. It keeps its tier, enchantments, damage, and name.

Blocks without a preferred tool, such as glass, leave the tool as it is.

## Remote Loot

1. Hold the tool and left-click a chest without sneaking. The tool is now linked to that chest.
2. Break blocks or kill mobs with the tool. The drops go into the chest instead of onto the ground.
3. Left-click any chest again to unlink.

Things to know:

- Drops are calculated the same way as a normal break, so Fortune and Silk Touch apply and a tool that cannot harvest a block yields nothing.
- Normal block breaks send the actual dropped items, including changes from custom-loot plugins. Drops disabled by an autosell or other plugin are not recreated.
- If the chest is full, removed, or its chunk cannot be loaded, undelivered drops fall where the block was broken or the mob died.
- The chest can be anywhere. Its chunk is loaded when a delivery arrives.
- Experience still drops at the block or mob.
- Chests, shulker boxes, spawners, and the blocks in <Text color="#38bdf8"><code>Sync Touch Blacklist</code></Text> keep their normal drops.
- Only a regular chest can be linked. If a protection plugin denies you access to the chest, the click does nothing.

## Blast

Breaking a block also clears a 3×3×3 cube. The cube sits one block past the broken block, in the direction you are facing. Look steeply up or down to dig vertically.

Air, liquids, unbreakable blocks such as bedrock, and the blocks in <Text color="#38bdf8"><code>Blast Blacklist</code></Text> are skipped.

## Vein Miner

Breaking an ore also breaks every block of that same ore within three blocks in each direction. Deepslate and regular variants count as different ores. Ancient debris is included.

## Rules shared by Blast and Vein Miner

- **Protection:** the starting block and every extra block are checked through SongodaCore's registered protection hooks. Each extra block also fires a cancellable block-break event for other protection and custom-block plugins. Denied or cancelled extra blocks stay in place.
- **Durability:** each extra block costs one durability point, with the normal Unbreaking chance. Mining stops before the tool would break. Unbreakable tools take no wear.
- **Creative mode:** extra blocks are removed without drops or wear.
- **Remote Loot:** on a linked tool, drops from the extra blocks go to the chest too.
- **Experience:** extra blocks do not drop experience.

<Callout variant="info">
  On Folia, Blast and Vein Miner only break blocks in the region the player is mining in. A cube that crosses a region border is cleared up to that border.
</Callout>

## Glow

Enchanted tools show the enchantment glint. Tools enchanted by UltimateTools 3 or older carried a hidden marker enchant to fake the glint; it is replaced by the item's glint setting when the tool is converted.
