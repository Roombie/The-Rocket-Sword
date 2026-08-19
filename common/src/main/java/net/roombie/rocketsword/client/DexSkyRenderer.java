package net.roombie.rocketsword.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.multiplayer.ClientLevel;

import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Renders upright, camera-facing sun and moon billboards for the Dex sky
 * Easter egg while preserving Minecraft's celestial positions and moon phases.
 */
public final class DexSkyRenderer {

    // Keep approximately the same apparent sizes as vanilla's celestial bodies.

    private static final float SUN_SIZE =
            30.0F;

    private static final float MOON_SIZE =
            20.0F;


    /*
     * ============================================================
     * ROTATION CONSTANTS
     * ============================================================
     */

    private static final float HALF_PI =
            (float) (Math.PI / 2.0);

    private static final float TWO_PI =
            (float) (Math.PI * 2.0);


    /*
     * Sky rendering runs on the render thread, so these reusable objects avoid
     * allocating new matrices and vectors several times per frame.
     */

    private static final Matrix4f WORK_MATRIX =
            new Matrix4f();

    private static final Vector3f WORK_CENTER =
            new Vector3f();


    /*
     * ============================================================
     * SUN
     * ============================================================
     */

    public static void renderSun(
            Matrix4f modelViewMatrix,
            ClientLevel level,
            float partialTick
    ) {

        Vector3f center =
                getCelestialCenter(
                        modelViewMatrix,
                        level,
                        partialTick,
                        100.0F
                );


        /*
         * Full texture.
         */
        drawBillboard(
                center,
                SUN_SIZE,

                0.0F,
                0.0F,

                1.0F,
                1.0F
        );
    }


    /*
     * ============================================================
     * MOON
     * ============================================================
     */

    public static void renderMoon(
            Matrix4f modelViewMatrix,
            ClientLevel level,
            float partialTick
    ) {

        Vector3f center =
                getCelestialCenter(
                        modelViewMatrix,
                        level,
                        partialTick,
                        -100.0F
                );


        // dex_moon_phases.png follows vanilla's 4 x 2 moon-phase atlas layout.

        int phase =
                level.getMoonPhase();


        int column =
                phase % 4;

        int row =
                phase / 4 % 2;


        float u0 =
                column / 4.0F;

        float v0 =
                row / 2.0F;

        float u1 =
                (column + 1) / 4.0F;

        float v1 =
                (row + 1) / 2.0F;


        drawBillboard(
                center,
                MOON_SIZE,

                u0,
                v0,

                u1,
                v1
        );
    }


    /*
     * Reproduce vanilla's celestial orbit (-90 degrees around Y, followed by
     * the time-of-day X rotation) only to calculate the billboard center. The
     * orbit rotation is deliberately not used to orient the image itself.
     */

    private static Vector3f getCelestialCenter(
            Matrix4f modelViewMatrix,
            ClientLevel level,
            float partialTick,
            float celestialY
    ) {

        float celestialAngle =
                level.getTimeOfDay(
                        partialTick
                )
                        * TWO_PI;


        // Reuse the working matrix to avoid per-frame allocation.
        WORK_MATRIX
                .set(modelViewMatrix)

                /*
                 * Vanilla:
                 * Axis.YP.rotationDegrees(-90)
                 */
                .rotateY(
                        -HALF_PI
                )

                /*
                 * Vanilla:
                 * Axis.XP.rotationDegrees(time * 360)
                 */
                .rotateX(
                        celestialAngle
                );


        /*
         * Sun:
         *
         * (0, +100, 0)
         *
         * Moon:
         *
         * (0, -100, 0)
         */
        return WORK_MATRIX.transformPosition(
                0.0F,
                celestialY,
                0.0F,
                WORK_CENTER
        );
    }


    /*
     * The center is already in camera space, so the quad can be built directly
     * along screen X and Y. This keeps the texture facing the local player,
     * prevents roll, and keeps the face upright throughout the orbit.
     */

    private static void drawBillboard(
            Vector3f center,
            float halfSize,

            float u0,
            float v0,

            float u1,
            float v1
    ) {

        BufferBuilder buffer =
                Tesselator
                        .getInstance()
                        .begin(
                                VertexFormat.Mode.QUADS,
                                DefaultVertexFormat.POSITION_TEX
                        );


        /*
         * Bottom-left
         */
        buffer.addVertex(
                        center.x - halfSize,
                        center.y - halfSize,
                        center.z
                )
                .setUv(
                        u0,
                        v1
                );


        /*
         * Bottom-right
         */
        buffer.addVertex(
                        center.x + halfSize,
                        center.y - halfSize,
                        center.z
                )
                .setUv(
                        u1,
                        v1
                );


        /*
         * Top-right
         */
        buffer.addVertex(
                        center.x + halfSize,
                        center.y + halfSize,
                        center.z
                )
                .setUv(
                        u1,
                        v0
                );


        /*
         * Top-left
         */
        buffer.addVertex(
                        center.x - halfSize,
                        center.y + halfSize,
                        center.z
                )
                .setUv(
                        u0,
                        v0
                );


        BufferUploader.drawWithShader(
                buffer.buildOrThrow()
        );
    }


    private DexSkyRenderer() {
    }
}