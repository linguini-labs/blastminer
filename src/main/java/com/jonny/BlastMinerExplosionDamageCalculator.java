package com.jonny;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.EntityBasedExplosionDamageCalculator;
import net.minecraft.world.level.Explosion;

public class BlastMinerExplosionDamageCalculator extends EntityBasedExplosionDamageCalculator {

    public BlastMinerExplosionDamageCalculator(final Entity source) {
        super(source);
    }

    @Override
    public boolean shouldDamageEntity(final Explosion explosion, final Entity entity) {
        // Don't hurt mobs or destroy item drops
        return false;
    }

}