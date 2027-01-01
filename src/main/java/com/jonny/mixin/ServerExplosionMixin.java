package com.jonny.mixin;

import java.util.Optional;
import java.util.function.BiConsumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final Logger LOGGER = LoggerFactory.getLogger(BlastMiner.MOD_ID);

    @Shadow
    @Final
    private ExplosionDamageCalculator damageCalculator;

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
            LOGGER.debug("Turned {} {} into {} {}", stack.count(), stack.getItemName(), smelted.count(),
                    smelted.getItemName());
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