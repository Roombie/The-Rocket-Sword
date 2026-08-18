package net.roombie.rocketsword.item;

import net.minecraft.resources.ResourceLocation;
import net.roombie.rocketsword.Constants;

public final class ModItems {

    public static final ResourceLocation ROCKET_SWORD_ID =
            ResourceLocation.fromNamespaceAndPath(
                    Constants.MOD_ID,
                    "rocket_sword"
            );

    private ModItems() {
    }
}