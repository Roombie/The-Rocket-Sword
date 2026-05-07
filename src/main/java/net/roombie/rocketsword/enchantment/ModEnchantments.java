package net.roombie.rocketsword.enchantment;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.enchantment.Enchantment;
import net.roombie.rocketsword.RocketSword;

    public class ModEnchantments {

    // Resource keys
    public static final ResourceKey<Enchantment> AFTERBURNER = key("afterburner");
    public static final ResourceKey<Enchantment> OVERDRIVE   = key("overdrive");
    public static final ResourceKey<Enchantment> WARHEAD     = key("warhead");
    public static final ResourceKey<Enchantment> HEATSEEKER  = key("heatseeker");
    public static final ResourceKey<Enchantment> ZERO_G      = key("zero_g");

    private static ResourceKey<Enchantment> key(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT,
                ResourceLocation.fromNamespaceAndPath(RocketSword.MOD_ID, name));
    }

    /**
     * Bootstrap is called by the data provider to generate enchantment JSON files.
     * All five enchantments are registered here with their max levels,
     * rarity, and which items they can be applied to.
     */
    public static void bootstrap(BootstrapContext<Enchantment> ctx) {
        HolderGetter<Enchantment> enchantments = ctx.lookup(Registries.ENCHANTMENT);

        // AFTERBURNER — reduces cooldown per level (applied in RocketSwordItem)
        // Max level 3, rare, swords only
        ctx.register(AFTERBURNER, Enchantment.enchantment(
                        Enchantment.definition(
                                ctx.lookup(Registries.ITEM).getOrThrow(ItemTags.SWORDS),
                                ctx.lookup(Registries.ITEM).getOrThrow(ItemTags.SWORDS),
                                5,    // weight (rarity) — lower = rarer
                                3,    // max level
                                Enchantment.dynamicCost(10, 8),
                                Enchantment.dynamicCost(60, 8),
                                4,    // anvil cost
                                EquipmentSlotGroup.bySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND)
                        ))
                .build(ResourceLocation.fromNamespaceAndPath(RocketSword.MOD_ID, "afterburner")));

        // OVERDRIVE — increases dash/rocket power and recoil per level
        ctx.register(OVERDRIVE, Enchantment.enchantment(
                        Enchantment.definition(
                                ctx.lookup(Registries.ITEM).getOrThrow(ItemTags.SWORDS),
                                ctx.lookup(Registries.ITEM).getOrThrow(ItemTags.SWORDS),
                                3,
                                3,
                                Enchantment.dynamicCost(15, 9),
                                Enchantment.dynamicCost(65, 9),
                                6,
                                EquipmentSlotGroup.bySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND)
                        ))
                .build(ResourceLocation.fromNamespaceAndPath(RocketSword.MOD_ID, "overdrive")));

        // WARHEAD — increases rocket explosion damage/radius per level
        ctx.register(WARHEAD, Enchantment.enchantment(
                        Enchantment.definition(
                                ctx.lookup(Registries.ITEM).getOrThrow(ItemTags.SWORDS),
                                ctx.lookup(Registries.ITEM).getOrThrow(ItemTags.SWORDS),
                                3,
                                3,
                                Enchantment.dynamicCost(15, 9),
                                Enchantment.dynamicCost(65, 9),
                                6,
                                EquipmentSlotGroup.bySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND)
                        ))
                .build(ResourceLocation.fromNamespaceAndPath(RocketSword.MOD_ID, "warhead")));

        // HEATSEEKER — rocket curves toward nearest mob per level
        ctx.register(HEATSEEKER, Enchantment.enchantment(
                        Enchantment.definition(
                                ctx.lookup(Registries.ITEM).getOrThrow(ItemTags.SWORDS),
                                ctx.lookup(Registries.ITEM).getOrThrow(ItemTags.SWORDS),
                                2,
                                3,
                                Enchantment.dynamicCost(20, 10),
                                Enchantment.dynamicCost(70, 10),
                                8,
                                EquipmentSlotGroup.bySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND)
                        ))
                .build(ResourceLocation.fromNamespaceAndPath(RocketSword.MOD_ID, "heatseeker")));

        // ZERO_G — negates fall damage after a dash or rocket launch
        ctx.register(ZERO_G, Enchantment.enchantment(
                        Enchantment.definition(
                                ctx.lookup(Registries.ITEM).getOrThrow(ItemTags.SWORDS),
                                ctx.lookup(Registries.ITEM).getOrThrow(ItemTags.SWORDS),
                                4,
                                1,    // max level 1 — you either have it or you don't
                                Enchantment.dynamicCost(25, 0),
                                Enchantment.dynamicCost(75, 0),
                                8,
                                EquipmentSlotGroup.bySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND)
                        ))
                .build(ResourceLocation.fromNamespaceAndPath(RocketSword.MOD_ID, "zero_g")));
    }
}
