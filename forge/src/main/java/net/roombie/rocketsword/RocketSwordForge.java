package net.roombie.rocketsword;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import net.roombie.rocketsword.config.ForgeConfig;
import net.roombie.rocketsword.entity.ForgeModEntities;
import net.roombie.rocketsword.event.ForgeRocketSwordEvents;
import net.roombie.rocketsword.item.ForgeModItems;
import net.roombie.rocketsword.sound.ForgeModSounds;

@Mod(Constants.MOD_ID)
public class RocketSwordForge {

    public RocketSwordForge(
            FMLJavaModLoadingContext context
    ) {

        /*
         * NOTE to myself:
         * Forge has two important event buses:
         *
         * MOD BUS:
         * - registries
         * - setup
         * - client registration
         *
         * FORGE BUS:
         * - attacks
         * - deaths
         * - player ticks
         * - falls
         * - normal gameplay events
         */

        IEventBus modEventBus = context.getModEventBus();

        Constants.LOG.info(
                "Loading {} on Forge",
                Constants.MOD_NAME
        );

        ForgeConfig.register(context);

        // Registries
        ForgeModItems.register(modEventBus);
        ForgeModSounds.register(modEventBus);
        ForgeModEntities.register(modEventBus);

        // Gameplay Events
        ForgeRocketSwordEvents.register();

        Constants.LOG.info(
                "Loaded {} on Forge",
                Constants.MOD_NAME
        );
    }
}