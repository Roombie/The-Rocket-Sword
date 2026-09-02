package net.roombie.rocketsword.client;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.roombie.rocketsword.Constants;

import static net.minecraft.commands.Commands.literal;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ForgeClientCommands {

    @SubscribeEvent
    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
                literal("rocketswordclient")
                        .executes(context -> {
                            context.getSource().sendSuccess(
                                    () -> Component.literal(
                                            "Usage: /rocketswordclient <dexmoon|dexzombie|dexenderman|dexcreeper> <on|off|random>"
                                    ),
                                    false
                            );
                            return 1;
                        })
                        .then(literal("dexmoon")
                                .then(literal("on").executes(context -> setMoon(context.getSource(), OverrideMode.ON)))
                                .then(literal("off").executes(context -> setMoon(context.getSource(), OverrideMode.OFF)))
                                .then(literal("random").executes(context -> setMoon(context.getSource(), OverrideMode.RANDOM))))
                        .then(literal("dexzombie")
                                .then(literal("on").executes(context -> setZombie(context.getSource(), OverrideMode.ON)))
                                .then(literal("off").executes(context -> setZombie(context.getSource(), OverrideMode.OFF)))
                                .then(literal("random").executes(context -> setZombie(context.getSource(), OverrideMode.RANDOM))))
                        .then(mobCommand("dexenderman", true))
                        .then(mobCommand("dexcreeper", false))
        );
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> mobCommand(String name, boolean enderman) {
        return literal(name)
                .then(literal("on").executes(context -> setMob(context.getSource(), OverrideMode.ON, enderman)))
                .then(literal("off").executes(context -> setMob(context.getSource(), OverrideMode.OFF, enderman)))
                .then(literal("random").executes(context -> setMob(context.getSource(), OverrideMode.RANDOM, enderman)));
    }

    private static int setMob(CommandSourceStack source, OverrideMode mode, boolean enderman) {
        if (enderman) DexEndermanEasterEgg.setLocalOverrideMode(mode);
        else DexCreeperEasterEgg.setLocalOverrideMode(mode);
        source.sendSuccess(() -> Component.literal("Client Dex " + (enderman ? "Enderman" : "Creeper") + " override: " + mode.name().toLowerCase()), false);
        return 1;
    }

    private static int setMoon(CommandSourceStack source, OverrideMode mode) {
        DexSkyEasterEgg.setLocalOverrideMode(mode);
        source.sendSuccess(() -> Component.literal("Client Dex Moon override: " + mode.name().toLowerCase()), false);
        return 1;
    }

    private static int setZombie(CommandSourceStack source, OverrideMode mode) {
        DexZombieEasterEgg.setLocalOverrideMode(mode);
        source.sendSuccess(() -> Component.literal("Client Dex Zombie override: " + mode.name().toLowerCase()), false);
        return 1;
    }

    private ForgeClientCommands() {
    }
}
