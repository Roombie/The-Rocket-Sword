package net.roombie.rocketsword.event;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.roombie.rocketsword.Constants;
import net.roombie.rocketsword.gameplay.DexEasterEggCommands;
import net.roombie.rocketsword.gameplay.DexEasterEggServerState;

@EventBusSubscriber(modid = Constants.MOD_ID)
public final class NeoForgeDexEasterEggEvents {

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(DexEasterEggCommands.createGlobalCommand());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            DexEasterEggServerState.sync(player);
        }
    }

    private NeoForgeDexEasterEggEvents() {
    }
}
