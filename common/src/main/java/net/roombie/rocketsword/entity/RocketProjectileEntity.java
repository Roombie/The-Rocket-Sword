package net.roombie.rocketsword.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import net.roombie.rocketsword.config.RocketSwordConfig;
import net.roombie.rocketsword.sound.ModSounds;

import org.joml.Vector3f;

import java.util.UUID;

public class RocketProjectileEntity extends ThrowableItemProjectile {

    /*
     * ============================================================
     * SYNCHRONIZED DATA
     * ============================================================
     */

    public static final EntityDataAccessor<String> OWNER_NAME =
            SynchedEntityData.defineId(
                    RocketProjectileEntity.class,
                    EntityDataSerializers.STRING
            );

    private static final EntityDataAccessor<Integer> WARHEAD_LEVEL =
            SynchedEntityData.defineId(
                    RocketProjectileEntity.class,
                    EntityDataSerializers.INT
            );

    private static final EntityDataAccessor<Integer> HEATSEEKER_LEVEL =
            SynchedEntityData.defineId(
                    RocketProjectileEntity.class,
                    EntityDataSerializers.INT
            );


    /*
     * ============================================================
     * AXOLOTL FACE
     * ============================================================
     */

    private static final int[][] AXOLOTL_FACE = {
            {0, 0, 0, 0, 2, 0, 0, 0, 0, 2, 0, 0, 0, 0},
            {2, 0, 0, 0, 3, 2, 0, 0, 2, 3, 0, 0, 0, 2},
            {3, 2, 0, 0, 0, 3, 2, 2, 3, 0, 0, 0, 2, 3},
            {0, 3, 2, 7, 7, 7, 7, 7, 7, 7, 7, 2, 3, 0},
            {0, 0, 2, 7, 7, 7, 7, 7, 7, 7, 7, 2, 0, 0},
            {2, 0, 0, 1, 0, 0, 4, 4, 0, 0, 1, 0, 0, 2},
            {3, 2, 0, 7, 7, 7, 7, 7, 7, 7, 7, 0, 2, 3},
            {0, 3, 2, 5, 6, 7, 7, 7, 7, 6, 5, 2, 3, 0}
    };

    private static final float[][] AXOLOTL_COLORS = {
            {0.000f, 0.000f, 0.000f},
            {0.208f, 0.000f, 0.580f},
            {0.988f, 0.216f, 0.220f},
            {1.000f, 0.373f, 0.541f},
            {0.824f, 0.365f, 0.651f},
            {0.933f, 0.502f, 0.737f},
            {0.996f, 0.651f, 0.839f},
            {0.976f, 0.761f, 0.886f}
    };


    /*
     * ============================================================
     * MYSTERY FACE
     * ============================================================
     */

    private static final int[][] MYSTERY_FACE = {
            {1, 4, 4, 4, 4, 4, 4, 1},
            {1, 1, 8, 7, 1, 7, 6, 1},
            {1, 4, 3, 1, 1, 1, 2, 1},
            {12, 5, 12, 10, 10, 12, 5, 12},
            {12, 12, 12, 10, 10, 12, 12, 12},
            {10, 10, 10, 10, 10, 10, 10, 10},
            {10, 10, 10, 9, 9, 10, 10, 10},
            {10, 10, 10, 10, 10, 10, 10, 10}
    };

    private static final float[][] MYSTERY_COLORS = {
            {0.000f, 0.000f, 0.000f},
            {0.010f, 0.000f, 0.000f},
            {0.004f, 0.004f, 0.004f},
            {0.043f, 0.039f, 0.035f},
            {0.067f, 0.063f, 0.055f},
            {0.220f, 0.220f, 0.220f},
            {0.533f, 0.333f, 0.051f},
            {0.741f, 0.478f, 0.129f},
            {0.804f, 0.608f, 0.153f},
            {0.945f, 0.706f, 0.620f},
            {0.992f, 0.824f, 0.718f},
            {0.996f, 0.827f, 0.718f},
            {1.000f, 1.000f, 1.000f}
    };


    /*
     * ============================================================
     * KILL EFFECT STATE
     * ============================================================
     */

    private int faceTicksRemaining = 0;

