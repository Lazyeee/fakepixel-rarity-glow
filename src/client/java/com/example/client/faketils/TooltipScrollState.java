package com.example.client.faketils;

import net.minecraft.client.MinecraftClient;
import com.example.faketils.FakepixelRarityGlow;

public class TooltipScrollState {

	private static int targetOffset = 0;
	private static float currentOffset = 0f;
	private static long lastTickTime = 0;

	public static boolean scroll(double amount) {
		int before = targetOffset;
		int step = FakepixelRarityGlow.CONFIG.tooltips.scrollStepPixels;
		targetOffset += (int) Math.signum(amount) * -step;
		return targetOffset != before;
	}

	public static float getOffset() {
		tickAnimation();
		return currentOffset;
	}

	public static void reset() {
		targetOffset = 0;
		currentOffset = 0f;
	}

	private static void tickAnimation() {
		long now = System.nanoTime();
		if (lastTickTime == 0) lastTickTime = now;
		float deltaSeconds = (now - lastTickTime) / 1_000_000_000f;
		lastTickTime = now;

		float speed = FakepixelRarityGlow.CONFIG.tooltips.scrollSmoothness / 100f;
		float lerpAmount = Math.min(1f, deltaSeconds * (2f + speed * 18f));
		currentOffset += (targetOffset - currentOffset) * lerpAmount;

		if (Math.abs(targetOffset - currentOffset) < 0.05f) {
			currentOffset = targetOffset;
		}
	}
}
