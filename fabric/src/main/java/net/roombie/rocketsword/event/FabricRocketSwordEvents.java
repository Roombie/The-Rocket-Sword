package net.roombie.rocketsword.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;

import net.roombie.rocketsword.gameplay.RocketSwordGameplay;

public final class FabricRocketSwordEvents {

    public static void register() {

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
                (entity, damageSource) ->
                        RocketSwordGameplay.onLivingDeath(
                                entity,
                                damageSource
                        )
        );
    }


    private FabricRocketSwordEvents() {
    }
}