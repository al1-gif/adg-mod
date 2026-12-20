package com.shuuphe.adgmod.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;

import java.util.List;

public class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            ADGModConfig config = ADGModConfig.get();

            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Component.translatable("config.adg-mod.title"))
                    .setSavingRunnable(config::save);

            ConfigEntryBuilder entryBuilder = builder.entryBuilder();

            ConfigCategory general = builder.getOrCreateCategory(Component.translatable("category.adg-mod.general"));

            general.addEntry(entryBuilder.startEnumSelector(
                            Component.translatable("option.adg-mod.sneak_mode"),
                            ADGModConfig.SneakMode.class, config.sneakMode)
                    .setDefaultValue(ADGModConfig.SneakMode.SNEAK_ENABLE)
                    .setTooltip(Component.translatable("option.adg-mod.sneak_mode.tooltip"))
                    .setSaveConsumer(newValue -> config.sneakMode = newValue)
                    .build());

            general.addEntry(entryBuilder.startBooleanToggle(
                            Component.translatable("option.adg-mod.break_in_creative"), config.breakInCreative)
                    .setDefaultValue(false)
                    .setTooltip(Component.translatable("option.adg-mod.break_in_creative.tooltip"))
                    .setSaveConsumer(newValue -> config.breakInCreative = newValue)
                    .build());

            general.addEntry(entryBuilder.startBooleanToggle(
                            Component.translatable("option.adg-mod.loot_in_creative"), config.lootInCreative)
                    .setDefaultValue(true)
                    .setTooltip(Component.translatable("option.adg-mod.loot_in_creative.tooltip"))
                    .setSaveConsumer(newValue -> config.lootInCreative = newValue)
                    .build());

            general.addEntry(entryBuilder.startDoubleField(
                            Component.translatable("option.adg-mod.durability_per_block"), config.durabilityPerBlock)
                    .setDefaultValue(1.0)
                    .setMin(0.0)
                    .setTooltip(Component.translatable("option.adg-mod.durability_per_block.tooltip"))
                    .setSaveConsumer(newValue -> config.durabilityPerBlock = newValue)
                    .build());

            general.addEntry(entryBuilder.startBooleanToggle(
                            Component.translatable("option.adg-mod.preserve_tool_from_breaking"), config.preserveToolFromBreaking)
                    .setDefaultValue(true)
                    .setTooltip(Component.translatable("option.adg-mod.preserve_tool_from_breaking.tooltip"))
                    .setSaveConsumer(newValue -> config.preserveToolFromBreaking = newValue)
                    .build());

            ConfigCategory blocks = builder.getOrCreateCategory(Component.translatable("category.adg-mod.adg_blocks"));

            blocks.addEntry(entryBuilder.startEnumSelector(
                            Component.translatable("option.adg-mod.break_mode"),
                            ADGModConfig.BreakMode.class, config.breakMode)
                    .setDefaultValue(ADGModConfig.BreakMode.INSTANTANEOUS)
                    .setTooltip(Component.translatable("option.adg-mod.break_mode.tooltip"))
                    .setSaveConsumer(newValue -> config.breakMode = newValue)
                    .build());

            blocks.addEntry(entryBuilder.startIntField(
                            Component.translatable("option.adg-mod.max_scan_size"), config.maxScanSize)
                    .setDefaultValue(500)
                    .setMin(1)
                    .setTooltip(Component.translatable("option.adg-mod.max_scan_size.tooltip"))
                    .setSaveConsumer(newValue -> config.maxScanSize = newValue)
                    .build());

            blocks.addEntry(entryBuilder.startIntField(
                            Component.translatable("option.adg-mod.min_size"), config.minSize)
                    .setDefaultValue(0)
                    .setMin(0)
                    .setTooltip(Component.translatable("option.adg-mod.min_size.tooltip"))
                    .setSaveConsumer(newValue -> config.minSize = newValue)
                    .build());

            blocks.addEntry(entryBuilder.startIntField(
                            Component.translatable("option.adg-mod.max_size"), config.maxSize)
                    .setDefaultValue(100)
                    .setMin(1)
                    .setTooltip(Component.translatable("option.adg-mod.max_size.tooltip"))
                    .setSaveConsumer(newValue -> config.maxSize = newValue)
                    .build());

            blocks.addEntry(entryBuilder.startEnumSelector(
                            Component.translatable("option.adg-mod.max_size_action"),
                            ADGModConfig.MaxSizeAction.class, config.maxSizeAction)
                    .setDefaultValue(ADGModConfig.MaxSizeAction.ABORT)
                    .setTooltip(Component.translatable("option.adg-mod.max_size_action.tooltip"))
                    .setSaveConsumer(newValue -> config.maxSizeAction = newValue)
                    .build());

            blocks.addEntry(entryBuilder.startStrList(
                            Component.translatable("option.adg-mod.adjacent_blocks_allowed"), config.adjacentBlocksAllowed)
                    .setDefaultValue(List.of())
                    .setTooltip(Component.translatable("option.adg-mod.adjacent_blocks_allowed.tooltip"))
                    .setSaveConsumer(newValue -> config.adjacentBlocksAllowed = newValue)
                    .build());

            blocks.addEntry(entryBuilder.startEnumSelector(
                            Component.translatable("option.adg-mod.adjacent_stop_mode"),
                            ADGModConfig.AdjacentStopMode.class, config.adjacentStopMode)
                    .setDefaultValue(ADGModConfig.AdjacentStopMode.STOP_ALL)
                    .setTooltip(Component.translatable("option.adg-mod.adjacent_stop_mode.tooltip"))
                    .setSaveConsumer(newValue -> config.adjacentStopMode = newValue)
                    .build());

            blocks.addEntry(entryBuilder.startStrList(
                            Component.translatable("option.adg-mod.extra_vein_blocks"), config.extraVeinBlocks)
                    .setDefaultValue(List.of())
                    .setTooltip(Component.translatable("option.adg-mod.extra_vein_blocks.tooltip"))
                    .setSaveConsumer(newValue -> config.extraVeinBlocks = newValue)
                    .build());

            return builder.build();
        };
    }
}