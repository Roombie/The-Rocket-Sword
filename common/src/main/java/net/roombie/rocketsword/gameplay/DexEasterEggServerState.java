package net.roombie.rocketsword.gameplay;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.roombie.rocketsword.client.OverrideMode;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.roombie.rocketsword.sound.ModSounds;

import java.util.Map;
import java.util.WeakHashMap;

public final class DexEasterEggServerState {

    public static final byte MOON_ON_EVENT = 121;
    public static final byte MOON_OFF_EVENT = 122;
    public static final byte MOON_RANDOM_EVENT = 123;
    public static final byte ZOMBIE_ON_EVENT = 124;
    public static final byte ZOMBIE_OFF_EVENT = 125;
    public static final byte ZOMBIE_RANDOM_EVENT = 126;
    public static final byte ENDERMAN_ON_EVENT = -128;
    public static final byte ENDERMAN_OFF_EVENT = -127;
    public static final byte ENDERMAN_RANDOM_EVENT = -126;
    public static final byte CREEPER_ON_EVENT = -125;
    public static final byte CREEPER_OFF_EVENT = -124;
    public static final byte CREEPER_RANDOM_EVENT = -123;

    private static final Map<MinecraftServer, State> STATES = new WeakHashMap<>();

    public static synchronized OverrideMode getMoonMode(MinecraftServer server) {
        return state(server).moonMode;
    }

    public static synchronized OverrideMode getZombieMode(MinecraftServer server) {
        return state(server).zombieMode;
    }

    public static synchronized OverrideMode getEndermanMode(MinecraftServer server) {
        return state(server).endermanMode;
    }

    public static synchronized OverrideMode getCreeperMode(MinecraftServer server) {
        return state(server).creeperMode;
    }

    public static synchronized void setMoonMode(MinecraftServer server, OverrideMode mode) {
        state(server).moonMode = mode;
        syncAll(server);
    }

    public static synchronized void setZombieMode(MinecraftServer server, OverrideMode mode) {
        state(server).zombieMode = mode;
        syncAll(server);
    }

    public static synchronized void setEndermanMode(MinecraftServer server, OverrideMode mode) {
        state(server).endermanMode = mode;
        syncAll(server);
    }

    public static synchronized void setCreeperMode(MinecraftServer server, OverrideMode mode) {
        state(server).creeperMode = mode;
        syncAll(server);
    }

    public static synchronized boolean isDexCreeper(Creeper creeper) {
        if (creeper.getServer() == null) {
            return false;
        }
        return DexEntitySelector.isSelected(
                creeper.getUUID(),
                0xC8EE9E12L,
                state(creeper.getServer()).creeperMode,
                2
        );
    }

    public static void onLivingDeath(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof ServerPlayer player)) {
            return;
        }
        if (!source.is(DamageTypes.EXPLOSION)
                && !source.is(DamageTypes.PLAYER_EXPLOSION)) {
            return;
        }

        Entity sourceEntity = source.getEntity();
        if (!(sourceEntity instanceof Creeper)) {
            sourceEntity = source.getDirectEntity();
        }

        if (!(sourceEntity instanceof Creeper creeper) || !isDexCreeper(creeper)) {
            return;
        }

        ServerLevel level = player.serverLevel();
        int index = level.getRandom().nextInt(ModSounds.DEX_CREEPER_KILLS.length);
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                ModSounds.DEX_CREEPER_KILLS[index],
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );
    }

    public static synchronized void sync(ServerPlayer player) {
        State state = state(player.getServer());
        send(player, moonEvent(state.moonMode));
        send(player, zombieEvent(state.zombieMode));
        send(player, endermanEvent(state.endermanMode));
        send(player, creeperEvent(state.creeperMode));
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

    private static byte endermanEvent(OverrideMode mode) {
        return switch (mode) {
            case ON -> ENDERMAN_ON_EVENT;
            case OFF -> ENDERMAN_OFF_EVENT;
            case RANDOM -> ENDERMAN_RANDOM_EVENT;
        };
    }

    private static byte creeperEvent(OverrideMode mode) {
        return switch (mode) {
            case ON -> CREEPER_ON_EVENT;
            case OFF -> CREEPER_OFF_EVENT;
            case RANDOM -> CREEPER_RANDOM_EVENT;
        };
    }

    private static State state(MinecraftServer server) {
        return STATES.computeIfAbsent(server, ignored -> new State());
    }

    private static final class State {
        private OverrideMode moonMode = OverrideMode.RANDOM;
        private OverrideMode zombieMode = OverrideMode.RANDOM;
        private OverrideMode endermanMode = OverrideMode.RANDOM;
        private OverrideMode creeperMode = OverrideMode.RANDOM;
    }

    private DexEasterEggServerState() {
    }
}
