package net.roombie.rocketsword.event;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.roombie.rocketsword.Constants;
import net.roombie.rocketsword.gameplay.RocketSwordGameplay;

@EventBusSubscriber(modid = Constants.MOD_ID)
public final class NeoForgeRocketSwordEvents {

    /*
     * ============================================================
     * LEFT-CLICK ENTITY
     * ============================================================
     */

    @SubscribeEvent
    public static void onAttack(
            AttackEntityEvent event
    ) {

        RocketSwordGameplay.onMeleeAttack(
                event.getEntity()
        );
    }


    /*
     * ============================================================
     * FALL PROTECTION
     * ============================================================
     */

    @SubscribeEvent
    public static void onLivingFall(
            LivingFallEvent event
    ) {

        if (
                event.getEntity()
                        instanceof net.minecraft.world.entity.player.Player player
        ) {

            if (
                    RocketSwordGameplay
                            .consumeFallProtection(player)
            ) {

                event.setCanceled(true);
            }
        }
    }


    /*
     * ============================================================
     * PLAYER TICK
     * ============================================================
     */

    @SubscribeEvent
    public static void onPlayerTick(
            PlayerTickEvent.Post event
    ) {

        RocketSwordGameplay.tickPlayer(
                event.getEntity()
        );
    }


    /*
     * ============================================================
     * PROJECTILE KILL
     * ============================================================
     */

    @SubscribeEvent
    public static void onLivingDeath(
            LivingDeathEvent event
    ) {

        RocketSwordGameplay.onLivingDeath(
                event.getEntity(),
                event.getSource()
        );
        net.roombie.rocketsword.gameplay.DexEasterEggServerState.onLivingDeath(
                event.getEntity(),
                event.getSource()
        );
    }

    private NeoForgeRocketSwordEvents() {
    }
}
