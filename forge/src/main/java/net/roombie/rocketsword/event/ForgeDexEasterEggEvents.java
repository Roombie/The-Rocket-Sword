package net.roombie.rocketsword.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.roombie.rocketsword.Constants;
import net.roombie.rocketsword.gameplay.DexEasterEggCommands;
import net.roombie.rocketsword.gameplay.DexEasterEggServerState;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgeDexEasterEggEvents {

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

    private ForgeDexEasterEggEvents() {
    }
}