    private double faceX;
    private double faceY;
    private double faceZ;

    private boolean useAxolotlFace = true;


    /*
     * ============================================================
     * HEATSEEKER STATE
     * ============================================================
     */

    private UUID heatseekerTargetId = null;

    private LivingEntity heatseekerTarget = null;


    /*
     * ============================================================
     * CONSTRUCTORS
     * ============================================================
     */

    public RocketProjectileEntity(
            EntityType<? extends RocketProjectileEntity> type,
            Level level
    ) {
        super(type, level);
    }


    public RocketProjectileEntity(
            Level level,
            LivingEntity owner
    ) {
        super(
                ModEntities.ROCKET_PROJECTILE,
                owner,
                level
        );

        this.entityData.set(
                OWNER_NAME,
                owner.getName().getString()
        );
    }


    /*
     * ============================================================
     * SYNCHED DATA
     * ============================================================
     */

    @Override
    protected void defineSynchedData(
            SynchedEntityData.Builder builder
    ) {
        super.defineSynchedData(builder);

        builder.define(
                OWNER_NAME,
                ""
        );

        builder.define(
                WARHEAD_LEVEL,
                0
        );

        builder.define(
                HEATSEEKER_LEVEL,
                0
        );
    }


    /*
     * ============================================================
     * ENCHANTMENT LEVELS
     * ============================================================
     */

    public void setWarheadLevel(int level) {
        this.entityData.set(
                WARHEAD_LEVEL,
                level
        );
    }


    public void setHeatseekerLevel(int level) {
        this.entityData.set(
                HEATSEEKER_LEVEL,
                level
        );
    }


    private int getWarheadLevel() {
        return this.entityData.get(
                WARHEAD_LEVEL
        );
    }


    private int getHeatseekerLevel() {
        return this.entityData.get(
                HEATSEEKER_LEVEL
        );
    }


    /*
     * ============================================================
     * RENDERED ITEM
     * ============================================================
     */

    @Override
    protected Item getDefaultItem() {
        return Items.FIREWORK_ROCKET;
    }


    /*
     * ============================================================
     * COLLISION PROTECTION
     * ============================================================
     */

    @Override
    protected boolean canHitEntity(Entity target) {

        /*
         * Never hit the player that fired the rocket.
         */
        if (target == this.getOwner()) {
            return false;
        }

        /*
         * Let the rocket clear the player's hitbox before
         * allowing entity collisions.
         */
        if (this.tickCount < 5) {
            return false;
        }

        return super.canHitEntity(target);
    }


    /*
     * ============================================================
     * TICK
     * ============================================================
     */

