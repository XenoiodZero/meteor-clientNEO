/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.addons;

import meteordevelopment.meteorclient.utils.render.color.Color;

import java.lang.invoke.MethodHandles;

public abstract class MeteorAddon {
    /** This field is automatically assigned from neoforge.mods.toml metadata. */
    public String name;

    /** This field is automatically assigned from neoforge.mods.toml metadata. */
    public String[] authors;

    /** This field is automatically assigned from [modproperties.meteor_client] color in neoforge.mods.toml. */
    public final Color color = new Color(255, 255, 255);

    public abstract void onInitialize();

    public void onRegisterCategories() {}

    public abstract String getPackage();

    /**
     * Override in addons packaged as separate NeoForge JPMS modules so Orbit can create lambda listeners
     * for private @EventHandler methods inside the addon module.
     */
    public MethodHandles.Lookup getLookup() {
        return MethodHandles.lookup();
    }

    public String getWebsite() {
        return null;
    }

    public GithubRepo getRepo() {
        return null;
    }

    public String getCommit() {
        return null;
    }
}
