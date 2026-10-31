package com.songoda.ultimatetools;

import com.songoda.core.SongodaPlugin;
import net.vortexdevelopment.vinject.annotation.component.Root;
import net.vortexdevelopment.vinject.annotation.template.TemplateDependency;
import org.jetbrains.annotations.Nullable;

/**
 * UltimateTools plugin bootstrap.
 */
@Root(
        packageName = "com.songoda.ultimatetools",
        createInstance = false,
        templateDependencies = {
                @TemplateDependency(
                        groupId = "com.songoda",
                        artifactId = "SongodaCore",
                        version = "latest"
                )
        }
)
public final class UltimateTools extends SongodaPlugin {

    @Override
    protected void verifyLicense() {
    }

    @Override
    public void onPreComponentLoad() {
    }

    @Override
    public void onPluginLoad() {
    }

    @Override
    protected void onPluginEnable() {
    }

    @Override
    protected void onPluginDisable() {
    }

    @Override
    protected @Nullable Integer getBstatsPluginId() {
        return 10445;
    }
}