    @Override
    public void tick() {

        /*
         * ========================================================
         * HEATSEEKER
         * ========================================================
         *
         * Steering is calculated before super.tick(), so the
         * corrected velocity is used for this tick's movement.
         */

        int heatseekerLevel =
                getHeatseekerLevel();


        if (heatseekerLevel > 0) {

            /*
             * Search again if:
             *
             * - we don't have a target
             * - it died
             * - it moved farther than 48 blocks away
             */
            if (
                    heatseekerTarget == null
                            || !heatseekerTarget.isAlive()
                            || heatseekerTarget.distanceToSqr(this)
                            > 48.0 * 48.0
            ) {

                heatseekerTarget =
                        findNearestTarget(48.0);

                heatseekerTargetId =
                        heatseekerTarget != null
                                ? heatseekerTarget.getUUID()
                                : null;
            }


            /*
             * If the server lost the Java reference but still
             * knows the UUID, resolve the entity again.
             */
            if (
                    heatseekerTarget == null
                            && heatseekerTargetId != null
                            && this.level()
                            instanceof ServerLevel serverLevel
            ) {

                Entity resolved =
                        serverLevel.getEntity(
                                heatseekerTargetId
                        );

                if (
                        resolved instanceof LivingEntity living
                                && living.isAlive()
                ) {

                    heatseekerTarget =
                            living;

                } else {

                    heatseekerTargetId =
                            null;
                }
            }


            if (
                    heatseekerTarget != null
                            && heatseekerTarget.isAlive()
            ) {

                /*
                 * Make the locked target glow.
                 *
                 * Only apply effects on the server;
                 * Minecraft synchronizes them to clients.
                 */
                if (!this.level().isClientSide) {

                    heatseekerTarget.addEffect(
                            new MobEffectInstance(
                                    MobEffects.GLOWING,
                                    3,
                                    0,
                                    false,
                                    false
                            )
                    );
                }


                double speed =
                        this.getDeltaMovement()
                                .length();


                /*
                 * Prevent invalid normalization if the rocket
                 * somehow has zero velocity.
                 */
                if (speed > 1.0E-6) {

                    /*
                     * Heatseeker turn rates:
                     *
                     * I   = 0.08
                     * II  = 0.16
                     * III = 0.28
                     */
                    float turnRate =
                            heatseekerLevel == 1
                                    ? 0.08f
                                    : heatseekerLevel == 2
                                      ? 0.16f
                                      : 0.28f;


                    Vec3 targetPosition =
                            heatseekerTarget
                                    .position()
                                    .add(
                                            0.0,
                                            heatseekerTarget
                                                    .getBbHeight()
                                                    * 0.5,
                                            0.0
                                    );


                    Vec3 toTarget =
                            targetPosition
                                    .subtract(
                                            this.position()
                                    )
                                    .normalize();


                    Vec3 currentDirection =
                            this.getDeltaMovement()
                                    .scale(
                                            1.0 / speed
                                    );


                    Vec3 steeredDirection =
                            new Vec3(
                                    currentDirection.x
                                            + (
                                            toTarget.x
                                                    - currentDirection.x
                                    ) * turnRate,

                                    currentDirection.y
                                            + (
                                            toTarget.y
                                                    - currentDirection.y
                                    ) * turnRate,

                                    currentDirection.z
                                            + (
                                            toTarget.z
                                                    - currentDirection.z
                                    ) * turnRate
                            )
                                    .normalize()
                                    .scale(speed);


                    this.setDeltaMovement(
                            steeredDirection
                    );
                }


                /*
                 * Prevent gravity from pulling the homing rocket
                 * away from its target.
                 */
                this.setNoGravity(true);

            } else {

                /*
                 * No valid target.
                 */
                if (
                        !this.level().isClientSide
                                && heatseekerTarget != null
                ) {

                    heatseekerTarget.removeEffect(
                            MobEffects.GLOWING
                    );
                }


                heatseekerTarget = null;
                heatseekerTargetId = null;

                this.setNoGravity(false);
            }
        }


        super.tick();


        /*
         * Client-only trail.
         */
        if (this.level().isClientSide) {
            spawnTrailParticles();
        }


        /*
         * Continue the Jojo face effect.
         */
        if (
                faceTicksRemaining > 0
                        && !this.level().isClientSide
        ) {

            if (
                    this.tickCount % 3 == 0
                            && this.level()
                            instanceof ServerLevel serverLevel
            ) {

                if (useAxolotlFace) {

                    spawnFaceAt(
                            serverLevel,
                            faceX,
                            faceY,
                            faceZ,
                            AXOLOTL_FACE,
                            AXOLOTL_COLORS
                    );

                } else {

                    spawnFaceAt(
                            serverLevel,
                            faceX,
                            faceY,
                            faceZ,
                            MYSTERY_FACE,
                            MYSTERY_COLORS
                    );
                }
            }

            faceTicksRemaining--;
        }
    }


    /*
     * ============================================================
     * ROCKET TRAIL
     * ============================================================
     */

