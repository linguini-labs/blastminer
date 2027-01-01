package com.jonny.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.jonny.BlastMiner;
import com.jonny.BlastMinerSettings;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

@Mixin(Item.class)
public class ItemMixin {

    @ModifyArg(method = "mineBlock", at = @At(value = "INVOKE", desc = @Desc(owner = ItemStack.class, value = "hurtAndBreak", args = {
            int.class,
            LivingEntity.class,
            EquipmentSlot.class
    }, ret = void.class)), index = 0)
    public int modifyToolDamage(int original, @Local(argsOnly = true) ItemStack itemStack,
            @Local(argsOnly = true) Level level) {
        ItemEnchantments enchantments = itemStack.getEnchantments();
        Holder<Enchantment> blastMiner = level.registryAccess().getOrThrow(BlastMiner.BLAST_MINER);
        int toolDamage = switch (enchantments.getLevel(blastMiner)) {
            case 1 -> BlastMinerSettings.getDurability(1) * original;
            case 2 -> BlastMinerSettings.getDurability(2) * original;
            case 3 -> BlastMinerSettings.getDurability(3) * original;
            default -> original;
        };
        return toolDamage;
    }
}