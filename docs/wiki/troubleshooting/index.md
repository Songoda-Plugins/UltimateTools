---
title: Troubleshooting
description: Troubleshoot UltimateTools Minecraft enchantment books, tool compatibility, Remote Loot links, and block blacklists.
order: 1
categoryOrder: 4
---

# UltimateTools troubleshooting

## A book does not apply

- Confirm that the enchantment supports the target tool type.
- Put the enchanted book on the cursor and click the tool in a normal inventory.
- Check that the tool does not already have that enchantment.
- Creative inventory clicks are not supported by the book application handler.

## Remote Loot does not link or deliver drops

- Confirm the held tool has `REMOTE_LOOT` and supports that enchantment.
- Left-click a chest without sneaking; right-click does not create a link.
- Make sure the player can interact with the chest and that the block or drop type is routable.
- Check `Main.Sync Touch Blacklist` for blocks that should not participate in remote loot.

## Blast skips blocks

Blast skips air, liquids, unbreakable blocks, and entries in `Main.Blast Blacklist`. Check the list before changing it, especially if other plugins store data in block states.

## A command is denied

Use `/ultimatetools` or `/uto` for help, then assign `ultimatetools.givebook` or `ultimatetools.reload` as appropriate.
