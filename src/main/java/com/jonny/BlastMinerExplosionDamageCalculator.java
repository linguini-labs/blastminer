package com.jonny;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.NonNull;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EntityBasedExplosionDamageCalculator;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class BlastMinerExplosionDamageCalculator extends EntityBasedExplosionDamageCalculator {

    public static volatile float hardnessMultiplier = 0.125f;
    private static final float MIN_RESISTANCE_MINEABLE = 3.0f;
    private static final float MIN_RESISTANCE_NON_MINEABLE = 7.5f;

    public BlastMinerExplosionDamageCalculator(final Entity source) {
        super(source);
    }

    @Override
    public boolean shouldDamageEntity(final @NonNull Explosion explosion, final @NonNull Entity entity) {
        // Don't hurt mobs or destroy item drops
        return false;
    }

    @Override
    public @NonNull Optional<Float> getBlockExplosionResistance(final @NonNull Explosion explosion,
            final @NonNull BlockGetter level, final @NonNull BlockPos pos, final @NonNull BlockState block,
            final @NonNull FluidState fluid) {
        float hardness = block.getDestroySpeed(level, pos);
        float hardnessofStone = Blocks.STONE.defaultBlockState().getDestroySpeed(level, pos);
        return Objects.requireNonNull(
                super.getBlockExplosionResistance(explosion, level, pos, block, fluid)
                        .map(resistance -> {
                            if (block.is(BlockTags.MINEABLE_WITH_PICKAXE))
                                return Math.max(adjustedResistance(resistance, hardness, hardnessofStone),
                                        MIN_RESISTANCE_MINEABLE);
                            else
                                return Math.max(adjustedResistance(resistance, hardness, hardnessofStone),
                                        MIN_RESISTANCE_NON_MINEABLE);
                        }));
    }

    private static float adjustedResistance(float baseResistance, float hardness, float hardnessOfStone) {
        // Increase resistance for hard blocks to lower effectiveness on deepslate.
        // Resistance is adjusted based on this formula:
        // R' = R * (1 + p * max(0, H/H_s - 1), where p is the hardness multiplier
        // The intent is to only affect materials that are harder than stone.
        final float R = baseResistance;
        final float H = hardness;
        final float H_s = hardnessOfStone;
        final float p = BlastMinerExplosionDamageCalculator.hardnessMultiplier;
        return R * (1 + p * Math.max(0, H / H_s - 1));
    }
}