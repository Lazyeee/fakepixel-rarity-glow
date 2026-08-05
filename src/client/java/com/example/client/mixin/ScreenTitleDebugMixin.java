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
public class ScreenTitleDebugMixin {

        private static boolean hoverHookRegistered = false;
        private static String lastLoggedState = "";

        private static boolean fakepixelrarityglow$titleDebugOn() {
                return FakepixelRarityGlow.CONFIG.verboseDebugLogging;
        }

        @Inject(method = "init", at = @At("TAIL"))
        private void fakepixelrarityglow$logAnyScreenTitle(CallbackInfo ci) {
                if (fakepixelrarityglow$titleDebugOn()) {
                        HandledScreen<?> screen = (HandledScreen<?>) (Object) this;
                        String title = screen.getTitle().getString();
                        System.out.println("[TITLE-DEBUG] opened screen, title=[" + title + "] length=" + title.length());
                }

                if (hoverHookRegistered) return;
                hoverHookRegistered = true;

                if (fakepixelrarityglow$titleDebugOn()) System.out.println("[TITLE-DEBUG] registering hover-tracking tick hook");

                ClientTickEvents.END_CLIENT_TICK.register(client -> {
                        if (!fakepixelrarityglow$titleDebugOn()) return;

                        Screen current = client.currentScreen;
                        if (!(current instanceof HandledScreen<?> hoverScreen)) return;

                        String hoverTitle = hoverScreen.getTitle().getString();
                        if (!hoverTitle.startsWith("Chronomatron (")) return;

                        Slot focused = findFocusedSlot(hoverScreen);
                        if (focused == null) return;

                        ItemStack stack = focused.getStack();
                        String state = "slot=" + focused.id
                                        + " item=" + (stack.isEmpty() ? "EMPTY" : stack.getItem().toString())
                                        + " glint=" + (stack.isEmpty() ? "n/a" : stack.hasGlint());

                        if (!state.equals(lastLoggedState)) {
                                lastLoggedState = state;
                                System.out.println("[HOVER-DEBUG] " + state);
                        }
                });
        }

        private Slot findFocusedSlot(HandledScreen<?> screen) {
                try {
                        java.lang.reflect.Field f = HandledScreen.class.getDeclaredField("focusedSlot");
                        f.setAccessible(true);
                        return (Slot) f.get(screen);
                } catch (Exception e) {
                        return null;
                }
        }
}
