/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.utils.misc.input;

import com.mojang.blaze3d.platform.InputConstants;
import meteordevelopment.meteorclient.mixin.KeyBindingAccessor;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

import java.util.Map;

public class KeyBinds {
    private static final String CATEGORY = "Meteor Client";

    public static KeyMapping OPEN_GUI = new KeyMapping("key.meteor-client.open-gui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY);
    public static KeyMapping OPEN_COMMANDS = new KeyMapping("key.meteor-client.open-commands", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_PERIOD, CATEGORY);

    private KeyBinds() {
    }

    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        Map<String, Integer> categories = KeyBindingAccessor.getCategoryOrderMap();
        if (categories != null && !categories.containsKey(CATEGORY)) {
            int highest = 0;
            for (int i : categories.values()) {
                if (i > highest) highest = i;
            }
            categories.put(CATEGORY, highest + 1);
        }

        event.register(OPEN_GUI);
        event.register(OPEN_COMMANDS);
    }
}
