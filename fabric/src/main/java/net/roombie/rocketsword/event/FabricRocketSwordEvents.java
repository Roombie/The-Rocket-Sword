package net.roombie.rocketsword.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;

import net.roombie.rocketsword.gameplay.RocketSwordGameplay;
import net.roombie.rocketsword.gameplay.DexEasterEggServerState;

public final class FabricRocketSwordEvents {

    public static void register() {

        ServerPlayConnectionEvents.JOIN.register(
                (handler, sender, server) ->
                        DexEasterEggServerState.sync(handler.player)
        );

        /*
         * ========================================================
         * LEFT-CLICK ENTITY
         * ========================================================
         */

        AttackEntityCallback.EVENT.register(
                (player, level, hand, target, hitResult) -> {

                    RocketSwordGameplay.onMeleeAttack(
                            player
                    );

                    /*
                     * PASS allows the normal Minecraft attack
                     * to continue afterward.
                     */
                    return InteractionResult.PASS;
                }
        );


        /*
         * ========================================================
         * DASH TRAIL
         * ========================================================
         */

        ServerTickEvents.END_SERVER_TICK.register(
                server -> {

                    for (
                            Player player :
                            server.getPlayerList().getPlayers()
                    ) {

                        RocketSwordGameplay.tickPlayer(
                                player
                        );
                    }
                }
        );


        /*
         * ========================================================
         * FALL PROTECTION
         * ========================================================
         */

        ServerLivingEntityEvents.ALLOW_DAMAGE.register(
                (entity, source, amount) -> {

                    if (
                            entity instanceof Player player
                                    && source.is(DamageTypes.FALL)
                    ) {

                        /*
                         * false = cancel this damage.
                         */
                        if (
                                RocketSwordGameplay
                                        .consumeFallProtection(player)
                        ) {

                            return false;
                        }
                    }

                    return true;
                }
        );


        /*
         * ========================================================
         * PROJECTILE KILL
         * ========================================================
         */

        ServerLivingEntityEvents.AFTER_DEATH.register(
                (entity, damageSource) -> {
                    RocketSwordGameplay.onLivingDeath(entity, damageSource);
                    DexEasterEggServerState.onLivingDeath(entity, damageSource);
                }
        );
    }


    private FabricRocketSwordEvents() {
    }
}
