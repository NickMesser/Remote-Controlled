package net.messer.remote_controlled.item.custom;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Manages a remote's binding channels inside the CUSTOM_DATA component:
 * "bindings" (list of binding compounds, one per channel), "active" (selected channel),
 * "channels" (how many channels the remote has; more are added with Channel Upgrades).
 *
 * Remotes from before multi-channel support stored a single binding at the component root;
 * that layout is still read, and migrated into the list on the first write.
 */
public final class RemoteBindings {

    private static final String BINDINGS_KEY = "bindings";
    private static final String ACTIVE_KEY = "active";
    private static final String CHANNELS_KEY = "channels";

    private RemoteBindings() {
    }

    public static int getChannelCount(ItemStack stack) {
        NbtCompound nbt = customData(stack);
        return nbt == null ? 1 : channelsIn(nbt);
    }

    public static int getActiveChannel(ItemStack stack) {
        NbtCompound nbt = customData(stack);
        return nbt == null ? 0 : activeIn(nbt);
    }

    @Nullable
    public static RemoteTarget getActiveTarget(ItemStack stack) {
        NbtCompound nbt = customData(stack);
        if (nbt == null)
            return null;

        if (!nbt.contains(BINDINGS_KEY))
            return RemoteTarget.fromNbt(nbt); // legacy single-binding layout at the component root

        NbtList bindings = nbt.getList(BINDINGS_KEY, NbtElement.COMPOUND_TYPE);
        int active = activeIn(nbt);
        if (active >= bindings.size())
            return null;
        return RemoteTarget.fromNbt(bindings.getCompound(active));
    }

    public static void setActiveBinding(ItemStack stack, RemoteTarget target) {
        edit(stack, nbt -> {
            NbtList bindings = nbt.getList(BINDINGS_KEY, NbtElement.COMPOUND_TYPE);
            int active = activeIn(nbt);
            while (bindings.size() <= active)
                bindings.add(new NbtCompound());
            bindings.set(active, target.toNbt());
            nbt.put(BINDINGS_KEY, bindings);
        });
    }

    public static void clearActiveBinding(ItemStack stack) {
        edit(stack, nbt -> {
            NbtList bindings = nbt.getList(BINDINGS_KEY, NbtElement.COMPOUND_TYPE);
            int active = activeIn(nbt);
            if (active < bindings.size())
                bindings.set(active, new NbtCompound());
            nbt.put(BINDINGS_KEY, bindings);
        });
        cleanup(stack);
    }

    /** Adds one channel, up to maxChannels. Returns false if the remote is already maxed. */
    public static boolean addChannel(ItemStack stack, int maxChannels) {
        if (getChannelCount(stack) >= maxChannels)
            return false;
        edit(stack, nbt -> nbt.putInt(CHANNELS_KEY, channelsIn(nbt) + 1));
        return true;
    }

    /** Moves the active channel by direction (wrapping) and returns the new channel index. */
    public static int cycleChannel(ItemStack stack, int direction) {
        int channels = getChannelCount(stack);
        int next = Math.floorMod(getActiveChannel(stack) + direction, channels);
        edit(stack, nbt -> nbt.putInt(ACTIVE_KEY, next));
        return next;
    }

    @Nullable
    private static NbtCompound customData(ItemStack stack) {
        NbtComponent data = stack.get(DataComponentTypes.CUSTOM_DATA);
        return data == null ? null : data.copyNbt();
    }

    private static int channelsIn(NbtCompound nbt) {
        return Math.max(1, nbt.getInt(CHANNELS_KEY));
    }

    private static int activeIn(NbtCompound nbt) {
        return MathHelper.clamp(nbt.getInt(ACTIVE_KEY), 0, channelsIn(nbt) - 1);
    }

    private static void edit(ItemStack stack, Consumer<NbtCompound> editor) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> {
            migrate(nbt);
            editor.accept(nbt);
        });
    }

    /** Moves a legacy root-level binding into the bindings list. */
    private static void migrate(NbtCompound nbt) {
        if (nbt.contains(BINDINGS_KEY) || !nbt.contains(RemoteTarget.POS_KEY))
            return;
        NbtCompound binding = new NbtCompound();
        binding.putLong(RemoteTarget.POS_KEY, nbt.getLong(RemoteTarget.POS_KEY));
        binding.putString(RemoteTarget.WORLD_KEY, nbt.getString(RemoteTarget.WORLD_KEY));
        binding.putString(RemoteTarget.BLOCK_KEY, nbt.getString(RemoteTarget.BLOCK_KEY));
        nbt.remove(RemoteTarget.POS_KEY);
        nbt.remove(RemoteTarget.WORLD_KEY);
        nbt.remove(RemoteTarget.BLOCK_KEY);
        NbtList bindings = new NbtList();
        bindings.add(binding);
        nbt.put(BINDINGS_KEY, bindings);
    }

    /** Drops empty structures so un-upgraded, unbound remotes go back to having no component. */
    private static void cleanup(ItemStack stack) {
        NbtComponent data = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (data == null)
            return;
        NbtCompound nbt = data.copyNbt();
        if (nbt.getInt(CHANNELS_KEY) > 1)
            return; // upgraded remotes keep their channel data

        NbtList bindings = nbt.getList(BINDINGS_KEY, NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < bindings.size(); i++) {
            if (!bindings.getCompound(i).isEmpty())
                return;
        }

        nbt.remove(BINDINGS_KEY);
        nbt.remove(ACTIVE_KEY);
        nbt.remove(CHANNELS_KEY);
        if (nbt.isEmpty())
            stack.remove(DataComponentTypes.CUSTOM_DATA);
        else
            stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }
}
