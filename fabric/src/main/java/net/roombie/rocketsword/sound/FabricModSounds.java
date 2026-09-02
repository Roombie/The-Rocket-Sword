package net.roombie.rocketsword.sound;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.roombie.rocketsword.Constants;

public final class FabricModSounds {

    public static void register() {

        registerSound("jojo_kill_1", ModSounds.JOJO_KILL_1);
        registerSound("jojo_kill_2", ModSounds.JOJO_KILL_2);
        registerSound("jojo_kill_3", ModSounds.JOJO_KILL_3);
        registerSound("jojo_kill_4", ModSounds.JOJO_KILL_4);
        registerSound("jojo_kill_5", ModSounds.JOJO_KILL_5);
        registerSound("jojo_kill_6", ModSounds.JOJO_KILL_6);
        registerSound("jojo_kill_7", ModSounds.JOJO_KILL_7);
        registerSound("jojo_kill_8", ModSounds.JOJO_KILL_8);
        registerSound("jojo_kill_9", ModSounds.JOJO_KILL_9);
        registerSound("jojo_kill_10", ModSounds.JOJO_KILL_10);

        registerSound("jojo_kill_11", ModSounds.JOJO_KILL_11);
        registerSound("jojo_kill_12", ModSounds.JOJO_KILL_12);
        registerSound("jojo_kill_13", ModSounds.JOJO_KILL_13);
        registerSound("jojo_kill_14", ModSounds.JOJO_KILL_14);
        registerSound("jojo_kill_15", ModSounds.JOJO_KILL_15);
        registerSound("jojo_kill_16", ModSounds.JOJO_KILL_16);
        registerSound("jojo_kill_17", ModSounds.JOJO_KILL_17);
        registerSound("jojo_kill_18", ModSounds.JOJO_KILL_18);
        registerSound("jojo_kill_19", ModSounds.JOJO_KILL_19);
        registerSound("jojo_kill_20", ModSounds.JOJO_KILL_20);

        registerSound(
                "dex_impact",
                ModSounds.DEX_IMPACT
        );

        registerSound(
                "thanos_gg",
                ModSounds.THANOS_GG
        );

        registerSound("dex_creeper_hiss", ModSounds.DEX_CREEPER_HISS);
        registerSound("dex_creeper_explosion", ModSounds.DEX_CREEPER_EXPLODE);
        registerSound("dex_creeper_kill_1", ModSounds.DEX_CREEPER_KILL_1);
        registerSound("dex_creeper_kill_2", ModSounds.DEX_CREEPER_KILL_2);
        registerSound("dex_creeper_kill_3", ModSounds.DEX_CREEPER_KILL_3);
        registerSound("dex_creeper_kill_4", ModSounds.DEX_CREEPER_KILL_4);

        Constants.LOG.info(
                "Registered {} sounds for Fabric",
                Constants.MOD_NAME
        );
    }


    private static void registerSound(
            String name,
            SoundEvent soundEvent
    ) {

        ResourceLocation id =
                ResourceLocation.fromNamespaceAndPath(
                        Constants.MOD_ID,
                        name
                );

        Registry.register(
                BuiltInRegistries.SOUND_EVENT,
                id,
                soundEvent
        );
    }


    private FabricModSounds() {
    }
}
