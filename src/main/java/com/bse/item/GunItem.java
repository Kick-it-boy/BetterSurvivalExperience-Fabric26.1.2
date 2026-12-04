package com.bse.item;

import com.bse.ModItems;
import com.bse.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;

/** Shared gun mechanics with default single-projectile hitscan; subclasses may customize firing. */
public class GunItem extends Item {
    private final GunStats stats;

    public GunItem(Properties properties, GunStats stats) {
        // Use an ammo component, not MAX_DAMAGE: an empty magazine must never break the gun.
        super(properties.stacksTo(1).component(GunComponents.AMMO, 0));
        this.stats = stats;
    }

    public final GunStats stats() { return stats; }

    public final int ammo(ItemStack stack) {
        return Math.clamp(stack.getOrDefault(GunComponents.AMMO, 0), 0, stats.magazineCapacity());
    }

    @Override public boolean isBarVisible(ItemStack stack) { return true; }
    @Override public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * ammo(stack) / stats.magazineCapacity());
    }
    @Override public int getBarColor(ItemStack stack) {
        return ammo(stack) == 0 ? 0xCC3333 : 0x55CC55;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // Keep the active use hand exclusive during reload, but allow vanilla to try the
        // offhand when this hand has nothing actionable (empty/no ammo or on cooldown).
        if (player.isUsingItem()) return InteractionResult.FAIL;
        if (!stack.is(this) || player.getCooldowns().isOnCooldown(stack)) return InteractionResult.PASS;
        if (player.isShiftKeyDown() || ammo(stack) == 0) return startReload(player, hand);
        if (level instanceof ServerLevel server) {
            // Subclasses return false if no shot was produced, so ammunition isn't lost.
            if (!fire(server, player, stack)) return InteractionResult.FAIL;
            if (!player.getAbilities().instabuild) stack.set(GunComponents.AMMO, ammo(stack) - 1);
            player.getCooldowns().addCooldown(stack, stats.shotIntervalTicks());
        }
        return InteractionResult.SUCCESS;
    }

    /** May also be called by a future server-side reload key handler. */
    public final InteractionResult startReload(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(this) || player.isUsingItem() || player.getCooldowns().isOnCooldown(stack)
                || ammo(stack) >= stats.magazineCapacity() || !canFill(player, stack)) {
            return InteractionResult.PASS;
        }
        // Vanilla synchronizes the active hand, so reload animation follows that hand
        // even when the player's preferred main arm is LEFT.
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    protected boolean canFill(Player player, ItemStack gun) {
        if (player.getAbilities().instabuild) return true;
        int needed = stats.magazineCapacity() - ammo(gun);
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(ModItems.BULLET)) needed -= stack.getCount();
            if (needed <= 0) return true;
        }
        return false;
    }

    @Override public int getUseDuration(ItemStack stack, LivingEntity entity) { return stats.reloadTicks(); }
    @Override public ItemUseAnimation getUseAnimation(ItemStack stack) { return ItemUseAnimation.DRINK; }

    /** Repeated short clicks only while the vanilla use/reload action is active. */
    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTicks) {
        int elapsed = stats.reloadTicks() - remainingTicks;
        if (level instanceof ServerLevel server && entity instanceof Player player
                && player.isUsingItem() && player.getUseItem() == stack
                && remainingTicks > 0 && elapsed >= 0 && elapsed % 8 == 0) {
            // Server broadcasts once to the user and nearby players; no duplicate client playback.
            server.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.GUN_RELOAD_CLICK, SoundSource.PLAYERS, 0.7F, 1.0F);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(level instanceof ServerLevel) || !(entity instanceof Player player)
                || !stack.is(this) || !canFill(player, stack)) return stack;
        int needed = stats.magazineCapacity() - ammo(stack);
        if (!player.getAbilities().instabuild) {
            for (int i = 0; i < player.getInventory().getContainerSize() && needed > 0; i++) {
                ItemStack bullets = player.getInventory().getItem(i);
                if (bullets.is(ModItems.BULLET)) {
                    int taken = Math.min(needed, bullets.getCount());
                    bullets.shrink(taken);
                    needed -= taken;
                }
            }
            player.getInventory().setChanged();
        }
        stack.set(GunComponents.AMMO, stats.magazineCapacity());
        return stack;
    }

    // Early release / switching items cancels vanilla use; no ammunition is consumed until completion.
    protected boolean fire(ServerLevel level, Player player, ItemStack stack) {
        GunShooting.shoot(level, player, stats);
        // A miss or an invulnerable target still consumes a shot and starts the cooldown.
        return true;
    }
}
