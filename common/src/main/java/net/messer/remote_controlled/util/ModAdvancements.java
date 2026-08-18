package net.messer.remote_controlled.util;

import net.messer.remote_controlled.RemoteControlled;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * The mod's advancements use the "minecraft:impossible" trigger and are granted from code
 * at the moment the thing happens - no custom criteria needed, and it works on both loaders.
 */
public final class ModAdvancements {

    public static final String BIND_BLOCK = "bind_block";
    public static final String CROSS_DIMENSION = "cross_dimension";
    public static final String CHANNEL_UPGRADE = "channel_upgrade";

    private ModAdvancements() {
    }

    public static void grant(PlayerEntity player, String path) {
        if (!(player instanceof ServerPlayerEntity serverPlayer))
            return;
        AdvancementEntry advancement = serverPlayer.server.getAdvancementLoader()
                .get(Identifier.of(RemoteControlled.MOD_ID, path));
        if (advancement != null)
            serverPlayer.getAdvancementTracker().grantCriterion(advancement, "granted");
    }
}
