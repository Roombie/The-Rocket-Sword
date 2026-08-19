package net.roombie.rocketsword.client;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

import net.roombie.rocketsword.Constants;
import net.roombie.rocketsword.sound.ModSounds;

public final class ThanosGGOverlay {

    /*
     * ============================================================
     * VIDEO
     * ============================================================
     *
     * El MP4 fue convertido a 69 PNGs a 10 FPS.
     *
     * 69 frames × 100 ms = 6.9 segundos.
     */

    private static final int FRAME_COUNT = 69;

    private static final int FRAME_WIDTH = 320;
    private static final int FRAME_HEIGHT = 311;

    private static final long FRAME_MS = 100L;

    private static final long DURATION_MS =
            FRAME_COUNT * FRAME_MS;


    /*
     * ============================================================
     * TEXTURES
     * ============================================================
     */

    private static final ResourceLocation[] FRAMES =
            new ResourceLocation[FRAME_COUNT];


    static {

        for (
                int i = 0;
                i < FRAME_COUNT;
                i++
        ) {

            FRAMES[i] =
                    ResourceLocation.fromNamespaceAndPath(
                            Constants.MOD_ID,
                            String.format(
                                    "textures/gui/thanos/frame_%03d.png",
                                    i
                            )
                    );
        }
    }


    /*
     * -1 significa que la animación no está activa.
     */
    private static long startTimeMs = -1L;


    /*
     * ============================================================
     * START
     * ============================================================
     */

    public static void start() {

        startTimeMs =
                Util.getMillis();


        Minecraft minecraft =
                Minecraft.getInstance();


        if (minecraft.player != null) {

            minecraft.player.playNotifySound(
                    ModSounds.THANOS_GG,
                    SoundSource.MASTER,
                    1.0f,
                    1.0f
            );
        }
    }


    /*
     * ============================================================
     * RENDER
     * ============================================================
     */

    public static void render(
            GuiGraphics graphics
    ) {

        if (startTimeMs < 0L) {
            return;
        }


        long elapsed =
                Util.getMillis()
                        - startTimeMs;


        /*
         * Finalizar después de 6.9 segundos.
         */
        if (elapsed >= DURATION_MS) {

            startTimeMs = -1L;

            return;
        }


        /*
         * Progreso general:
         *
         * 0.0 → comienzo
         * 1.0 → final
         */
        float progress =
                Mth.clamp(
                        elapsed
                                / (float) DURATION_MS,
                        0.0f,
                        1.0f
                );


        /*
         * ========================================================
         * FRAME ACTUAL
         * ========================================================
         */

        int frameIndex =
                Math.min(
                        FRAME_COUNT - 1,
                        (int) (elapsed / FRAME_MS)
                );


        /*
         * ========================================================
         * OPACITY
         * ========================================================
         *
         * Pedido original:
         *
         * 10% → 50%
         *
         * Hacemos que llegue a 50% durante aproximadamente
         * el primer 35% de la animación.
         */

        float fadeProgress =
                Mth.clamp(
                        progress / 0.35f,
                        0.0f,
                        1.0f
                );


        float alpha =
                Mth.lerp(
                        fadeProgress,
                        0.10f,
                        0.50f
                );


        /*
         * ========================================================
         * SCALE
         * ========================================================
         *
         * Empieza en 70% y termina en 115%.
         *
         * Usamos easing cúbico para que no crezca linealmente.
         */

        float eased =
                1.0f
                        - (float) Math.pow(
                        1.0f - progress,
                        3.0
                );


        float baseScale =
                Mth.lerp(
                        eased,
                        0.70f,
                        1.15f
                );


        /*
         * ========================================================
         * SQUASH / STRETCH
         * ========================================================
         *
         * Oscilación pequeña que desaparece progresivamente.
         */

        float squash =
                (float) Math.sin(
                        progress
                                * Math.PI
                                * 6.0
                )
                        * 0.04f
                        * (1.0f - progress);


        int width =
                Math.max(
                        1,
                        Math.round(
                                FRAME_WIDTH
                                        * baseScale
                                        * (1.0f + squash)
                        )
                );


        int height =
                Math.max(
                        1,
                        Math.round(
                                FRAME_HEIGHT
                                        * baseScale
                                        * (1.0f - squash)
                        )
                );


        /*
         * Mantenerlo centrado.
         */

        int x =
                (
                        graphics.guiWidth()
                                - width
                ) / 2;


        int y =
                (
                        graphics.guiHeight()
                                - height
                ) / 2;


        /*
         * ========================================================
         * DRAW
         * ========================================================
         */

        RenderSystem.enableBlend();

        RenderSystem.defaultBlendFunc();


        graphics.setColor(
                1.0f,
                1.0f,
                1.0f,
                alpha
        );


        graphics.blit(
                FRAMES[frameIndex],

                x,
                y,

                width,
                height,

                0.0f,
                0.0f,

                FRAME_WIDTH,
                FRAME_HEIGHT,

                FRAME_WIDTH,
                FRAME_HEIGHT
        );


        /*
         * IMPORTANT:
         * Restaurar color para no afectar el resto del HUD.
         */

        graphics.setColor(
                1.0f,
                1.0f,
                1.0f,
                1.0f
        );


        RenderSystem.disableBlend();
    }


    private ThanosGGOverlay() {
    }
}