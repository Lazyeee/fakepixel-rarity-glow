package com.example.client.fakepixelrarityglow;

import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashSet;
import java.util.Set;

public class GoldenEnchants {

    private static final Set<String> MAX_LEVEL_ENCHANTS = new HashSet<>();

    static {
        String[] entries = {
                "Aiming IV", "Angler VI", "Aqua Affinity I", "Bane of Arthropods VII",
                "Big Brain V", "Blast Protection VII", "Blessing VI", "Caster VI",
                "Cayenne V", "Chance V", "Cleave VI", "Counter-Strike V", "Critical VII",
                "Cubism VI", "Charm V", "Corruption V", "Delicate V", "Depth Strider III",
                "Divine Gift III", "Dragon Hunter V", "Dragon Tracer V", "Efficiency X",
                "Ender Slayer VII", "Execute VI", "Experience IV", "Feather Falling X",
                "Fire Aspect III", "Fire Protection VII", "First Strike V", "Flame II",
                "Fortune IV", "Frail VI", "Frost Walker II", "Ferocious Mana X",
                "Giant Killer VII", "Growth VII", "Harvesting VI", "Hardened Mana X",
                "Impaling III", "Infinite Quiver X", "Knockback II", "Lethality VI",
                "Life Steal V", "Looting V", "Luck VII", "Luck of the Sea VI", "Lure VI",
                "Magnet VI", "Mana Steal III", "Mana Vampire X", "Overload V",
                "Piercing I", "Piscary VI", "Power VII", "Pristine V",
                "Projectile Protection VII", "Prosecute VI", "Protection VII", "Punch II",
                "Rainbow II", "Rejuvenate V", "Replenish I", "Respiration III",
                "Respite V", "Scavenger V", "Sharpness VII", "Silk Touch I",
                "Smarty Pants V", "Smelting Touch I", "Smite VII", "Snipe IV",
                "Spiked Hook VI", "Sugar Rush III", "Syphon V", "Smoldering V",
                "Strong Mana X", "Tabasco III", "Telekinesis I", "Thorns III",
                "Thunderbolt VI", "Thunderlord VII", "Titan Killer VII", "Triple-Strike V",
                "True Protection I", "Turbo-Cacti V", "Turbo-Cane V", "Turbo-Carrot V",
                "Turbo-Cocoa V", "Turbo-Melon V", "Turbo-Mushrooms V", "Turbo-Potato V",
                "Turbo-Pumpkin V", "Turbo-Warts V", "Turbo-Wheat V", "Vampirism VI",
                "Venomous VI", "Vicious V",
                "Compact X", "Cultivating X", "Expertise X", "Hecatomb X", "Champion X",
                "Ultimate Wise V"
        };
        for (String e : entries) {
            MAX_LEVEL_ENCHANTS.add(e);
        }
    }

    /**
     * Given a tooltip line, checks it for one or more comma-separated enchant
     * names (e.g. "Critical V, Cubism V, Ender Slayer V"). Any segment that
     * exactly matches a known max-level enchant gets recolored gold; other
     * segments and separators are preserved as-is.
     */
    public static Text recolor(Text line) {
        String plain = line.getString();
        if (plain == null || plain.isEmpty()) return line;

        if (!plain.contains(",") ) {
            if (MAX_LEVEL_ENCHANTS.contains(plain.trim())) {
                return Text.literal(plain).formatted(Formatting.GOLD);
            }
            return line;
        }

        String[] segments = plain.split(", ");
        boolean anyMatch = false;
        for (String seg : segments) {
            if (MAX_LEVEL_ENCHANTS.contains(seg.trim())) {
                anyMatch = true;
                break;
            }
        }
        if (!anyMatch) return line;

        MutableText rebuilt = Text.literal("");
        for (int i = 0; i < segments.length; i++) {
            String seg = segments[i];
            boolean isMax = MAX_LEVEL_ENCHANTS.contains(seg.trim());
            rebuilt.append(Text.literal(seg).formatted(isMax ? Formatting.GOLD : Formatting.BLUE));
            if (i < segments.length - 1) {
                rebuilt.append(Text.literal(", ").formatted(Formatting.BLUE));
            }
        }
        return rebuilt;
    }
}
