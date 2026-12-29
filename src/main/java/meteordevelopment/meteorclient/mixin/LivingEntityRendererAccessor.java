/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntityRenderer.class)
public interface LivingEntityRendererAccessor {
    @Invoker("setupRotations")
    void meteor$invokeSetupRotations(LivingEntity entity, PoseStack matrices, float animationProgress, float bodyYaw, float tickDelta, float scale);

    @Invoker("scale")
    void meteor$invokeScale(LivingEntity entity, PoseStack matrices, float tickDelta);

    @Invoker("getBob")
    float meteor$invokeGetBob(LivingEntity entity, float tickDelta);
}
