package com.bse.client;

import com.bse.network.GunTracerPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.core.particles.ParticleTypes;

/** Dense, stationary white particles form a short-lived tracer along the authoritative shot. */
public final class GunTracers {
    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(GunTracerPayload.TYPE, (payload, context) -> {
            var client = context.client();
            if (client.level == null) return;
            var start = payload.start();
            var delta = payload.end().subtract(start);
            double length = delta.length();
            if (!Double.isFinite(start.x) || !Double.isFinite(start.y) || !Double.isFinite(start.z)
                    || !Double.isFinite(length) || length < 0.001) return;
            int steps = Math.min(4096, Math.max(1, (int) Math.ceil(length / 0.08)));
            // Skip the first 0.3 blocks so the shooter doesn't get a white flash inside the camera.
            for (int i = 1; i <= steps; i++) {
                double fraction = (double) i / steps;
                if (length * fraction < 0.3) continue;
                var point = start.add(delta.scale(fraction));
                var particle = client.particleEngine.createParticle(ParticleTypes.END_ROD,
                        point.x, point.y, point.z, 0, 0, 0);
                if (particle != null) {
                    particle.setParticleSpeed(0, 0, 0);
                    particle.setLifetime(2); // 0.1 seconds at 20 TPS.
                    particle.scale(0.5F);
                    if (particle instanceof SingleQuadParticle quad) quad.setColor(1, 1, 1);
                }
            }
        });
    }
    private GunTracers() { }
}
