/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.asm;

import org.objectweb.asm.tree.FieldInsnNode;

public class FieldInfo {
    private final String owner, name, descriptor;

    public FieldInfo(String owner, String name, Descriptor descriptor, boolean map) {
        this.owner = owner;
        this.name = name;
        this.descriptor = descriptor != null ? descriptor.toString(false, map) : null;
    }

    public boolean equals(FieldInsnNode insn) {
        return (owner == null || insn.owner.equals(owner)) && (name == null || insn.name.equals(name)) && (descriptor == null || insn.desc.equals(descriptor));
    }
}
