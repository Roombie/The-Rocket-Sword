package net.roombie.rocketsword.mixin.client;

import net.minecraft.client.player.LocalPlayer;

import net.roombie.rocketsword.client.ThanosGGOverlay;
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

        if (
                eventId
                        == RocketSwordGameplay.THANOS_GG_EVENT
        ) {

            ThanosGGOverlay.start();

            // Prevent vanilla from processing this mod-specific event ID.
            ci.cancel();
        }
    }
}