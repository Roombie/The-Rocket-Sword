package net.roombie.rocketsword.item;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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

import net.roombie.rocketsword.config.RocketSwordConfig;
import net.roombie.rocketsword.enchantment.ModEnchantments;
import net.roombie.rocketsword.entity.RocketProjectileEntity;
import net.roombie.rocketsword.gameplay.RocketSwordGameplay;

import java.util.List;

public class RocketSwordItem extends SwordItem {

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
                        "Dash + Attack: Rocket Strike"
                )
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

        if (level.isClientSide) {
            return;
        }

        RocketSwordConfig.Values config =
                RocketSwordConfig.values();

        int chargeDuration =
                this.getUseDuration(stack, player)
                        - timeLeft;

        // Afterburner reduces the configured base cooldown.
        int afterburnerLevel =
                ModEnchantments.getLevel(
                        stack,
                        level,
                        ModEnchantments.AFTERBURNER
                );

        int cooldown =
                Math.max(
                        10,
                        config.firedCooldownTicks()
                                - (afterburnerLevel * 10)
                );

        // Overdrive scales dash, projectile, and recoil power.
        int overdriveLevel =
                ModEnchantments.getLevel(
                        stack,
                        level,
                        ModEnchantments.OVERDRIVE
                );

        float powerBonus =
                1.0f + (overdriveLevel * 0.5f);

        int holdThreshold =
                config.holdThresholdTicks();

        boolean dash =
                chargeDuration <= holdThreshold;

        if (dash) {
            applyRocketDash(
                    player,
                    powerBonus,
                    config
            );

        } else {
            int fullChargeTicks =
                    Math.max(
                            config.projectileFullChargeTicks(),
                            holdThreshold + 1
                    );

            int chargeWindow =
                    fullChargeTicks - holdThreshold;

            float chargeFactor =
                    Math.min(
                            Math.max(
                                    (chargeDuration - holdThreshold)
                                            / (float) chargeWindow,
                                    0.0f
                            ),
                            1.0f
                    );

            fireRocket(
                    level,
                    player,
                    stack,
                    chargeFactor,
                    powerBonus,
                    config
            );

            applyRecoil(
                    player,
                    powerBonus,
                    config
            );
        }

        player.getCooldowns().addCooldown(
                this,
                cooldown
        );

        // Preserve the existing durability costs: 2 for a dash, 5 for a projectile.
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


    private void applyRocketDash(
            Player player,
            float powerBonus,
            RocketSwordConfig.Values config
    ) {
        Vec3 look =
                player.getLookAngle();

        double power =
                config.dashPower()
                        * powerBonus;

        player.push(
                look.x * power,
                look.y * power
                        + config.dashVerticalBoost(),
                look.z * power
        );

        player.hurtMarked = true;

        RocketSwordGameplay.startDash(
                player
        );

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


    private void fireRocket(
            Level level,
            Player player,
            ItemStack stack,
            float chargeFactor,
            float powerBonus,
            RocketSwordConfig.Values config
    ) {
        RocketProjectileEntity rocket =
                new RocketProjectileEntity(
                        level,
                        player
                );

        int warheadLevel =
                ModEnchantments.getLevel(
                        stack,
                        level,
                        ModEnchantments.WARHEAD
                );

        rocket.setWarheadLevel(
                warheadLevel
        );

        int heatseekerLevel =
                ModEnchantments.getLevel(
                        stack,
                        level,
                        ModEnchantments.HEATSEEKER
                );

        rocket.setHeatseekerLevel(
                heatseekerLevel
        );

        float speed =
                (float) (
                        config.projectileBaseSpeed()
                                + config.projectileChargeSpeedBonus()
                                * chargeFactor
                )
                        * powerBonus;

        float inaccuracy =
                (float) config.projectileInaccuracy();

        rocket.shootFromRotation(
                player,
                player.getXRot(),
                player.getYRot(),
                0.0f,
                speed,
                inaccuracy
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


    private void applyRecoil(
            Player player,
            float powerBonus,
            RocketSwordConfig.Values config
    ) {
        Vec3 look =
                player.getLookAngle();

        double recoilPower =
                config.recoilPower()
                        * powerBonus;

        player.push(
                -look.x * recoilPower,
                -look.y * recoilPower
                        + config.recoilVerticalBoost(),
                -look.z * recoilPower
        );

        player.hurtMarked = true;
        player.fallDistance = 0.0f;
    }
}
