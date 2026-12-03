package com.susen36.apple_enchantment;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

public class Config {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    // 为兼容旧配置保留原名；这里限制的是每批苹果的颗数，不是附魔等级。
    public static final ForgeConfigSpec.IntValue ENCHANT_ABSORPTION_MAX_LEVEL;
    public static final ForgeConfigSpec.IntValue ENCHANT_ABSORPTION_LEVEL_CAP;

    static {
        BUILDER.push("enchantments");
        ENCHANT_ABSORPTION_MAX_LEVEL = BUILDER
                .comment("铁砧或附魔台每批最多可处理多少颗附魔吸收金苹果（默认 16，范围 1–32）。")
                .defineInRange("enchantAbsorptionMaxLevel", 16, 1, 32);
        ENCHANT_ABSORPTION_LEVEL_CAP = BUILDER
                .comment("附魔吸收自身的最高等级，与每批苹果的颗数无关（默认 1，范围 1–32）。")
                .defineInRange("enchantAbsorptionLevelCap", 1, 1, 32);
        BUILDER.pop();

        SPEC = BUILDER.build();
    }
    @SuppressWarnings("removal")
    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SPEC);
    }
}