package com.bse;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
    public static final SoundEvent GUN_RELOAD_CLICK = Registry.register(
            BuiltInRegistries.SOUND_EVENT, AdvancedSurvival.id("item.gun.reload_click"),
            SoundEvent.createVariableRangeEvent(AdvancedSurvival.id("item.gun.reload_click")));

    public static void initialize() { }
    private ModSounds() { }
}
