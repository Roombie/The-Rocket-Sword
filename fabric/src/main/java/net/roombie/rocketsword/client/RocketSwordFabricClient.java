package net.roombie.rocketsword.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import net.roombie.rocketsword.Constants;
import net.roombie.rocketsword.entity.ModEntities;
import net.roombie.rocketsword.item.FabricModItems;

public class RocketSwordFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {

        FabricClientCommands.register();
        ItemProperties.register(
                FabricModItems.ROCKET_SWORD,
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

        EntityRendererRegistry.register(
                ModEntities.ROCKET_PROJECTILE,
                context -> new ThrownItemRenderer<>(
                        context,
                        1.0f,
                        false
                )
        );

        Constants.LOG.info(
                "Initialized {} Fabric client",
                Constants.MOD_NAME
        );
    }
}
