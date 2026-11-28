package com.shuuphe.adgmod;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ADGMod implements ModInitializer {
	public static final String MOD_ID = "adg-mod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Hello Everynyan~...");
		ADGMiner.register();
	}

	public static Identifier id(String path) {
		return Identifier.tryParse(MOD_ID + ":" + path);
	}
}
