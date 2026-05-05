package net.roombie.rocketsword;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.roombie.rocketsword.entity.ModEntities;
import net.roombie.rocketsword.entity.RocketProjectileEntity;
import net.roombie.rocketsword.item.ModItems;
import net.roombie.rocketsword.item.RocketSwordItem;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.roombie.rocketsword.enchantment.ModEnchantments;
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
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(RocketSword.MOD_ID)
public class RocketSword {
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "rocketswordmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    // Centralized player names — change here only, referenced everywhere else
    public static final String JOJO_PLAYER = "XxJojolover69xX";
    public static final String DEX_PLAYER  = "Dexnauter";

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

        // Register custom enchantments via data generation bootstrap
        modEventBus.addListener(this::onDatapackRegistry);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    // Hooks into NeoForge's data-driven registry so our enchantment JSON is loaded
    private void onDatapackRegistry(net.neoforged.neoforge.registries.DataPackRegistryEvent.NewRegistry event) {
        // Enchantments in NeoForge 1.21+ are purely data-driven — no Java registration needed.
        // The JSON files under data/rocketswordmod/enchantment/ are auto-loaded by vanilla.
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
            float power = 0.9f;
            // Push the player in their look direction with a slight upward offset
            player.push(look.x * power, look.y * power + 0.2, look.z * power);
            // Mark velocity as changed so the server syncs it to the client
            player.hurtMarked = true;
        }
    }

    // Cancels fall damage if it was caused by a rocket dash AND the sword has Zero-G.
    // Without the enchantment, fall damage applies normally — so Zero-G feels earned.
    @SubscribeEvent
    public void onLivingFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (!player.getPersistentData().getBoolean("rocketDash")) return;

        // Always clear the flag so it doesn't carry over to the next fall
        player.getPersistentData().remove("rocketDash");

        // Only cancel damage if the held Rocket Sword has Zero-G enchanted
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof RocketSwordItem)) return;

        var registry = player.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        registry.get(ModEnchantments.ZERO_G).ifPresent(zeroG -> {
            if (EnchantmentHelper.getItemEnchantmentLevel(zeroG, held) > 0) {
                event.setCanceled(true);
            }
        });
    }

    // Spawns firework trail particles behind the player for 20 ticks after a rocket dash.
    // dashTrailTicks is set in RocketSwordItem.applyRocketDash and counted down here.
    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        int ticks = player.getPersistentData().getInt("dashTrailTicks");
        if (ticks <= 0) return;

        if (player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    net.minecraft.core.particles.ParticleTypes.FIREWORK,
                    player.getX(), player.getY() + 0.5, player.getZ(),
                    3, 0.2, 0.2, 0.2, 0.05);
        }
        player.getPersistentData().putInt("dashTrailTicks", ticks - 1);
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
        RocketProjectileEntity rocket = null;
        if (event.getSource().getDirectEntity() instanceof RocketProjectileEntity r) {
            rocket = r;
        } else if (event.getSource().getEntity() instanceof RocketProjectileEntity r) {
            rocket = r;
        }
        if (rocket == null) return;

        String ownerName = rocket.getEntityData().get(RocketProjectileEntity.OWNER_NAME);
        if (!ownerName.equals(JOJO_PLAYER) && !ownerName.equals(DEX_PLAYER)) return;

        if (rocket.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            rocket.triggerKillEffects(serverLevel);
        }
    }

    // You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
    @EventBusSubscriber(modid = RocketSword.MOD_ID, value = Dist.CLIENT)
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