package com.songoda.ultimatetools.config;

import com.songoda.core.SongodaPlugin;
import com.songoda.core.vinject.annotation.RegisterReloadHook;
import com.songoda.ultimatetools.config.entry.MainConfig;
import lombok.Getter;
import lombok.Setter;
import net.vortexdevelopment.vinject.annotation.lifecycle.OnLoad;
import net.vortexdevelopment.vinject.annotation.yaml.Comment;
import net.vortexdevelopment.vinject.annotation.yaml.Key;
import net.vortexdevelopment.vinject.annotation.yaml.YamlConfiguration;
import org.bukkit.Material;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Main configuration container mapped to config.yml via VInject YamlConfiguration.
 */
@Getter
@Setter
@RegisterReloadHook(priority = 100)
@YamlConfiguration(file = "config.yml")
public class ToolsConfig {

    @Comment("Block blacklists for the tool enchants.")
    @Key("Main")
    private MainConfig main = new MainConfig();

    private transient Set<Material> resolvedSyncTouchBlacklist = EnumSet.noneOf(Material.class);
    private transient Set<Material> resolvedBlastBlacklist = EnumSet.noneOf(Material.class);

    @OnLoad
    public void onLoad() {
        this.resolvedSyncTouchBlacklist = resolve(this.main.getSyncTouchBlacklist(), "Sync Touch Blacklist");
        this.resolvedBlastBlacklist = resolve(this.main.getBlastBlacklist(), "Blast Blacklist");
    }

    private static Set<Material> resolve(List<String> names, String settingName) {
        Set<Material> materials = EnumSet.noneOf(Material.class);
        if (names == null) {
            return materials;
        }

        for (String name : names) {
            if (name == null || name.isBlank()) {
                continue;
            }

            Material material = Material.matchMaterial(name.trim());
            if (material == null) {
                SongodaPlugin.getInstance().getLogger().warning("Invalid material '" + name + "' in " + settingName + ".");
                continue;
            }

            materials.add(material);
        }
        return materials;
    }
}
