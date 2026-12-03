package com.susen36.apple_enchantment.enchantment;

import com.susen36.apple_enchantment.Config;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.enchantment.Enchantment;

public class EnchantAbsorptionEnchantment extends Enchantment {

    public EnchantAbsorptionEnchantment() {
        super(Rarity.UNCOMMON, AppleEnchantments.ENCHANTED_APPLE, new EquipmentSlot[]{EquipmentSlot.MAINHAND});
    }

    @Override
    public int getMaxLevel() {
        return Config.SPEC.isLoaded() ? Config.ENCHANT_ABSORPTION_LEVEL_CAP.get() : Config.ENCHANT_ABSORPTION_LEVEL_CAP.getDefault();
    }

    @Override
    public int getMinCost(int level) {
        return 10;
    }

    @Override
    public int getMaxCost(int level) {
        return 35;
    }

    @Override
    protected boolean checkCompatibility(Enchantment other) {
        return super.checkCompatibility(other) && !(other instanceof InfusingEnchantment);
    }

    @Override
    public boolean isDiscoverable() {
        return false;
    }
}