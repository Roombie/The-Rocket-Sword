package net.roombie.rocketsword.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.EnderMan;
import net.roombie.rocketsword.Constants;
import net.roombie.rocketsword.gameplay.DexEntitySelector;

public final class DexEndermanEasterEgg {
    private static final boolean TEXTURE_ENABLED = true;
    private static OverrideMode localMode = OverrideMode.RANDOM;
    private static OverrideMode serverMode = OverrideMode.RANDOM;
    private static ClientLevel serverLevel;
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Constants.MOD_ID, "textures/entity/dex_enderman.png");
    private static final ResourceLocation EYES_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            Constants.MOD_ID, "textures/entity/dex_enderman_eyes.png");

    public static boolean shouldUseDexTexture(EnderMan entity) {
        return TEXTURE_ENABLED && isDex(entity);
    }

    public static boolean isDex(EnderMan entity) {
        if (entity.level() != serverLevel) serverMode = OverrideMode.RANDOM;
        OverrideMode mode = localMode != OverrideMode.RANDOM ? localMode : serverMode;
        return DexEntitySelector.isSelected(entity.getUUID(), 0xE4D3A11L, mode, 2);
    }

    public static ResourceLocation getTexture() { return TEXTURE; }
    public static ResourceLocation getEyesTexture() { return EYES_TEXTURE; }
    public static void setLocalOverrideMode(OverrideMode mode) { localMode = mode; }
    public static void setServerMode(OverrideMode mode) {
        serverMode = mode;
        serverLevel = Minecraft.getInstance().level;
    }
    private DexEndermanEasterEgg() {}
}
