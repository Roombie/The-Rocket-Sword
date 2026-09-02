package net.roombie.rocketsword.mixin;

import net.minecraft.world.entity.monster.Creeper;
import net.roombie.rocketsword.gameplay.DexEasterEggServerState;
import net.minecraft.sounds.SoundEvent;
import net.roombie.rocketsword.sound.ModSounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Creeper.class)
public abstract class CreeperMixin {
    @ModifyArg(
            method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Creeper;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"),
            index = 0
    )
    private SoundEvent rocketswordmod$dexHiss(SoundEvent original) {
        Creeper creeper = (Creeper) (Object) this;
        return DexEasterEggServerState.isDexCreeper(creeper)
                ? ModSounds.DEX_CREEPER_HISS
                : original;
    }

    @Inject(method = "explodeCreeper", at = @At("HEAD"))
    private void rocketswordmod$dexExplosionSound(CallbackInfo ci) {
        Creeper creeper = (Creeper) (Object) this;
        if (!creeper.level().isClientSide && DexEasterEggServerState.isDexCreeper(creeper)) {
            creeper.playSound(ModSounds.DEX_CREEPER_EXPLODE, 4.0F, 1.0F);
        }
    }

    @ModifyVariable(method = "explodeCreeper", at = @At("STORE"), ordinal = 0)
    private float rocketswordmod$doubleDexExplosion(float powerMultiplier) {
        Creeper creeper = (Creeper) (Object) this;
        return DexEasterEggServerState.isDexCreeper(creeper)
                ? powerMultiplier * 2.0F
                : powerMultiplier;
    }
}
