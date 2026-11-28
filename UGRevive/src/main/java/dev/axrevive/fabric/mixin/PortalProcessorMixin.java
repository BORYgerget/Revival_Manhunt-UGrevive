package dev.axrevive.fabric.mixin;

import dev.axrevive.fabric.AxReviveMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PortalProcessor;
import net.minecraft.world.level.portal.TeleportTransition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PortalProcessor.class)
public abstract class PortalProcessorMixin {
    @Inject(method = "getPortalDestination", at = @At("RETURN"))
    private void axrevive$recordRunnerPortal(
        ServerLevel source,
        Entity entity,
        CallbackInfoReturnable<TeleportTransition> callbackInfo
    ) {
        TeleportTransition transition = callbackInfo.getReturnValue();
        if (!(entity instanceof ServerPlayer player)
            || transition == null
            || source.dimension().equals(transition.newLevel().dimension())) {
            return;
        }

        PortalProcessor portalProcessor = (PortalProcessor) (Object) this;
        AxReviveMod.MANHUNT_COMPASS_MANAGER.recordPortalEntry(
            player,
            source,
            portalProcessor.getEntryPosition()
        );
    }
}
