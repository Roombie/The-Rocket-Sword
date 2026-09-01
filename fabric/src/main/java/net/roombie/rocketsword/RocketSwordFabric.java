package net.roombie.rocketsword;

import net.fabricmc.api.ModInitializer;
import net.roombie.rocketsword.config.FabricConfig;
import net.roombie.rocketsword.entity.FabricModEntities;
import net.roombie.rocketsword.event.FabricRocketSwordEvents;
import net.roombie.rocketsword.item.FabricModItems;
import net.roombie.rocketsword.sound.FabricModSounds;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.roombie.rocketsword.gameplay.DexEasterEggCommands;

public class RocketSwordFabric implements ModInitializer {

    @Override
    public void onInitialize() {

        // This method is invoked by the Fabric mod loader when it is ready
        // to load your mod. You can access Fabric and Common code in this
        // project.

        Constants.LOG.info(
                "Loading {} on Fabric",
                Constants.MOD_NAME
        );
        FabricConfig.load();
        FabricModItems.register();
        FabricModSounds.register();
        FabricModEntities.register();
        FabricRocketSwordEvents.register();
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) ->
                        dispatcher.register(DexEasterEggCommands.createGlobalCommand())
        );
        Constants.LOG.info(
                "Loaded {} on Fabric",
                Constants.MOD_NAME
        );
    }
}
