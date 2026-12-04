package com.bse.mixin;

import com.bse.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.world.level.block.entity.BrewingStandBlockEntity.class)
public class BrewingBottleAutomationMixin {
    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void advancedSurvival$bottles(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (slot >= 0 && slot < 3 && (stack.is(Items.HONEY_BOTTLE) || stack.is(ModItems.BERRY_JUICE))) {
            var stand = (net.minecraft.world.level.block.entity.BrewingStandBlockEntity) (Object) this;
            cir.setReturnValue(stand.getItem(slot).isEmpty());
        }
    }
}
