package net.messer.remote_controlled.client;

import net.messer.remote_controlled.item.custom.AbstractRemoteControl;
import net.messer.remote_controlled.item.custom.RemoteTarget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;

/**
 * Client-only. Draws a half-size icon of the bound block in the bottom-right corner of a
 * remote's item icon, so bound remotes are recognizable at a glance in any inventory slot
 * or the hotbar. Invoked from the DrawContext mixin after vanilla draws the slot overlays.
 */
public final class BoundBlockOverlay {

    private BoundBlockOverlay() {
    }

    public static void render(DrawContext context, ItemStack stack, int x, int y) {
        if (!(stack.getItem() instanceof AbstractRemoteControl))
            return;

        RemoteTarget target = RemoteTarget.fromStack(stack);
        if (target == null)
            return;

        ItemStack miniature = new ItemStack(target.block().asItem());
        if (miniature.isEmpty())
            return;

        MatrixStack matrices = context.getMatrices();
        matrices.push();
        // Bottom-right quadrant of the 16x16 slot, above the item and its bars (z 200).
        matrices.translate(x + 8f, y + 8f, 200f);
        matrices.scale(0.5f, 0.5f, 0.5f);
        context.drawItem(miniature, 0, 0);
        matrices.pop();
    }
}
