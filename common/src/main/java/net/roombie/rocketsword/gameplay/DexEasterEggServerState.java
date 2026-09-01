package net.roombie.rocketsword.gameplay;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.roombie.rocketsword.client.OverrideMode;

import java.util.Map;
import java.util.WeakHashMap;

public final class DexEasterEggServerState {

    public static final byte MOON_ON_EVENT = 121;
    public static final byte MOON_OFF_EVENT = 122;
    public static final byte MOON_RANDOM_EVENT = 123;
    public static final byte ZOMBIE_ON_EVENT = 124;
    public static final byte ZOMBIE_OFF_EVENT = 125;
    public static final byte ZOMBIE_RANDOM_EVENT = 126;

    private static final Map<MinecraftServer, State> STATES = new WeakHashMap<>();

    public static synchronized OverrideMode getMoonMode(MinecraftServer server) {
        return state(server).moonMode;
    }

    public static synchronized OverrideMode getZombieMode(MinecraftServer server) {
        return state(server).zombieMode;
    }

    public static synchronized void setMoonMode(MinecraftServer server, OverrideMode mode) {
        state(server).moonMode = mode;
        syncAll(server);
    }

    public static synchronized void setZombieMode(MinecraftServer server, OverrideMode mode) {
        state(server).zombieMode = mode;
        syncAll(server);
    }

    public static synchronized void sync(ServerPlayer player) {
        State state = state(player.getServer());
        send(player, moonEvent(state.moonMode));
        send(player, zombieEvent(state.zombieMode));
    }

    private static void syncAll(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            sync(player);
        }
    }

    private static void send(ServerPlayer player, byte eventId) {
        player.serverLevel().broadcastEntityEvent(player, eventId);
    }

    private static byte moonEvent(OverrideMode mode) {
        return switch (mode) {
            case ON -> MOON_ON_EVENT;
            case OFF -> MOON_OFF_EVENT;
            case RANDOM -> MOON_RANDOM_EVENT;
        };
    }

    private static byte zombieEvent(OverrideMode mode) {
        return switch (mode) {
            case ON -> ZOMBIE_ON_EVENT;
            case OFF -> ZOMBIE_OFF_EVENT;
            case RANDOM -> ZOMBIE_RANDOM_EVENT;
        };
    }

    private static State state(MinecraftServer server) {
        return STATES.computeIfAbsent(server, ignored -> new State());
    }

    private static final class State {
        private OverrideMode moonMode = OverrideMode.RANDOM;
        private OverrideMode zombieMode = OverrideMode.RANDOM;
    }

    private DexEasterEggServerState() {
    }
}
