package com.example.client.fakepixelrarityglow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import me.shedaniel.autoconfig.AutoConfig;
import com.example.fakepixelrarityglow.ModConfig;

import java.util.List;

public class FakepixelRarityGlowClient implements ClientModInitializer {

private static KeyBinding openConfigKey;
private static KeyBinding toggleGlowKey;

@Override
public void onInitializeClient() {
System.out.println("[FakepixelRarityGlow] Client initialized!");

StatBarsHud.register();

ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();
if (!config.goldenEnchantsEnabled) return;

for (int i = 0; i < lines.size(); i++) {
Text recolored = GoldenEnchants.recolor(lines.get(i));
lines.set(i, recolored);
}
});

openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
"key.fakepixelrarityglow.openconfig",
InputUtil.Type.KEYSYM,
GLFW.GLFW_KEY_UNKNOWN,
"category.fakepixelrarityglow"
));

toggleGlowKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
"key.fakepixelrarityglow.toggleglow",
InputUtil.Type.KEYSYM,
GLFW.GLFW_KEY_UNKNOWN,
"category.fakepixelrarityglow"
));

ClientTickEvents.END_CLIENT_TICK.register(client -> {
while (openConfigKey.wasPressed()) {
if (client.currentScreen == null) {
client.setScreen(AutoConfig.getConfigScreen(ModConfig.class, null).get());
}
}
while (toggleGlowKey.wasPressed()) {
ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();
config.glowEnabled = !config.glowEnabled;
AutoConfig.getConfigHolder(ModConfig.class).save();

if (client.player != null) {
client.player.sendMessage(
net.minecraft.text.Text.literal("[Rarity Glow] " + (config.glowEnabled ? "Enabled" : "Disabled")),
true
);
}
}
});
}
}
