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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityPortalMixin {
    @Inject(method = "teleportToPortalDestination", at = @At("HEAD"))
    private void axrevive$recordRunnerPortal(
        ServerLevel source,
        TeleportTransition transition,
        CallbackInfo callbackInfo
    ) {
        Entity entity = (Entity) (Object) this;
        if (!(entity instanceof ServerPlayer player)
            || source.dimension().equals(transition.newLevel().dimension())) {
            return;
        }

        PortalProcessor portalProcessor = entity.portalProcess;
        if (portalProcessor != null) {
            AxReviveMod.MANHUNT_COMPASS_MANAGER.recordPortalEntry(
                player,
                source,
                portalProcessor.getEntryPosition()
            );
        }
    }
}
