package net.roombie.rocketsword.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.roombie.rocketsword.RocketSword;
import net.roombie.rocketsword.sound.ModSounds;
import org.joml.Vector3f;

public class RocketProjectileEntity extends ThrowableItemProjectile {

    // Package-accessible so LivingDeathEvent in RocketSword.java can read the owner name
    public static final EntityDataAccessor<String> OWNER_NAME =
            SynchedEntityData.defineId(RocketProjectileEntity.class, EntityDataSerializers.STRING);

    // Pixel map of the axolotl face (14x8), mapped to palette indices
    // 0=empty, 1=darkest purple, 2=vibrant pink, 3-5=hot pink shades, 6-8=light pink shades
    private static final int[][] AXOLOTL_FACE = {
            {0,0,0,0,2,0,0,0,0,2,0,0,0,0},
            {2,0,0,0,3,2,0,0,2,3,0,0,0,2},
            {3,2,0,0,0,3,2,2,3,0,0,0,2,3},
            {0,3,2,7,7,7,7,7,7,7,7,2,3,0},
            {0,0,2,7,7,7,7,7,7,7,7,2,0,0},
            {2,0,0,1,0,0,4,4,0,0,1,0,0,2},
            {3,2,0,7,7,7,7,7,7,7,7,0,2,3},
            {0,3,2,5,6,7,7,7,7,6,5,2,3,0}
    };

    // Exact RGB values from the axolotl palette, normalized to 0.0-1.0
    private static final float[][] AXOLOTL_COLORS = {
            {0,0,0},                       // 0 = empty
            {0.208f,0.00f,0.58f},          // 1 = darkest purple
            {0.988f,0.216f,0.22f},         // 2 = vibrant pink
            {1.00f,0.373f,0.541f},         // 3 = hot pink
            {0.824f,0.365f,0.651f},        // 4 = bright pink
            {0.933f,0.502f,0.737f},        // 5 = mid pink
            {0.996f,0.651f,0.839f},        // 6 = soft pink
            {0.976f,0.761f,0.886f},        // 7 = light pink
    };

    // Pixel map of the mystery face (8x8), mapped to palette indices
    // 0=empty, 1=dark outline, 2=shadow/detail, 3=medium skin, 4=light cream
    private static final int[][] MYSTERY_FACE = {
            {1,4,4,4,4,4,4,1},
            {1,1,8,7,1,7,6,1},
            {1,4,3,1,1,1,2,1},
            {12,5,12,10,10,12,5,12},
            {12,12,12,10,10,12,12,12},
            {10,10,10,10,10,10,10,10},
            {10,10,10,9,9,10,10,10},
            {10,10,10,10,10,10,10,10}
    };

    // RGB values for the mystery face palette, normalized to 0.0-1.0
    private static final float[][] MYSTERY_COLORS = {
            {0,0,0},                    // 0 = empty
            {0.01f,0.00f,0.00f},        // 1
            {0.004f,0.004f,0.004f},     // 2
            {0.043f,0.039f,0.035f},     // 3
            {0.067f,0.063f,0.055f},     // 4
            {0.22f,0.22f,0.22f},        // 5
            {0.533f,0.333f,0.051f},     // 6
            {0.741f,0.478f,0.129f},     // 7
            {0.804f,0.608f,0.153f},     // 8
            {0.945f,0.706f,0.62f},      // 9
            {0.992f,0.824f,0.718f},     // 10
            {0.996f,0.827f,0.718f},     // 11
            {1.00f,1.00f,1.00f}         // 12
    };

    // Tracks how many ticks to keep spawning the chosen face after explosion
    private int faceTicksRemaining = 0;

    // Enchantment levels stored on the entity at fire time
    private int warheadLevel    = 0;
    private int heatseekerLevel = 0;
    // Locked homing target — set once on tick 1, cleared if target dies
    private net.minecraft.world.entity.LivingEntity heatseekerTarget = null;

    public void setWarheadLevel(int level)    { this.warheadLevel    = level; }
    public void setHeatseekerLevel(int level) { this.heatseekerLevel = level; }
    private double faceX, faceY, faceZ;
    // Stores which face was chosen at explosion time so tick() keeps spawning the same one
    private boolean useAxolotlFace = true;

    public RocketProjectileEntity(EntityType<? extends RocketProjectileEntity> type, Level level) {
        super(type, level);
    }

