package net.messer.remote_controlled;

import net.messer.remote_controlled.item.ModItems;
import net.messer.remote_controlled.network.ModNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RemoteControlled {

	public static final String MOD_ID = "remote_controlled";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** Common initialization, called from each loader's entrypoint. Config registration is loader-specific. */
	public static void init() {
		ModItems.register();
		ModNetworking.init();
		LOGGER.info("Remote Controlled initialized");
	}
}
