package com.susen36.apple_enchantment.enchantment;

import com.susen36.apple_enchantment.Config;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AppleEnchanting {
    private AppleEnchanting() {}

    public static boolean isAbsorptionApple(ItemStack stack) {
        return stack.is(Items.ENCHANTED_GOLDEN_APPLE) && stack.getEnchantmentLevel(AppleEnchantments.ENCHANT_ABSORPTION.get()) > 0;
    }

    public interface TableInput {
        DataSlot apple_enchantment$batchLimit();
    }

    public static int tableLimit(EnchantmentMenu menu) {
        return menu.getSlot(0) instanceof TableInput input ? input.apple_enchantment$batchLimit().get() : Config.ENCHANT_ABSORPTION_MAX_LEVEL.get();
    }

    public static int discountedCost(double unitCost, int count) {
        double total = 0.0;
        for (int i = 0; i < count; i++) {
            total += unitCost * Math.max(0.5, 1.0 - i * 0.1);
        }
        return (int) Math.ceil(total);
    }

    public static int tableCost(EnchantmentMenu menu, int vanillaCost) {
        ItemStack stack = menu.getSlot(0).getItem();
        return isAbsorptionApple(stack) ? tableCost(vanillaCost, stack.getCount(), tableLimit(menu)) : vanillaCost;
    }

    public static int tableCost(int vanillaCost, int count, int configuredLimit) {
        // 经验和青金石都按整批总价向上取整，不逐颗取整。
        return (vanillaCost * count + configuredLimit - 1) / configuredLimit;
    }
}