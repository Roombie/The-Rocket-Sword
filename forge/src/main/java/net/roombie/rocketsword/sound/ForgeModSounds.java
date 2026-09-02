package net.roombie.rocketsword.sound;

import net.minecraft.sounds.SoundEvent;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import net.roombie.rocketsword.Constants;

public final class ForgeModSounds {

    /*
     * ============================================================
     * SOUND REGISTRY
     * ============================================================
     */

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(
                    ForgeRegistries.SOUND_EVENTS,
                    Constants.MOD_ID
            );


    /*
     * ============================================================
     * JOJO KILL SOUNDS
     * ============================================================
     */

    static {

        SOUND_EVENTS.register(
                "jojo_kill_1",
                () -> ModSounds.JOJO_KILL_1
        );

        SOUND_EVENTS.register(
                "jojo_kill_2",
                () -> ModSounds.JOJO_KILL_2
        );

        SOUND_EVENTS.register(
                "jojo_kill_3",
                () -> ModSounds.JOJO_KILL_3
        );

        SOUND_EVENTS.register(
                "jojo_kill_4",
                () -> ModSounds.JOJO_KILL_4
        );

        SOUND_EVENTS.register(
                "jojo_kill_5",
                () -> ModSounds.JOJO_KILL_5
        );

        SOUND_EVENTS.register(
                "jojo_kill_6",
                () -> ModSounds.JOJO_KILL_6
        );

        SOUND_EVENTS.register(
                "jojo_kill_7",
                () -> ModSounds.JOJO_KILL_7
        );

        SOUND_EVENTS.register(
                "jojo_kill_8",
                () -> ModSounds.JOJO_KILL_8
        );

        SOUND_EVENTS.register(
                "jojo_kill_9",
                () -> ModSounds.JOJO_KILL_9
        );

        SOUND_EVENTS.register(
                "jojo_kill_10",
                () -> ModSounds.JOJO_KILL_10
        );

        SOUND_EVENTS.register(
                "jojo_kill_11",
                () -> ModSounds.JOJO_KILL_11
        );

        SOUND_EVENTS.register(
                "jojo_kill_12",
                () -> ModSounds.JOJO_KILL_12
        );

        SOUND_EVENTS.register(
                "jojo_kill_13",
                () -> ModSounds.JOJO_KILL_13
        );

        SOUND_EVENTS.register(
                "jojo_kill_14",
                () -> ModSounds.JOJO_KILL_14
        );

        SOUND_EVENTS.register(
                "jojo_kill_15",
                () -> ModSounds.JOJO_KILL_15
        );

        SOUND_EVENTS.register(
                "jojo_kill_16",
                () -> ModSounds.JOJO_KILL_16
        );

        SOUND_EVENTS.register(
                "jojo_kill_17",
                () -> ModSounds.JOJO_KILL_17
        );

        SOUND_EVENTS.register(
                "jojo_kill_18",
                () -> ModSounds.JOJO_KILL_18
        );

        SOUND_EVENTS.register(
                "jojo_kill_19",
                () -> ModSounds.JOJO_KILL_19
        );

        SOUND_EVENTS.register(
                "jojo_kill_20",
                () -> ModSounds.JOJO_KILL_20
        );


        /*
         * ========================================================
         * DEX
         * ========================================================
         */

        SOUND_EVENTS.register(
                "dex_impact",
                () -> ModSounds.DEX_IMPACT
        );

        SOUND_EVENTS.register(
                "thanos_gg",
                () -> ModSounds.THANOS_GG
        );

        SOUND_EVENTS.register("dex_creeper_hiss", () -> ModSounds.DEX_CREEPER_HISS);
        SOUND_EVENTS.register("dex_creeper_explosion", () -> ModSounds.DEX_CREEPER_EXPLODE);
        SOUND_EVENTS.register("dex_creeper_kill_1", () -> ModSounds.DEX_CREEPER_KILL_1);
        SOUND_EVENTS.register("dex_creeper_kill_2", () -> ModSounds.DEX_CREEPER_KILL_2);
        SOUND_EVENTS.register("dex_creeper_kill_3", () -> ModSounds.DEX_CREEPER_KILL_3);
        SOUND_EVENTS.register("dex_creeper_kill_4", () -> ModSounds.DEX_CREEPER_KILL_4);
    }


    /*
     * ============================================================
     * REGISTRATION
     * ============================================================
     */

    public static void register(
            IEventBus eventBus
    ) {

        SOUND_EVENTS.register(
                eventBus
        );


        Constants.LOG.info(
                "Registered {} sounds for Forge",
                Constants.MOD_NAME
        );
    }


    private ForgeModSounds() {
    }
}
