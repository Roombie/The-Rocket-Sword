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
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import java.util.List;

public class RocketSwordItem extends SwordItem {

    // How many ticks the broken/fired state lasts — matches the cooldown (60 ticks = 3 seconds)
    public static final int FIRED_DURATION = 60;

    public RocketSwordItem(Tier tier, Properties properties) {
        super(tier, properties);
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
            if (chargeDuration < 5) {
                // TAP: very quick press releases a dash — no projectile fired.
                // chargeFactor scales with how briefly it was tapped (0.0 to 1.0)
                float chargeFactor = Math.min(chargeDuration / 5.0f, 1.0f);
                applyRocketDash(player, chargeFactor);
            } else {
                // HOLD: fire a rocket projectile forward with recoil pushing player back.
                // chargeFactor scales with hold duration up to 20 ticks (1 second)
                float chargeFactor = Math.min(chargeDuration / 20.0f, 1.0f);
                fireRocket(level, player, chargeFactor);
                applyRecoil(player);
            }

            player.getCooldowns().addCooldown(this, FIRED_DURATION);
        }
    }

    private void applyRocketDash(Player player, float chargeFactor) {
        Vec3 look = player.getLookAngle();
        double power = 2.0D + (2.5D * chargeFactor);
        player.push(look.x * power, look.y * power + (0.2D * chargeFactor), look.z * power);
        // Mark velocity dirty so the server syncs it to the client
        player.hurtMarked = true;
        // Store the dash flag directly on the player's persistent data
        // so it's accessible server-side when the fall event fires
        player.getPersistentData().putBoolean("rocketDash", true);
        // Start the firework trail — PlayerTickEvent in RocketSword.java counts this down
        player.getPersistentData().putInt("dashTrailTicks", 20);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    private void fireRocket(Level level, Player player, float chargeFactor) {
        RocketProjectileEntity rocket = new RocketProjectileEntity(level, player);
        // shootFromRotation: (shooter, xRot, yRot, roll, speed, inaccuracy)
        rocket.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, 2.0f + (1.5f * chargeFactor), 0.5f);
        level.addFreshEntity(rocket);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.0f, 1.0f);
    }

    private void applyRecoil(Player player) {
        Vec3 look = player.getLookAngle();
        double recoilPower = 0.6D;
        player.push(-look.x * recoilPower, -look.y * recoilPower + 0.1, -look.z * recoilPower);
        // Mark velocity dirty so the server syncs it to the client
        player.hurtMarked = true;
        // Reset fall distance so the recoil launch counts toward fall damage
        player.fallDistance = 0.0f;
    }

    @Override
    public Component getName(ItemStack stack) {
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
}