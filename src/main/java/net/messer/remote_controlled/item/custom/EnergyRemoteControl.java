package net.messer.remote_controlled.item.custom;

import net.messer.remote_controlled.config.RemoteControlledConfig;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import team.reborn.energy.api.base.SimpleEnergyItem;

import java.util.List;

public class EnergyRemoteControl extends AbstractRemoteControl implements SimpleEnergyItem {

    public EnergyRemoteControl(Settings settings) {
        super(settings);
    }

    private static RemoteControlledConfig.EnergyRemoteConfig config() {
        return RemoteControlledConfig.ENERGY_REMOTE_CONFIG;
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
    public long getEnergyCapacity(ItemStack stack) {
        return config().ENERGY_REMOTE_CAPACITY.get();
    }

    @Override
    public long getEnergyMaxInput(ItemStack stack) {
        return config().ENERGY_MAX_IO.get();
    }

    @Override
    public long getEnergyMaxOutput(ItemStack stack) {
        return config().ENERGY_MAX_IO.get();
    }

    @Override
    public boolean isItemBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getItemBarStep(ItemStack stack) {
        return (int) Math.round((double) getStoredEnergy(stack) / (double) getEnergyCapacity(stack) * 13d);
    }

    @Override
    public int getItemBarColor(ItemStack stack) {
        return 0x00FF00;
    }
}
