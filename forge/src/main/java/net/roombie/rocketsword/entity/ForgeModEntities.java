package net.roombie.rocketsword.entity;

import net.minecraft.world.entity.EntityType;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.roombie.rocketsword.Constants;

public final class ForgeModEntities {

    /*
     * ============================================================
     * ENTITY TYPE REGISTRY
     * ============================================================
     */

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(
                    ForgeRegistries.ENTITY_TYPES,
                    Constants.MOD_ID
            );


    /*
     * ============================================================
     * ROCKET PROJECTILE
     * ============================================================
     *
     * The actual EntityType is constructed in common.
     *
     * Forge only registers that shared object.
     */

    public static final RegistryObject<EntityType<RocketProjectileEntity>>
            ROCKET_PROJECTILE =
            ENTITY_TYPES.register(
                    "rocket_projectile",
                    () -> ModEntities.ROCKET_PROJECTILE
            );


    /*
     * ============================================================
     * REGISTRATION
     * ============================================================
     */

    public static void register(
            IEventBus eventBus
    ) {

        ENTITY_TYPES.register(
                eventBus
        );
    }


    private ForgeModEntities() {
    }
}