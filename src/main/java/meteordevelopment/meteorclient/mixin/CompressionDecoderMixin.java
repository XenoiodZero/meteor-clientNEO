/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.mixin;

import net.minecraft.network.CompressionDecoder;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Trigger mixin so MixinPlugin#postApply invokes PacketInflaterTransformer on CompressionDecoder.
 */
@Mixin(CompressionDecoder.class)
public abstract class CompressionDecoderMixin {
}
