package com.songoda.ultimatetools.regression;

import com.songoda.core.command.CommandManager;
import com.songoda.ultimatetools.api.enchant.ToolEnchant;
import com.songoda.ultimatetools.api.enchant.ToolType;
import com.songoda.ultimatetools.command.UltimateToolsCommand;
import com.songoda.ultimatetools.manager.EnchantManagerImpl;
import net.vortexdevelopment.vinject.annotation.component.Root;
import net.vortexdevelopment.vinject.di.DependencyContainer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UltimateToolsCommandTest {
    private UltimateToolsCommand command;
    private EnchantManagerImpl enchants;

    @BeforeEach
    void setUp() throws ReflectiveOperationException {
        DependencyContainer container = new DependencyContainer(TestRoot.class.getAnnotation(Root.class), TestRoot.class, null, null, null, null);
        this.enchants = container.newInstance(EnchantManagerImpl.class);
        this.command = new UltimateToolsCommand();
        Field field = UltimateToolsCommand.class.getDeclaredField("enchantManager");
        field.setAccessible(true);
        field.set(this.command, this.enchants);
    }

    @Test
    void suggestsBuiltInIdsWithoutCaseSensitivity() {
        assertEquals(List.of("VEIN_MINER"), this.command.completeEnchants("vEi"));
        assertEquals(List.of("BLAST", "MULTI_TOOL", "REMOTE_LOOT", "VEIN_MINER"), this.command.completeEnchants(""));
    }

    @Test
    void suggestsTheExecutableIdForARegisteredCustomEnchant() {
        ToolEnchant custom = new ToolEnchant() {
            @Override
            public String getId() {
                return "custom effect";
            }

            @Override
            public String getDisplayName() {
                return "Custom Effect";
            }

            @Override
            public Set<ToolType> getApplicableTools() {
                return Set.of(ToolType.PICKAXE);
            }
        };
        assertTrue(this.enchants.registerEnchant(custom));

        List<String> suggestions = this.command.completeEnchants("cus");
        assertEquals(List.of("CUSTOM_EFFECT"), suggestions);
        assertEquals(custom, this.enchants.getEnchant(suggestions.get(0)));
    }

    @Test
    void anInvalidEnchantDoesNotSuggestPlayerTargets() {
        assertTrue(this.command.completePlayers(null, new String[]{"givebook", "unknown", ""}, "").isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void songodaCompleterExposesOnlyPermittedSubcommandsAndIds() throws ReflectiveOperationException {
        CommandManager manager = new CommandManager();
        manager.init(null);
        Field instances = CommandManager.class.getDeclaredField("commandInstances");
        instances.setAccessible(true);
        ((Map<String, Object>) instances.get(manager)).put("ultimatetools", this.command);
        Field tabCompleter = CommandManager.class.getDeclaredField("sharedTabCompleter");
        tabCompleter.setAccessible(true);
        TabCompleter completer = (TabCompleter) tabCompleter.get(manager);
        Command stub = new Command("ultimatetools") {
            @Override
            public boolean execute(CommandSender sender, String label, String[] args) {
                throw new AssertionError("This test exercises tab completion only");
            }
        };
        CommandSender grantSender = (CommandSender) Proxy.newProxyInstance(CommandSender.class.getClassLoader(),
                new Class<?>[]{CommandSender.class}, (proxy, method, args) -> method.getName().equals("hasPermission")
                        && args[0].equals("ultimatetools.givebook"));

        assertEquals(List.of("givebook"), completer.onTabComplete(grantSender, stub, "uto", new String[]{""})
                .stream().distinct().toList());
        assertEquals(List.of("VEIN_MINER"), completer.onTabComplete(grantSender, stub, "uto",
                new String[]{"givebook", "ve"}).stream().distinct().toList());
    }

    @Root(packageName = "com.songoda.ultimatetools.regression.empty", loadProperties = false)
    private static final class TestRoot {
    }
}
