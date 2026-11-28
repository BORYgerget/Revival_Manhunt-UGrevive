package dev.ugrevive.fabric.mixin;

import dev.ugrevive.fabric.UGreviveMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.libreh.worldreset.world.ResetManager", remap = false)
public abstract class WorldResetMixin {
    @Inject(method = "resetWorlds", at = @At("HEAD"), remap = false)
    private void ugrevive$captureWorldBorderBeforeReset(CallbackInfo callbackInfo) {
        UGreviveMod.beforeWorldReset();
    }

    @Inject(method = "resetWorlds", at = @At("RETURN"), remap = false)
    private void ugrevive$finishReset(CallbackInfo callbackInfo) {
        UGreviveMod.onWorldReset();
    }
}
