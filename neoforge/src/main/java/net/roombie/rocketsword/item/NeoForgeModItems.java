package net.roombie.rocketsword.item;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import net.roombie.rocketsword.Constants;

public final class NeoForgeModItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(Constants.MOD_ID);

    public static final DeferredItem<RocketSwordItem> ROCKET_SWORD =
            ITEMS.register(
                    "rocket_sword",
                    () -> new RocketSwordItem(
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

    public static void register(IEventBus eventBus) {

        ITEMS.register(eventBus);

        eventBus.addListener(NeoForgeModItems::addCreative);
    }

    private static void addCreative(
            BuildCreativeModeTabContentsEvent event
    ) {

        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ROCKET_SWORD);
        }
    }

    private NeoForgeModItems() {
    }
}