package com.susen36.apple_enchantment.mixin;

import com.susen36.apple_enchantment.enchantment.AppleEnchanting;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(targets = "net.minecraft.world.inventory.EnchantmentMenu$2")
public abstract class EnchantingInputSlotMixin extends Slot implements AppleEnchanting.TableInput {
    @Unique private final DataSlot apple_enchantment$limit = DataSlot.standalone();

    @Override
    public DataSlot apple_enchantment$batchLimit() {
        return this.apple_enchantment$limit;
    }

    private EnchantingInputSlotMixin(Container container, int index, int x, int y) {
        super(container, index, x, y);
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return AppleEnchanting.isAbsorptionApple(stack) ? Math.min(Math.min(container.getMaxStackSize(), stack.getMaxStackSize()), this.apple_enchantment$limit.get()) : super.getMaxStackSize(stack);
    }
}
