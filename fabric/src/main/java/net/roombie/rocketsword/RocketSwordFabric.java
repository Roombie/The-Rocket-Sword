package net.roombie.rocketsword;

import net.fabricmc.api.ModInitializer;
import net.roombie.rocketsword.entity.FabricModEntities;
import net.roombie.rocketsword.event.FabricRocketSwordEvents;
import net.roombie.rocketsword.item.FabricModItems;
import net.roombie.rocketsword.sound.FabricModSounds;

public class RocketSwordFabric implements ModInitializer {
    
    @Override
    public void onInitialize() {
        
        // This method is invoked by the Fabric mod loader when it is ready
        // to load your mod. You can access Fabric and Common code in this
        // project.

        // Use Fabric to bootstrap the Common mod.
        Constants.LOG.info("Loading The Rocket Sword on Fabric");
        FabricModItems.register();
        FabricModSounds.register();
        FabricModEntities.register();
        FabricRocketSwordEvents.register();
        Constants.LOG.info(
                "Loaded {} on Fabric",
                Constants.MOD_NAME
        );
    }
}
