package net.messer.remote_controlled;

import fuzs.forgeconfigapiport.api.config.v2.ForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.messer.remote_controlled.config.RemoteControlledConfig;
import net.messer.remote_controlled.item.ModItems;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RemoteControlled implements ModInitializer {

	public static final String MOD_ID = "remote_controlled";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ForgeConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.COMMON, RemoteControlledConfig.CONFIG);
		ModItems.registerModItems();
		LOGGER.info("Remote Controlled initialized");
	}
}
