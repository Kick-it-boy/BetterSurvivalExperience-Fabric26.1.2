package com.bse.network;

import com.bse.AdvancedSurvival;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

/** One server-to-client packet per shot, rather than a packet for every particle. */
public record GunTracerPayload(Vec3 start, Vec3 end) implements CustomPacketPayload {
    public static final Type<GunTracerPayload> TYPE = new Type<>(AdvancedSurvival.id("gun_tracer"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GunTracerPayload> CODEC = StreamCodec.composite(
            Vec3.STREAM_CODEC, GunTracerPayload::start,
            Vec3.STREAM_CODEC, GunTracerPayload::end, GunTracerPayload::new);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
