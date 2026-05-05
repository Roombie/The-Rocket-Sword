package net.roombie.rocketsword.item;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.roombie.rocketsword.RocketSword;
import net.roombie.rocketsword.entity.RocketProjectileEntity;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.roombie.rocketsword.enchantment.ModEnchantments;
import java.util.List;
import java.util.Optional;

public class RocketSwordItem extends SwordItem {

    // How many ticks the broken/fired state lasts — matches the cooldown (100 ticks = 5 seconds)
    public static final int FIRED_DURATION = 100;

    public RocketSwordItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    // Returns "Pichula Explosiva" when the local client player is DEX_PLAYER or JOJO_PLAYER
    // and has the game language set to es_cl. Guarded with a dist check so it never
    // calls Minecraft.getInstance() on the server, which would crash a dedicated server.
    @Override
    public Component getName(ItemStack stack) {
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            return getNameClient(stack);
        }
        return super.getName(stack);
    }

    @net.neoforged.api.distmarker.OnlyIn(net.neoforged.api.distmarker.Dist.CLIENT)
    private Component getNameClient(ItemStack stack) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player != null) {
            String name = mc.player.getGameProfile().getName();
            if ((name.equals(RocketSword.DEX_PLAYER) || name.equals(RocketSword.JOJO_PLAYER))
                    && "es_cl".equals(mc.getLanguageManager().getSelected())) {
                return Component.literal("Pichula Explosiva");
            }
        }
        return super.getName(stack);
    }

    // Registers the "fired" predicate so the model can switch to the broken sprite.
    // Reads directly from the player's cooldown map which Minecraft syncs automatically —
    // works in hotbar, inventory, dropped on ground, item frames, everywhere.
    public static void registerPropertyOverride() {
        ItemProperties.register(
                ModItems.ROCKET_SWORD.get(),
                ResourceLocation.fromNamespaceAndPath(RocketSword.MOD_ID, "fired"),
                (stack, level, entity, seed) -> {
                    if (!(entity instanceof Player player)) return 0.0f;
                    return player.getCooldowns().getCooldownPercent(stack.getItem(), 0.0f) > 0.0f
                            ? 1.0f : 0.0f;
                }
        );
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipData, TooltipFlag tooltipFlag) {
        tooltipData.add(Component.literal("Tap: Dash forward"));
        tooltipData.add(Component.literal("Hold: Charge & fire rocket (recoil)"));
        tooltipData.add(Component.literal("3s cooldown after use"));
        tooltipData.add(Component.empty());
        tooltipData.add(Component.literal("Enchantments: Afterburner · Overdrive · Warhead · Heatseeker · Zero-G"));
        tooltipData.add(Component.empty());
        tooltipData.add(Component.literal("A gift to one of my best online friends ever. Happy Birthday bro!"));
    }

    // Returns true if the sword is in the fired/broken state
    public static boolean isFired(Player player, ItemStack stack) {
        return player.getCooldowns().isOnCooldown(stack.getItem());
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        // Don't allow charging if the sword is on cooldown (fired state)
        if (player.getCooldowns().isOnCooldown(player.getItemInHand(hand).getItem())) {
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) return;

        int chargeDuration = this.getUseDuration(stack, player) - timeLeft;

        if (!level.isClientSide) {
            // AFTERBURNER: each level reduces cooldown by 10 ticks (0.5s)
            int afterburnerLevel = getEnchantLevel(stack, level, ModEnchantments.AFTERBURNER);
            int cooldown = Math.max(10, FIRED_DURATION - (afterburnerLevel * 10));

            // OVERDRIVE: each level adds 0.5 to dash/rocket power multiplier
            int overdriveLevel = getEnchantLevel(stack, level, ModEnchantments.OVERDRIVE);
            float powerBonus = 1.0f + (overdriveLevel * 0.5f);

            if (chargeDuration < 5) {
                // TAP: very quick press releases a dash — no projectile fired.
                float chargeFactor = Math.min(chargeDuration / 5.0f, 1.0f);
                applyRocketDash(player, chargeFactor, powerBonus);
            } else {
                // HOLD: fire a rocket projectile forward with recoil pushing player back.
                float chargeFactor = Math.min(chargeDuration / 20.0f, 1.0f);
                fireRocket(level, player, chargeFactor, powerBonus, stack);
                applyRecoil(player, powerBonus);
            }

            player.getCooldowns().addCooldown(this, cooldown);

            // Durability drain: dash costs 2, rocket fire costs 5
            ItemStack heldStack = player.getMainHandItem();
            int durabilityDrain = (chargeDuration < 5) ? 2 : 5;
            if (player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
                heldStack.hurtAndBreak(durabilityDrain, serverLevel,
                        player, item -> player.onEquippedItemBroken(item,
                                LivingEntity.getSlotForHand(player.getUsedItemHand())));
            }
        }
    }

    /** Safely reads an enchantment level from the stack — returns 0 if not present. */
    private int getEnchantLevel(ItemStack stack, Level level,
                                net.minecraft.resources.ResourceKey<Enchantment> key) {
        var registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        Optional<Holder.Reference<Enchantment>> holder = registry.get(key);
        return holder.map(h -> EnchantmentHelper.getItemEnchantmentLevel(h, stack)).orElse(0);
    }

    private void applyRocketDash(Player player, float chargeFactor, float powerBonus) {
        Vec3 look = player.getLookAngle();
        double power = (2.0D + (2.5D * chargeFactor)) * powerBonus;
        player.push(look.x * power, look.y * power + (0.2D * chargeFactor), look.z * power);
        // Mark velocity dirty so the server syncs it to the client
        player.hurtMarked = true;
        // Store the dash flag so onLivingFall can check for Zero-G
        player.getPersistentData().putBoolean("rocketDash", true);
        // Start the firework trail — PlayerTickEvent in RocketSword.java counts this down
        player.getPersistentData().putInt("dashTrailTicks", 20);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    private void fireRocket(Level level, Player player, float chargeFactor,
                            float powerBonus, ItemStack stack) {
        RocketProjectileEntity rocket = new RocketProjectileEntity(level, player);

        // WARHEAD: each level adds 0.5 to explosion radius (handled in RocketProjectileEntity)
        int warheadLevel = getEnchantLevel(stack, level, ModEnchantments.WARHEAD);
        rocket.setWarheadLevel(warheadLevel);

        // HEATSEEKER: each level increases the homing turn rate
        int heatseekerLevel = getEnchantLevel(stack, level, ModEnchantments.HEATSEEKER);
        rocket.setHeatseekerLevel(heatseekerLevel);

        float speed = (2.0f + (1.5f * chargeFactor)) * powerBonus;
        rocket.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, speed, 0.5f);
        level.addFreshEntity(rocket);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    private void applyRecoil(Player player, float powerBonus) {
        Vec3 look = player.getLookAngle();
        double recoilPower = 0.6D * powerBonus;
        player.push(-look.x * recoilPower, -look.y * recoilPower + 0.1, -look.z * recoilPower);
        // Mark velocity dirty so the server syncs it to the client
        player.hurtMarked = true;
        // Reset fall distance so the recoil launch counts toward fall damage
        player.fallDistance = 0.0f;
    }
}