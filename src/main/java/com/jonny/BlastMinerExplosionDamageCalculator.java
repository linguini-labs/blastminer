package com.jonny;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EntityBasedExplosionDamageCalculator;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class BlastMinerExplosionDamageCalculator extends EntityBasedExplosionDamageCalculator {

    private static final float MIN_RESISTANCE_MINEABLE = 3.0f;
    private static final float MIN_RESISTANCE_NON_MINEABLE = 7.5f;

    public BlastMinerExplosionDamageCalculator(final Entity source) {
        super(source);
    }

    @Override
    public boolean shouldDamageEntity(final Explosion explosion, final Entity entity) {
        // Don't hurt mobs or destroy item drops
        return false;
    }

    @Override
    public Optional<Float> getBlockExplosionResistance(final Explosion explosion,
            final BlockGetter level, final BlockPos pos, final BlockState block,
            final FluidState fluid) {
        return super.getBlockExplosionResistance(explosion, level, pos, block, fluid)
                .map(resistance -> {
                    if (block.is(BlockTags.MINEABLE_WITH_PICKAXE))
                        return Math.max(resistance, MIN_RESISTANCE_MINEABLE);
                    else
                        return Math.max(resistance, MIN_RESISTANCE_NON_MINEABLE);
                });
    }
}