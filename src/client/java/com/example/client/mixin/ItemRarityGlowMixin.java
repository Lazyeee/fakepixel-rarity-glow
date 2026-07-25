package com.example.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.fakepixelrarityglow.RarityUtil;

@Mixin(DrawContext.class)
public class ItemRarityGlowMixin {

@Inject(method = "drawItem(Lnet/minecraft/item/ItemStack;II)V", at = @At("HEAD"))
private void fakepixelrarityglow$drawGlowCursor(ItemStack stack, int x, int y, CallbackInfo ci) {
if (!stack.isEmpty()) {
System.out.println("[RarityGlow-HOTBAR-DEBUG] 3-arg drawItem: " + stack.getItem() + " at " + x + "," + y);
}
drawGlow(stack, x, y);
}

@Inject(method = "drawItem(Lnet/minecraft/item/ItemStack;III)V", at = @At("HEAD"))
private void fakepixelrarityglow$drawGlowSlot(ItemStack stack, int x, int y, int seed, CallbackInfo ci) {
if (!stack.isEmpty()) {
System.out.println("[RarityGlow-HOTBAR-DEBUG] 4-arg drawItem: " + stack.getItem() + " at " + x + "," + y);
}
drawGlow(stack, x, y);
}

private void drawGlow(ItemStack stack, int x, int y) {
int color = RarityUtil.getRarityColor(stack);
if (color != 0) {
DrawContext ctx = (DrawContext) (Object) this;
ctx.fill(x, y, x + 16, y + 16, color);
}
}
}
