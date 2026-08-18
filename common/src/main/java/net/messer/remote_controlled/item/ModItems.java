package net.messer.remote_controlled.item;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.messer.remote_controlled.RemoteControlled;
import net.messer.remote_controlled.item.custom.ChannelUpgrade;
import net.messer.remote_controlled.item.custom.EnergyRemoteControl;
import net.messer.remote_controlled.item.custom.RemoteControl;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(RemoteControlled.MOD_ID, RegistryKeys.ITEM);
    public static final DeferredRegister<ItemGroup> ITEM_GROUPS = DeferredRegister.create(RemoteControlled.MOD_ID, RegistryKeys.ITEM_GROUP);

    public static final RegistrySupplier<Item> REMOTE_CONTROL = ITEMS.register("remote_control",
            () -> new RemoteControl(new Item.Settings().maxCount(1)));

    public static final RegistrySupplier<Item> ENERGY_REMOTE_CONTROL = ITEMS.register("energy_remote_control",
            () -> new EnergyRemoteControl(new Item.Settings().maxCount(1)));

    public static final RegistrySupplier<Item> CHANNEL_UPGRADE = ITEMS.register("channel_upgrade",
            () -> new ChannelUpgrade(new Item.Settings().maxCount(16)));

    /** The mod's own creative tab with every remote in it. */
    public static final RegistrySupplier<ItemGroup> REMOTE_CONTROLLED_TAB = ITEM_GROUPS.register("remote_controlled",
            () -> CreativeTabRegistry.create(builder -> builder
                    .displayName(Text.translatable("itemGroup.remote_controlled"))
                    .icon(() -> new ItemStack(REMOTE_CONTROL.get()))
                    .entries((context, entries) -> {
                        entries.add(REMOTE_CONTROL.get());
                        entries.add(ENERGY_REMOTE_CONTROL.get());
                        entries.add(CHANNEL_UPGRADE.get());
                    })));

    public static void register() {
        RemoteControlled.LOGGER.info("Registering items for " + RemoteControlled.MOD_ID);
        ITEMS.register();
        ITEM_GROUPS.register();

        // Also keep the remotes visible in the vanilla Tools tab.
        // Suppliers because on NeoForge registration is deferred until the registry event.
        CreativeTabRegistry.appendStack(ItemGroups.TOOLS,
                () -> new ItemStack(REMOTE_CONTROL.get()),
                () -> new ItemStack(ENERGY_REMOTE_CONTROL.get()),
                () -> new ItemStack(CHANNEL_UPGRADE.get()));
    }
}
