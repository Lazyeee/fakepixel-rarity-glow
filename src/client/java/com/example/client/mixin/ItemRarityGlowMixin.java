package com.example.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.example.fakepixelrarityglow.RarityUtil;

@Mixin(DrawContext.class)
public class ItemRarityGlowMixin {

	@Inject(method = "drawItem(Lnet/minecraft/item/ItemStack;II)V", at = @At("HEAD"))
	private void fakepixelrarityglow$drawGlowCursor(ItemStack stack, int x, int y, CallbackInfo ci) {
		drawGlow(stack, x, y);
	}

	@Inject(method = "drawItem(Lnet/minecraft/item/ItemStack;III)V", at = @At("HEAD"))
	private void fakepixelrarityglow$drawGlowSlot(ItemStack stack, int x, int y, int seed, CallbackInfo ci) {
		drawGlow(stack, x, y);
	}

	private void drawGlow(ItemStack stack, int x, int y) {
		int color = RarityUtil.getRarityColor(stack);

		String itemId = stack.getItem().toString();
		boolean isGearType = itemId.contains("sword") || itemId.contains("chestplate") || itemId.contains("pickaxe");

		// Only log full lore for FAILED (color=0) gear items, to cut noise
		if (!stack.isEmpty() && isGearType && color == 0) {
			NbtCompound display = stack.getSubNbt("display");
			if (display != null) {
				String name = display.contains("Name") ? display.getString("Name") : "(no name)";
				System.out.println("[RarityGlow-FAIL] Name: " + name);
				System.out.println("[RarityGlow-FAIL] FullLore: " + display.getList("Lore", 8));
			}
		}

		if (color != 0) {
			DrawContext ctx = (DrawContext) (Object) this;
			ctx.fill(x, y, x + 16, y + 16, color);
		}
	}
}