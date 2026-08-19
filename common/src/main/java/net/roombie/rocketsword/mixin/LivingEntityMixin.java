package net.roombie.rocketsword.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.roombie.rocketsword.config.RocketSwordConfig;
import net.roombie.rocketsword.gameplay.RocketSwordGameplay;
import net.roombie.rocketsword.item.RocketSwordItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Applies loader-independent Rocket Sword melee damage rules to living entities.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    /**
     * Applies the fired-state damage reduction before {@link LivingEntity#hurt} handles
     * the hit. Rocket Strike receives a one-shot bypass so its intentional combo hit
     * keeps normal sword damage.
     */
    @ModifyVariable(
            method = "hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private float rocketswordmod$reduceFiredSwordDamage(
            float amount,
            DamageSource source,
            float originalAmount
    ) {

        // Only direct player melee damage is relevant to the Rocket Sword.
        if (!(source.getDirectEntity() instanceof Player player)) {
            return amount;
        }

        ItemStack held =
                player.getMainHandItem();

        if (!(held.getItem() instanceof RocketSwordItem)) {
            return amount;
        }

        // Rocket Strike intentionally bypasses the fired-state damage reduction once.
        if (
                RocketSwordGameplay
                        .consumeRocketStrikeDamageBypass(player)
        ) {
            return amount;
        }

        // Other attacks during cooldown use the configurable fired-state damage.
        if (RocketSwordItem.isFired(player, held)) {
            return (float) RocketSwordConfig.values().firedMeleeDamage();
        }

        return amount;
    }
}