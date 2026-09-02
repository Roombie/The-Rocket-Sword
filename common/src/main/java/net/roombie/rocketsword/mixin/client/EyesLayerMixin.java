package net.roombie.rocketsword.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.EnderEyesLayer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.EnderMan;
import net.roombie.rocketsword.client.DexEndermanEasterEgg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EyesLayer.class)
public abstract class EyesLayerMixin {

    @Unique
    private Entity rocketswordmod$currentEntity;

    @Inject(method = "render", at = @At("HEAD"))
    private void rocketswordmod$captureEntity(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            Entity entity,
            float limbSwing,
            float limbSwingAmount,
            float partialTicks,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            CallbackInfo ci
    ) {
        rocketswordmod$currentEntity = entity;
    }

    @ModifyArg(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/MultiBufferSource;getBuffer(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"
            ),
            index = 0
    )
    private RenderType rocketswordmod$useDexEndermanEyes(RenderType original) {
        if ((Object) this instanceof EnderEyesLayer<?>
                && rocketswordmod$currentEntity instanceof EnderMan enderman
                && DexEndermanEasterEgg.isDex(enderman)) {
            return RenderType.eyes(DexEndermanEasterEgg.getEyesTexture());
        }
        return original;
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void rocketswordmod$clearEntity(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            Entity entity,
            float limbSwing,
            float limbSwingAmount,
            float partialTicks,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            CallbackInfo ci
    ) {
        rocketswordmod$currentEntity = null;
    }
}
