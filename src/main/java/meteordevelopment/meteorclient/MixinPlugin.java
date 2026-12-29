/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient;

import meteordevelopment.meteorclient.asm.Asm;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class MixinPlugin implements IMixinConfigPlugin {
    private static final String mixinPackage = "meteordevelopment.meteorclient.mixin";

    private static boolean loaded;

    private static boolean isOriginsPresent;
    public static boolean isSodiumPresent;
    private static boolean isLithiumPresent;
    public static boolean isIrisPresent;
    private static boolean isBaritonePresent;
    private static boolean isBaritoneComeCommandPresent;

    @Override
    public void onLoad(String mixinPackage) {
        if (loaded) return;

        Asm.init();

        LoadingModList modList = FMLLoader.getLoadingModList();
        isOriginsPresent = isModPresent(modList, "origins");
        isSodiumPresent = isModPresent(modList, "sodium");
        isLithiumPresent = isModPresent(modList, "lithium");
        isIrisPresent = isModPresent(modList, "iris");
        // Note: Baritone's standalone NeoForge 1.11.2 neoforge.mods.toml declares modId="baritoe"
        isBaritonePresent = isModPresent(modList, "baritone")
            || isModPresent(modList, "baritoe")
            || isModPresent(modList, "baritone_api")
            || hasClassResource("baritone/api/BaritoneAPI.class");
        isBaritoneComeCommandPresent = isBaritonePresent && hasClassResource("baritone/command/defaults/ComeCommand.class");

        loaded = true;
    }

    private static boolean isModPresent(LoadingModList modList, String modId) {
        return modList != null && modList.getModFileById(modId) != null;
    }

    private static boolean hasClassResource(String resourcePath) {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        if (cl != null && cl.getResource(resourcePath) != null) return true;
        return MixinPlugin.class.getClassLoader().getResource(resourcePath) != null;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!mixinClassName.startsWith(mixinPackage)) {
            throw new RuntimeException("Mixin " + mixinClassName + " is not in the mixin package");
        }
        else if (mixinClassName.endsWith("PlayerEntityRendererMixin")) {
            return !isOriginsPresent;
        }
        else if (mixinClassName.startsWith(mixinPackage + ".sodium")) {
            return isSodiumPresent;
        }
        else if (mixinClassName.startsWith(mixinPackage + ".lithium")) {
            return isLithiumPresent;
        }
        else if (mixinClassName.startsWith(mixinPackage + ".baritone")) {
            if (mixinClassName.endsWith("ComeCommandMixin")) return isBaritoneComeCommandPresent;
            return isBaritonePresent;
        }

        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (Asm.INSTANCE != null) {
            Asm.INSTANCE.postApply(targetClassName, targetClass);
        }
    }
}
