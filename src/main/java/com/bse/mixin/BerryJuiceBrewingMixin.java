package com.bse.mixin;

import com.bse.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Honey bottles have no POTION_CONTENTS; handle only our exact recipe before vanilla's guard.
@Mixin(net.minecraft.world.item.alchemy.PotionBrewing.class)
public class BerryJuiceBrewingMixin {
    @Inject(method = "isIngredient", at = @At("HEAD"), cancellable = true)
    private void advancedSurvival$ingredient(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack.is(Items.SWEET_BERRIES)) cir.setReturnValue(true);
    }

    @Inject(method = "hasMix", at = @At("HEAD"), cancellable = true)
    private void advancedSurvival$hasMix(ItemStack bottle, ItemStack ingredient, CallbackInfoReturnable<Boolean> cir) {
        if (bottle.is(Items.HONEY_BOTTLE) && ingredient.is(Items.SWEET_BERRIES)) cir.setReturnValue(true);
    }

    @Inject(method = "mix", at = @At("HEAD"), cancellable = true)
    private void advancedSurvival$mix(ItemStack ingredient, ItemStack bottle, CallbackInfoReturnable<ItemStack> cir) {
        if (bottle.is(Items.HONEY_BOTTLE) && ingredient.is(Items.SWEET_BERRIES)) {
            cir.setReturnValue(new ItemStack(ModItems.BERRY_JUICE, bottle.getCount()));
        }
    }
}
