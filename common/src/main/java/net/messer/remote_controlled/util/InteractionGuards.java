package net.messer.remote_controlled.util;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;

/**
 * Lets claim/protection mods veto remote interactions. Each loader module installs a guard
 * that fires its native block-interaction event (UseBlockCallback on Fabric,
 * PlayerInteractEvent.RightClickBlock on NeoForge) so protection mods see the interaction
 * exactly as if the player had clicked the block.
 */
public final class InteractionGuards {

    @FunctionalInterface
    public interface Guard {
        boolean canInteract(ServerPlayerEntity player, ServerWorld world, BlockPos pos, BlockHitResult hit);
    }

    private static Guard loaderGuard = (player, world, pos, hit) -> true;

    private InteractionGuards() {
    }

    public static void setLoaderGuard(Guard guard) {
        loaderGuard = guard;
    }

    public static boolean canInteract(ServerPlayerEntity player, ServerWorld world, BlockPos pos, BlockHitResult hit) {
        if (!world.canPlayerModifyAt(player, pos))
            return false; // vanilla spawn protection / world border / adventure rules
        return loaderGuard.canInteract(player, world, pos, hit);
    }
}
