package net.roombie.rocketsword.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.roombie.rocketsword.config.RocketSwordConfig;
import net.roombie.rocketsword.item.RocketSwordItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    /*
     * Modifies the incoming damage amount at the beginning
     * of LivingEntity#hurt.
     *
     * This reproduces the old NeoForge behavior:
     *
     *     if the attacker is using the Rocket Sword
     *     while it is on cooldown,
     *     damage becomes 1.0F.
     *
     * Because this mixin lives in common, the same behavior
     * works on both Fabric and NeoForge.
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

        /*
         * Preserve the behavior of the original mod:
         * only direct player damage is checked.
         */
        if (!(source.getDirectEntity() instanceof Player player)) {
            return amount;
        }

        ItemStack held =
                player.getMainHandItem();

        if (!(held.getItem() instanceof RocketSwordItem)) {
            return amount;
        }

        /*
         * Sword is currently in its fired/broken cooldown state.
         */
        if (RocketSwordItem.isFired(player, held)) {
            return (float) RocketSwordConfig.values().firedMeleeDamage();
        }

        return amount;
    }
}