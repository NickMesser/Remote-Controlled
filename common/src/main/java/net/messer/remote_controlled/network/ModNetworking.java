package net.messer.remote_controlled.network;

import dev.architectury.networking.NetworkManager;
import net.messer.remote_controlled.item.custom.AbstractRemoteControl;
import net.messer.remote_controlled.item.custom.RemoteBindings;
import net.messer.remote_controlled.item.custom.RemoteTarget;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

public final class ModNetworking {

    private ModNetworking() {
    }

    /** Called from common init on both sides - registering the C2S receiver also registers the payload type. */
    public static void init() {
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, CycleChannelPayload.ID, CycleChannelPayload.CODEC,
                (payload, context) -> context.queue(() -> {
                    if (!(context.getPlayer() instanceof ServerPlayerEntity player))
                        return;

                    ItemStack remote = findHeldRemote(player);
                    if (remote.isEmpty() || RemoteBindings.getChannelCount(remote) <= 1)
                        return;

                    int direction = payload.direction() >= 0 ? 1 : -1;
                    int channel = RemoteBindings.cycleChannel(remote, direction);

                    RemoteTarget target = RemoteBindings.getActiveTarget(remote);
                    Text boundTo = target == null
                            ? Text.translatable("message.remote_controlled.channel_empty")
                            : target.block().getName();
                    player.sendMessage(Text.translatable("message.remote_controlled.channel",
                            channel + 1, RemoteBindings.getChannelCount(remote), boundTo), true);
                    player.getWorld().playSound(null, player.getBlockPos(),
                            SoundEvents.UI_BUTTON_CLICK.value(), SoundCategory.PLAYERS, 0.25f, 1.6f);
                }));
    }

    public static ItemStack findHeldRemote(PlayerEntity player) {
        if (player.getMainHandStack().getItem() instanceof AbstractRemoteControl)
            return player.getMainHandStack();
        if (player.getOffHandStack().getItem() instanceof AbstractRemoteControl)
            return player.getOffHandStack();
        return ItemStack.EMPTY;
    }
}
