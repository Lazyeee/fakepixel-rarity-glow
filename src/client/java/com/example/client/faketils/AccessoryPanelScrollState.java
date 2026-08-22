package com.example.client.faketils;

/**
 * Plain (non-mixin) holder for the Accessory Panel's pending wheel-scroll
 * delta - same real pattern as the project's existing TooltipScrollState.
 * AccessoryPanelWheelMixin (mixed into Mouse) writes into this; the panel
 * mixin (AccessoryPanelTestMixin, on HandledScreen) reads/consumes it
 * during render. Mixin classes themselves can only contain private methods
 * (confirmed via a real crash: "contains non-private static method" - a
 * mixin's body is merged directly into the target class's bytecode, so it
 * can't expose a normal public API the way an ordinary class can), so this
 * plain class exists specifically to be the shared point both mixins talk
 * through.
 */
public class AccessoryPanelScrollState {

    private static int pendingScrollDelta = 0;

    public static void add(int delta) {
        pendingScrollDelta += delta;
    }

    public static int consume() {
        int value = pendingScrollDelta;
        pendingScrollDelta = 0;
        return value;
    }

    private AccessoryPanelScrollState() {}
}
