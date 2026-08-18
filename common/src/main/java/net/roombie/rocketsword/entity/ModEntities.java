package net.roombie.rocketsword.entity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.roombie.rocketsword.Constants;

public final class ModEntities {

    public static final ResourceLocation ROCKET_PROJECTILE_ID =
            ResourceLocation.fromNamespaceAndPath(
                    Constants.MOD_ID,
                    "rocket_projectile"
            );

    public static final EntityType<RocketProjectileEntity> ROCKET_PROJECTILE =
            EntityType.Builder
                    .<RocketProjectileEntity>of(
                            RocketProjectileEntity::new,
                            MobCategory.MISC
                    )
                    .sized(0.5f, 0.5f)
                    .build("rocket_projectile");

    private ModEntities() {
    }
}