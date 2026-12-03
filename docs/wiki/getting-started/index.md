---
title: Getting Started
description: Install UltimateTools and apply your first Minecraft tool enchantment book.
order: 1
categoryOrder: 1
---

# Install UltimateTools

1. Check the supported Minecraft versions and server types for the selected release on the [UltimateTools marketplace page](https://songoda-reborn.com/plugins/ultimatetools).
2. Download the release JAR and place it in the server's `plugins` directory.
3. Start the server and confirm UltimateTools loads successfully.
4. Review `plugins/UltimateTools/config.yml` and adjust the block blacklists before distributing enchanted tools.

UltimateTools supports Folia in the current plugin manifest. Its optional integrations include ProtocolLib, PlaceholderAPI, WorldGuard, GriefPrevention, and UltimateClaims; availability depends on the installed plugin versions.

## Give and apply an enchantment book

An administrator with `ultimatetools.givebook` can give an enchantment book with:

```text
/ultimatetools givebook MULTI_TOOL
```

The command also accepts a player name:

```text
/ultimatetools givebook VEIN_MINER Alex
```

In a normal inventory, place the enchanted book on the cursor and click a compatible tool. UltimateTools consumes one book when it applies an enchantment. The current handler does not apply these books from the Creative inventory.

See [built-in enchantments](../features/built-in-enchantments.md) for compatible tool types and effects.
