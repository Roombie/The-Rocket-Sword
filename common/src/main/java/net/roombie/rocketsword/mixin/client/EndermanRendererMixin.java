package net.roombie.rocketsword.mixin.client;

import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.EnderMan;
import net.roombie.rocketsword.client.DexEndermanEasterEgg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndermanRenderer.class)
public abstract class EndermanRendererMixin {
    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/monster/EnderMan;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void rocketswordmod$dexTexture(EnderMan entity, CallbackInfoReturnable<ResourceLocation> cir) {
        if (DexEndermanEasterEgg.shouldUseDexTexture(entity)) cir.setReturnValue(DexEndermanEasterEgg.getTexture());
    }
}
