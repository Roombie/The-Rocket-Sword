package net.roombie.rocketsword.sound;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.roombie.rocketsword.RocketSword;

import java.util.function.Supplier;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, RocketSword.MOD_ID);

    // 10 random kill sounds for XxJojolover69xX
    public static final Supplier<SoundEvent> JOJO_KILL_1  = registerSoundEvent("jojo_kill_1");
    public static final Supplier<SoundEvent> JOJO_KILL_2  = registerSoundEvent("jojo_kill_2");
    public static final Supplier<SoundEvent> JOJO_KILL_3  = registerSoundEvent("jojo_kill_3");
    public static final Supplier<SoundEvent> JOJO_KILL_4  = registerSoundEvent("jojo_kill_4");
    public static final Supplier<SoundEvent> JOJO_KILL_5  = registerSoundEvent("jojo_kill_5");
    public static final Supplier<SoundEvent> JOJO_KILL_6  = registerSoundEvent("jojo_kill_6");
    public static final Supplier<SoundEvent> JOJO_KILL_7  = registerSoundEvent("jojo_kill_7");
    public static final Supplier<SoundEvent> JOJO_KILL_8  = registerSoundEvent("jojo_kill_8");
    public static final Supplier<SoundEvent> JOJO_KILL_9  = registerSoundEvent("jojo_kill_9");
    public static final Supplier<SoundEvent> JOJO_KILL_10 = registerSoundEvent("jojo_kill_10");

    // Impact sound for Dexnauter
    public static final Supplier<SoundEvent> DEX_IMPACT = registerSoundEvent("dex_impact");

    // Array for easy random access to jojo kill sounds
    @SuppressWarnings("unchecked")
    public static final Supplier<SoundEvent>[] JOJO_KILLS = new Supplier[]{
            JOJO_KILL_1, JOJO_KILL_2, JOJO_KILL_3, JOJO_KILL_4, JOJO_KILL_5,
            JOJO_KILL_6, JOJO_KILL_7, JOJO_KILL_8, JOJO_KILL_9, JOJO_KILL_10
    };

    public static Supplier<SoundEvent> registerSoundEvent(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(RocketSword.MOD_ID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}