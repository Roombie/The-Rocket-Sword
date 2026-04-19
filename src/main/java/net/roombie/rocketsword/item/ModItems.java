package net.roombie.rocketsword.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.roombie.rocketsword.RocketSword;

public class ModItems {
    // Give object attributes
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RocketSword.MOD_ID);

    // To register the object, on the register, add object name and a supplier to add the properties
    public static final DeferredItem<RocketSwordItem> ROCKET_SWORD = ITEMS.register("rocket_sword",
            () -> new RocketSwordItem(Tiers.NETHERITE, new Item.Properties()
                    .attributes(RocketSwordItem.createAttributes(Tiers.NETHERITE, 4, -2.4f))));

    public static void register(IEventBus eventBus)
    {
        ITEMS.register(eventBus);
    }
}
