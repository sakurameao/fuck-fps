package com.yuchao.blockcull;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public final class BlockCullConfig {
    public static final ForgeConfigSpec SPEC;
    public static final Config CONFIG;

    static {
        Pair<Config, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(Config::new);
        CONFIG = pair.getLeft();
        SPEC = pair.getRight();
    }

    private BlockCullConfig() {
    }

    public static boolean cullOccludedBlockEntities() {
        try {
            return CONFIG.cullOccludedBlockEntities.get();
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static double maxBlockEntityDistance() {
        try {
            return CONFIG.maxBlockEntityDistance.get();
        } catch (Throwable ignored) {
            return 96.0;
        }
    }

    public static boolean lodBillboard() {
        try {
            return CONFIG.lodBillboard.get();
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static double lodDistance() {
        try {
            return CONFIG.lodDistance.get();
        } catch (Throwable ignored) {
            return 48.0;
        }
    }

    public static boolean cullOccludedEntities() {
        try {
            return CONFIG.cullOccludedEntities.get();
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static double resolutionScale() {
        try {
            return CONFIG.resolutionScale.get();
        } catch (Throwable ignored) {
            return 0.75D;
        }
    }

    public static boolean showFrameStats() {
        try {
            return CONFIG.showFrameStats.get();
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static int frameGenCount() {
        try {
            return CONFIG.frameGenCount.get();
        } catch (Throwable ignored) {
            return 2;
        }
    }

    public static boolean frameInterpolation() {
        try {
            return CONFIG.frameInterpolation.get();
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static boolean cubeFaceCulling() {
        try {
            return CONFIG.cubeFaceCulling.get();
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static final class Config {
        public final ForgeConfigSpec.BooleanValue cullOccludedBlockEntities;
        public final ForgeConfigSpec.DoubleValue maxBlockEntityDistance;
        public final ForgeConfigSpec.BooleanValue lodBillboard;
        public final ForgeConfigSpec.DoubleValue lodDistance;
        public final ForgeConfigSpec.BooleanValue cubeFaceCulling;
        public final ForgeConfigSpec.BooleanValue cullOccludedEntities;
        public final ForgeConfigSpec.BooleanValue frameInterpolation;
        public final ForgeConfigSpec.IntValue frameGenCount;
        public final ForgeConfigSpec.BooleanValue showFrameStats;
        public final ForgeConfigSpec.DoubleValue resolutionScale;

        Config(ForgeConfigSpec.Builder builder) {
            builder.push("blockcull");
            cullOccludedBlockEntities = builder
                    .comment("Skip block entity rendering when a solid block blocks the line from the camera to its center, or when it is further than maxBlockEntityDistance.")
                    .define("cullOccludedBlockEntities", true);
            maxBlockEntityDistance = builder
                    .comment("Block entities further than this (blocks) are not rendered at all.")
                    .defineInRange("maxBlockEntityDistance", 96.0D, 16.0D, 512.0D);
            lodBillboard = builder
                    .comment("For TaCZ decor block entities beyond lodDistance, draw one textured billboard quad instead of the full Bedrock model.")
                    .define("lodBillboard", true);
            lodDistance = builder
                    .comment("Distance (blocks) beyond which TaCZ decor block entities use the billboard LOD.")
                    .defineInRange("lodDistance", 48.0D, 8.0D, 512.0D);
            cubeFaceCulling = builder
                    .comment("Skip cube faces of static Bedrock models that are completely covered by an adjacent cube in the same bone.")
                    .define("cubeFaceCulling", true);
            cullOccludedEntities = builder
                    .comment("Do not render entities whose eye position is blocked by solid blocks from the camera (200 ms per-entity cache).")
                    .define("cullOccludedEntities", true);
            resolutionScale = builder
                    .comment("Internal render resolution scale (0.25-1.0). Below 1.0 the world/GUI render at reduced resolution and are upscaled at present (GGTU classic style).")
                    .defineInRange("resolutionScale", 0.75D, 0.25D, 1.0D);
            showFrameStats = builder
                    .comment("Show the frame generation stats line in the HUD and debug screen.")
                    .define("showFrameStats", true);
            frameGenCount = builder
                    .comment("Number of output frames per real frame (2-6). 2 inserts one blended frame between A and B.")
                    .defineInRange("frameGenCount", 2, 2, 6);
            frameInterpolation = builder
                    .comment("Simple frame generation: after each presented frame, render and present one extra frame at the interpolated partial tick. Doubles GPU cost per game loop.")
                    .define("frameInterpolation", true);
            builder.pop();
        }
    }
}
