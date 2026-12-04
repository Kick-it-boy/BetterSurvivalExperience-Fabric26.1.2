package com.bse.mixin;

import com.bse.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.inventory.BrewingStandMenu$PotionSlot")
public class BrewingPotionSlotMixin {
    @Inject(method = "mayPlaceItem", at = @At("HEAD"), cancellable = true)
    private static void advancedSurvival$bottles(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.is(Items.HONEY_BOTTLE) || stack.is(ModItems.BERRY_JUICE)) cir.setReturnValue(true);
    }
}
