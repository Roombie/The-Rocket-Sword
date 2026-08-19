package net.roombie.rocketsword;


import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.roombie.rocketsword.config.NeoForgeConfig;
import net.roombie.rocketsword.entity.NeoForgeModEntities;
import net.roombie.rocketsword.item.NeoForgeModItems;
import net.roombie.rocketsword.sound.NeoForgeModSounds;

@Mod(Constants.MOD_ID)
public class RocketSwordNeoForge {

    public RocketSwordNeoForge(IEventBus eventBus, ModContainer modContainer) {

        // This method is invoked by the NeoForge mod loader when it is ready
        // to load your mod. You can access NeoForge and Common code in this
        // project.

        Constants.LOG.info(
                "Loading {} on NeoForge",
                Constants.MOD_NAME
        );
        NeoForgeConfig.register(modContainer, eventBus);
        NeoForgeModItems.register(eventBus);
        NeoForgeModSounds.register(eventBus);
        NeoForgeModEntities.register(eventBus);
        Constants.LOG.info(
                "Loaded {} on NeoForge",
                Constants.MOD_NAME
        );
    }
}