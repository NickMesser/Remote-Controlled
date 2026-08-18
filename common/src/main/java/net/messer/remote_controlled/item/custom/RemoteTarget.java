package net.messer.remote_controlled.item.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

/**
 * Immutable view of one block a remote is bound to. Items are singletons shared by every
 * stack on both sides, so binding state must never live on the item instance itself.
 *
 * Storage lives in the CUSTOM_DATA component, managed by {@link RemoteBindings}.
 */
public record RemoteTarget(BlockPos pos, RegistryKey<World> worldKey, Block block) {

    static final String POS_KEY = "pos";
    static final String WORLD_KEY = "world";
    static final String BLOCK_KEY = "block";

    public static RemoteTarget of(BlockPos pos, World world, BlockState state) {
        return new RemoteTarget(pos.toImmutable(), world.getRegistryKey(), state.getBlock());
    }

    /** Reads the remote's currently active binding, or null if that channel is unbound. */
    @Nullable
    public static RemoteTarget fromStack(ItemStack stack) {
        return RemoteBindings.getActiveTarget(stack);
    }

    @Nullable
    static RemoteTarget fromNbt(NbtCompound nbt) {
        if (!nbt.contains(POS_KEY) || !nbt.contains(WORLD_KEY) || !nbt.contains(BLOCK_KEY))
            return null;

        Identifier worldId = Identifier.tryParse(nbt.getString(WORLD_KEY));
        Identifier blockId = Identifier.tryParse(nbt.getString(BLOCK_KEY));
        if (worldId == null || blockId == null)
            return null;

        return Registries.BLOCK.getOrEmpty(blockId)
                .map(block -> new RemoteTarget(
                        BlockPos.fromLong(nbt.getLong(POS_KEY)),
                        RegistryKey.of(RegistryKeys.WORLD, worldId),
                        block))
                .orElse(null);
    }

    NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        nbt.putLong(POS_KEY, pos.asLong());
        nbt.putString(WORLD_KEY, worldKey.getValue().toString());
        nbt.putString(BLOCK_KEY, Registries.BLOCK.getId(block).toString());
        return nbt;
    }
}
