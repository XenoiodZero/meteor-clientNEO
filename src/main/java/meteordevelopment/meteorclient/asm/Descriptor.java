/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.asm;

public class Descriptor {
    private final String[] components;

    public Descriptor(String... components) {
        this.components = components;
    }

    public String toString(boolean method, boolean map) {
        StringBuilder sb = new StringBuilder();

        if (method) sb.append('(');
        for (int i = 0; i < components.length; i++) {
            if (method && i == components.length - 1) sb.append(')');
            sb.append(components[i]);
        }

        return sb.toString();
    }
}
