package com.example.fakepixelrarityglow;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "fakepixelrarityglow")
public class ModConfig implements ConfigData {

@ConfigEntry.Gui.Tooltip
@ConfigEntry.BoundedDiscrete(min = 0, max = 100)
public int opacityPercent = 50;

@ConfigEntry.Gui.Tooltip
public boolean debugMode = false;

@ConfigEntry.Gui.Tooltip
public boolean glowEnabled = true;
}
