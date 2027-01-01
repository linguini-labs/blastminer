package com.jonny;

import java.util.List;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;

public final class BlastMinerSettings {
    public static volatile float radiusI = 1.98f;
    public static volatile float radiusII = 2.19f;
    public static volatile float radiusIII = 2.60f;
    public static volatile @NonNull SimpleParticleType smallParticle = ParticleTypes.EXPLOSION;
    public static volatile @NonNull SimpleParticleType largeParticle = ParticleTypes.EXPLOSION_EMITTER;
    public static final List<@NonNull SimpleParticleType> PARTICLES = List.of(
            ParticleTypes.EXPLOSION,
            ParticleTypes.EXPLOSION_EMITTER,
            ParticleTypes.POOF,
            ParticleTypes.SMOKE,
            ParticleTypes.CLOUD,
            ParticleTypes.FLAME,
            ParticleTypes.LAVA,
            ParticleTypes.CRIT,
            ParticleTypes.ELECTRIC_SPARK,
            ParticleTypes.ASH);

    public static float getRadius(int level) {
        return switch (level) {
            case 1 -> radiusI;
            case 2 -> radiusII;
            case 3 -> radiusIII;
            default -> level;
        };
    }

    public static void setRadius(int level, float radius) {
        switch (level) {
            case 1 -> radiusI = radius;
            case 2 -> radiusII = radius;
            case 3 -> radiusIII = radius;
        }
    }

    public static void reset() {
        radiusI = 1.98f;
        radiusII = 2.19f;
        radiusIII = 2.60f;
    }
}
