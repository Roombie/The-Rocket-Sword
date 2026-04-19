package net.roombie.rocketsword;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;
import net.roombie.rocketsword.entity.ModEntities;
import net.roombie.rocketsword.entity.RocketProjectileEntity;
import net.roombie.rocketsword.item.ModItems;
import net.roombie.rocketsword.item.RocketSwordItem;
import net.roombie.rocketsword.sound.ModSounds;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(RocketSword.MOD_ID)
public class RocketSword {
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "rocketswordmod"; // only lowercase characters, no spaces or special characters
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public RocketSword(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (ExampleMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        // Register all mod items (e.g. Rocket Sword) into the game registry
        ModItems.register(modEventBus);

        // Register all mod entities (e.g. Rocket Projectile) into the game registry
        ModEntities.register(modEventBus);

        // Register all mod sounds into the game registry
        ModSounds.register(modEventBus);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {

    }

    // Add the rocket sword to the Combat creative tab so players can find it
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.ROCKET_SWORD); // this will add it to the tab in creative mode
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }

    // Left-click handler: when the player attacks with the Rocket Sword,
    // they get launched in the direction they are looking (rocket jump on melee).
    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();

        // Only trigger the rocket boost if the player is holding the Rocket Sword
        if (held.getItem() instanceof RocketSwordItem) {
            Vec3 look = player.getLookAngle();
            float power = 1.5f;
            // Push the player in their look direction with a slight upward offset
            player.push(look.x * power, look.y * power + 0.3, look.z * power);
            // Mark velocity as changed so the server syncs it to the client
            player.hurtMarked = true;
        }
    }

    // Cancels fall damage if it was caused by a rocket dash.
    // The rocketDash tag is set in RocketSwordItem when a dash is performed,
    // and removed here after the first landing so it only applies once.
    @SubscribeEvent
    public void onLivingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player) {
            // Check the persistent data tag set by applyRocketDash
            if (player.getPersistentData().getBoolean("rocketDash")) {
                event.setCanceled(true);
                // Remove the tag so it only cancels the one landing after the dash
                player.getPersistentData().remove("rocketDash");
            }
        }
    }

    // Reduces left-click damage when the sword is in the fired/broken state.
    // The sword feels weak and unusable until it cools down.
    @SubscribeEvent
    public void onLivingAttack(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof Player player) {
            ItemStack held = player.getMainHandItem();
            if (held.getItem() instanceof RocketSwordItem && RocketSwordItem.isFired(player, held)) {
                // Reduce damage to 1 (half a heart) while the sword is in fired state
                event.setAmount(1.0f);
            }
        }
    }

    // Fires when a living entity dies. If the killer was our rocket projectile,
    // triggers the face particles and random kill sound at the explosion position.
    // This is more reliable than predicting kills before the explosion.
    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        // Check if the damage source was directly our rocket projectile
        if (!(event.getSource().getDirectEntity() instanceof RocketProjectileEntity rocket)) return;

        String ownerName = rocket.getEntityData().get(RocketProjectileEntity.OWNER_NAME);
        if (!ownerName.equals("Dev")) return; // change back to XxJojolover69xX

        // Trigger face particles and kill sound at the rocket's last known position
        if (rocket.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            rocket.triggerKillEffects(serverLevel);
        }
    }

    // Syncs the "fired" tag on the ItemStack to match the cooldown state every tick.
    // This makes the model predicate work in the hotbar and inventory,
    // not just when the item is held in hand.
    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (held.getItem() instanceof RocketSwordItem) {
            boolean onCooldown = player.getCooldowns().isOnCooldown(held.getItem());
            // Use stack.get() with null check instead of getOrDefault for 1.21
            CustomData existingData = held.get(DataComponents.CUSTOM_DATA);
            CompoundTag tag = existingData != null ? existingData.copyTag() : new CompoundTag();
            boolean currentlyFired = tag.getBoolean("fired");

            if (onCooldown && !currentlyFired) {
                // Mark as fired — switches model to broken sprite
                tag.putBoolean("fired", true);
                held.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            } else if (!onCooldown && currentlyFired) {
                // Remove fired tag when cooldown expires — switches back to normal sprite
                tag.remove("fired");
                held.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            }
        }
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @EventBusSubscriber(modid = RocketSword.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    static class ClientModEvents {
        @SubscribeEvent
        static void onClientSetup(FMLClientSetupEvent event) {
            // Register the "fired" model predicate so the broken sprite shows during cooldown
            event.enqueueWork(RocketSwordItem::registerPropertyOverride);
        }

        // Registers the visual renderer for the rocket projectile entity.
        // Without this, Minecraft crashes when the entity spawns because it doesn't know how to draw it.
        // ThrownItemRenderer with flatItem=false renders the firework rocket as a 3D model.
        @SubscribeEvent
        static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(
                    ModEntities.ROCKET_PROJECTILE.get(),
                    context -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(context, 1.0f, false)
            );
        }
    }
}