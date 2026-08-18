package net.roombie.rocketsword.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.roombie.rocketsword.enchantment.ModEnchantments;
import net.roombie.rocketsword.entity.RocketProjectileEntity;
import net.roombie.rocketsword.gameplay.RocketSwordGameplay;

import java.util.List;

public class RocketSwordItem extends SwordItem {

    /*
     * Original value:
     * 100 ticks = 5 seconds.
     */
    public static final int FIRED_DURATION = 100;


    public RocketSwordItem(
            Tier tier,
            Properties properties
    ) {
        super(tier, properties);
    }


    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            List<Component> tooltipData,
            TooltipFlag tooltipFlag
    ) {

        tooltipData.add(
                Component.literal("Tap: Dash forward")
        );

        tooltipData.add(
                Component.literal(
                        "Hold: Charge & fire rocket (recoil)"
                )
        );
    }


    public static boolean isFired(
            Player player,
            ItemStack stack
    ) {

        return player
                .getCooldowns()
                .isOnCooldown(stack.getItem());
    }


    @Override
    public int getUseDuration(
            ItemStack stack,
            LivingEntity entity
    ) {
        return 72000;
    }


    @Override
    public UseAnim getUseAnimation(
            ItemStack stack
    ) {
        return UseAnim.SPEAR;
    }


    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {

        ItemStack stack =
                player.getItemInHand(hand);

        if (
                player.getCooldowns()
                        .isOnCooldown(stack.getItem())
        ) {

            return InteractionResultHolder.fail(stack);
        }

        player.startUsingItem(hand);

        return InteractionResultHolder.consume(stack);
    }


    @Override
    public void releaseUsing(
            ItemStack stack,
            Level level,
            LivingEntity entity,
            int timeLeft
    ) {

        if (!(entity instanceof Player player)) {
            return;
        }


        int chargeDuration =
                this.getUseDuration(stack, player)
                        - timeLeft;


        if (level.isClientSide) {
            return;
        }


        /*
         * ========================================================
         * AFTERBURNER
         * ========================================================
         *
         * Base = 100 ticks
         *
         * Level I   = 90
         * Level II  = 80
         * Level III = 70
         */

        int afterburnerLevel =
                ModEnchantments.getLevel(
                        stack,
                        level,
                        ModEnchantments.AFTERBURNER
                );

        int cooldown =
                Math.max(
                        10,
                        FIRED_DURATION
                                - (afterburnerLevel * 10)
                );


        /*
         * ========================================================
         * OVERDRIVE
         * ========================================================
         *
         * Level 0   = x1.0
         * Level I   = x1.5
         * Level II  = x2.0
         * Level III = x2.5
         */

        int overdriveLevel =
                ModEnchantments.getLevel(
                        stack,
                        level,
                        ModEnchantments.OVERDRIVE
                );

        float powerBonus =
                1.0f + (overdriveLevel * 0.5f);


        boolean dash =
                chargeDuration < 5;


        if (dash) {

            float chargeFactor =
                    Math.min(
                            chargeDuration / 5.0f,
                            1.0f
                    );

            applyRocketDash(
                    player,
                    chargeFactor,
                    powerBonus
            );

        } else {

            float chargeFactor =
                    Math.min(
                            chargeDuration / 20.0f,
                            1.0f
                    );


            fireRocket(
                    level,
                    player,
                    chargeFactor,
                    powerBonus,
                    stack
            );


            applyRecoil(
                    player,
                    powerBonus
            );
        }


        /*
         * Apply Afterburner-modified cooldown.
         */
        player.getCooldowns().addCooldown(
                this,
                cooldown
        );


        /*
         * Original durability costs:
         *
         * Dash   = 2
         * Rocket = 5
         */
        if (
                level instanceof ServerLevel serverLevel
                        && player instanceof ServerPlayer serverPlayer
        ) {

            int durabilityDrain =
                    dash ? 2 : 5;


            stack.hurtAndBreak(
                    durabilityDrain,
                    serverLevel,
                    serverPlayer,
                    item ->
                            serverPlayer.onEquippedItemBroken(
                                    item,
                                    LivingEntity.getSlotForHand(
                                            serverPlayer.getUsedItemHand()
                                    )
                            )
            );
        }
    }


    /*
     * ============================================================
     * DASH
     * ============================================================
     */

    private void applyRocketDash(
            Player player,
            float chargeFactor,
            float powerBonus
    ) {

        Vec3 look =
                player.getLookAngle();


        /*
         * Original dash equation:
         *
         * (2.0 + 2.5 * charge) * Overdrive
         */
        double power =
                (
                        2.0D
                                + (2.5D * chargeFactor)
                )
                        * powerBonus;


        player.push(
                look.x * power,
                look.y * power
                        + (0.2D * chargeFactor),
                look.z * power
        );


        player.hurtMarked = true;


        /*
         * Starts:
         * - dash particle trail
         * - Zero-G fall check
         */
        RocketSwordGameplay.startDash(player);


        player.level().playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.FIREWORK_ROCKET_LAUNCH,
                SoundSource.PLAYERS,
                1.0f,
                1.0f
        );
    }


    /*
     * ============================================================
     * ROCKET
     * ============================================================
     */

    private void fireRocket(
            Level level,
            Player player,
            float chargeFactor,
            float powerBonus,
            ItemStack stack
    ) {

        RocketProjectileEntity rocket =
                new RocketProjectileEntity(
                        level,
                        player
                );


        /*
         * WARHEAD gets transferred into the projectile.
         */
        int warheadLevel =
                ModEnchantments.getLevel(
                        stack,
                        level,
                        ModEnchantments.WARHEAD
                );

        rocket.setWarheadLevel(
                warheadLevel
        );


        /*
         * HEATSEEKER also gets transferred into
         * the projectile.
         */
        int heatseekerLevel =
                ModEnchantments.getLevel(
                        stack,
                        level,
                        ModEnchantments.HEATSEEKER
                );

        rocket.setHeatseekerLevel(
                heatseekerLevel
        );


        /*
         * OVERDRIVE also increases rocket speed.
         */
        float speed =
                (
                        2.0f
                                + (1.5f * chargeFactor)
                )
                        * powerBonus;


        rocket.shootFromRotation(
                player,
                player.getXRot(),
                player.getYRot(),
                0.0f,
                speed,
                0.5f
        );


        level.addFreshEntity(
                rocket
        );


        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.FIREWORK_ROCKET_LAUNCH,
                SoundSource.PLAYERS,
                1.0f,
                1.0f
        );
    }


    /*
     * ============================================================
     * RECOIL
     * ============================================================
     */

    private void applyRecoil(
            Player player,
            float powerBonus
    ) {

        Vec3 look =
                player.getLookAngle();


        /*
         * OVERDRIVE increases recoil as well.
         */
        double recoilPower =
                0.6D * powerBonus;


        player.push(
                -look.x * recoilPower,
                -look.y * recoilPower + 0.1D,
                -look.z * recoilPower
        );


        player.hurtMarked = true;

        player.fallDistance = 0.0f;
    }
}