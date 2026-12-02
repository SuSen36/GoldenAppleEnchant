package com.susen36.apple_enchantment.enchantment;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

public class InfusingEnchantment extends Enchantment {

    public InfusingEnchantment() {
        super(Rarity.COMMON, AppleEnchantments.APPLE, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMinCost(int level) {
        return 5;
    }

    @Override
    public int getMaxCost(int level) {
        return this.getMinCost(level) + 30;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return stack.is(Items.BOOK);
    }

    @Override
    public boolean canEnchant(ItemStack stack) {
        return AppleEnchantments.APPLE.canEnchant(stack.getItem()) || stack.is(Items.BOOK);
    }

    @Override
    public boolean isAllowedOnBooks() {
        return true;
    }
}