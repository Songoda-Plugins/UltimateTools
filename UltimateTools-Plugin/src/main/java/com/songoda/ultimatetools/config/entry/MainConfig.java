package com.songoda.ultimatetools.config.entry;

import lombok.Getter;
import lombok.Setter;
import net.vortexdevelopment.vinject.annotation.yaml.Comment;
import net.vortexdevelopment.vinject.annotation.yaml.Key;
import net.vortexdevelopment.vinject.annotation.yaml.YamlItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Configuration DTO for the enchant block blacklists.
 */
@Getter
@Setter
@YamlItem
public class MainConfig {

    @Comment("Blocks that shouldn't work with Remote Loot tools. Put blocks in here that other plugins use to store data with.")
    @Key("Sync Touch Blacklist")
    private List<String> syncTouchBlacklist = new ArrayList<>(List.of("CHEST", "FURNACE", "HOPPER"));

    @Comment("Blocks that shouldn't be broken by Blast tools. Put blocks in here that other plugins use to store data with.")
    @Key("Blast Blacklist")
    private List<String> blastBlacklist = new ArrayList<>(List.of("END_PORTAL", "END_PORTAL_FRAME", "HOPPER", "CHEST", "FURNACE"));
}
