/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.asm;

import meteordevelopment.meteorclient.asm.transformers.GameRendererTransformer;
import meteordevelopment.meteorclient.asm.transformers.PacketInflaterTransformer;
import net.neoforged.fml.loading.FMLPaths;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.transformers.MixinClassWriter;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * When mixins are just not good enough
 **/
public class Asm {
    public static Asm INSTANCE;

    private final Map<String, AsmTransformer> transformers = new HashMap<>();
    private final Set<String> appliedTargets = new HashSet<>();
    private final boolean export;

    public Asm(boolean export) {
        this.export = export;
    }

    public static void init() {
        if (INSTANCE != null) return;

        INSTANCE = new Asm(System.getProperty("meteor.asm.export") != null);
        INSTANCE.add(new GameRendererTransformer());
        INSTANCE.add(new PacketInflaterTransformer());
    }

    private void add(AsmTransformer transformer) {
        transformers.put(transformer.targetName, transformer);
    }

    public synchronized void postApply(String targetClassName, ClassNode targetClass) {
        AsmTransformer transformer = transformers.get(targetClassName);
        if (transformer == null || !appliedTargets.add(targetClassName)) return;

        transformer.transform(targetClass);

        if (export) {
            ClassWriter writer = new MixinClassWriter(ClassWriter.COMPUTE_FRAMES);
            targetClass.accept(writer);
            export(targetClassName, writer.toByteArray());
        }
    }

    private void export(String name, byte[] bytes) {
        if (export) {
            try {
                Path path = FMLPaths.GAMEDIR.get().resolve(".meteor.asm.out").resolve(name.replace('.', '/') + ".class");
                new File(path.toUri()).getParentFile().mkdirs();
                Files.write(path, bytes);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
