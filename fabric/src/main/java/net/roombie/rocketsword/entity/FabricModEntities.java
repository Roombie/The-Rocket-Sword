package net.roombie.rocketsword.entity;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class FabricModEntities {

    public static void register() {

        Registry.register(
                BuiltInRegistries.ENTITY_TYPE,
                ModEntities.ROCKET_PROJECTILE_ID,
                ModEntities.ROCKET_PROJECTILE
        );
    }

    private FabricModEntities() {
    }
}