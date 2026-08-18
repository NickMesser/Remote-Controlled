package net.messer.remote_controlled.client;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientRawInputEvent;
import dev.architectury.networking.NetworkManager;
import net.messer.remote_controlled.item.custom.RemoteBindings;
import net.messer.remote_controlled.network.CycleChannelPayload;
import net.messer.remote_controlled.network.ModNetworking;
import net.minecraft.item.ItemStack;

/** Client-only. Sneak + scroll while holding an upgraded remote cycles its binding channel. */
public final class ChannelScrollHandler {

    private ChannelScrollHandler() {
    }

    public static void init() {
        ClientRawInputEvent.MOUSE_SCROLLED.register((client, amountX, amountY) -> {
            if (client.player == null || client.currentScreen != null || amountY == 0)
                return EventResult.pass();
            if (!client.player.isSneaking())
                return EventResult.pass();

            ItemStack remote = ModNetworking.findHeldRemote(client.player);
            if (remote.isEmpty() || RemoteBindings.getChannelCount(remote) <= 1)
                return EventResult.pass();

            NetworkManager.sendToServer(new CycleChannelPayload(amountY > 0 ? 1 : -1));
            return EventResult.interruptFalse(); // swallow the hotbar slot scroll
        });
    }
}