    public RocketProjectileEntity(Level level, LivingEntity owner) {
        super(ModEntities.ROCKET_PROJECTILE.get(), owner, level);
        this.entityData.set(OWNER_NAME, owner.getName().getString());
    }

    // Register the synced data field with a default empty value
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OWNER_NAME, "");
    }

    // This tells ThrownItemRenderer which item model to use.
    // FIREWORK_ROCKET renders as the 3D rocket model instead of a flat sprite.
    @Override
    protected Item getDefaultItem() {
        return Items.FIREWORK_ROCKET;
    }

    @Override
    public void tick() {
        super.tick();
        // Trail particles are client-side only — no need to sync them
        if (this.level().isClientSide) {
            spawnTrailParticles();
        }

        // HEATSEEKER: redirect rocket toward a locked target each tick.
        // - Re-scans for the nearest hostile every tick until a target is found,
        //   so a mob that walks into range mid-flight will still get locked on.
        // - Steering is applied BEFORE super.tick() movement via setDeltaMovement,
        //   so the corrected velocity is what actually drives the entity this tick.
        // - Drops the lock if the target dies or runs beyond 48 blocks.
        // - Guards against zero-length velocity to avoid NaN corrupting position.
        if (!this.level().isClientSide && heatseekerLevel > 0) {
            // Keep scanning until we have a living target in range
            if (heatseekerTarget == null || !heatseekerTarget.isAlive()
                    || heatseekerTarget.distanceToSqr(this) > 48.0 * 48.0) {
                heatseekerTarget = findNearestTarget(48.0);
            }

            if (heatseekerTarget != null && heatseekerTarget.isAlive()) {
                double speed = this.getDeltaMovement().length();

                // Guard: skip steering if the rocket somehow has no velocity yet
                if (speed > 1e-6) {
                    // Turn rate per level: I=0.08, II=0.16, III=0.28
                    float turnRate = heatseekerLevel == 1 ? 0.08f
                            : heatseekerLevel == 2 ? 0.16f : 0.28f;

                    net.minecraft.world.phys.Vec3 toTarget =
                            heatseekerTarget.position()
                                    .add(0, heatseekerTarget.getBbHeight() * 0.5, 0)
                                    .subtract(this.position()).normalize();

                    net.minecraft.world.phys.Vec3 current = this.getDeltaMovement().scale(1.0 / speed);

                    // Blend current direction toward target and restore original speed
                    net.minecraft.world.phys.Vec3 steered = new net.minecraft.world.phys.Vec3(
                            current.x + (toTarget.x - current.x) * turnRate,
                            current.y + (toTarget.y - current.y) * turnRate,
                            current.z + (toTarget.z - current.z) * turnRate
                    ).normalize().scale(speed);

                    this.setDeltaMovement(steered);
                }
                // Cancel gravity while actively homing so the arc doesn't fight the steering
                this.setNoGravity(true);
            } else {
                // No target in range — restore gravity and fly straight
                heatseekerTarget = null;
                this.setNoGravity(false);
            }
        }

        // Keep spawning the chosen face on the server for several ticks after impact.
        // Throttled to every 3 ticks to reduce packet load.
        if (faceTicksRemaining > 0 && !this.level().isClientSide) {
            if (this.tickCount % 3 == 0) {
                if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                    if (useAxolotlFace) {
                        spawnFaceAt(serverLevel, faceX, faceY, faceZ, AXOLOTL_FACE, AXOLOTL_COLORS);
                    } else {
                        spawnFaceAt(serverLevel, faceX, faceY, faceZ, MYSTERY_FACE, MYSTERY_COLORS);
                    }
                }
            }
            faceTicksRemaining--;
        }
    }

    // Spawns colored trail particles behind the rocket every tick
    private void spawnTrailParticles() {
        String ownerName = this.entityData.get(OWNER_NAME);

        if (ownerName.equals(RocketSword.JOJO_PLAYER)) {
            // Rainbow: cycles through hues every 20 ticks
            double hue = (this.tickCount % 20) / 20.0;
            int rgb = hsbToRgb((float) hue, 1.0f, 1.0f);
            float r = ((rgb >> 16) & 0xFF) / 255f;
            float g = ((rgb >> 8) & 0xFF) / 255f;
            float b = (rgb & 0xFF) / 255f;
            this.level().addParticle(
                    new DustParticleOptions(new Vector3f(r, g, b), 1.0f),
                    this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        } else if (ownerName.equals(RocketSword.DEX_PLAYER)) {
            // Brown trail
            this.level().addParticle(
                    new DustParticleOptions(new Vector3f(0.4f, 0.2f, 0.0f), 1.0f),
                    this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        } else {
            // Default smoke trail
            this.level().addParticle(ParticleTypes.SMOKE,
                    this.getX(), this.getY(), this.getZ(), 0, 0, 0);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.level().isClientSide) return;

        String ownerName = this.entityData.get(OWNER_NAME);

        // Play dragon fireball sound on impact
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.PLAYERS, 1.0f, 1.0f);

        // Play Dexnauter's custom impact sound on every hit
        if (ownerName.equals(RocketSword.DEX_PLAYER)) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    ModSounds.DEX_IMPACT.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        }

        // WARHEAD: each level adds 0.5 to the explosion radius
        float explosionRadius = 2.0f + (warheadLevel * 0.5f);

        if (ownerName.equals(RocketSword.DEX_PLAYER)) {
            // Skip vanilla explosion visual so only brown particles show
            this.level().explode(this, this.getX(), this.getY(), this.getZ(),
                    explosionRadius, Level.ExplosionInteraction.NONE);
        } else {
            // Everyone else gets the normal explosion visual
            this.level().explode(this, this.getX(), this.getY(), this.getZ(),
                    explosionRadius, Level.ExplosionInteraction.MOB);
        }

        if (ownerName.equals(RocketSword.JOJO_PLAYER))
        {
            // Surprise Landing: 67% chance to place a cake on block hits only.
            // Placed AFTER the explosion so it is never destroyed by it.
            if (result.getType() == HitResult.Type.BLOCK && this.level().random.nextFloat() < 0.67f) {
                // Check the block above the impact surface — the surface itself is solid ground,
                // so the cake goes on top of it
                net.minecraft.core.BlockPos impactPos = net.minecraft.core.BlockPos.containing(
                        this.getX(), this.getY(), this.getZ());
                net.minecraft.core.BlockPos cakePos = impactPos.above();
                if (this.level().getBlockState(cakePos).isAir()) {
                    this.level().setBlock(cakePos,
                            net.minecraft.world.level.block.Blocks.CAKE.defaultBlockState(),
                            3);
                }
            }
        }

        // Spawn base explosion particles — face and kill sound are handled
        // by LivingDeathEvent in RocketSword.java for accurate kill detection
        if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            spawnExplosionParticles(serverLevel, ownerName, false);
        }

        this.discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.level().isClientSide && result.getEntity() instanceof LivingEntity target) {
            // Apply strong knockback on direct hit
            target.knockback(5.0f,
                    this.getDeltaMovement().x,
                    this.getDeltaMovement().z);
        }
    }

    // Called from LivingDeathEvent in RocketSword.java when a kill is confirmed.
    // Triggers the face particles and random kill sound at the explosion position.
    // Only triggers once per explosion — faceTicksRemaining guards against duplicates.
    public void triggerKillEffects(net.minecraft.server.level.ServerLevel serverLevel) {
        String ownerName = this.entityData.get(OWNER_NAME);

        boolean isJojo = ownerName.equals(RocketSword.JOJO_PLAYER);
        boolean isDex = ownerName.equals(RocketSword.DEX_PLAYER);

        if (!isJojo && !isDex) return;

        // One-time visual setup only
        if (isJojo && faceTicksRemaining <= 0) {
            useAxolotlFace = this.level().random.nextBoolean();
            faceTicksRemaining = 80;
            faceX = this.getX();
            faceY = this.getY();
            faceZ = this.getZ();

            // Jojo keeps the face effect only once per explosion
            spawnExplosionParticles(serverLevel, ownerName, true);
        }

        // Audio plays once per entity killed
        int index = this.level().random.nextInt(ModSounds.JOJO_KILLS.length);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                ModSounds.JOJO_KILLS[index].get(), SoundSource.PLAYERS, 1.0f, 1.0f);

        // Optional: keep Dex's own impact sound layered too on each kill
        if (isDex) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    ModSounds.DEX_IMPACT.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        }
    }

    // Routes explosion particles based on owner name.
    // willKill=true adds the face on top of the rainbow burst.
    private void spawnExplosionParticles(net.minecraft.server.level.ServerLevel serverLevel,
                                         String ownerName, boolean willKill) {
        if (ownerName.equals(RocketSword.JOJO_PLAYER)) {
            // Face only appears if the explosion killed something
            if (willKill) {
                if (useAxolotlFace) {
                    spawnFaceAt(serverLevel, faceX, faceY, faceZ, AXOLOTL_FACE, AXOLOTL_COLORS);
                } else {
                    spawnFaceAt(serverLevel, faceX, faceY, faceZ, MYSTERY_FACE, MYSTERY_COLORS);
                }
            }
            // Rainbow burst always appears regardless of kills
            for (int i = 0; i < 12; i++) {
                float hue = i / 12.0f;
                int rgb = hsbToRgb(hue, 1.0f, 1.0f);
                float r = ((rgb >> 16) & 0xFF) / 255f;
                float g = ((rgb >> 8) & 0xFF) / 255f;
                float b = (rgb & 0xFF) / 255f;
                serverLevel.sendParticles(
                        new DustParticleOptions(new Vector3f(r, g, b), 2.0f),
                        this.getX(), this.getY(), this.getZ(),
                        5, 1.0, 1.0, 1.0, 0.3);
            }
        } else if (ownerName.equals(RocketSword.DEX_PLAYER)) {
            // Single packet of 60 brown particles spread around the explosion center
            serverLevel.sendParticles(
                    new DustParticleOptions(new Vector3f(0.4f, 0.2f, 0.0f), 2.0f),
                    this.getX(), this.getY(), this.getZ(),
                    60, 1.0, 1.0, 1.0, 0.3);
        }
    }

    // Generic face spawner — works for any face grid and color palette.
    // Called once on impact and then every tick for faceTicksRemaining ticks.
    private void spawnFaceAt(net.minecraft.server.level.ServerLevel serverLevel,
                             double cx, double cy, double cz,
                             int[][] face, float[][] colors) {
        double scale = 0.4;
        int rows = face.length;
        int cols = face[0].length;

        // Center the face on the explosion point, slightly above ground
        double startX = cx - (cols / 2.0) * scale;
        double startY = cy + 2.0;
        double startZ = cz;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int colorIdx = face[row][col];
                if (colorIdx == 0) continue;

                float[] c = colors[colorIdx];

                // Small spread (0.01) keeps each pixel tight so the face stays readable
                serverLevel.sendParticles(
                        new DustParticleOptions(new Vector3f(c[0], c[1], c[2]), 1.5f),
                        startX + col * scale,
                        startY - row * scale,
                        startZ,
                        3, 0.01, 0.01, 0.01, 0);
            }
        }
    }

    /** Returns the nearest LivingEntity (not the owner) within range, or null. */
    private net.minecraft.world.entity.LivingEntity findNearestTarget(double range) {
        net.minecraft.world.phys.AABB box = this.getBoundingBox().inflate(range);
        return this.level().getEntitiesOfClass(
                net.minecraft.world.entity.LivingEntity.class, box,
                e -> e != this.getOwner() && e.isAlive()
                        && e instanceof net.minecraft.world.entity.monster.Monster
        ).stream().min(java.util.Comparator.comparingDouble(
                e -> e.distanceToSqr(this))).orElse(null);
    }

    // Inline HSB-to-RGB — avoids the java.awt.Color dependency.
    // Returns a packed int in 0x00RRGGBB format, same as java.awt.Color.HSBtoRGB.
    private static int hsbToRgb(float hue, float sat, float brightness) {
        int h = (int)(hue * 6);
        float f = hue * 6 - h;
        float p = brightness * (1 - sat);
        float q = brightness * (1 - f * sat);
        float t = brightness * (1 - (1 - f) * sat);
        return switch (h % 6) {
            case 0 -> (int)(brightness*255)<<16 | (int)(t*255)<<8 | (int)(p*255);
            case 1 -> (int)(q*255)<<16 | (int)(brightness*255)<<8 | (int)(p*255);
            case 2 -> (int)(p*255)<<16 | (int)(brightness*255)<<8 | (int)(t*255);
            case 3 -> (int)(p*255)<<16 | (int)(q*255)<<8 | (int)(brightness*255);
            case 4 -> (int)(t*255)<<16 | (int)(p*255)<<8 | (int)(brightness*255);
            default -> (int)(brightness*255)<<16 | (int)(p*255)<<8 | (int)(q*255);
        };
    }
}