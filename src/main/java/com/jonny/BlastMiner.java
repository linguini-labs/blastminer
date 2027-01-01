package com.jonny;

import java.util.Optional;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

public class BlastMiner implements ModInitializer {
	public static final String MOD_ID = "blastminer";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final @NonNull ResourceKey<Enchantment> BLAST_MINER = ResourceKey.create(Registries.ENCHANTMENT,
			id("blast_miner"));

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		LOGGER.info("Initializing blast miner!");

		LootTableEvents.MODIFY_DROPS.register((holder, context, drops) -> {
			LOGGER.debug("Modifying loot drops!");
			BlockState blockState = context.getOptionalParameter(LootContextParams.BLOCK_STATE);
			Vec3 origin = context.getOptionalParameter(LootContextParams.ORIGIN);
			ItemInstance tool = context.getOptionalParameter(LootContextParams.TOOL);
			Entity thisEntity = context.getOptionalParameter(LootContextParams.THIS_ENTITY);
			ServerLevel level = context.getLevel();
			RegistryAccess registries = level.registryAccess();

			if (blockState == null || origin == null || tool == null || thisEntity == null)
				return;
			if (!thisEntity.is(EntityType.PLAYER))
				return;
			if (!blockState.is(BlockTags.MINEABLE_WITH_PICKAXE))
				return;
			if (!tool.is(ItemTags.PICKAXES))
				return;

			Holder<Enchantment> blastMiner = registries.getOrThrow(BLAST_MINER);
			int blastMinerLevel = EnchantmentHelper.getItemEnchantmentLevel(blastMiner, tool);
			if (blastMinerLevel == 0)
				return;
			LOGGER.debug("Blast Miner {} detected.", blastMinerLevel);

			drops.replaceAll(stack -> smelt(level, stack));
		});

		PlayerBlockBreakEvents.AFTER.register((level, player, pos, blockState, blockEntity) -> {
			// Don't trigger explosions on blocks like tall grass
			if (blockState.getDestroySpeed(level, pos) == 0)
				return;
			ItemStack item = player.getMainHandItem();
			if (!item.is(ItemTags.PICKAXES))
				return;
			if (!item.isEnchanted())
				return;
			ItemEnchantments enchantments = item.getEnchantments();
			int blastMinerLevel = enchantments.getLevel(level.registryAccess().getOrThrow(BLAST_MINER));
			if (blastMinerLevel == 0)
				return;
			float radius = BlastMinerSettings.getRadius(blastMinerLevel);
			Vec3 center = Vec3.atCenterOf(pos);
			level.explode(
					player,
					null,
					new BlastMinerExplosionDamageCalculator(player, item),
					center.x(),
					center.y(),
					center.z(),
					radius,
					false,
					Level.ExplosionInteraction.TNT,
					ParticleTypes.EXPLOSION,
					ParticleTypes.EXPLOSION,
					WeightedList.of(),
					SoundEvents.GENERIC_EXPLODE);
			if (level instanceof ServerLevel serverLevel) {
				int additionalParticleCount = switch (blastMinerLevel) {
					case 1 -> 1;
					case 2 -> 3;
					case 3 -> 6;
					default -> 0;
				};
				if (additionalParticleCount > 0) {
					serverLevel.sendParticles(ParticleTypes.EXPLOSION,
							center.x(), center.y(), center.z(),
							additionalParticleCount, 0.6, 0.6, 0.6, 0.0);
				}
			}
		});
	}

	public static ItemStack smelt(ServerLevel level, ItemStack stack) {
		if (stack.isEmpty())
			return stack;
		SingleRecipeInput input = new SingleRecipeInput(stack);
		Optional<RecipeHolder<BlastingRecipe>> recipe = level.recipeAccess().getRecipeFor(RecipeType.BLASTING, input,
				level);
		if (recipe.isEmpty()) // No blasting recipe, return original stack
			return stack;
		ItemStack result = recipe.get().value().assemble(input);
		if (result.isEmpty())
			return stack;
		int count = stack.getCount() * result.getCount(); // result will only have the recipe result for one item
		return result.copyWithCount(count);
	}

	public static @NonNull Identifier id(@NonNull String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
