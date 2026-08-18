package net.messer.remote_controlled.item.custom;

import net.messer.remote_controlled.config.RemoteControlledConfig;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

/**
 * Energy is stored as a long under the "energy" key in the CUSTOM_DATA component, managed
 * here in common code. Loader-specific adapters expose it to each energy ecosystem
 * (Team Reborn Energy on Fabric, Forge Energy capabilities on NeoForge).
 */
public class EnergyRemoteControl extends AbstractRemoteControl {

    public static final String ENERGY_KEY = "energy";

    public EnergyRemoteControl(Settings settings) {
        super(settings);
    }

    private static RemoteControlledConfig.EnergyRemoteConfig config() {
        return RemoteControlledConfig.ENERGY_REMOTE_CONFIG;
    }

    public static long getStoredEnergy(ItemStack stack) {
        NbtComponent data = stack.get(DataComponentTypes.CUSTOM_DATA);
        return data == null ? 0L : data.copyNbt().getLong(ENERGY_KEY);
    }

    public static void setStoredEnergy(ItemStack stack, long amount) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putLong(ENERGY_KEY, amount));
    }

    public static boolean tryUseEnergy(ItemStack stack, long amount) {
        long stored = getStoredEnergy(stack);
        if (stored < amount)
            return false;
        setStoredEnergy(stack, stored - amount);
        return true;
    }

    public static long getCapacity() {
        return config().ENERGY_REMOTE_CAPACITY.get();
    }

    public static long getMaxIo() {
        return config().ENERGY_MAX_IO.get();
    }

    @Override
    protected List<? extends String> getBlockBlacklist() {
        return config().BLOCK_BLACKLIST.get();
    }

    @Override
    protected int getRange() {
        return config().RANGE_OF_REMOTE.get();
    }

    @Override
    protected boolean canAffordUse(PlayerEntity user, ItemStack stack) {
        if (getStoredEnergy(stack) >= config().ENERGY_PER_USE.get())
            return true;
        sendMessage(user, Text.translatable("message.remote_controlled.not_enough_energy"));
        return false;
    }

    @Override
    protected void payForUse(PlayerEntity user, ItemStack stack) {
        tryUseEnergy(stack, config().ENERGY_PER_USE.get());
    }

    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getItemBarStep(ItemStack stack) {
        return (int) Math.round((double) getStoredEnergy(stack) / (double) getCapacity() * 13d);
    }

    @Override
    public int getItemBarColor(ItemStack stack) {
        return 0x00FF00;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.remote_controlled.energy",
                String.format("%,d", getStoredEnergy(stack)),
                String.format("%,d", getCapacity())).formatted(Formatting.GRAY));
        super.appendTooltip(stack, context, tooltip, type);
    }
}
