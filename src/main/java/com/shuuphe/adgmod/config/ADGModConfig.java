package com.shuuphe.adgmod.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class ADGModConfig {

    private ADGModConfig() {
    }

    public enum SneakMode {
        SNEAK_DISABLE,
        SNEAK_ENABLE,
        IGNORE
    }

    public enum BreakMode {
        INSTANTANEOUS,
        CASCADE
    }

    public enum MaxSizeAction {
        ABORT,
        CUT
    }

    public enum AdjacentStopMode {
        STOP_ALL,
        STOP_BRANCH
    }

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.EnumValue<SneakMode> SNEAK_MODE;
    public static final ModConfigSpec.BooleanValue BREAK_IN_CREATIVE;
    public static final ModConfigSpec.BooleanValue LOOT_IN_CREATIVE;
    public static final ModConfigSpec.DoubleValue DURABILITY_PER_BLOCK;
    public static final ModConfigSpec.BooleanValue PRESERVE_TOOL_FROM_BREAKING;

    public static final ModConfigSpec.EnumValue<BreakMode> BREAK_MODE;
    public static final ModConfigSpec.IntValue MAX_SCAN_SIZE;
    public static final ModConfigSpec.IntValue MIN_SIZE;
    public static final ModConfigSpec.IntValue MAX_SIZE;
    public static final ModConfigSpec.EnumValue<MaxSizeAction> MAX_SIZE_ACTION;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> ADJACENT_BLOCKS_ALLOWED;
    public static final ModConfigSpec.EnumValue<AdjacentStopMode> ADJACENT_STOP_MODE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXTRA_VEIN_BLOCKS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        SNEAK_MODE = b
                .comment("Defines what happens when sneaking.",
                        "SNEAK_DISABLE: Sneaking will disable the mod",
                        "SNEAK_ENABLE: Sneaking will enable the mod",
                        "IGNORE: Mod will always be activated")
                .translation("adgmod.configuration.sneakMode")
                .defineEnum("sneakMode", SneakMode.SNEAK_ENABLE);

        BREAK_IN_CREATIVE = b
                .comment("Allow the vein-mining mechanic to trigger while in Creative mode")
                .translation("adgmod.configuration.breakInCreative")
                .define("breakInCreative", false);

        LOOT_IN_CREATIVE = b
                .comment("Drop block loot from vein-mined blocks while in Creative mode")
                .translation("adgmod.configuration.lootInCreative")
                .define("lootInCreative", true);

        DURABILITY_PER_BLOCK = b
                .comment("How much durability each block of the vein costs your tool.",
                        "1.0 is the same as vanilla (1 per block)",
                        "0.5 means every block has a 50% chance to cost 1",
                        "2.0 costs 2 per block",
                        "0 means the vein costs no durability")
                .translation("adgmod.configuration.durabilityPerBlock")
                .defineInRange("durabilityPerBlock", 1.0, 0.0, Double.MAX_VALUE);

        PRESERVE_TOOL_FROM_BREAKING = b
                .comment("Stops the vein mining when your tool is on its last durability point, so mining a vein can't break your tool.")
                .translation("adgmod.configuration.preserveToolFromBreaking")
                .define("preserveToolFromBreaking", true);

        BREAK_MODE = b
                .comment("How the block-vein is mined.",
                        "INSTANTANEOUS: Breaks the whole connected block-vein at once (up to Max size)",
                        "CASCADE: Breaks one block, pulling the farthest connected block into its place so you can keep mining without moving")
                .translation("adgmod.configuration.breakMode")
                .defineEnum("breakMode", BreakMode.INSTANTANEOUS);

        MAX_SCAN_SIZE = b
                .comment("The maximum number of connected blocks the mod will search through and mine in a single block-vein. Higher values impact performance more.")
                .translation("adgmod.configuration.maxScanSize")
                .defineInRange("maxScanSize", 500, 1, Integer.MAX_VALUE);

        MIN_SIZE = b
                .comment("The minimum size of a block-vein. If there are fewer blocks than this value, the vein will be skipped by the mod.")
                .translation("adgmod.configuration.minSize")
                .defineInRange("minSize", 0, 0, Integer.MAX_VALUE);

        MAX_SIZE = b
                .comment("The maximum size of a block-vein. What happens when a vein is bigger than this depends on Max size action.")
                .translation("adgmod.configuration.maxSize")
                .defineInRange("maxSize", 100, 1, Integer.MAX_VALUE);

        MAX_SIZE_ACTION = b
                .comment("What to do when the max size of a block-vein is reached.",
                        "ABORT: Block-Vein won't be mined.",
                        "CUT: Block-Vein will still be mined, leaving some of it untouched.")
                .translation("adgmod.configuration.maxSizeAction")
                .defineEnum("maxSizeAction", MaxSizeAction.ABORT);

        ADJACENT_BLOCKS_ALLOWED = b
                .comment("Block IDs allowed to touch the Block-vein without triggering Adjacent stop mode. Leave empty to disable this check.")
                .translation("adgmod.configuration.adjacentBlocksAllowed")
                .defineListAllowEmpty("adjacentBlocksAllowed", List.of(), () -> "", obj -> obj instanceof String);

        ADJACENT_STOP_MODE = b
                .comment("Defines what happens when an adjacent block that isn't allowed is found.",
                        "STOP_ALL will make it so that the block-vein isn't mined at all.",
                        "STOP_BRANCH will stop the current branch but still mine the rest of the vein up to the adjacent block.")
                .translation("adgmod.configuration.adjacentStopMode")
                .defineEnum("adjacentStopMode", AdjacentStopMode.STOP_ALL);

        EXTRA_VEIN_BLOCKS = b
                .comment("Additional block IDs (e.g. minecraft:deepslate) that trigger vein mining, on top of andesite, diorite and granite which are always included.")
                .translation("adgmod.configuration.extraVeinBlocks")
                .defineListAllowEmpty("extraVeinBlocks", List.of(), () -> "", obj -> obj instanceof String);

        SPEC = b.build();
    }
}