package dev.axrevive.fabric.mixin;

import dev.axrevive.fabric.AxReviveMod;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "dev.fagraves.gui.GraveContainer")
abstract class GraveContainerMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void axrevive$registerGraveContainer(CallbackInfo callbackInfo) {
        AxReviveMod.DEPOSIT_TRACKER.registerContainer(this);
    }

    @Inject(method = "syncBack", at = @At("TAIL"))
    private void axrevive$processGraveDeposit(CallbackInfo callbackInfo) {
        AxReviveMod.DEPOSIT_TRACKER.onContainerChanged(this);
    }
}
