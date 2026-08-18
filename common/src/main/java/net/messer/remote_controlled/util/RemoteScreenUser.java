package net.messer.remote_controlled.util;

import net.minecraft.screen.ScreenHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Duck interface implemented on PlayerEntity via mixin, tracking the screen handler
 * that was opened by a remote so only that screen bypasses the reach check.
 */
public interface RemoteScreenUser {

    void remote_controlled$setRemoteScreenHandler(@Nullable ScreenHandler handler);

    @Nullable
    ScreenHandler remote_controlled$getRemoteScreenHandler();
}
