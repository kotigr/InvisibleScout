package dev.kovi.invisiblescout.mixin;

import dev.kovi.invisiblescout.config.ModConfig;
import dev.kovi.invisiblescout.render.TrackedPlayerRenderState;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Shadow
    public abstract Identifier getTexture(LivingEntityRenderState state);

    @Inject(method = "getRenderLayer", at = @At("HEAD"), cancellable = true)
    private void invisiblescout$useTranslucentLayer(LivingEntityRenderState state, boolean showBody, boolean translucent, boolean showOutline, CallbackInfoReturnable<RenderLayer> cir) {
        if (state instanceof PlayerEntityRenderState
                && ((TrackedPlayerRenderState) state).invisiblescout$isTracked()
                && ModConfig.INSTANCE.showModel
                && showBody) {
            cir.setReturnValue(RenderLayers.entityTranslucent(
                    this.getTexture(state),
                    ModConfig.INSTANCE.highlightEnabled
            ));
        }
    }

    @Inject(method = "getMixColor", at = @At("HEAD"), cancellable = true)
    private void invisiblescout$applyOpacity(LivingEntityRenderState state, CallbackInfoReturnable<Integer> cir) {
        if (state instanceof PlayerEntityRenderState
                && ((TrackedPlayerRenderState) state).invisiblescout$isTracked()) {
            TrackedPlayerRenderState trackedState = (TrackedPlayerRenderState) state;
            ModConfig config = ModConfig.INSTANCE;
            float opacity = trackedState.invisiblescout$isLocalPlayer()
                    ? config.selfOpacity
                    : config.opacity;
            int alpha = Math.round(opacity * 255.0F);
            // White tint keeps the player's original skin colours; alpha controls transparency.
            cir.setReturnValue((alpha << 24) | 0x00FFFFFF);
        }
    }
}
