package com.jonny.mixin;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.jonny.BlastMiner;
import com.jonny.BlastMinerExplosionDamageCalculator;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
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

    @Inject(method = "interactWithBlocks", at = @At("HEAD"))
    private void logExplosionStats(List<BlockPos> targetBlocks, CallbackInfo info) {
        if (!(this.damageCalculator instanceof BlastMinerExplosionDamageCalculator)) {
            return;
        }
        int nonAirBlocks = 0;
        for (BlockPos pos : targetBlocks) {
            if (!this.level.getBlockState(pos).isAir()) {
                nonAirBlocks++;
            }
        }
        BlastMiner.LOGGER.info("Power: {} | Positions: {} | Blocks: {}", this.radius, targetBlocks.size(),
                nonAirBlocks);
    }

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
        BlockState state = level.getBlockState(pos);

        if (!state.is(BlockTags.MINEABLE_WITH_PICKAXE))
            return original;
        return (stack, position) -> {
            ItemStack smelted = smelt(level, stack);
            original.accept(smelted, position);
        };
    }

    private static ItemStack smelt(ServerLevel level, ItemStack stack) {
        if (stack.isEmpty())
            return stack;
        SingleRecipeInput input = new SingleRecipeInput(stack);
        Optional<RecipeHolder<SmeltingRecipe>> recipe = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input,
                level);
        if (recipe.isEmpty()) // No smelting recipe, return original stack
            return stack;
        ItemStack result = recipe.get().value().assemble(input);
        if (result.isEmpty())
            return stack;
        int count = stack.getCount() * result.getCount(); // result will only have the recipe result for one item
        return result.copyWithCount(count);
    }
}