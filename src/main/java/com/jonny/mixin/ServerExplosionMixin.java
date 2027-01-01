package com.jonny.mixin;

import java.util.function.BiConsumer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.jonny.BlastMiner;
import com.jonny.BlastMinerExplosionDamageCalculator;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(ServerExplosion.class)
public class ServerExplosionMixin {

    @Shadow
    @Final
    private ExplosionDamageCalculator damageCalculator;

    @Shadow
    @Final
    private ServerLevel level;

    @Shadow
    @Final
    private float radius;

    @ModifyArg(method = "interactWithBlocks", at = @At(value = "INVOKE", desc = @Desc(owner = BlockState.class, value = "onExplosionHit", args = {
            ServerLevel.class,
            BlockPos.class,
            Explosion.class,
            BiConsumer.class
    }, ret = void.class)), index = 3)
    private BiConsumer<ItemStack, BlockPos> modifyDropConsumer(
            ServerLevel level,
            BlockPos pos,
            Explosion explosion,
            BiConsumer<ItemStack, BlockPos> original) {
        if (!(this.damageCalculator instanceof BlastMinerExplosionDamageCalculator)) {
            return original;
        }
        if (pos == null)
            return original;
        // Only smelt blocks that are mineable with a pickaxe. Also ignore anything with
        // a block entity (like a chest) to be safe.
        if (level.getBlockState(pos).is(BlockTags.MINEABLE_WITH_PICKAXE) && level.getBlockEntity(pos) == null) {
            return (stack, position) -> {
                ItemStack smelted = BlastMiner.smelt(level, stack);
                original.accept(smelted, position);
            };
        } else
            return original;
    }

}