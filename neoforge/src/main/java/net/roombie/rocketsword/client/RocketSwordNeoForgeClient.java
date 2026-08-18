package net.roombie.rocketsword.client;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import net.roombie.rocketsword.Constants;
import net.roombie.rocketsword.item.NeoForgeModItems;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.roombie.rocketsword.entity.ModEntities;

@EventBusSubscriber(
        modid = Constants.MOD_ID,
        bus = EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class RocketSwordNeoForgeClient {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {

        event.enqueueWork(() -> {

            ItemProperties.register(
                    NeoForgeModItems.ROCKET_SWORD.get(),
                    ResourceLocation.fromNamespaceAndPath(
                            Constants.MOD_ID,
                            "fired"
                    ),
                    (stack, level, entity, seed) -> {

                        if (!(entity instanceof Player player)) {
                            return 0.0f;
                        }

                        return player.getCooldowns()
                                .getCooldownPercent(
                                        stack.getItem(),
                                        0.0f
                                ) > 0.0f
                                ? 1.0f
                                : 0.0f;
                    }
            );
        });
    }

    @SubscribeEvent
    public static void registerEntityRenderers(
            EntityRenderersEvent.RegisterRenderers event
    ) {
        event.registerEntityRenderer(
                ModEntities.ROCKET_PROJECTILE,
                context -> new ThrownItemRenderer<>(
                        context,
                        1.0f,
                        false
                )
        );
    }

    private RocketSwordNeoForgeClient() {
    }
}