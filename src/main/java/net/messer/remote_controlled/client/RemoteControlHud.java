package net.messer.remote_controlled.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.messer.remote_controlled.item.custom.AbstractRemoteControl;
import net.messer.remote_controlled.item.custom.RemoteTarget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;

public class RemoteControlHud implements ClientModInitializer, HudRenderCallback {

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register(this);
    }

    @Override
    public void onHudRender(DrawContext drawContext, float tickDelta) {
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
        Text label = Text.translatable("hud.remote_controlled.controlling");
        drawContext.drawTextWithShadow(textRenderer, label, 10, 10, 0xFFFFFFFF);
        drawContext.drawItem(new ItemStack(target.block().asItem()), 10 + textRenderer.getWidth(label) + 4, 5);
    }
}
