package com.bse;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.function.Function;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

public class ModItems {
    public static final Item RIFLE = register("rifle",
            p -> new com.bse.item.GunItem(p, new com.bse.item.GunStats(15, 100, 4, 1, 8, 0)),
            new Item.Properties());
    public static final Item PISTOL = register("pistol", com.bse.item.PistolItem::new, new Item.Properties());
    public static final Item BULLET = register("bullet", Item::new, new Item.Properties().stacksTo(64));
    public static final Item FIRING_PIN = register("firing_pin", Item::new, new Item.Properties());
    public static final Item GUN_BARREL = register("gun_barrel", Item::new, new Item.Properties());
    public static final Item GUN_GRIP = register("gun_grip", Item::new, new Item.Properties());
    public static final Item GUN_STOCK = register("gun_stock", Item::new, new Item.Properties());

    public static final Item RAW_MIXED_STEEL = register("raw_mixed_steel", Item::new, new Item.Properties());
    public static final Item STEEL_ALLOY_NUGGET = register("steel_alloy_nugget", Item::new, new Item.Properties());
    public static final Item MIXED_STEEL_INGOT = register("mixed_steel_ingot", Item::new, new Item.Properties());
    // A whole vanilla cake gives 14 nutrition and 2.8 saturation over seven bites.
    // Nutrition is rounded down by request; saturation remains exactly one sixth.
    public static final Item SLICED_CAKE = register("sliced_cake", Item::new, new Item.Properties()
            .stacksTo(16)
            .food(new FoodProperties.Builder().nutrition(2)
                    .saturationModifier((2.8F / 6.0F) / (2.0F * 2.0F)).build()));

    public static final Item BERRY_JUICE = register("berry_juice", Item::new, new Item.Properties()
            .stacksTo(16)
            .food(new FoodProperties.Builder().nutrition(0).saturationModifier(0).alwaysEdible().build(),
                    Consumables.defaultDrink().onConsume(new ApplyStatusEffectsConsumeEffect(
                            new MobEffectInstance(MobEffects.REGENERATION, 20 * 20, 0))).build())
            .usingConvertsTo(Items.GLASS_BOTTLE)
            .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false));

    public static final Item ALLOY_HELMET = register("alloy_helmet", Item::new, AlloyTier.armorProperties(ArmorType.HELMET));
    public static final Item ALLOY_CHESTPLATE = register("alloy_chestplate", Item::new, AlloyTier.armorProperties(ArmorType.CHESTPLATE));
    public static final Item ALLOY_LEGGINGS = register("alloy_leggings", Item::new, AlloyTier.armorProperties(ArmorType.LEGGINGS));
    public static final Item ALLOY_BOOTS = register("alloy_boots", Item::new, AlloyTier.armorProperties(ArmorType.BOOTS));
    public static final Item ALLOY_PICKAXE = register("alloy_pickaxe", Item::new, new Item.Properties().pickaxe(AlloyTier.ALLOY, 1.0F, -2.8F));
    public static final Item ALLOY_AXE = register("alloy_axe", p -> new AxeItem(AlloyTier.ALLOY, 6.0F, -3.1F, p), new Item.Properties());
    public static final Item ALLOY_SHOVEL = register("alloy_shovel", p -> new ShovelItem(AlloyTier.ALLOY, 1.5F, -3.0F, p), new Item.Properties());
    // Match vanilla IRON_SPEAR combat parameters; alloy supplies durability and repair material.
    public static final Item ALLOY_SPEAR = register("alloy_spear", Item::new, new Item.Properties()
            .spear(AlloyTier.ALLOY, 0.95F, 0.95F, 0.6F, 2.5F, 11.0F, 6.75F, 5.1F, 11.25F, 4.6F));
    public static final Item ALLOY_HOE = register("alloy_hoe", p -> new HoeItem(AlloyTier.ALLOY, -2.0F, -1.0F, p), new Item.Properties());

    public static <T extends Item> T register(String name, Function<Item.Properties, T> itemFactory, Item.Properties settings) {
        // Create the item key.
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(AdvancedSurvival.MOD_ID, name));

        // Create the item instance.
        T item = itemFactory.apply(settings.setId(itemKey));

        // Register the item.
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        return item;
    }
    public static void initialize() {

    }
}
