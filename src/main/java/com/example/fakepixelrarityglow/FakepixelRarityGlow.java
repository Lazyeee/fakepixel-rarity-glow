package com.example.fakepixelrarityglow;

import net.fabricmc.api.ModInitializer;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;

public class FakepixelRarityGlow implements ModInitializer {
@Override
public void onInitialize() {
AutoConfig.register(ModConfig.class, GsonConfigSerializer::new);
System.out.println("[FakepixelRarityGlow] Mod loaded!");
}
}
