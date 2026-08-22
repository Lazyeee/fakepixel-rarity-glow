package com.example.client.mixin;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TEMP diagnostic only. Dumps every non-empty slot's real display name for
 * the Ultrasequencer screen on EVERY tick while it's open (no throttle,
 * intentionally - the round may be too short for a %20 threshold to ever
 * be hit, as seen last test).
 */
@Mixin(HandledScreen.class)
public class UltrasequencerSolverMixin {

	private static boolean tickHookRegistered = false;
	private static int dumpCount = 0;

	@Inject(method = "init", at = @At("TAIL"))
	private void faketils$registerTickHook(CallbackInfo ci) {
		if (tickHookRegistered) return;
		tickHookRegistered = true;

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (!(client.currentScreen instanceof HandledScreen<?> screen)) return;

			String title = screen.getTitle().getString();
			if (!title.matches("^Ultrasequencer \\(\\w+\\)$")) return;

			dumpCount++;

			var slots = screen.getScreenHandler().slots;
			System.out.println("[ULTRA-DUMP] ===== tick #" + dumpCount + ", title=[" + title + "] slotCount=" + slots.size() + " =====");
			for (int i = 0; i < slots.size(); i++) {
				ItemStack stack = slots.get(i).getStack();
				if (stack.isEmpty()) continue;
				System.out.println("[ULTRA-DUMP] slot=" + i + " item=" + stack.getItem()
						+ " name=[" + stack.getName().getString() + "] count=" + stack.getCount());
			}
		});
	}
}
