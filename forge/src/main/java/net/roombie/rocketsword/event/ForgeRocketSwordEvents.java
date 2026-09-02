package net.roombie.rocketsword.event;

import net.minecraft.world.entity.player.Player;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import net.roombie.rocketsword.gameplay.RocketSwordGameplay;

public final class ForgeRocketSwordEvents {

    /*
     * ============================================================
     * REGISTRATION
     * ============================================================
     *
     * These are normal gameplay events, therefore they belong
     * to MinecraftForge.EVENT_BUS rather than the mod event bus.
     */

    public static void register() {

        MinecraftForge.EVENT_BUS.register(
                ForgeRocketSwordEvents.class
        );
    }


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
     * ZERO-G / FALL PROTECTION
     * ============================================================
     */

    @SubscribeEvent
    public static void onLivingFall(
            LivingFallEvent event
    ) {

        if (
                event.getEntity()
                        instanceof Player player
        ) {

            if (
                    RocketSwordGameplay
                            .consumeFallProtection(
                                    player
                            )
            ) {

                event.setCanceled(
                        true
                );
            }
        }
    }


    /*
     * ============================================================
     * PLAYER TICK
     * ============================================================
     *
     * Forge 1.21 uses separate Pre/Post tick event classes.
     */

    @SubscribeEvent
    public static void onPlayerTick(
            TickEvent.PlayerTickEvent.Post event
    ) {

        RocketSwordGameplay.tickPlayer(
                event.player
        );
    }


    /*
     * ============================================================
     * ROCKET KILL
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

    private ForgeRocketSwordEvents() {
    }
}
