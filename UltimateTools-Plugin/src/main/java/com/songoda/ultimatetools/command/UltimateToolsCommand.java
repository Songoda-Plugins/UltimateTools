package com.songoda.ultimatetools.command;

import com.songoda.core.command.annotation.BaseCommand;
import com.songoda.core.command.annotation.Command;
import com.songoda.core.command.annotation.Current;
import com.songoda.core.command.annotation.Param;
import com.songoda.core.command.annotation.Permission;
import com.songoda.core.command.annotation.Sender;
import com.songoda.core.command.annotation.SubCommand;
import com.songoda.core.command.annotation.TabArgs;
import com.songoda.core.command.annotation.TabComplete;
import com.songoda.core.compatibility.folia.SchedulerUtils;
import com.songoda.core.text.MiniMessagePlaceholder;
import com.songoda.core.text.lang.Lang;
import com.songoda.ultimatetools.UltimateTools;
import com.songoda.ultimatetools.api.enchant.ToolEnchant;
import com.songoda.ultimatetools.api.manager.EnchantManager;
import com.songoda.ultimatetools.enchant.EnchantIds;
import net.vortexdevelopment.vinject.annotation.Inject;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Locale;

/**
 * Main command handler for /ultimatetools (/uto).
 */
@Command(value = "ultimatetools", aliases = {"uto"})
public class UltimateToolsCommand {

    @Inject
    private EnchantManager enchantManager;

    @Inject
    private UltimateTools plugin;

    @BaseCommand
    public void baseCommand(@Sender CommandSender sender) {
        Lang.send(sender, "Command.Help.Header");
        if (sender.hasPermission("ultimatetools.givebook")) {
            Lang.send(sender, "Command.Help.Give Book");
        }
        if (sender.hasPermission("ultimatetools.reload")) {
            Lang.send(sender, "Command.Help.Reload");
        }
    }

    @SubCommand("givebook {enchant}")
    @Permission("ultimatetools.givebook")
    public void giveBook(@Sender Player player, @Param("enchant") String enchantId) {
        grantBook(player, enchantId, player);
    }

    @SubCommand("givebook {enchant} {player}")
    @Permission("ultimatetools.givebook")
    public void giveBook(@Sender CommandSender sender, @Param("enchant") String enchantId, @Param("player") String playerName) {
        Player target = Bukkit.getPlayerExact(playerName);
        if (sender instanceof Player viewer && target != null && !viewer.canSee(target)) {
            target = null;
        }
        grantBook(sender, enchantId, target);
    }

    private void grantBook(CommandSender sender, String enchantId, Player target) {
        if (target == null) {
            Lang.send(sender, "Command.Give Book.Player Not Found");
            return;
        }

        ToolEnchant enchant = this.enchantManager.getEnchant(enchantId);
        if (enchant == null) {
            Lang.send(sender, "Command.Give Book.Unknown Enchant", new MiniMessagePlaceholder("enchant", enchantId));
            return;
        }

        Runnable grant = () -> giveBookToTarget(sender, target, enchant);
        if (SchedulerUtils.isOwnedByCurrentRegion(target)) {
            grant.run();
        } else {
            SchedulerUtils.runEntityTask(this.plugin, target, grant,
                    () -> sendFeedback(sender, "Command.Give Book.Player Not Found"));
        }
    }

    private void giveBookToTarget(CommandSender sender, Player target, ToolEnchant enchant) {
        if (!target.isOnline()) {
            sendFeedback(sender, "Command.Give Book.Player Not Found");
            return;
        }

        ItemStack book = this.enchantManager.createBook(enchant);
        // Overflow drops at the target's feet instead of being lost.
        for (ItemStack leftover : target.getInventory().addItem(book).values()) {
            target.getWorld().dropItemNaturally(target.getLocation(), leftover);
        }

        sendFeedback(sender, "Command.Give Book.Given",
                new MiniMessagePlaceholder("enchant", enchant.getDisplayName()),
                new MiniMessagePlaceholder("player", target.getName()));
    }

    private void sendFeedback(CommandSender sender, String key, MiniMessagePlaceholder... placeholders) {
        Runnable feedback = () -> Lang.send(sender, key, placeholders);
        if (sender instanceof Player player) {
            if (SchedulerUtils.isOwnedByCurrentRegion(player)) {
                feedback.run();
            } else {
                SchedulerUtils.runEntityTask(this.plugin, player, feedback, () -> {});
            }
        } else if (SchedulerUtils.isFolia()) {
            SchedulerUtils.runTask(this.plugin, feedback);
        } else {
            feedback.run();
        }
    }

    @TabComplete(param = "enchant")
    public List<String> completeEnchants(@Current String current) {
        String prefix = EnchantIds.normalize(current);
        return this.enchantManager.getEnchants().stream()
                .map(enchant -> EnchantIds.normalize(enchant.getId()))
                .filter(id -> id.startsWith(prefix))
                .sorted()
                .toList();
    }

    @TabComplete(param = "player")
    public List<String> completePlayers(@Sender CommandSender sender, @TabArgs String[] args, @Current String current) {
        if (args.length != 3 || this.enchantManager.getEnchant(args[1]) == null) {
            return List.of();
        }

        String prefix = current.toLowerCase(Locale.ROOT);
        return Bukkit.getOnlinePlayers().stream()
                .filter(target -> !(sender instanceof Player viewer) || viewer.canSee(target))
                .map(Player::getName)
                .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(prefix))
                .toList();
    }

    @SubCommand("reload")
    @Permission("ultimatetools.reload")
    public void reload(@Sender CommandSender sender) {
        this.plugin.runReloadHooks();
        Lang.send(sender, "Command.Reload.Reloaded");
    }
}
