package dev.kovi.invisiblescout.render;

public interface TrackedPlayerRenderState {
    void invisiblescout$setTracked(boolean tracked);
    boolean invisiblescout$isTracked();

    void invisiblescout$setLocalPlayer(boolean localPlayer);
    boolean invisiblescout$isLocalPlayer();
}
