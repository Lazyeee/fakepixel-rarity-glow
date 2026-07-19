package com.example.fakepixelrarityglow;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.Text;

import java.util.LinkedHashMap;
import java.util.Map;

public class RarityUtil {

	private static final int ALPHA = 0x80000000;

	// Ordered so longer/more-specific words are checked first (e.g. "VERY SPECIAL"
	// before "SPECIAL") to avoid a short word matching inside a longer one.
	private static final Map<String, String> RARITY_COLORS = new LinkedHashMap<>();
	static {
		RARITY_COLORS.put("VERY SPECIAL", "dark_red");
		RARITY_COLORS.put("ADMIN", "dark_red");
		RARITY_COLORS.put("UNOBTAINABLE", "dark_red");
		RARITY_COLORS.put("SPECIAL", "red");
		RARITY_COLORS.put("DIVINE", "aqua");
		RARITY_COLORS.put("MYTHIC", "light_purple");
		RARITY_COLORS.put("LEGENDARY", "gold");
		RARITY_COLORS.put("EPIC", "dark_purple");
		RARITY_COLORS.put("RARE", "blue");
		RARITY_COLORS.put("UNCOMMON", "green");
		RARITY_COLORS.put("COMMON", "gray");
	}

	public static int getRarityColor(ItemStack stack) {
		if (stack.isEmpty()) return 0;

		NbtCompound display = stack.getSubNbt("display");
		if (display == null) return 0;

		NbtList loreList = display.getList("Lore", 8);
		if (loreList == null || loreList.isEmpty()) return 0;

		// Scan the WHOLE lore array - AH listings put seller/price/click-to-inspect
		// lines after the rarity tag, so it's not always the last line.
		for (int i = 0; i < loreList.size(); i++) {
			String rawLine = loreList.getString(i);
			if (rawLine == null || rawLine.isBlank()) continue;

			try {
				Text parsed = Text.Serializer.fromJson(rawLine);
				if (parsed == null) continue;

				// Flatten the full text (handles "extra" arrays), strip decorative
				// obfuscated glyph characters and symbols, then uppercase.
				// NOTE: we deliberately do NOT require isBold() here - some servers
				// nest bold only on the inner "extra" pieces, not the outer object,
				// so the top-level style can read as non-bold even when every
				// visible character is bold.
				String plainText = parsed.getString()
						.replaceAll("[^A-Za-z ]", " ")
						.trim()
						.replaceAll("\\s+", " ")
						.toUpperCase();

				if (plainText.isEmpty()) continue;

				for (Map.Entry<String, String> entry : RARITY_COLORS.entrySet()) {
					if (plainText.contains(entry.getKey())) {
						return ALPHA | mapColor(entry.getValue());
					}
				}
			} catch (Exception e) {
				// skip malformed lines, keep scanning
			}
		}
		return 0;
	}

	private static int mapColor(String colorName) {
		return switch (colorName) {
			case "gray" -> 0xAAAAAA;
			case "green" -> 0x55FF55;
			case "aqua" -> 0x55FFFF;
			case "blue" -> 0x5555FF;
			case "dark_purple" -> 0xAA00AA;
			case "gold" -> 0xFFAA00;
			case "light_purple" -> 0xFF55FF;
			case "red" -> 0xFF5555;
			case "dark_red" -> 0xAA0000;
			default -> 0;
		};
	}
}