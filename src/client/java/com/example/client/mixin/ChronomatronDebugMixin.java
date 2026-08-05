package com.example.client.mixin;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.fakepixelrarityglow.FakepixelRarityGlow;

@Mixin(HandledScreen.class)
public class ChronomatronDebugMixin {

        private static boolean tickHookRegistered = false;
        private static int tickCounter = 0;

        private static boolean fakepixelrarityglow$chronoDebugOn() {
                return FakepixelRarityGlow.CONFIG.verboseDebugLogging;
        }

        @Inject(method = "init", at = @At("TAIL"))
        private void fakepixelrarityglow$registerDebugTick(CallbackInfo ci) {
                if (fakepixelrarityglow$chronoDebugOn()) {
                        HandledScreen<?> screen = (HandledScreen<?>) (Object) this;
                        String initTitle = screen.getTitle().getString();
                        System.out.println("[CHRONO-DEBUG] init() injection fired, title=[" + initTitle + "], alreadyRegistered=" + tickHookRegistered);
                }

                if (tickHookRegistered) return;
                tickHookRegistered = true;

                if (fakepixelrarityglow$chronoDebugOn()) System.out.println("[CHRONO-DEBUG] registering tick hook now");

                ClientTickEvents.END_CLIENT_TICK.register(client -> {
                        if (!fakepixelrarityglow$chronoDebugOn()) return;

                        Screen current = client.currentScreen;
                        if (!(current instanceof HandledScreen<?> tickScreen)) return;

                        String title = tickScreen.getTitle().getString();
                        if (!title.startsWith("Chronomatron (")) return;

                        tickCounter++;
                        if (tickCounter % 5 != 0) return;

                        System.out.println("[CHRONO-DEBUG] ===== tick " + tickCounter + ", title: " + title + " =====");
                        for (Slot slot : tickScreen.getScreenHandler().slots) {
                                if (slot.id > 53) continue;
                                ItemStack stack = slot.getStack();
                                if (!stack.isEmpty()) {
                                        System.out.println("[CHRONO-DEBUG] Slot " + slot.id + ": " + stack.getItem()
                                                        + " | glint=" + stack.hasGlint()
                                                        + " | count=" + stack.getCount());
                                }
                        }
                });
        }
}
