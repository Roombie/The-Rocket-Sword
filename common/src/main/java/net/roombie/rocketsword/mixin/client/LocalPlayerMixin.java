package net.roombie.rocketsword.mixin.client;

import net.minecraft.client.player.LocalPlayer;

import net.roombie.rocketsword.client.ThanosGGOverlay;
import net.roombie.rocketsword.client.DexSkyEasterEgg;
import net.roombie.rocketsword.client.DexZombieEasterEgg;
import net.roombie.rocketsword.client.OverrideMode;
import net.roombie.rocketsword.client.DexEndermanEasterEgg;
import net.roombie.rocketsword.client.DexCreeperEasterEgg;
import net.roombie.rocketsword.gameplay.DexEasterEggServerState;
import net.roombie.rocketsword.gameplay.RocketSwordGameplay;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Handles client-only Rocket Sword entity events that are sent through
 * Minecraft's vanilla entity-event channel.
 */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {

    @Inject(
            method = "handleEntityEvent",
            at = @At("HEAD"),
            cancellable = true
    )
    private void rocketswordmod$handleCustomEntityEvent(
            byte eventId,
            CallbackInfo ci
    ) {

        if (eventId == RocketSwordGameplay.THANOS_GG_EVENT) {

            ThanosGGOverlay.start();

            // Prevent vanilla from processing this mod-specific event ID.
            ci.cancel();
            return;
        }

        switch (eventId) {
            case DexEasterEggServerState.MOON_ON_EVENT ->
                    DexSkyEasterEgg.setServerMode(OverrideMode.ON);
            case DexEasterEggServerState.MOON_OFF_EVENT ->
                    DexSkyEasterEgg.setServerMode(OverrideMode.OFF);
            case DexEasterEggServerState.MOON_RANDOM_EVENT ->
                    DexSkyEasterEgg.setServerMode(OverrideMode.RANDOM);
            case DexEasterEggServerState.ZOMBIE_ON_EVENT ->
                    DexZombieEasterEgg.setServerMode(OverrideMode.ON);
            case DexEasterEggServerState.ZOMBIE_OFF_EVENT ->
                    DexZombieEasterEgg.setServerMode(OverrideMode.OFF);
            case DexEasterEggServerState.ZOMBIE_RANDOM_EVENT ->
                    DexZombieEasterEgg.setServerMode(OverrideMode.RANDOM);
            case DexEasterEggServerState.ENDERMAN_ON_EVENT ->
                    DexEndermanEasterEgg.setServerMode(OverrideMode.ON);
            case DexEasterEggServerState.ENDERMAN_OFF_EVENT ->
                    DexEndermanEasterEgg.setServerMode(OverrideMode.OFF);
            case DexEasterEggServerState.ENDERMAN_RANDOM_EVENT ->
                    DexEndermanEasterEgg.setServerMode(OverrideMode.RANDOM);
            case DexEasterEggServerState.CREEPER_ON_EVENT ->
                    DexCreeperEasterEgg.setServerMode(OverrideMode.ON);
            case DexEasterEggServerState.CREEPER_OFF_EVENT ->
                    DexCreeperEasterEgg.setServerMode(OverrideMode.OFF);
            case DexEasterEggServerState.CREEPER_RANDOM_EVENT ->
                    DexCreeperEasterEgg.setServerMode(OverrideMode.RANDOM);
            default -> {
                return;
            }
        }

        ci.cancel();
    }
}
