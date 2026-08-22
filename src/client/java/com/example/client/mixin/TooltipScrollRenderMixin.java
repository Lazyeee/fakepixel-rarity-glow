package com.example.client.mixin;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.client.gui.tooltip.TooltipPositioner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.client.faketils.TooltipScrollState;
import com.example.faketils.FakepixelRarityGlow;

import java.util.List;

@Mixin(DrawContext.class)
public class TooltipScrollRenderMixin {

	@Inject(
		method = "drawTooltip(Lnet/minecraft/client/font/TextRenderer;Ljava/util/List;IILnet/minecraft/client/gui/tooltip/TooltipPositioner;)V",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/util/math/MatrixStack;push()V", shift = At.Shift.AFTER)
	)
	private void faketils$translateForScroll(TextRenderer textRenderer, List<TooltipComponent> components, int x, int y, TooltipPositioner positioner, CallbackInfo ci) {
		if (!FakepixelRarityGlow.CONFIG.tooltips.scrollEnabled) return;

		DrawContext self = (DrawContext) (Object) this;
		self.getMatrices().translate(0, TooltipScrollState.getOffset(), 0);
	}
}
