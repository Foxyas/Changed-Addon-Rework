package net.foxyas.changedaddon.entity.api;

public interface IDynamicOwnerGrabControl {

    default boolean forceOwnerGrabSuit() {
        return true;
    }

    default boolean forceOwnerGrabControl() {
        return true;
    }
}
