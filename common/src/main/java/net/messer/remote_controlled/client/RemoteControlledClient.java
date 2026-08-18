package net.messer.remote_controlled.client;

/** Client-only common init, called from each loader's client entrypoint. */
public final class RemoteControlledClient {

    private RemoteControlledClient() {
    }

    public static void init() {
        RemoteControlHud.init();
        ChannelScrollHandler.init();
    }
}
