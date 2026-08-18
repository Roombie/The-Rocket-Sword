package net.roombie.rocketsword.item;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;

import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import net.roombie.rocketsword.Constants;

public final class ForgeModItems {

    /*
     * ============================================================
     * ITEM REGISTRY
     * ============================================================
     */

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(
                    ForgeRegistries.ITEMS,
                    Constants.MOD_ID
            );


    /*
     * ============================================================
     * ROCKET SWORD
     * ============================================================
     */

    public static final RegistryObject<RocketSwordItem> ROCKET_SWORD =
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


    /*
     * ============================================================
     * REGISTRATION
     * ============================================================
     */

    public static void register(
            IEventBus eventBus
    ) {

        ITEMS.register(
                eventBus
        );


        /*
         * BuildCreativeModeTabContentsEvent is a mod-bus event,
         * so register it on the same event bus.
         */
        eventBus.addListener(
                ForgeModItems::addCreative
        );
    }


    /*
     * ============================================================
     * CREATIVE TAB
     * ============================================================
     */

    private static void addCreative(
            BuildCreativeModeTabContentsEvent event
    ) {

        if (
                event.getTabKey()
                        == CreativeModeTabs.COMBAT
        ) {

            event.accept(
                    ROCKET_SWORD.get()
            );
        }
    }


    private ForgeModItems() {
    }
}