package net.roombie.rocketsword.enchantment;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

import net.roombie.rocketsword.Constants;

import java.util.Optional;

public final class ModEnchantments {

    public static final ResourceKey<Enchantment> AFTERBURNER =
            key("afterburner");

    public static final ResourceKey<Enchantment> OVERDRIVE =
            key("overdrive");

    public static final ResourceKey<Enchantment> WARHEAD =
            key("warhead");

    public static final ResourceKey<Enchantment> HEATSEEKER =
            key("heatseeker");

    public static final ResourceKey<Enchantment> ZERO_G =
            key("zero_g");


    /*
     * ============================================================
     * ENCHANTMENT KEY CREATION
     * ============================================================
     */

    private static ResourceKey<Enchantment> key(
            String name
    ) {

        return ResourceKey.create(
                Registries.ENCHANTMENT,
                ResourceLocation.fromNamespaceAndPath(
                        Constants.MOD_ID,
                        name
                )
        );
    }


    /*
     * ============================================================
     * GET ENCHANTMENT LEVEL
     * ============================================================
     *
     * Minecraft 1.21 enchantments are datapack registry objects,
     * so we first obtain the enchantment registry from the
     * current Level.
     *
     * Then we resolve our ResourceKey into the actual
     * Holder<Enchantment> and ask Minecraft for the level
     * present on this ItemStack.
     */

    public static int getLevel(
            ItemStack stack,
            Level level,
            ResourceKey<Enchantment> key
    ) {

        var registry =
                level.registryAccess()
                        .lookupOrThrow(
                                Registries.ENCHANTMENT
                        );


        Optional<Holder.Reference<Enchantment>> holder =
                registry.get(key);


        return holder
                .map(
                        enchantment ->
                                EnchantmentHelper
                                        .getItemEnchantmentLevel(
                                                enchantment,
                                                stack
                                        )
                )
                .orElse(0);
    }


    /*
     * Utility-only class.
     */
    private ModEnchantments() {
    }
}