package net.roombie.rocketsword.sound;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.roombie.rocketsword.Constants;

public final class ModSounds {

    public static final SoundEvent JOJO_KILL_1 = create("jojo_kill_1");
    public static final SoundEvent JOJO_KILL_2 = create("jojo_kill_2");
    public static final SoundEvent JOJO_KILL_3 = create("jojo_kill_3");
    public static final SoundEvent JOJO_KILL_4 = create("jojo_kill_4");
    public static final SoundEvent JOJO_KILL_5 = create("jojo_kill_5");
    public static final SoundEvent JOJO_KILL_6 = create("jojo_kill_6");
    public static final SoundEvent JOJO_KILL_7 = create("jojo_kill_7");
    public static final SoundEvent JOJO_KILL_8 = create("jojo_kill_8");
    public static final SoundEvent JOJO_KILL_9 = create("jojo_kill_9");
    public static final SoundEvent JOJO_KILL_10 = create("jojo_kill_10");

    public static final SoundEvent JOJO_KILL_11 = create("jojo_kill_11");
    public static final SoundEvent JOJO_KILL_12 = create("jojo_kill_12");
    public static final SoundEvent JOJO_KILL_13 = create("jojo_kill_13");
    public static final SoundEvent JOJO_KILL_14 = create("jojo_kill_14");
    public static final SoundEvent JOJO_KILL_15 = create("jojo_kill_15");
    public static final SoundEvent JOJO_KILL_16 = create("jojo_kill_16");
    public static final SoundEvent JOJO_KILL_17 = create("jojo_kill_17");
    public static final SoundEvent JOJO_KILL_18 = create("jojo_kill_18");
    public static final SoundEvent JOJO_KILL_19 = create("jojo_kill_19");
    public static final SoundEvent JOJO_KILL_20 = create("jojo_kill_20");

    public static final SoundEvent DEX_IMPACT =
            create("dex_impact");

    public static final SoundEvent THANOS_GG =
            create("thanos_gg");

    public static final SoundEvent DEX_CREEPER_HISS =
            create("dex_creeper_hiss");

    public static final SoundEvent DEX_CREEPER_EXPLODE =
            create("dex_creeper_explosion");

    public static final SoundEvent DEX_CREEPER_KILL_1 = create("dex_creeper_kill_1");
    public static final SoundEvent DEX_CREEPER_KILL_2 = create("dex_creeper_kill_2");
    public static final SoundEvent DEX_CREEPER_KILL_3 = create("dex_creeper_kill_3");
    public static final SoundEvent DEX_CREEPER_KILL_4 = create("dex_creeper_kill_4");

    public static final SoundEvent[] DEX_CREEPER_KILLS = {
            DEX_CREEPER_KILL_1,
            DEX_CREEPER_KILL_2,
            DEX_CREEPER_KILL_3,
            DEX_CREEPER_KILL_4
    };

    public static final SoundEvent[] JOJO_KILLS = {
            JOJO_KILL_1,
            JOJO_KILL_2,
            JOJO_KILL_3,
            JOJO_KILL_4,
            JOJO_KILL_5,
            JOJO_KILL_6,
            JOJO_KILL_7,
            JOJO_KILL_8,
            JOJO_KILL_9,
            JOJO_KILL_10,
            JOJO_KILL_11,
            JOJO_KILL_12,
            JOJO_KILL_13,
            JOJO_KILL_14,
            JOJO_KILL_15,
            JOJO_KILL_16,
            JOJO_KILL_17,
            JOJO_KILL_18,
            JOJO_KILL_19,
            JOJO_KILL_20
    };


    private static SoundEvent create(String name) {

        ResourceLocation id =
                ResourceLocation.fromNamespaceAndPath(
                        Constants.MOD_ID,
                        name
                );

        return SoundEvent.createVariableRangeEvent(id);
    }


    private ModSounds() {
    }
}
