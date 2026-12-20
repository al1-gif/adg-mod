package com.shuuphe.adgmod;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

import com.shuuphe.adgmod.config.ADGModConfig;

@Mod(ADGMod.MOD_ID)
public class ADGMod {
    public static final String MOD_ID = "adgmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ADGMod(ModContainer container) {
        LOGGER.info("Hello Everynyan~...");
        container.registerConfig(ModConfig.Type.LOCAL, ADGModConfig.SPEC);
    }

    public static Identifier id(String path) {
        return Identifier.tryParse(MOD_ID + ":" + path);
    }
}