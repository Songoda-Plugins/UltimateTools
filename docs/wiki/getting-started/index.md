---
title: "Getting started"
description: "Install UltimateTools, give an enchant book, and apply it to a tool."
order: 0
hidden: false
categoryOrder: 1
---

# Getting started

UltimateTools works on Paper and Folia for Minecraft 1.20.5 and newer. Download the current jar from the [Songoda Reborn plugin page](https://songoda-reborn.com/plugins/ultimatetools).

## Install the plugin

1. Stop the server.
2. Put the UltimateTools jar in the server's <Text color="#38bdf8"><code>plugins</code></Text> folder.
3. Start the server and let the plugin create its configuration files.
4. Edit <Text color="#38bdf8"><code>plugins/UltimateTools/config.yml</code></Text>, then restart or run <Text color="#fbbf24"><code>/uto reload</code></Text> after changing settings.

## Enchant your first tool

1. Run <Text color="#fbbf24"><code>/uto givebook VEIN_MINER</code></Text> to get an enchant book.
2. Open your inventory and pick the book up with the cursor.
3. Click a pickaxe with the book. The enchant name is added to the pickaxe's lore and the book is used up.
4. Break an ore with the pickaxe.

A book is only used up when it adds something. If the tool already has the enchant, or the enchant does not fit that tool type, the book stays on your cursor.

<Callout variant="success">
**Upgrading from UltimateTools 3 or older? Enchanted tools and books keep working.** UltimateTools converts an old item the first time a player holds, picks up, or clicks it. Remote Loot tools stay linked to their chest.
</Callout>

## Next steps

1. Read the [enchant guide](../features/index.md) to see which tools each enchant fits.
2. Use [commands and permissions](commands-permissions.md) to control who can give books.
3. Adjust the block blacklists in the [configuration guide](../configuration/index.md).

## Why does my enchant book not apply?

Each enchant only fits certain tool types, and a Multi Tool changes type as it is used. Drop the book onto the tool while it has a fitting type. Books cannot be applied in the Creative mode inventory; UltimateTools tells you so in chat when you try.
