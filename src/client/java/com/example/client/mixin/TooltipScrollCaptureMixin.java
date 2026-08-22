package com.example.client.mixin;

import net.minecraft.client.Mouse;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.client.faketils.TooltipScrollState;
import com.example.faketils.FakepixelRarityGlow;

@Mixin(Mouse.class)
public class TooltipScrollCaptureMixin {

	@Inject(method = "onMouseScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/Screen;mouseScrolled(DDD)Z"), cancellable = true)
	private void faketils$captureTooltipScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
		boolean debug = FakepixelRarityGlow.CONFIG.debug.verboseDebugLogging;
		if (debug) System.out.println("[TOOLTIP-SCROLL-DEBUG] onMouseScroll fired, vertical=" + vertical);

		if (!FakepixelRarityGlow.CONFIG.tooltips.scrollEnabled) return;

		MinecraftClient client = MinecraftClient.getInstance();
		if (client == null || client.player == null) return;

		Screen currentScreen = client.currentScreen;
		if (!(currentScreen instanceof HandledScreen<?> handledScreen)) {
			if (debug) System.out.println("[TOOLTIP-SCROLL-DEBUG] not a HandledScreen, currentScreen=" + currentScreen);
			return;
		}

		Slot focusedSlot = ((HandledScreenFocusedSlotAccessor) handledScreen).faketils$getFocusedSlot();

		if (debug) System.out.println("[TOOLTIP-SCROLL-DEBUG] focusedSlot=" + focusedSlot + " hasStack=" + (focusedSlot != null && focusedSlot.hasStack()) + " cursorEmpty=" + handledScreen.getScreenHandler().getCursorStack().isEmpty());

		if (handledScreen.getScreenHandler().getCursorStack().isEmpty()
				&& focusedSlot != null
				&& focusedSlot.hasStack()) {
			boolean changed = TooltipScrollState.scroll(vertical);
			if (debug) System.out.println("[TOOLTIP-SCROLL-DEBUG] scroll() called, changed=" + changed + " newOffset=" + TooltipScrollState.getOffset());
			if (changed) {
				ci.cancel();
			}
		}
	}
}
