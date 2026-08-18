package net.messer.remote_controlled.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.messer.remote_controlled.item.custom.AbstractRemoteControl;
import net.messer.remote_controlled.util.RemoteScreenUser;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerEntity.class)
public class PlayerEntityMixin implements RemoteScreenUser {

    @Unique
    @Nullable
    private ScreenHandler remote_controlled$remoteScreenHandler;

    @Override
    public void remote_controlled$setRemoteScreenHandler(@Nullable ScreenHandler handler) {
        this.remote_controlled$remoteScreenHandler = handler;
    }

    @Override
    @Nullable
    public ScreenHandler remote_controlled$getRemoteScreenHandler() {
        return this.remote_controlled$remoteScreenHandler;
    }

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/screen/ScreenHandler;canUse(Lnet/minecraft/entity/player/PlayerEntity;)Z"))
    private boolean remote_controlled$allowRemoteAccess(boolean original) {
        return original || AbstractRemoteControl.isRemoteScreenActive((PlayerEntity) (Object) this);
    }
}
