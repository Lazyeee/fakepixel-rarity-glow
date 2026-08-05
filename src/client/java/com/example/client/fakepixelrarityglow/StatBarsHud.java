package com.example.client.fakepixelrarityglow;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.Identifier;

import com.example.fakepixelrarityglow.FakepixelRarityGlow;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StatBarsHud {

    public static final PlayerStats STATS = new PlayerStats();

    private static final Pattern HEALTH_PATTERN =
            Pattern.compile("(?<health>[0-9,]+)/(?<maxHealth>[0-9,]+)\u2764.*");
    private static final Pattern MANA_PATTERN =
            Pattern.compile("(?<mana>[0-9,]+)/(?<maxMana>[0-9,]+)\u270E Mana( ?(?<overflow>-?[0-9,]+)\u02AC)?.*");
    private static final Pattern DEFENSE_PATTERN =
            Pattern.compile("(?<defense>[0-9,]+)\u2747 Defense.*");

    private static final int BAR_H = 7;
    private static final float Z_OFFSET = 500f;
    private static String lastActionBarText = "";
    private static int tabScanCounter = 0;
    private static boolean debugDumped = false;

    public static void register() {
        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null) return;
            if (!FakepixelRarityGlow.CONFIG.statBarsEnabled) return;

            STATS.setExp(client.player.experienceProgress, client.player.experienceLevel);

            tabScanCounter++;
            if (tabScanCounter % 20 == 0) {
                scanTabListForSpeed(client);
            }

            if (!STATS.isValid()) return;

            context.getMatrices().push();
            context.getMatrices().translate(0, 0, Z_OFFSET);
            drawAllBars(context);
            context.getMatrices().pop();
        });
    }

    private static void scanTabListForSpeed(MinecraftClient client) {
        if (client.getNetworkHandler() == null) return;

        var playerList = client.getNetworkHandler().getPlayerList();

        if (!debugDumped) {
            debugDumped = true;
            System.out.println("[TAB-SCAN-DEBUG] player list size=" + playerList.size());
            int i = 0;
            for (PlayerListEntry entry : playerList) {
                String raw = entry.getDisplayName() != null ? entry.getDisplayName().getString() : "(null displayName)";
                System.out.println("[TAB-SCAN-DEBUG] entry[" + i + "] profileName=" + entry.getProfile().getName()
                                + " displayName=[" + raw.replace("\n", "\\n") + "]");
                i++;
            }
        }

        for (PlayerListEntry entry : playerList) {
            if (entry.getDisplayName() == null) continue;
            String raw = entry.getDisplayName().getString();
            if (!raw.contains("Speed:")) continue;

            String[] lines = raw.split("\n");
            for (String line : lines) {
                String stripped = line.replaceAll("\u00A7[0-9a-fk-or]", "").trim();
                if (stripped.startsWith("Speed: ")) {
                    String speedStr = stripped.substring(7).replace("\u2726", "").trim();
                    int speed = parseNum(speedStr);
                    System.out.println("[TAB-SCAN-DEBUG] FOUND speed line, parsed=" + speed);
                    if (speed > 0) {
                        STATS.setSpeed(speed);
                    }
                }
            }
        }
    }

    public static void onActionBar(String raw) {
        if (raw.equals(lastActionBarText)) return;
        lastActionBarText = raw;

        if (!raw.contains("\u2764") && !raw.contains("\u270E") && !raw.contains("\u2747")) return;

        String[] sections = raw.split(" {3,}");
        for (String section : sections) {
            String stripped = section.replaceAll("\u00A7[0-9a-fk-or]", "").trim();
            try {
                if (section.contains("\u2764")) {
                    parseHealth(stripped);
                } else if (section.contains("\u2747")) {
                    parseDefense(stripped);
                } else if (section.contains("\u270E")) {
                    parseMana(stripped);
                }
            } catch (Exception ignored) {
            }
        }
    }

    private static void parseHealth(String stripped) {
        String cleaned = stripped.replaceAll("\\+[0-9,]+[\u2586\u2585\u2584\u2583\u2582\u2581]", "").trim();
        Matcher m = HEALTH_PATTERN.matcher(cleaned);
        if (m.matches()) {
            STATS.setHealth(parseNum(m.group("health")), parseNum(m.group("maxHealth")));
        }
    }

    private static void parseMana(String stripped) {
        Matcher m = MANA_PATTERN.matcher(stripped);
        if (m.matches()) {
            String ovStr = m.group("overflow");
            STATS.setMana(parseNum(m.group("mana")), parseNum(m.group("maxMana")),
                    ovStr != null ? parseNum(ovStr) : 0);
        }
    }

    private static void parseDefense(String stripped) {
        Matcher m = DEFENSE_PATTERN.matcher(stripped);
        if (m.matches()) {
            STATS.setDefence(parseNum(m.group("defense")));
        }
    }

    private static int parseNum(String s) {
        if (s == null) return 0;
        try {
            return Integer.parseInt(s.replace(",", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private enum BarType {
        HEALTH, MANA, DEFENCE, EXP, SPEED
    }

    private static void drawAllBars(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        int screenW = client.getWindow().getScaledWidth();
        int screenH = client.getWindow().getScaledHeight();

        if (FakepixelRarityGlow.CONFIG.healthBarEnabled) {
            drawBar(context, BarType.HEALTH, screenW, screenH);
        }
        if (FakepixelRarityGlow.CONFIG.manaBarEnabled) {
            drawBar(context, BarType.MANA, screenW, screenH);
        }
        if (FakepixelRarityGlow.CONFIG.defenceBarEnabled) {
            drawBar(context, BarType.DEFENCE, screenW, screenH);
        }
        if (FakepixelRarityGlow.CONFIG.expBarEnabled) {
            drawBar(context, BarType.EXP, screenW, screenH);
        }
        if (FakepixelRarityGlow.CONFIG.speedBarEnabled) {
            drawBar(context, BarType.SPEED, screenW, screenH);
        }
    }

    private static void drawBar(DrawContext context, BarType type, int screenW, int screenH) {
        int configX;
        int configY;
        Identifier icon;
        float r, g, b;
        float fill;
        String label;

        switch (type) {
            case HEALTH -> {
                configX = FakepixelRarityGlow.CONFIG.healthBarX;
                configY = FakepixelRarityGlow.CONFIG.healthBarY;
                icon = Identifier.of("fakepixelrarityglow", "skyblock/stats/heart.png");
                r = 1f; g = 0f; b = 0f;
                fill = STATS.getMaxHealth() == 0 ? 0f : Math.min(1f, (float) STATS.getHealth() / STATS.getMaxHealth());
                label = STATS.getHealth() + "/" + STATS.getMaxHealth();
            }
            case MANA -> {
                configX = FakepixelRarityGlow.CONFIG.manaBarX;
                configY = FakepixelRarityGlow.CONFIG.manaBarY;
                icon = Identifier.of("fakepixelrarityglow", "skyblock/stats/mana.png");
                r = 0.075f; g = 0.906f; b = 1f;
                fill = STATS.getMaxMana() == 0 ? 0f : Math.min(1f, (float) STATS.getMana() / STATS.getMaxMana());
                label = STATS.getMana() + "/" + STATS.getMaxMana();
            }
            case DEFENCE -> {
                configX = FakepixelRarityGlow.CONFIG.defenceBarX;
                configY = FakepixelRarityGlow.CONFIG.defenceBarY;
                icon = Identifier.of("fakepixelrarityglow", "skyblock/stats/defense.png");
                r = 0.5f; g = 1f; b = 0.5f;
                fill = Math.min(1f, STATS.getDefence() / 1000f);
                label = String.valueOf(STATS.getDefence());
            }
            case EXP -> {
                configX = FakepixelRarityGlow.CONFIG.expBarX;
                configY = FakepixelRarityGlow.CONFIG.expBarY;
                icon = Identifier.of("fakepixelrarityglow", "skyblock/stats/exp.png");
                r = 0.784f; g = 1f; b = 0.561f;
                fill = Math.min(1f, STATS.getExp());
                label = "Lvl " + STATS.getExpLevel();
            }
            default -> {
                configX = FakepixelRarityGlow.CONFIG.speedBarX;
                configY = FakepixelRarityGlow.CONFIG.speedBarY;
                icon = Identifier.of("fakepixelrarityglow", "skyblock/stats/speed.png");
                r = 1f; g = 1f; b = 1f;
                fill = Math.min(1f, STATS.getSpeed() / 400f);
                label = String.valueOf(STATS.getSpeed());
            }
        }

        int x = configX >= 0 ? configX : screenW + configX;
        int y = configY >= 0 ? configY : screenH + configY;

        int barWidth = 80;
        Identifier baseTexture = Identifier.of("fakepixelrarityglow", "skyblock/stats/bars/size_2_base.png");
        Identifier fillTexture = Identifier.of("fakepixelrarityglow", "skyblock/stats/bars/size_2_fill.png");

        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        context.drawTexture(icon, x - 11, y - 1, 0, 0, 9, 9, 9, 9);

        context.drawTexture(baseTexture, x, y, 0, 0, barWidth, BAR_H, barWidth, BAR_H);

        int fillPx = Math.round(barWidth * fill);
        if (fillPx > 0) {
            RenderSystem.setShaderColor(r, g, b, 1f);
            context.drawTexture(fillTexture, x, y, 0, 0, fillPx, BAR_H, barWidth, BAR_H);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        }

        TextRenderer fr = MinecraftClient.getInstance().textRenderer;
        int textX = x + barWidth / 2 - fr.getWidth(label) / 2;
        int textColor = (0xFF << 24) | (Math.round(r * 255) << 16) | (Math.round(g * 255) << 8) | Math.round(b * 255);
        context.drawTextWithShadow(fr, label, textX, y + 1, textColor);
    }
}
