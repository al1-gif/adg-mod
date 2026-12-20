package com.shuuphe.adgmod.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import com.shuuphe.adgmod.ADGMod;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ADGModConfig {

    public enum SneakMode {
        SNEAK_DISABLE,
        SNEAK_ENABLE,
        IGNORE
    }
    public enum BreakMode {
        INSTANTANEOUS,
        CASCADE
    }
    public BreakMode breakMode = BreakMode.INSTANTANEOUS;

    public enum MaxSizeAction {
        ABORT,
        CUT
    }
    public MaxSizeAction maxSizeAction = MaxSizeAction.ABORT;

    public enum AdjacentStopMode {
        STOP_ALL,
        STOP_BRANCH
    }
    public AdjacentStopMode adjacentStopMode = AdjacentStopMode.STOP_ALL;
    public List<String> adjacentBlocksAllowed = new ArrayList<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve(ADGMod.MOD_ID + ".json");
    private static ADGModConfig INSTANCE;

    public SneakMode sneakMode = SneakMode.SNEAK_ENABLE;
    public boolean breakInCreative = false;
    public boolean lootInCreative = true;

    public int maxScanSize = 500;
    public int minSize = 0;
    public int maxSize = 100;

    public List<String> extraVeinBlocks = new ArrayList<>();

    public double durabilityPerBlock = 1.0;
    public boolean preserveToolFromBreaking = true;

    public static ADGModConfig get() {
        if (INSTANCE == null) {
            INSTANCE = load();
        }
        return INSTANCE;
    }

    private static ADGModConfig load() {
        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                ADGModConfig loaded = GSON.fromJson(reader, ADGModConfig.class);
                if (loaded != null) {
                    return loaded;
                }
            } catch (IOException e) {
                ADGMod.LOGGER.error("Failed to load adg-mod config, using defaults", e);
            }
        }
        return new ADGModConfig();
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            ADGMod.LOGGER.error("Failed to save adg-mod config", e);
        }
    }
}