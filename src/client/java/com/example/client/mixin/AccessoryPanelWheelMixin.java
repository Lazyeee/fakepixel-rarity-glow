package com.example.client.mixin;

import net.minecraft.client.Mouse;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.client.faketils.AccessoryPanelScrollState;

/**
 * Captures raw mouse-wheel scroll events (same proven Mouse-mixin pattern
 * as TooltipScrollCaptureMixin). Trigger narrowed to the real Accessory
 * Bag title, matching AccessoryPanelTestMixin's check.
 */
@Mixin(Mouse.class)
public class AccessoryPanelWheelMixin {

    private static final String TITLE_PREFIX = "Accessory Bag";

    @Inject(method = "onMouseScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/Screen;mouseScrolled(DDD)Z"), cancellable = true)
    private void faketils$captureScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null) return;

        Screen currentScreen = client.currentScreen;
        if (!(currentScreen instanceof HandledScreen<?> handledScreen)) return;
        if (!handledScreen.getTitle().getString().startsWith(TITLE_PREFIX)) return;

        AccessoryPanelScrollState.add((int) Math.signum(vertical));
        ci.cancel();
    }
}
