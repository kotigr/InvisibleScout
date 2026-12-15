package dev.kovi.invisiblescout.mixin;

import dev.kovi.invisiblescout.render.TrackedPlayerRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PlayerEntityRenderState.class)
public abstract class PlayerEntityRenderStateMixin implements TrackedPlayerRenderState {
    @Unique
    private boolean invisiblescout$tracked;

    @Override
    public void invisiblescout$setTracked(boolean tracked) {
        this.invisiblescout$tracked = tracked;
    }

    @Override
    public boolean invisiblescout$isTracked() {
        return this.invisiblescout$tracked;
    }
}
