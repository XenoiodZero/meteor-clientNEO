/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.asm;

import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

public class MethodInfo {
    private final String owner, name, descriptor;

    public MethodInfo(String owner, String name, Descriptor descriptor, boolean map) {
        this.owner = owner;
        this.name = name;
        this.descriptor = descriptor != null ? descriptor.toString(true, map) : null;
    }

    public boolean equals(MethodNode method) {
        return (name == null || method.name.equals(name)) && (descriptor == null || method.desc.equals(descriptor));
    }

    public boolean equals(MethodInsnNode insn) {
        return (owner == null || insn.owner.equals(owner)) && (name == null || insn.name.equals(name)) && (descriptor == null || insn.desc.equals(descriptor));
    }
}
