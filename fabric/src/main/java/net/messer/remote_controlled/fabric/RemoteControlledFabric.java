package net.messer.remote_controlled.fabric;

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.messer.remote_controlled.RemoteControlled;
import net.messer.remote_controlled.config.RemoteControlledConfig;
import net.messer.remote_controlled.item.ModItems;
import net.neoforged.fml.config.ModConfig;
import team.reborn.energy.api.EnergyStorage;

public final class RemoteControlledFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        NeoForgeConfigRegistry.INSTANCE.register(RemoteControlled.MOD_ID, ModConfig.Type.COMMON, RemoteControlledConfig.CONFIG);

        RemoteControlled.init();

        // Expose the energy remote to the Team Reborn Energy ecosystem (chargers etc.).
        EnergyStorage.ITEM.registerForItems(
                (stack, context) -> new RemoteControlEnergyStorage(context),
                ModItems.ENERGY_REMOTE_CONTROL.get());
    }
}
