package net.messer.remote_controlled.neoforge;

import net.messer.remote_controlled.RemoteControlled;
import net.messer.remote_controlled.client.RemoteControlHud;
import net.messer.remote_controlled.config.RemoteControlledConfig;
import net.messer.remote_controlled.item.ModItems;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@Mod(RemoteControlled.MOD_ID)
public final class RemoteControlledNeoForge {

    public RemoteControlledNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, RemoteControlledConfig.CONFIG);

        RemoteControlled.init();

        modEventBus.addListener(RemoteControlledNeoForge::registerCapabilities);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            RemoteControlHud.init();
        }
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Expose the energy remote to the Forge Energy (FE) ecosystem.
        event.registerItem(Capabilities.EnergyStorage.ITEM,
                (stack, context) -> new RemoteControlEnergyStorage(stack),
                ModItems.ENERGY_REMOTE_CONTROL.get());
    }
}
