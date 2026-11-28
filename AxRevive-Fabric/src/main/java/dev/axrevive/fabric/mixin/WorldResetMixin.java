package dev.axrevive.fabric.mixin;

import dev.axrevive.fabric.AxReviveMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.libreh.worldreset.world.ResetManager", remap = false)
public abstract class WorldResetMixin {
    @Inject(method = "resetWorlds", at = @At("HEAD"), remap = false)
    private void axrevive$captureWorldBorderBeforeReset(CallbackInfo callbackInfo) {
        AxReviveMod.beforeWorldReset();
    }

    @Inject(method = "postReset", at = @At("TAIL"), remap = false)
    private void axrevive$resetCostsAfterWorldReset(CallbackInfo callbackInfo) {
        AxReviveMod.onWorldReset();
    }
}