    private void spawnTrailParticles() {

        String ownerName =
                this.entityData.get(
                        OWNER_NAME
                );


        /*
         * Jojo:
         * rainbow trail.
         */
        if (
                ownerName.equals(
                        RocketSwordConfig.values().jojoPlayerName()
                )
        ) {

            double hue =
                    (this.tickCount % 20)
                            / 20.0;


            int rgb =
                    hsbToRgb(
                            (float) hue,
                            1.0f,
                            1.0f
                    );


            float red =
                    ((rgb >> 16) & 0xFF)
                            / 255.0f;

            float green =
                    ((rgb >> 8) & 0xFF)
                            / 255.0f;

            float blue =
                    (rgb & 0xFF)
                            / 255.0f;


            this.level().addParticle(
                    new DustParticleOptions(
                            new Vector3f(
                                    red,
                                    green,
                                    blue
                            ),
                            1.0f
                    ),
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    0.0,
                    0.0,
                    0.0
            );
        }

        /*
         * Dex:
         * brown trail.
         */
        else if (
                ownerName.equals(
                        RocketSwordConfig.values().dexPlayerName()
                )
        ) {

            this.level().addParticle(
                    new DustParticleOptions(
                            new Vector3f(
                                    0.4f,
                                    0.2f,
                                    0.0f
                            ),
                            1.0f
                    ),
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    0.0,
                    0.0,
                    0.0
            );
        }

        /*
         * Everyone else:
         * smoke.
         */
        else {

            this.level().addParticle(
                    ParticleTypes.SMOKE,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    0.0,
                    0.0,
                    0.0
            );
        }
    }


    /*
     * ============================================================
     * IMPACT
     * ============================================================
     */

    @Override
    protected void onHit(
            HitResult result
    ) {

        super.onHit(result);


        if (this.level().isClientSide) {
            return;
        }


        String ownerName =
                this.entityData.get(
                        OWNER_NAME
                );


        /*
         * Base impact sound.
         */
        this.level().playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                SoundEvents.DRAGON_FIREBALL_EXPLODE,
                SoundSource.PLAYERS,
                1.0f,
                1.0f
        );


