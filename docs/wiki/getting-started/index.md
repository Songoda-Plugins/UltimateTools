---
title: "Getting Started"
description: "Install UltimateTools and apply your first enchantment book."
order: 0
categoryOrder: 1
---

# Install UltimateTools

1. Check the Minecraft versions and server types for the release you want on the [UltimateTools marketplace page](https://songoda-reborn.com/plugins/ultimatetools).
2. Put the release JAR in your server's `plugins` folder, start the server, and check that UltimateTools loads.
3. Review the [block blacklists](../configuration/index.md) before handing out books.

The v5 release has been startup-tested on Paper 1.21.11, Folia 26.1.2, and Purpur 26.3. On older servers, use a compatible legacy release rather than replacing it with v5.

## Try a book

In game, run this with `ultimatetools.givebook`:

```text
/uto givebook MULTI_TOOL
```

Pick up the book with your cursor, then click a compatible tool in your normal inventory. A successful application uses one book. Creative inventory clicks don't apply books.

See [book IDs and compatible tools](../features/built-in-enchantments.md) or [give a book to another player](commands-and-permissions.md).

## Upgrading from an older UltimateTools build

Back up your server first. Existing enchanted tools and books update as players join, pick up old items, or use them in their inventory. Try an old tool and its chest link before rolling the update out to everyone.
