package net.messer.remote_controlled.client;

import dev.architectury.event.events.client.ClientGuiEvent;
import net.messer.remote_controlled.item.custom.AbstractRemoteControl;
import net.messer.remote_controlled.item.custom.RemoteBindings;
import net.messer.remote_controlled.item.custom.RemoteTarget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

/** Client-only. Registered from each loader's client entrypoint via {@link #init()}. */
public class RemoteControlHud {

    public static void init() {
        ClientGuiEvent.RENDER_HUD.register(RemoteControlHud::render);
    }

    private static void render(DrawContext drawContext, RenderTickCounter tickCounter) {
        var player = MinecraftClient.getInstance().player;
        if (player == null)
            return;

        var remoteStack = player.getMainHandStack();
        if (!(remoteStack.getItem() instanceof AbstractRemoteControl))
            remoteStack = player.getOffHandStack();
        if (!(remoteStack.getItem() instanceof AbstractRemoteControl))
            return;

        RemoteTarget target = RemoteTarget.fromStack(remoteStack);
        if (target == null)
            return;

        var textRenderer = MinecraftClient.getInstance().textRenderer;
        int channels = RemoteBindings.getChannelCount(remoteStack);
        Text label = channels > 1
                ? Text.translatable("hud.remote_controlled.controlling_channel",
                        RemoteBindings.getActiveChannel(remoteStack) + 1, channels)
                : Text.translatable("hud.remote_controlled.controlling");
        drawContext.drawTextWithShadow(textRenderer, label, 10, 10, 0xFFFFFFFF);
        drawContext.drawItem(new ItemStack(target.block().asItem()), 10 + textRenderer.getWidth(label) + 4, 5);
    }
}
