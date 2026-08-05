package com.example.client.mixin;

import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.fakepixelrarityglow.FakepixelRarityGlow;
import com.example.client.fakepixelrarityglow.StatBarsHud;

@Mixin(InGameHud.class)
public class StatBarsHudMixin {

        @Inject(method = "setOverlayMessage", at = @At("HEAD"), cancellable = true)
        private void fakepixelrarityglow$captureActionBar(Text message, boolean tinted, CallbackInfo ci) {
                if (message == null) return;

                StatBarsHud.onActionBar(message.getString());

                if (FakepixelRarityGlow.CONFIG.statBarsEnabled) {
                        ci.cancel();
                }
        }

        @Inject(method = "renderStatusBars", at = @At("HEAD"), cancellable = true)
        private void fakepixelrarityglow$hideStatusBars(net.minecraft.client.gui.DrawContext context, CallbackInfo ci) {
                if (FakepixelRarityGlow.CONFIG.statBarsEnabled) {
                        ci.cancel();
                }
        }

        @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
        private void fakepixelrarityglow$hideExp(net.minecraft.client.gui.DrawContext context, int x, CallbackInfo ci) {
                if (FakepixelRarityGlow.CONFIG.statBarsEnabled) {
                        ci.cancel();
                }
        }
}
