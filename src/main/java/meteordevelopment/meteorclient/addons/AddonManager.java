/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.addons;

import meteordevelopment.meteorclient.MeteorClient;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModInfo;

import java.util.*;

public class AddonManager {
    public static final List<MeteorAddon> ADDONS = new ArrayList<>();

    public static void init() {
        Set<Class<?>> registeredClasses = new HashSet<>();

        // Meteor pseudo addon
        {
            MeteorClient.ADDON = new MeteorAddon() {
                @Override
                public void onInitialize() {}

                @Override
                public String getPackage() {
                    return "meteordevelopment.meteorclient";
                }

                @Override
                public String getWebsite() {
                    return "https://meteorclient.com";
                }

                @Override
                public GithubRepo getRepo() {
                    return new GithubRepo("MeteorDevelopment", "meteor-client");
                }

                @Override
                public String getCommit() {
                    return MeteorClient.COMMIT.isEmpty() ? null : MeteorClient.COMMIT;
                }
            };

            MeteorClient.ADDON.name = MeteorClient.NAME;
            MeteorClient.ADDON.authors = extractAuthors(MeteorClient.MOD_META, new String[]{"MineGame159", "squidoodly", "seasnail"});

            if (MeteorClient.MOD_META != null && MeteorClient.MOD_META.getModProperties().get("color") instanceof String col) {
                MeteorClient.ADDON.color.parse(col);
            } else {
                MeteorClient.ADDON.color.parse("145,61,226");
            }

            ADDONS.add(MeteorClient.ADDON);
            registeredClasses.add(MeteorClient.ADDON.getClass());
        }

        // 1. Discover NeoForge addons declaring [modproperties.meteor_client] (or [modproperties."meteor-client"]) in neoforge.mods.toml
        for (IModInfo modInfo : ModList.get().getMods()) {
            if (MeteorClient.MOD_ID.equals(modInfo.getModId())) continue;

            Map<String, Object> modProps = modInfo.getModProperties();
            Object meteorBlock = modProps.get(MeteorClient.MOD_ID);
            if (meteorBlock == null) meteorBlock = modProps.get(MeteorClient.RESOURCE_ID);

            List<String> entrypointClasses = new ArrayList<>();
            String customColor = null;

            if (meteorBlock instanceof Map<?, ?> subMap) {
                Object ep = subMap.get("entrypoints");
                if (ep == null) ep = subMap.get("entrypoint");
                collectStrings(ep, entrypointClasses);

                if (subMap.get("color") instanceof String c) customColor = c;
            } else if (modProps.get("meteor_entrypoint") instanceof String epStr) {
                entrypointClasses.add(epStr);
                if (modProps.get("meteor_color") instanceof String c) customColor = c;
            }

            for (String className : entrypointClasses) {
                MeteorAddon addon = instantiateAddon(className, modInfo.getDisplayName());
                if (registeredClasses.add(addon.getClass())) {
                    populateMetadata(addon, modInfo, customColor);
                    ADDONS.add(addon);
                }
            }
        }

        // 2. Discover addons registered via standard Java ServiceLoader (META-INF/services/meteordevelopment.meteorclient.addons.MeteorAddon)
        ServiceLoader<MeteorAddon> loader = ServiceLoader.load(MeteorAddon.class, Thread.currentThread().getContextClassLoader());
        for (MeteorAddon addon : loader) {
            if (!registeredClasses.add(addon.getClass())) continue;
            if (addon.name == null || addon.name.isBlank()) addon.name = addon.getClass().getSimpleName();
            if (addon.authors == null || addon.authors.length == 0) addon.authors = new String[]{"Unknown"};
            ADDONS.add(addon);
        }
    }

    private static void collectStrings(Object value, List<String> target) {
        if (value instanceof String s && !s.isBlank()) {
            target.add(s.trim());
        } else if (value instanceof Collection<?> col) {
            for (Object item : col) {
                if (item instanceof String s && !s.isBlank()) target.add(s.trim());
            }
        }
    }

    private static MeteorAddon instantiateAddon(String className, String modName) {
        try {
            Class<?> clazz = Class.forName(className, true, Thread.currentThread().getContextClassLoader());
            return (MeteorAddon) clazz.getDeclaredConstructor().newInstance();
        } catch (Throwable throwable) {
            throw new RuntimeException("Exception during addon init \"%s\" (%s).".formatted(modName, className), throwable);
        }
    }

    private static void populateMetadata(MeteorAddon addon, IModInfo modInfo, String customColor) {
        addon.name = modInfo.getDisplayName();
        addon.authors = extractAuthors(modInfo, null);
        if (addon.authors == null || addon.authors.length == 0) {
            throw new RuntimeException("Addon \"%s\" requires at least 1 author to be defined in its neoforge.mods.toml.".formatted(addon.name));
        }
        if (customColor != null && !customColor.isBlank()) {
            addon.color.parse(customColor);
        }
    }

    private static String[] extractAuthors(IModInfo modInfo, String[] fallback) {
        if (modInfo == null) return fallback;
        Optional<String> authorsOpt = modInfo.getConfig().getConfigElement("authors");
        if (authorsOpt.isPresent() && !authorsOpt.get().isBlank()) {
            return Arrays.stream(authorsOpt.get().split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
        }
        return fallback;
    }
}
