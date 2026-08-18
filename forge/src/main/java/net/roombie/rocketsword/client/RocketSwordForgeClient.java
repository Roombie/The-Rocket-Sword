package net.roombie.rocketsword.client;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import net.roombie.rocketsword.Constants;
import net.roombie.rocketsword.entity.ForgeModEntities;
import net.roombie.rocketsword.item.ForgeModItems;

@Mod.EventBusSubscriber(
        modid = Constants.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class RocketSwordForgeClient {

    /*
     * ============================================================
     * ITEM PROPERTY
     * ============================================================
     */

    @SubscribeEvent
    public static void onClientSetup(
            FMLClientSetupEvent event
    ) {

        event.enqueueWork(
                () -> {

                    ItemProperties.register(
                            ForgeModItems.ROCKET_SWORD.get(),

                            ResourceLocation
                                    .fromNamespaceAndPath(
                                            Constants.MOD_ID,
                                            "fired"
                                    ),

                            (
                                    stack,
                                    level,
                                    entity,
                                    seed
                            ) -> {

                                if (
                                        !(entity
                                                instanceof Player player)
                                ) {

                                    return 0.0f;
                                }


                                return player
                                        .getCooldowns()
                                        .getCooldownPercent(
                                                stack.getItem(),
                                                0.0f
                                        )
                                        > 0.0f

                                        ? 1.0f
                                        : 0.0f;
                            }
                    );
                }
        );
    }


    /*
     * ============================================================
     * ROCKET PROJECTILE RENDERER
     * ============================================================
     */

    @SubscribeEvent
    public static void registerEntityRenderers(
            EntityRenderersEvent.RegisterRenderers event
    ) {

        event.registerEntityRenderer(
                ForgeModEntities
                        .ROCKET_PROJECTILE
                        .get(),

                context ->
                        new ThrownItemRenderer<>(
                                context,
                                1.0f,
                                false
                        )
        );
    }


    private RocketSwordForgeClient() {
    }
}