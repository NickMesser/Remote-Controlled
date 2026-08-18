package net.messer.remote_controlled.item.custom;

import net.messer.remote_controlled.config.RemoteControlledConfig;
import net.messer.remote_controlled.util.ModAdvancements;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;

/**
 * Use while holding a remote in the other hand to add a binding channel to it.
 * Sneak + scroll on an upgraded remote cycles between its channels.
 */
public class ChannelUpgrade extends Item {

    public ChannelUpgrade(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        var upgradeStack = user.getStackInHand(hand);
        var otherHand = hand == Hand.MAIN_HAND ? Hand.OFF_HAND : Hand.MAIN_HAND;
        var remoteStack = user.getStackInHand(otherHand);

        if (!(remoteStack.getItem() instanceof AbstractRemoteControl))
            return TypedActionResult.pass(upgradeStack);

        if (world.isClient)
            return TypedActionResult.success(upgradeStack);

        int maxChannels = RemoteControlledConfig.GENERAL_CONFIG.MAX_CHANNELS.get();
        if (!RemoteBindings.addChannel(remoteStack, maxChannels)) {
            user.sendMessage(Text.translatable("message.remote_controlled.max_channels"), true);
            world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(), SoundCategory.PLAYERS, 0.6f, 0.6f);
            return TypedActionResult.fail(upgradeStack);
        }

        if (!user.isCreative())
            upgradeStack.decrement(1);

        user.sendMessage(Text.translatable("message.remote_controlled.channel_added",
                RemoteBindings.getChannelCount(remoteStack)), true);
        world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.5f, 1.8f);
        ModAdvancements.grant(user, ModAdvancements.CHANNEL_UPGRADE);

        return TypedActionResult.success(upgradeStack);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.remote_controlled.channel_upgrade").formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("tooltip.remote_controlled.channel_upgrade_scroll").formatted(Formatting.GRAY));
        super.appendTooltip(stack, context, tooltip, type);
    }
}
