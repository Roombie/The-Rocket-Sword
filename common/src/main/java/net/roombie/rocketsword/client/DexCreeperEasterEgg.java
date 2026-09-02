package net.roombie.rocketsword.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Creeper;
import net.roombie.rocketsword.Constants;
import net.roombie.rocketsword.gameplay.DexEntitySelector;

public final class DexCreeperEasterEgg {
    private static final boolean TEXTURE_ENABLED = true;
    private static OverrideMode localMode = OverrideMode.RANDOM;
    private static OverrideMode serverMode = OverrideMode.RANDOM;
    private static ClientLevel serverLevel;
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Constants.MOD_ID, "textures/entity/dex_creeper.png");

    public static boolean shouldUseDexTexture(Creeper entity) {
        return TEXTURE_ENABLED && isDex(entity);
    }

    public static boolean isDex(Creeper entity) {
        if (entity.level() != serverLevel) serverMode = OverrideMode.RANDOM;
        OverrideMode mode = localMode != OverrideMode.RANDOM ? localMode : serverMode;
        return DexEntitySelector.isSelected(entity.getUUID(), 0xC8EE9E12L, mode, 2);
    }

    public static ResourceLocation getTexture() { return TEXTURE; }
    public static void setLocalOverrideMode(OverrideMode mode) { localMode = mode; }
    public static void setServerMode(OverrideMode mode) {
        serverMode = mode;
        serverLevel = Minecraft.getInstance().level;
    }
    private DexCreeperEasterEgg() {}
}
