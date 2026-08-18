package net.messer.remote_controlled.fabric;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.messer.remote_controlled.item.custom.EnergyRemoteControl;
import net.minecraft.item.ItemStack;
import team.reborn.energy.api.EnergyStorage;

/**
 * Bridges the energy remote's component-stored energy into the Team Reborn Energy API.
 * The energy value itself is managed in common code ({@link EnergyRemoteControl}).
 */
public class RemoteControlEnergyStorage implements EnergyStorage {

    private final ContainerItemContext context;

    public RemoteControlEnergyStorage(ContainerItemContext context) {
        this.context = context;
    }

    private ItemStack currentStack() {
        return context.getItemVariant().toStack();
    }

    @Override
    public boolean supportsInsertion() {
        return true;
    }

    @Override
    public long insert(long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notNegative(maxAmount);
        ItemStack stack = currentStack();
        if (!(stack.getItem() instanceof EnergyRemoteControl))
            return 0;

        long stored = EnergyRemoteControl.getStoredEnergy(stack);
        long inserted = Math.min(Math.min(maxAmount, EnergyRemoteControl.getMaxIo()),
                EnergyRemoteControl.getCapacity() - stored);
        if (inserted <= 0)
            return 0;

        EnergyRemoteControl.setStoredEnergy(stack, stored + inserted);
        if (context.exchange(ItemVariant.of(stack), 1, transaction) == 1)
            return inserted;
        return 0;
    }

    @Override
    public boolean supportsExtraction() {
        return true;
    }

    @Override
    public long extract(long maxAmount, TransactionContext transaction) {
        StoragePreconditions.notNegative(maxAmount);
        ItemStack stack = currentStack();
        if (!(stack.getItem() instanceof EnergyRemoteControl))
            return 0;

        long stored = EnergyRemoteControl.getStoredEnergy(stack);
        long extracted = Math.min(Math.min(maxAmount, EnergyRemoteControl.getMaxIo()), stored);
        if (extracted <= 0)
            return 0;

        EnergyRemoteControl.setStoredEnergy(stack, stored - extracted);
        if (context.exchange(ItemVariant.of(stack), 1, transaction) == 1)
            return extracted;
        return 0;
    }

    @Override
    public long getAmount() {
        return EnergyRemoteControl.getStoredEnergy(currentStack());
    }

    @Override
    public long getCapacity() {
        return EnergyRemoteControl.getCapacity();
    }
}
