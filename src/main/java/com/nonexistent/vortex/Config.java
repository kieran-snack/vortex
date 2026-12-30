package com.nonexistent.vortex;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Neo's config APIs
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue LOG_DIRT_BLOCK = BUILDER
            .comment("Whether to log the dirt block on common setup")
            .define("logDirtBlock", true);

    public static final ModConfigSpec.IntValue MAGIC_NUMBER = BUILDER
            .comment("A magic number")
            .defineInRange("magicNumber", 42, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.IntValue STORM_LIFESPAN = BUILDER
            .comment("Changes how long the storm lasts (in ticks).")
            .defineInRange("stormLifespan", 1200, 200, Integer.MAX_VALUE);

    public static final ModConfigSpec.DoubleValue WIND_STRENGTH = BUILDER
            .comment("Changes how intense the wind is, from 0.1 to 1.")
            .defineInRange("windStrength", 0.3, 0, 1.0);

    public static final ModConfigSpec.IntValue FUNNEL_HEIGHT = BUILDER
            .comment("How tall the funnel cloud is.")
            .defineInRange("funnelHeight", 20, 10, 300);

    public static final ModConfigSpec.DoubleValue STORM_INTENSITY = BUILDER
            .comment("How intense the storm is.")
            .defineInRange("stormIntensity", 0.3, 0.05, 1.0);

    public static final ModConfigSpec.IntValue SAFE_DEPTH = BUILDER
            .comment("The safe depth for which you will *not* be kidnapped by a tornado")
            .defineInRange("safeDepth", 10, 0, 200);

    public static final ModConfigSpec.DoubleValue LIFT_FACTOR = BUILDER
            .comment("How much a tornado lifts you up.")
            .defineInRange("liftFactor", 2.0, 0, 10.0);

    public static final ModConfigSpec.IntValue STORM_MINUTES = BUILDER
            .comment("Average number of minutes between storms.")
            .defineInRange("stormMinutes", 20, 1, 1000);

    public static final ModConfigSpec.ConfigValue<String> MAGIC_NUMBER_INTRODUCTION = BUILDER
            .comment("What you want the introduction message to be for the magic number")
            .define("magicNumberIntroduction", "The magic number is... ");

    // a list of strings that are treated as resource locations for items
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ITEM_STRINGS = BUILDER
            .comment("A list of items to log on common setup.")
            .defineListAllowEmpty("items", List.of("minecraft:iron_ingot"), () -> "", Config::validateItemName);

    static final ModConfigSpec SPEC = BUILDER.build();

    private static boolean validateItemName(final Object obj) {
        return obj instanceof String itemName && BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(itemName));
    }
}
