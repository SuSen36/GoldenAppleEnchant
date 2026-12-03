package com.susen36.apple_enchantment.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.susen36.apple_enchantment.Config;
import com.susen36.apple_enchantment.enchantment.AppleEnchanting;
import com.susen36.apple_enchantment.enchantment.AppleEnchantments;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

import java.util.Map;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {

    @WrapOperation(
            method = "createResult",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/Enchantment;canEnchant(Lnet/minecraft/world/item/ItemStack;)Z"),
            require = 1
    )
    private boolean apple_enchantment$allowBookOnAbsorptionApple(Enchantment enchantment, ItemStack left, Operation<Boolean> original) {
        boolean allowed = original.call(enchantment, left);
        if (!allowed && left.is(Items.ENCHANTED_GOLDEN_APPLE) && this.apple_enchantment$self().getSlot(AnvilMenu.ADDITIONAL_SLOT).getItem().is(Items.ENCHANTED_BOOK)
                && left.getEnchantmentLevel(AppleEnchantments.ENCHANT_ABSORPTION.get()) > 0) {
            allowed = !AppleEnchantments.isAppleSpecific(enchantment);
        }
        return allowed;
    }

    // 此处原版已将通过兼容性检查的附魔写入结果，接下来才检查堆叠数量。
    @WrapOperation(method = "createResult",
            slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/Enchantment;getRarity()Lnet/minecraft/world/item/enchantment/Enchantment$Rarity;")),
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getCount()I"), require = 1)
    private int apple_enchantment$batchStackPenalty(ItemStack left, Operation<Integer> original,
            @Local(ordinal = 0) Map<Enchantment, Integer> resultEnchantments, @Share("batchCount") LocalIntRef batchCount) {
        int count = original.call(left);
        if (count > 1 && (left.is(Items.ENCHANTED_GOLDEN_APPLE) || left.is(Items.GOLDEN_APPLE))
                && count <= Config.ENCHANT_ABSORPTION_MAX_LEVEL.get()
                && this.apple_enchantment$self().getSlot(AnvilMenu.ADDITIONAL_SLOT).getItem().is(Items.ENCHANTED_BOOK)
                && resultEnchantments.getOrDefault(AppleEnchantments.ENCHANT_ABSORPTION.get(), 0) > 0) {
            batchCount.set(count);
            return 1;
        }
        return count;
    }

    @WrapOperation(method = "createResult",
            slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;resetHoverName()V"),
                    to = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/DataSlot;get()I", ordinal = 0)),
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/DataSlot;set(I)V"), require = 1)
    private void apple_enchantment$setBatchCost(DataSlot cost, int singleCost, Operation<Void> original,
            @Share("batchCount") LocalIntRef batchCount) {
        int count = batchCount.get();
        int price = singleCost;
        if (count > 1 && singleCost > 0) {
            price = AppleEnchanting.discountedCost(singleCost / 8.0, count);
        }
        original.call(cost, price);
    }

    @Unique
    private AnvilMenu apple_enchantment$self() {
        return (AnvilMenu) (Object) this;
    }
}