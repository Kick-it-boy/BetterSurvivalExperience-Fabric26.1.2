package com.bse.item;

import com.bse.AdvancedSurvival;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;

public final class GunComponents {
    public static final DataComponentType<Integer> AMMO = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE, AdvancedSurvival.id("gun_ammo"),
            DataComponentType.<Integer>builder().persistent(Codec.intRange(0, Integer.MAX_VALUE))
                    .networkSynchronized(ByteBufCodecs.VAR_INT).build());

    public static void initialize() { }
    private GunComponents() { }
}
