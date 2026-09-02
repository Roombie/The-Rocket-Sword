package net.roombie.rocketsword.mixin.client;

import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Creeper;
import net.roombie.rocketsword.client.DexCreeperEasterEgg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CreeperRenderer.class)
public abstract class CreeperRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/monster/Creeper;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void rocketswordmod$dexTexture(Creeper entity, CallbackInfoReturnable<ResourceLocation> cir) {
        if (DexCreeperEasterEgg.shouldUseDexTexture(entity)) cir.setReturnValue(DexCreeperEasterEgg.getTexture());
    }
}
