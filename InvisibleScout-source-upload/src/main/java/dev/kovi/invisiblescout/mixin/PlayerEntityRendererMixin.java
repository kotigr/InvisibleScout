package dev.kovi.invisiblescout.mixin;

import dev.kovi.invisiblescout.config.ModConfig;
import dev.kovi.invisiblescout.render.TrackedPlayerRenderState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.entity.effect.StatusEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {
    @Inject(method = "updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V", at = @At("TAIL"))
    private void invisiblescout$updateRenderState(PlayerLikeEntity entity, PlayerEntityRenderState state, float tickProgress, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        ModConfig config = ModConfig.INSTANCE;
        boolean localPlayer = entity == client.player;
        boolean target = config.enabled
                && entity.hasStatusEffect(StatusEffects.INVISIBILITY);

        TrackedPlayerRenderState trackedState = (TrackedPlayerRenderState) state;
        trackedState.invisiblescout$setTracked(target);
        trackedState.invisiblescout$setLocalPlayer(localPlayer);

        if (!target) {
            return;
        }

        if (config.showModel) {
            // Client-side only: restore the model in this render state, not the server entity.
            state.invisible = false;
            state.invisibleToPlayer = false;
        }

        state.outlineColor = config.highlightEnabled
                ? config.highlightColor
                : EntityRenderState.NO_OUTLINE;
    }
}
