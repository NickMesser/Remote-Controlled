package net.messer.remote_controlled.item.custom;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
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
 * Immutable view of the block a remote is bound to. Items are singletons shared by every
 * stack on both sides, so binding state must never live on the item instance itself.
 *
 * Since 1.20.5 item NBT lives in the CUSTOM_DATA component. Vanilla migrates the old item
 * "tag" NBT into that component on world upgrade, so bindings from 1.20.1 keep working.
 */
public record RemoteTarget(BlockPos pos, RegistryKey<World> worldKey, Block block) {

    private static final String POS_KEY = "pos";
    private static final String WORLD_KEY = "world";
    private static final String BLOCK_KEY = "block";

    /** Reads the bound block from the stack without ever attaching data to it. */
    @Nullable
    public static RemoteTarget fromStack(ItemStack stack) {
        NbtComponent data = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (data == null)
            return null;

        NbtCompound nbt = data.copyNbt();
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

    public static void write(ItemStack stack, BlockPos pos, World world, BlockState state) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> {
            nbt.putLong(POS_KEY, pos.asLong());
            nbt.putString(WORLD_KEY, world.getRegistryKey().getValue().toString());
            nbt.putString(BLOCK_KEY, Registries.BLOCK.getId(state.getBlock()).toString());
        });
    }

    /** Removes the binding, dropping the component entirely if nothing else (e.g. stored energy) is in it. */
    public static void clear(ItemStack stack) {
        NbtComponent data = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (data == null)
            return;
        NbtCompound nbt = data.copyNbt();
        nbt.remove(POS_KEY);
        nbt.remove(WORLD_KEY);
        nbt.remove(BLOCK_KEY);
        if (nbt.isEmpty())
            stack.remove(DataComponentTypes.CUSTOM_DATA);
        else
            stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }
}