        /*
         * Dex custom impact.
         */
        if (
                ownerName.equals(
                        RocketSwordConfig.values().dexPlayerName()
                )
        ) {

            this.level().playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    ModSounds.DEX_IMPACT,
                    SoundSource.PLAYERS,
                    1.0f,
                    1.0f
            );
        }


        /*
         * ========================================================
         * WARHEAD
         * ========================================================
         */

        int warheadLevel =
                getWarheadLevel();


        /*
         * Explosion radius:
         *
         * Base = 2.0
         * I    = 2.5
         * II   = 3.0
         * III  = 3.5
         */
        float explosionRadius =
                (float) RocketSwordConfig.values().explosionRadius()
                        + (
                        warheadLevel
                                * 0.5f
                );


        if (
                ownerName.equals(
                        RocketSwordConfig.values().dexPlayerName()
                )
        ) {

            /*
             * Dex suppresses the normal block-affecting
             * explosion interaction.
             */
            this.level().explode(
                    this,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    explosionRadius,
                    Level.ExplosionInteraction.NONE
            );

        } else {

            this.level().explode(
                    this,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    explosionRadius,
                    Level.ExplosionInteraction.MOB
            );
        }


        /*
         * Warhead explicit damage.
         *
         * No Warhead = 6
         * I          = 8
         * II         = 11
         * III        = 15
         */
        float bonusDamage =
                warheadLevel == 0
                        ? 6.0f
                        : warheadLevel == 1
                          ? 8.0f
                          : warheadLevel == 2
                            ? 11.0f
                            : 15.0f;


        Entity owner =
                this.getOwner();


        DamageSource rocketDamage =
                this.level()
                        .damageSources()
                        .explosion(
                                this,
                                owner instanceof LivingEntity
                                        ? owner
                                        : this
                        );


        double damageRadius =
                explosionRadius
                        + 1.0;


        /*
         * Explicit damage makes the rocket consistently
         * damaging even when vanilla explosion falloff
         * would otherwise make it weak.
         */
        for (
                LivingEntity mob :
                this.level()
                        .getEntitiesOfClass(
                                LivingEntity.class,
                                this.getBoundingBox()
                                        .inflate(
                                                damageRadius
                                        ),
                                entity ->
                                        entity != owner
                                                && entity.isAlive()
                        )
        ) {

            double distance =
                    mob.distanceTo(this);


            /*
             * Full damage close to center,
             * minimum 50% at the outer edge.
             */
            float falloff =
                    (float) Math.max(
                            0.5,
                            1.0
                                    - (
                                    distance
                                            / damageRadius
                            )
                    );


            mob.hurt(
                    rocketDamage,
                    bonusDamage
                            * falloff
            );
        }


        /*
         * ========================================================
         * SURPRISE LANDING
         * ========================================================
         *
         * Latest original behavior:
         * cake only applies to Jojo.
         */

        if (
                ownerName.equals(
                        RocketSwordConfig.values().jojoPlayerName()
                )
        ) {

            if (
                    result.getType()
                            == HitResult.Type.BLOCK
                            && this.level()
                            .random
                            .nextFloat()
                            < RocketSwordConfig.values().cakeChance()
            ) {

                BlockPos impactPos =
                        BlockPos.containing(
                                this.getX(),
                                this.getY(),
                                this.getZ()
                        );


                BlockPos cakePos =
                        impactPos.above();


                if (
                        this.level()
                                .getBlockState(
                                        cakePos
                                )
                                .isAir()
                ) {

                    this.level().setBlock(
                            cakePos,
                            Blocks.CAKE
                                    .defaultBlockState(),
                            3
                    );
                }
            }
        }


        /*
         * Custom explosion particles.
         */
        if (
                this.level()
                        instanceof ServerLevel serverLevel
        ) {

            spawnExplosionParticles(
                    serverLevel,
                    ownerName,
                    false
            );
        }


        /*
         * Remove Heatseeker target glow immediately
         * when the rocket impacts.
         */
        if (
                heatseekerTarget != null
                        && heatseekerTarget.isAlive()
        ) {

            heatseekerTarget.removeEffect(
                    MobEffects.GLOWING
            );
        }


        this.discard();
    }


    /*
     * ============================================================
     * DIRECT ENTITY HIT
     * ============================================================
     */

    @Override
    protected void onHitEntity(
            EntityHitResult result
    ) {

        super.onHitEntity(result);


        if (
                !this.level().isClientSide
                        && result.getEntity()
                        instanceof LivingEntity target
        ) {

            target.knockback(
                    RocketSwordConfig.values().directHitKnockback(),
                    this.getDeltaMovement().x,
                    this.getDeltaMovement().z
            );
        }
    }


    /*
     * ============================================================
     * KILL EFFECTS
     * ============================================================
     */

    public void triggerKillEffects(
            ServerLevel serverLevel
    ) {

        String ownerName =
                this.entityData.get(
                        OWNER_NAME
                );


        boolean isJojo =
                ownerName.equals(
                        RocketSwordConfig.values().jojoPlayerName()
                );


        boolean isDex =
                ownerName.equals(
                        RocketSwordConfig.values().dexPlayerName()
                );


        if (!isJojo && !isDex) {
            return;
        }


        /*
         * Jojo's visual face effect is only initialized
         * once per explosion.
         */
        if (
                isJojo
                        && faceTicksRemaining <= 0
        ) {

            useAxolotlFace =
                    this.level()
                            .random
                            .nextBoolean();


            faceTicksRemaining = 80;

            faceX = this.getX();
            faceY = this.getY();
            faceZ = this.getZ();


            spawnExplosionParticles(
                    serverLevel,
                    ownerName,
                    true
            );
        }


        /*
         * Latest original behavior:
         *
         * Jojo and Dex both receive one of the random
         * JOJO_KILLS sounds for each confirmed kill.
         */
        int index =
                this.level()
                        .random
                        .nextInt(
                                ModSounds.JOJO_KILLS.length
                        );


        this.level().playSound(
                null,
                this.getX(),
                this.getY(),
                this.getZ(),
                ModSounds.JOJO_KILLS[index],
                SoundSource.PLAYERS,
                1.0f,
                1.0f
        );


        /*
         * Dex additionally layers the Dex impact sound.
         */
        if (isDex) {

            this.level().playSound(
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    ModSounds.DEX_IMPACT,
                    SoundSource.PLAYERS,
                    1.0f,
                    1.0f
            );
        }
    }


    /*
     * ============================================================
     * EXPLOSION PARTICLES
     * ============================================================
     */

    private void spawnExplosionParticles(
            ServerLevel serverLevel,
            String ownerName,
            boolean willKill
    ) {

        /*
         * Jojo rainbow explosion.
         */
        if (
                ownerName.equals(
                        RocketSwordConfig.values().jojoPlayerName()
                )
        ) {

            if (willKill) {

                if (useAxolotlFace) {

                    spawnFaceAt(
                            serverLevel,
                            faceX,
                            faceY,
                            faceZ,
                            AXOLOTL_FACE,
                            AXOLOTL_COLORS
                    );

                } else {

                    spawnFaceAt(
                            serverLevel,
                            faceX,
                            faceY,
                            faceZ,
                            MYSTERY_FACE,
                            MYSTERY_COLORS
                    );
                }
            }


            for (
                    int i = 0;
                    i < 12;
                    i++
            ) {

                float hue =
                        i / 12.0f;


                int rgb =
                        hsbToRgb(
                                hue,
                                1.0f,
                                1.0f
                        );


                float red =
                        ((rgb >> 16) & 0xFF)
                                / 255.0f;

                float green =
                        ((rgb >> 8) & 0xFF)
                                / 255.0f;

                float blue =
                        (rgb & 0xFF)
                                / 255.0f;


                serverLevel.sendParticles(
                        new DustParticleOptions(
                                new Vector3f(
                                        red,
                                        green,
                                        blue
                                ),
                                2.0f
                        ),
                        this.getX(),
                        this.getY(),
                        this.getZ(),
                        5,
                        1.0,
                        1.0,
                        1.0,
                        0.3
                );
            }
        }

        /*
         * Dex brown explosion.
         */
        else if (
                ownerName.equals(
                        RocketSwordConfig.values().dexPlayerName()
                )
        ) {

            serverLevel.sendParticles(
                    new DustParticleOptions(
                            new Vector3f(
                                    0.4f,
                                    0.2f,
                                    0.0f
                            ),
                            2.0f
                    ),
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    60,
                    1.0,
                    1.0,
                    1.0,
                    0.3
            );
        }
    }


    /*
     * ============================================================
     * FACE PARTICLES
     * ============================================================
     */

    private void spawnFaceAt(
            ServerLevel serverLevel,
            double centerX,
            double centerY,
            double centerZ,
            int[][] face,
            float[][] colors
    ) {

        double scale = 0.4;


        int rows =
                face.length;


        int columns =
                face[0].length;


        double startX =
                centerX
                        - (
                        columns / 2.0
                ) * scale;


        double startY =
                centerY + 2.0;


        double startZ =
                centerZ;


        for (
                int row = 0;
                row < rows;
                row++
        ) {

            for (
                    int column = 0;
                    column < columns;
                    column++
            ) {

                int colorIndex =
                        face[row][column];


                if (colorIndex == 0) {
                    continue;
                }


                float[] color =
                        colors[colorIndex];


                serverLevel.sendParticles(
                        new DustParticleOptions(
                                new Vector3f(
                                        color[0],
                                        color[1],
                                        color[2]
                                ),
                                1.5f
                        ),
                        startX
                                + column
                                * scale,
                        startY
                                - row
                                * scale,
                        startZ,
                        3,
                        0.01,
                        0.01,
                        0.01,
                        0.0
                );
            }
        }
    }


    /*
     * ============================================================
     * HEATSEEKER TARGET FILTER
     * ============================================================
     */

    private static boolean isHostile(
            LivingEntity entity
    ) {

        MobCategory category =
                entity.getType()
                        .getCategory();


        return category
                == MobCategory.MONSTER
                || entity instanceof EnderDragon
                || entity instanceof WitherBoss;
    }


    /*
     * ============================================================
     * HEATSEEKER TARGET SELECTION
     * ============================================================
     */

    private LivingEntity findNearestTarget(
            double range
    ) {

        int heatseekerLevel =
                getHeatseekerLevel();


        /*
         * Search cone:
         *
         * I   = 60 degrees
         * II  = 40 degrees
         * III = 25 degrees
         */
        double maxAngleDegrees =
                heatseekerLevel == 1
                        ? 60.0
                        : heatseekerLevel == 2
                          ? 40.0
                          : 25.0;


        /*
         * Higher Heatseeker levels care more about
         * where the player aimed and less about distance.
         */
        double aimWeight =
                heatseekerLevel == 1
                        ? 0.4
                        : heatseekerLevel == 2
                          ? 0.6
                          : 0.8;


        double distanceWeight =
                1.0
                        - aimWeight;


        Vec3 movement =
                this.getDeltaMovement();


        /*
         * A zero velocity can't provide a valid aiming
         * direction.
         */
        if (
                movement.lengthSqr()
                        < 1.0E-12
        ) {
            return null;
        }


        Vec3 rocketDirection =
                movement.normalize();


        AABB searchBox =
                this.getBoundingBox()
                        .inflate(range);


        LivingEntity bestTarget =
                null;


        double bestScore =
                Double.MAX_VALUE;


        for (
                LivingEntity candidate :
                this.level()
                        .getEntitiesOfClass(
                                LivingEntity.class,
                                searchBox,
                                entity ->
                                        entity
                                                != this.getOwner()
                                                && entity.isAlive()
                                                && isHostile(
                                                entity
                                        )
                        )
        ) {

            Vec3 toEntity =
                    candidate
                            .position()
                            .add(
                                    0.0,
                                    candidate
                                            .getBbHeight()
                                            * 0.5,
                                    0.0
                            )
                            .subtract(
                                    this.position()
                            );


            double distance =
                    toEntity.length();


            if (distance < 1.0E-6) {
                continue;
            }


            double cosine =
                    rocketDirection.dot(
                            toEntity.normalize()
                    );


            double angleDegrees =
                    Math.toDegrees(
                            Math.acos(
                                    Math.min(
                                            1.0,
                                            Math.max(
                                                    -1.0,
                                                    cosine
                                            )
                                    )
                            )
                    );


            /*
             * Ignore entities outside the aiming cone.
             */
            if (
                    angleDegrees
                            > maxAngleDegrees
            ) {
                continue;
            }


            double normalizedDistance =
                    distance
                            / range;


            double normalizedAngle =
                    angleDegrees
                            / maxAngleDegrees;


            double score =
                    distanceWeight
                            * normalizedDistance
                            +
                            aimWeight
                                    * normalizedAngle;


            if (score < bestScore) {

                bestScore =
                        score;

                bestTarget =
                        candidate;
            }
        }


        return bestTarget;
    }


    /*
     * ============================================================
     * HSB -> RGB
     * ============================================================
     */

    private static int hsbToRgb(
            float hue,
            float saturation,
            float brightness
    ) {

        int h =
                (int) (
                        hue * 6.0f
                );


        float fraction =
                hue * 6.0f
                        - h;


        float p =
                brightness
                        * (
                        1.0f
                                - saturation
                );


        float q =
                brightness
                        * (
                        1.0f
                                - fraction
                                * saturation
                );


        float t =
                brightness
                        * (
                        1.0f
                                - (
                                1.0f
                                        - fraction
                        )
                                * saturation
                );


        return switch (
                h % 6
                ) {

            case 0 ->
                    (
                            (int) (
                                    brightness * 255
                            ) << 16
                    )
                            |
                            (
                                    (int) (
                                            t * 255
                                    ) << 8
                            )
                            |
                            (int) (
                                    p * 255
                            );


            case 1 ->
                    (
                            (int) (
                                    q * 255
                            ) << 16
                    )
                            |
                            (
                                    (int) (
                                            brightness * 255
                                    ) << 8
                            )
                            |
                            (int) (
                                    p * 255
                            );


            case 2 ->
                    (
                            (int) (
                                    p * 255
                            ) << 16
                    )
                            |
                            (
                                    (int) (
                                            brightness * 255
                                    ) << 8
                            )
                            |
                            (int) (
                                    t * 255
                            );


            case 3 ->
                    (
                            (int) (
                                    p * 255
                            ) << 16
                    )
                            |
                            (
                                    (int) (
                                            q * 255
                                    ) << 8
                            )
                            |
                            (int) (
                                    brightness * 255
                            );


            case 4 ->
                    (
                            (int) (
                                    t * 255
                            ) << 16
                    )
                            |
                            (
                                    (int) (
                                            p * 255
                                    ) << 8
                            )
                            |
                            (int) (
                                    brightness * 255
                            );


            default ->
                    (
                            (int) (
                                    brightness * 255
                            ) << 16
                    )
                            |
                            (
                                    (int) (
                                            p * 255
                                    ) << 8
                            )
                            |
                            (int) (
                                    q * 255
                            );
        };
    }
}