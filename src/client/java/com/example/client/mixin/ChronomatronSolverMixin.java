package com.example.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.client.fakepixelrarityglow.ChronomatronSolver;
import com.example.client.fakepixelrarityglow.ModLog;
import com.example.fakepixelrarityglow.FakepixelRarityGlow;

@Mixin(HandledScreen.class)
public class ChronomatronSolverMixin {

        private static final ChronomatronSolver SOLVER = new ChronomatronSolver();
        private static final int HIGHLIGHT_COLOR = 0x8000FF00;
        private static final int CHEST_CLOCK_SLOT = 49;
        private static boolean tickHookRegistered = false;
        private static boolean wasClockPresent = true;

        private static final long MIN_CLICK_DELAY_MS = 250;

        private static boolean isNoteSlot(int slotId) {
                return slotId >= 9 && slotId <= 37;
        }

        @Inject(method = "init", at = @At("TAIL"))
        private void fakepixelrarityglow$registerTickHook(CallbackInfo ci) {
                if (tickHookRegistered) return;
                tickHookRegistered = true;

                ClientTickEvents.END_CLIENT_TICK.register(client -> {
                        if (!(client.currentScreen instanceof HandledScreen<?> screen)) {
                                SOLVER.setActive(false);
                                return;
                        }

                        String title = screen.getTitle().getString();
                        if (!title.startsWith("Chronomatron (")) {
                                if (SOLVER.isActive()) {
                                        ModLog.log("[SOLVER] deactivating, left Chronomatron screen");
                                }
                                SOLVER.setActive(false);
                                return;
                        }

                        if (!SOLVER.isActive()) {
                                ModLog.log("[SOLVER] activating, title=" + title);
                                wasClockPresent = true;
                        }
                        SOLVER.setActive(true);

                        var slots = screen.getScreenHandler().slots;
                        if (CHEST_CLOCK_SLOT >= slots.size()) return;

                        ItemStack clockCheck = slots.get(CHEST_CLOCK_SLOT).getStack();
                        boolean isClock = !clockCheck.isEmpty() && clockCheck.getItem() == Items.CLOCK;

                        if (isClock && !wasClockPresent) {
                                SOLVER.beginSolvePhase();
                                ModLog.log("[SOLVER] -> SHOW (clock appeared), sequence=" + SOLVER.getSequenceSnapshot());
                        } else if (!isClock && wasClockPresent) {
                                SOLVER.beginNewRound();
                                ModLog.log("[SOLVER] -> REMEMBER (new round)");
                        }
                        wasClockPresent = isClock;

                        if (!isClock) {
                                int glintSlot = -1;
                                Item glintItem = null;
                                for (int i = 9; i <= 37 && i < slots.size(); i++) {
                                        ItemStack stack = slots.get(i).getStack();
                                        if (!stack.isEmpty() && stack.hasGlint()) {
                                                glintSlot = i;
                                                glintItem = stack.getItem();
                                                break;
                                        }
                                }

                                int sizeBefore = SOLVER.getSequenceSize();
                                SOLVER.onTickReveal(glintSlot, glintItem);
                                int sizeAfter = SOLVER.getSequenceSize();
                                if (sizeAfter > sizeBefore) {
                                        ModLog.log("[REVEAL] recorded new note item=" + glintItem
                                                        + " slot=" + glintSlot
                                                        + " sequence=" + SOLVER.getSequenceSnapshot());
                                }
                        }

                        // --- auto-click ---
                        if (FakepixelRarityGlow.CONFIG.chronomatronAutoSolve
                                        && SOLVER.getState() == ChronomatronSolver.State.SHOW) {

                                long now = System.currentTimeMillis();

                                if (SOLVER.shouldAutoClickNow(now, MIN_CLICK_DELAY_MS)) {
                                        String expected = SOLVER.getExpectedColor();
                                        int targetSlot = -1;
                                        for (int i = 9; i <= 37 && i < slots.size(); i++) {
                                                ItemStack stack = slots.get(i).getStack();
                                                if (!stack.isEmpty() && expected.equals(ChronomatronSolver.colorFamily(stack.getItem()))) {
                                                        targetSlot = i;
                                                        break;
                                                }
                                        }

                                        if (targetSlot != -1 && client.player != null && client.interactionManager != null) {
                                                int syncId = screen.getScreenHandler().syncId;
                                                client.interactionManager.clickSlot(syncId, targetSlot, 0, SlotActionType.PICKUP, client.player);
                                                SOLVER.markAutoClicked(now);
                                                // clickSlot bypasses our own onMouseClick Mixin (that hook only fires for
                                                // real mouse-triggered clicks), so we must advance the solver ourselves -
                                                // we know this click is correct since we specifically searched for it.
                                                SOLVER.advance();
                                                ModLog.log("[AUTOCLICK] fired click on slot=" + targetSlot + " expected=" + expected
                                                                + " -> solvedCount now " + SOLVER.getSolvedCount());
                                        }
                                }
                        }
                });
        }

        @Inject(
                method = "onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V",
                at = @At("HEAD"),
                cancellable = true
        )
        private void fakepixelrarityglow$onSlotClicked(Slot slot, int slotId, int button, SlotActionType actionType, CallbackInfo ci) {
                if (!SOLVER.isActive()) return;
                if (SOLVER.getState() != ChronomatronSolver.State.SHOW) return;
                if (!isNoteSlot(slotId)) return;
                if (slot == null) return;

                Item clickedItem = slot.getStack().getItem();
                boolean correct = SOLVER.matchesExpected(clickedItem);

                if (!correct) {
                        boolean blockEnabled = com.example.fakepixelrarityglow.FakepixelRarityGlow.CONFIG.chronomatronMispressBlock;
                        ModLog.log("[CLICK] " + (blockEnabled ? "BLOCKED" : "WOULD-BLOCK")
                                        + " slotId=" + slotId + " clickedItem=" + clickedItem
                                        + " expected=" + SOLVER.getExpectedColor());
                        if (blockEnabled) {
                                ci.cancel();
                        }
                        return;
                }

                SOLVER.advance();
                ModLog.log("[CLICK] MATCHED slotId=" + slotId + " item=" + clickedItem
                                + " solvedCount=" + SOLVER.getSolvedCount()
                                + " state=" + SOLVER.getState());
        }

        @Inject(method = "drawSlot", at = @At("HEAD"))
        private void fakepixelrarityglow$highlightNote(DrawContext context, Slot slot, CallbackInfo ci) {
                if (!SOLVER.isActive()) return;
                if (SOLVER.getState() != ChronomatronSolver.State.SHOW) return;
                if (!isNoteSlot(slot.id)) return;

                String expected = SOLVER.getExpectedColor();
                if (expected == null) return;

                if (expected.equals(ChronomatronSolver.colorFamily(slot.getStack().getItem()))) {
                        context.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, HIGHLIGHT_COLOR);
                }
        }
}
