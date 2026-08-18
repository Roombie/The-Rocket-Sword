package net.roombie.rocketsword;


import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.roombie.rocketsword.entity.NeoForgeModEntities;
import net.roombie.rocketsword.item.NeoForgeModItems;
import net.roombie.rocketsword.sound.NeoForgeModSounds;

@Mod(Constants.MOD_ID)
public class RocketSwordNeoForge {

    public RocketSwordNeoForge(IEventBus eventBus) {

        // This method is invoked by the NeoForge mod loader when it is ready
        // to load your mod. You can access NeoForge and Common code in this
        // project.

        // Use NeoForge to bootstrap the Common mod.
        Constants.LOG.info("Loading The Rocket Sword on NeoForge");
        NeoForgeModItems.register(eventBus);
        NeoForgeModSounds.register(eventBus);
        NeoForgeModEntities.register(eventBus);
        Constants.LOG.info(
                "Loaded {} on NeoForge",
                Constants.MOD_NAME
        );
    }
}