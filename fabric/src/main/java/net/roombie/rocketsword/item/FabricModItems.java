package net.roombie.rocketsword.item;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;

public final class FabricModItems {

    public static RocketSwordItem ROCKET_SWORD;

    public static void register() {

        ROCKET_SWORD = Registry.register(
                BuiltInRegistries.ITEM,
                ModItems.ROCKET_SWORD_ID,
                new RocketSwordItem(
                        Tiers.NETHERITE,
                        new Item.Properties()
                                .attributes(
                                        RocketSwordItem.createAttributes(
                                                Tiers.NETHERITE,
                                                4,
                                                -2.4f
                                        )
                                )
                )
        );

        ItemGroupEvents
                .modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register(entries -> entries.accept(ROCKET_SWORD));
    }

    private FabricModItems() {
    }
}