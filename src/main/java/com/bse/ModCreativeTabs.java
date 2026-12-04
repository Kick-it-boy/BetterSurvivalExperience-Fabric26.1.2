package com.bse;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabs {
    public static final CreativeModeTab ADVANCED_SURVIVAL = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            AdvancedSurvival.id("main"),
            FabricCreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.advanced-survival.main"))
                    .icon(() -> new ItemStack(ModItems.MIXED_STEEL_INGOT))
                    .displayItems((parameters, output) -> {
                        // Materials and gun components.
                        output.accept(ModItems.RAW_MIXED_STEEL);
                        output.accept(ModItems.MIXED_STEEL_INGOT);
                        output.accept(ModItems.STEEL_ALLOY_NUGGET);
                        output.accept(ModItems.FIRING_PIN);
                        output.accept(ModItems.GUN_BARREL);
                        output.accept(ModItems.GUN_GRIP);
                        output.accept(ModItems.GUN_STOCK);

                        // Armor, tools and weapons.
                        output.accept(ModItems.ALLOY_HELMET);
                        output.accept(ModItems.ALLOY_CHESTPLATE);
                        output.accept(ModItems.ALLOY_LEGGINGS);
                        output.accept(ModItems.ALLOY_BOOTS);
                        output.accept(ModItems.ALLOY_PICKAXE);
                        output.accept(ModItems.ALLOY_AXE);
                        output.accept(ModItems.ALLOY_SHOVEL);
                        output.accept(ModItems.ALLOY_HOE);
                        output.accept(ModItems.ALLOY_SPEAR);
                        output.accept(ModItems.PISTOL);
                        output.accept(ModItems.RIFLE);
                        output.accept(ModItems.BULLET);

                        // Food and drinks.
                        output.accept(ModItems.SLICED_CAKE);
                        output.accept(ModItems.BERRY_JUICE);
                    })
                    .build());

    private ModCreativeTabs() {
    }

    public static void initialize() {
        // Triggers registration after the mod's items have been initialized.
    }
}
