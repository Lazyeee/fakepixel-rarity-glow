package com.example.client.fakepixelrarityglow;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import me.shedaniel.autoconfig.AutoConfig;
import com.example.fakepixelrarityglow.ModConfig;

public class FakepixelRarityGlowClient implements ClientModInitializer {

private static KeyBinding openConfigKey;
private static KeyBinding toggleGlowKey;

@Override
public void onInitializeClient() {
System.out.println("[FakepixelRarityGlow] Client initialized!");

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
