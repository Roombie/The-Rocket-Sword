package net.roombie.rocketsword.mixin.client;

import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Zombie;

import net.roombie.rocketsword.client.DexZombieEasterEgg;

import org.spongepowered.asm.mixin.Mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(AbstractZombieRenderer.class)
public abstract class AbstractZombieRendererMixin {

    /*
     * ============================================================
     * ZOMBIE TEXTURE
     * ============================================================
     *
     * Vanilla primero decide normalmente qué textura utilizar.
     *
     * Nosotros intervenimos justo antes de devolver el resultado.
     *
     * Si este zombie fue seleccionado para el Easter egg:
     *
     * vanilla zombie texture
     *
     * se convierte en:
     *
     * rocketswordmod:textures/entity/dex_zombie.png
     */

    @Inject(
            method =
                    "getTextureLocation"
                            + "(Lnet/minecraft/world/entity/monster/Zombie;)"
                            + "Lnet/minecraft/resources/ResourceLocation;",

            at = @At("RETURN"),

            cancellable = true
    )
    private void rocketswordmod$replaceZombieTexture(
            Zombie zombie,
            CallbackInfoReturnable<ResourceLocation> cir
    ) {

        /*
         * Normal zombie?
         *
         * Selected by the deterministic 2% roll?
         */
        if (
                !DexZombieEasterEgg
                        .shouldUseDexTexture(
                                zombie
                        )
        ) {

            return;
        }


        /*
         * Replace vanilla's return value.
         */
        cir.setReturnValue(
                DexZombieEasterEgg.getTexture()
        );
    }
}