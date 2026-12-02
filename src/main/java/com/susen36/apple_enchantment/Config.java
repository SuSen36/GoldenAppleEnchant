package com.susen36.apple_enchantment;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

public class Config {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.IntValue ENCHANT_ABSORPTION_MAX_LEVEL;

    static {
        BUILDER.push("enchantments");
        ENCHANT_ABSORPTION_MAX_LEVEL = BUILDER
                .comment("Max stack size for batch Enchant Absorption on enchanted golden apple via anvil (min: 16, max: 32)")
                .defineInRange("enchantAbsorptionMaxLevel", 16, 1, 32);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    @SuppressWarnings("removal")
    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SPEC);
    }
}