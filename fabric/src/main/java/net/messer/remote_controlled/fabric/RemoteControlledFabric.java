package net.messer.remote_controlled.fabric;

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.messer.remote_controlled.RemoteControlled;
import net.messer.remote_controlled.config.RemoteControlledConfig;
import net.messer.remote_controlled.item.ModItems;
import net.messer.remote_controlled.util.InteractionGuards;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.neoforged.fml.config.ModConfig;
import team.reborn.energy.api.EnergyStorage;

public final class RemoteControlledFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        NeoForgeConfigRegistry.INSTANCE.register(RemoteControlled.MOD_ID, ModConfig.Type.COMMON, RemoteControlledConfig.CONFIG);

        RemoteControlled.init();

        // Let claim/protection mods veto remote interactions through the normal Fabric event.
        InteractionGuards.setLoaderGuard((player, world, pos, hit) ->
                UseBlockCallback.EVENT.invoker().interact(player, world, Hand.MAIN_HAND, hit) != ActionResult.FAIL);

        // Expose the energy remote to the Team Reborn Energy ecosystem (chargers etc.).
        EnergyStorage.ITEM.registerForItems(
                (stack, context) -> new RemoteControlEnergyStorage(context),
                ModItems.ENERGY_REMOTE_CONTROL.get());
    }
}
