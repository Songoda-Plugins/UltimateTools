---
title: "Developer API"
description: "Add UltimateTools to a plugin, read and apply tool enchants, and listen for enchant events."
order: 0
hidden: false
categoryOrder: 4
---

# Developer API

Use the UltimateTools API to check which enchants an item has, apply enchants, create books, and react when a player enchants a tool. Compile against the separate API artifact and install UltimateTools on the server.

## Maven repository and dependency

Set `ultimateToolsApiVersion` to the published API version matching the UltimateTools build you target.

```xml
<repositories>
    <repository>
        <id>songoda-repo</id>
        <url>https://repo.songoda-reborn.com/repository/maven-public/</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.songoda</groupId>
        <artifactId>UltimateTools-API</artifactId>
        <version>${ultimateToolsApiVersion}</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

Add UltimateTools as a plugin dependency so it loads before your plugin:

```yaml
depend:
  - UltimateTools
```

Use <Text color="#38bdf8"><code>softdepend</code></Text> instead if the integration is optional, and check that UltimateTools is enabled before calling its API.

## Get API access

<Text color="#38bdf8"><code>UltimateToolsApi</code></Text> is a static entry point. Get the manager after UltimateTools has loaded, such as in your plugin's <Text color="#38bdf8"><code>onEnable</code></Text> method:

```java
import com.songoda.ultimatetools.api.UltimateToolsApi;
import com.songoda.ultimatetools.api.manager.EnchantManager;

EnchantManager enchants = UltimateToolsApi.getEnchantManager();
```

## Work with enchants

```java
import com.songoda.ultimatetools.api.enchant.ToolEnchant;
import org.bukkit.inventory.ItemStack;

ToolEnchant veinMiner = enchants.getEnchant("VEIN_MINER");

boolean hasIt = enchants.hasEnchant(item, veinMiner);
boolean added = enchants.applyEnchant(item, veinMiner);
ItemStack book = enchants.createBook(veinMiner);
```

| Method | Purpose |
| --- | --- |
| <Text color="#38bdf8"><code>getEnchants()</code></Text> | Lists every registered enchant. |
| <Text color="#38bdf8"><code>getEnchants(ItemStack)</code></Text> | Lists the enchants on an item. |
| <Text color="#38bdf8"><code>isEnchanted</code></Text> / <Text color="#38bdf8"><code>hasEnchant</code></Text> | Tests an item. |
| <Text color="#38bdf8"><code>applyEnchant</code></Text> | Adds an enchant if the item is a fitting tool and does not have it yet. |
| <Text color="#38bdf8"><code>createBook</code></Text> | Creates the book players apply. |
| <Text color="#38bdf8"><code>registerEnchant</code></Text> | Registers your own <Text color="#38bdf8"><code>ToolEnchant</code></Text> so it can be given and applied. Its behaviour is yours to implement with your own listeners. |

Enchant ids are stored on the item's persistent data container under <Text color="#38bdf8"><code>UltimateToolsApi.getENCHANTS_KEY()</code></Text>, joined by <Text color="#8b5cf6"><code>;</code></Text>. A Remote Loot link is stored under <Text color="#38bdf8"><code>getREMOTE_LOOT_KEY()</code></Text> as <Text color="#8b5cf6"><code>world:x:y:z</code></Text>.

## Bukkit events

```java
import com.songoda.ultimatetools.api.event.ToolEnchantApplyEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

public final class ToolsListener implements Listener {

    @EventHandler
    public void onApply(ToolEnchantApplyEvent event) {
        if (!event.getPlayer().hasPermission("example.enchant")) {
            event.setCancelled(true);
        }
    }
}
```

<Text color="#38bdf8"><code>ToolEnchantApplyEvent</code></Text> fires before a player applies a book to a tool. It is cancellable. Cancelling leaves the tool unchanged, and the book stays on the cursor unless another enchant on the same book was applied.
