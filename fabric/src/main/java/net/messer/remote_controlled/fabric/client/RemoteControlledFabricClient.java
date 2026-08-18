package net.messer.remote_controlled.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.messer.remote_controlled.client.RemoteControlHud;

public final class RemoteControlledFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        RemoteControlHud.init();
    }
}
