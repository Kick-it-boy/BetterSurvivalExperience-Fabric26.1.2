package com.bse.item;

import com.bse.ModItems;
import com.bse.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Six-round pistol; reload one round every four ticks, retaining rounds on interruption. */
public final class PistolItem extends GunItem {
    public static final int TICKS_PER_ROUND = 4;
    public PistolItem(Properties properties) {
        super(properties, new GunStats(10, 40, 4, 6, 24, 0));
    }

    @Override protected boolean canFill(Player player, ItemStack gun) {
        return player.getAbilities().instabuild || player.getInventory().contains(s -> s.is(ModItems.BULLET));
    }

    private void loadRound(ServerLevel level, Player player, ItemStack gun) {
        if (ammo(gun) >= stats().magazineCapacity()) return;
        boolean loaded = player.getAbilities().instabuild;
        if (!loaded) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack bullets = player.getInventory().getItem(i);
                if (bullets.is(ModItems.BULLET)) {
                    bullets.shrink(1);
                    player.getInventory().setChanged();
                    loaded = true;
                    break;
                }
            }
        }
        if (loaded) {
            gun.set(GunComponents.AMMO, ammo(gun) + 1);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.GUN_RELOAD_CLICK, SoundSource.PLAYERS, 0.7F, 1.0F);
        }
    }

    @Override public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTicks) {
        if (!(level instanceof ServerLevel server) || !(entity instanceof Player player)
                || !player.isUsingItem() || player.getUseItem() != stack) return;
        int elapsed = stats().reloadTicks() - remainingTicks + 1;
        if (remainingTicks > 0 && elapsed > 0 && elapsed % TICKS_PER_ROUND == 0) {
            loadRound(server, player, stack);
            if (ammo(stack) == stats().magazineCapacity() || !canFill(player, stack)) player.stopUsingItem();
        }
    }

    @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        // All six rounds are handled by onUseTick (ticks 4, 8, 12, 16, 20, 24).
        // Never call the base class's full-magazine reload or load an extra round here.
        return stack;
    }
}
