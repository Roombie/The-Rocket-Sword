package net.roombie.rocketsword.mixin.client;

import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.MeshData;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.resources.ResourceLocation;

import net.roombie.rocketsword.client.DexSkyEasterEgg;
import net.roombie.rocketsword.client.DexSkyRenderer;

import org.joml.Matrix4f;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Applies the Dex sky Easter egg to vanilla sun and moon rendering while
 * preserving the original rendering path when the Easter egg is inactive.
 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {

    /*
     * ============================================================
     * VANILLA TEXTURES
     * ============================================================
     */

    @Unique
    private static final ResourceLocation
            rocketswordmod$VANILLA_SUN =
            ResourceLocation.withDefaultNamespace(
                    "textures/environment/sun.png"
            );


    @Unique
    private static final ResourceLocation
            rocketswordmod$VANILLA_MOON =
            ResourceLocation.withDefaultNamespace(
                    "textures/environment/moon_phases.png"
            );


    /*
     * ============================================================
     * LEVEL
     * ============================================================
     */

    @Shadow
    private ClientLevel level;


    /*
     * ============================================================
     * SUN TEXTURE
     * ============================================================
     */

    @Redirect(
            method = "renderSky",
            at = @At(
                    value = "FIELD",
                    target =
                            "Lnet/minecraft/client/renderer/LevelRenderer;"
                                    + "SUN_LOCATION:"
                                    + "Lnet/minecraft/resources/ResourceLocation;"
            )
    )
    private ResourceLocation rocketswordmod$replaceSunTexture() {

        if (
                DexSkyEasterEgg.shouldUseDexSky(
                        this.level
                )
        ) {

            return DexSkyEasterEgg
                    .getSunTexture();
        }


        return rocketswordmod$VANILLA_SUN;
    }


    /*
     * ============================================================
     * MOON TEXTURE
     * ============================================================
     */

    @Redirect(
            method = "renderSky",
            at = @At(
                    value = "FIELD",
                    target =
                            "Lnet/minecraft/client/renderer/LevelRenderer;"
                                    + "MOON_LOCATION:"
                                    + "Lnet/minecraft/resources/ResourceLocation;"
            )
    )
    private ResourceLocation rocketswordmod$replaceMoonTexture() {

        if (
                DexSkyEasterEgg.shouldUseDexSky(
                        this.level
                )
        ) {

            return DexSkyEasterEgg
                    .getMoonTexture();
        }


        return rocketswordmod$VANILLA_MOON;
    }


    /*
     * In LevelRenderer.renderSky, drawWithShader ordinal 0 is the sunrise
     * gradient, ordinal 1 is the sun, and ordinal 2 is the moon. Only the
     * sun draw call is redirected here.
     */

    @Redirect(
            method = "renderSky",
            at = @At(
                    value = "INVOKE",
                    target =
                            "Lcom/mojang/blaze3d/vertex/BufferUploader;"
                                    + "drawWithShader("
                                    + "Lcom/mojang/blaze3d/vertex/MeshData;"
                                    + ")V",
                    ordinal = 1
            )
    )
    private void rocketswordmod$renderUprightSun(
            MeshData originalMesh,

            Matrix4f modelViewMatrix,
            Matrix4f projectionMatrix,
            float partialTick
    ) {

        /*
         * Vanilla day:
         *
         * absolutely no behavior change.
         */
        if (
                !DexSkyEasterEgg.shouldUseDexSky(
                        this.level
                )
        ) {

            BufferUploader.drawWithShader(
                    originalMesh
            );

            return;
        }


        /*
         * Vanilla already generated its little 4-vertex mesh.
         *
         * We're not going to upload/use it, so release its
         * native backing buffer immediately.
         */
        originalMesh.close();


        /*
         * Draw our billboard instead.
         */
        DexSkyRenderer.renderSun(
                modelViewMatrix,
                this.level,
                partialTick
        );
    }


    /*
     * ============================================================
     * MOON GEOMETRY
     * ============================================================
     */

    @Redirect(
            method = "renderSky",
            at = @At(
                    value = "INVOKE",
                    target =
                            "Lcom/mojang/blaze3d/vertex/BufferUploader;"
                                    + "drawWithShader("
                                    + "Lcom/mojang/blaze3d/vertex/MeshData;"
                                    + ")V",
                    ordinal = 2
            )
    )
    private void rocketswordmod$renderUprightMoon(
            MeshData originalMesh,

            Matrix4f modelViewMatrix,
            Matrix4f projectionMatrix,
            float partialTick
    ) {

        if (
                !DexSkyEasterEgg.shouldUseDexSky(
                        this.level
                )
        ) {

            BufferUploader.drawWithShader(
                    originalMesh
            );

            return;
        }


        // The vanilla moon quad is rotated, so discard it before drawing our billboard.
        originalMesh.close();


        // Draw a camera-facing moon that remains upright throughout its orbit.
        DexSkyRenderer.renderMoon(
                modelViewMatrix,
                this.level,
                partialTick
        );
    }
}