package net.messer.remote_controlled.neoforge;

import net.messer.remote_controlled.item.custom.EnergyRemoteControl;
import net.minecraft.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Bridges the energy remote's component-stored energy into the Forge Energy (FE) API.
 * The energy value itself is managed in common code ({@link EnergyRemoteControl}).
 */
public class RemoteControlEnergyStorage implements IEnergyStorage {

    private final ItemStack stack;

    public RemoteControlEnergyStorage(ItemStack stack) {
        this.stack = stack;
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        long stored = EnergyRemoteControl.getStoredEnergy(stack);
        long received = Math.min(Math.min(maxReceive, EnergyRemoteControl.getMaxIo()),
                EnergyRemoteControl.getCapacity() - stored);
        if (received <= 0)
            return 0;
        if (!simulate)
            EnergyRemoteControl.setStoredEnergy(stack, stored + received);
        return (int) received;
    }

    @Override
    public int extractEnergy(int maxExtract, boolean simulate) {
        long stored = EnergyRemoteControl.getStoredEnergy(stack);
        long extracted = Math.min(Math.min(maxExtract, EnergyRemoteControl.getMaxIo()), stored);
        if (extracted <= 0)
            return 0;
        if (!simulate)
            EnergyRemoteControl.setStoredEnergy(stack, stored - extracted);
        return (int) extracted;
    }

    @Override
    public int getEnergyStored() {
        return (int) Math.min(Integer.MAX_VALUE, EnergyRemoteControl.getStoredEnergy(stack));
    }

    @Override
    public int getMaxEnergyStored() {
        return (int) Math.min(Integer.MAX_VALUE, EnergyRemoteControl.getCapacity());
    }

    @Override
    public boolean canExtract() {
        return true;
    }

    @Override
    public boolean canReceive() {
        return true;
    }
}
