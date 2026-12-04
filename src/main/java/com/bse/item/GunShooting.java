package com.bse.item;

import com.bse.AdvancedSurvival;
import com.bse.network.GunTracerPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Server-authoritative, single-hit hitscan. No penetration, client-provided targets or damage. */
public final class GunShooting {
    private static final ResourceKey<DamageType> BULLET = ResourceKey.create(
            Registries.DAMAGE_TYPE, AdvancedSurvival.id("bullet"));

    public record ShotResult(Vec3 start, Vec3 end, Entity target, boolean damageApplied) { }

    public static ShotResult shoot(ServerLevel level, Player shooter, GunStats stats) {
        Vec3 start = shooter.getEyePosition();
        Vec3 forward = shooter.getLookAngle().normalize();
        // Spread is the cone's half-angle in degrees; sample uniformly over its solid angle.
        double cosine = 1 - shooter.getRandom().nextDouble()
                * (1 - Math.cos(Math.toRadians(stats.spreadDegrees())));
        double sine = Math.sqrt(Math.max(0, 1 - cosine * cosine));
        double angle = shooter.getRandom().nextDouble() * Math.PI * 2;
        Vec3 reference = Math.abs(forward.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 right = forward.cross(reference).normalize();
        Vec3 up = right.cross(forward).normalize();
        Vec3 direction = forward.scale(cosine).add(right.scale(sine * Math.cos(angle)))
                .add(up.scale(sine * Math.sin(angle))).normalize();
        Vec3 end = start.add(direction.scale(stats.range()));
        var blockHit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, shooter));
        boolean blocked = blockHit.getType() != HitResult.Type.MISS;
        if (blocked) end = blockHit.getLocation();

        double nearest = start.distanceToSqr(end);
        Entity target = null;
        Vec3 impact = end;
        for (Entity candidate : level.getEntities(shooter, new AABB(start, end).inflate(0.001),
                entity -> entity.isAlive() && !entity.isSpectator() && entity.isPickable())) {
            AABB box = candidate.getBoundingBox();
            Vec3 point = box.contains(start) ? start : box.clip(start, end).orElse(null);
            if (point == null) continue;
            double distance = start.distanceToSqr(point);
            // A wall wins exact ties; only the first entity absorbs the shot.
            if (distance < nearest || (!blocked && target == null && distance <= nearest)) {
                nearest = distance;
                target = candidate;
                impact = point;
            }
        }
        boolean damaged = false;
        if (target != null && (!(target instanceof Player other) || shooter.canHarmPlayer(other))) {
            var type = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(BULLET);
            damaged = target.hurtServer(level, new DamageSource(type, shooter, shooter), stats.damage());
        }
        var tracer = new GunTracerPayload(start, impact);
        Vec3 segment = impact.subtract(start);
        double lengthSquared = segment.lengthSqr();
        for (var observer : level.players()) {
            // Include players near any portion of the path, including the shooter and target.
            double t = lengthSquared == 0 ? 0 : Math.clamp(
                    observer.getEyePosition().subtract(start).dot(segment) / lengthSquared, 0.0, 1.0);
            if (observer.getEyePosition().distanceToSqr(start.add(segment.scale(t))) <= 64 * 64
                    && ServerPlayNetworking.canSend(observer, GunTracerPayload.TYPE)) {
                ServerPlayNetworking.send(observer, tracer);
            }
        }
        return new ShotResult(start, impact, target, damaged);
    }

    private GunShooting() { }
}
