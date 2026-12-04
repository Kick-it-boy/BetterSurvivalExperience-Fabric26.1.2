package com.bse;

import java.util.EnumMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.item.equipment.ArmorType;

/** Iron-grade alloy with gold enchantability and half diamond durability (rounded down per item). */
public final class AlloyTier {
    public static final TagKey<Item> REPAIR_ITEMS = TagKey.create(Registries.ITEM,
            AdvancedSurvival.id("alloy_repair_materials"));
    public static final ToolMaterial ALLOY = new ToolMaterial(
            ToolMaterial.IRON.incorrectBlocksForDrops(), ToolMaterial.DIAMOND.durability() / 2,
            ToolMaterial.IRON.speed(), ToolMaterial.IRON.attackDamageBonus(),
            ToolMaterial.GOLD.enchantmentValue(), REPAIR_ITEMS);
    public static final ArmorMaterial ARMOR = createArmor();

    private static ArmorMaterial createArmor() {
        var iron = ArmorMaterials.IRON;
        var defense = new EnumMap<ArmorType, Integer>(ArmorType.class);
        defense.putAll(iron.defense());
        defense.put(ArmorType.CHESTPLATE, iron.defense().get(ArmorType.CHESTPLATE) - 1);
        return new ArmorMaterial(iron.durability(), defense, ArmorMaterials.GOLD.enchantmentValue(),
                iron.equipSound(), iron.toughness(), iron.knockbackResistance(),
                REPAIR_ITEMS, ResourceKey.create(EquipmentAssets.ROOT_ID, AdvancedSurvival.id("alloy")));
    }

    public static Item.Properties armorProperties(ArmorType type) {
        // Override after humanoidArmor: halving the material multiplier would round too early.
        return new Item.Properties().humanoidArmor(ARMOR, type)
                .durability(type.getDurability(ArmorMaterials.DIAMOND.durability()) / 2);
    }

    private AlloyTier() { }
}
