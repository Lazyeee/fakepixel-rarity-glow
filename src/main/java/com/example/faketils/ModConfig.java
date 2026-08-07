package com.example.faketils;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "faketils")
public class ModConfig implements ConfigData {

    @ConfigEntry.Gui.Tooltip
    public int opacityPercent = 60;

    @ConfigEntry.Gui.Tooltip
    public boolean debugMode = false;

    @ConfigEntry.Gui.Tooltip
    public boolean verboseDebugLogging = false;

    @ConfigEntry.Gui.Tooltip
    public boolean glowEnabled = true;

    @ConfigEntry.Gui.Tooltip
    public boolean chronomatronMispressBlock = false;

    @ConfigEntry.Gui.Tooltip
    public boolean chronomatronAutoSolve = false;

    @ConfigEntry.Gui.Tooltip
    public boolean goldenEnchantsEnabled = true;

    @ConfigEntry.Gui.Tooltip
    public boolean fullBlockHitboxes = false;

    @ConfigEntry.Gui.Tooltip
    public boolean disableVillagerTrades = false;

    @ConfigEntry.Gui.Tooltip
    public boolean statBarsEnabled = true;

    @ConfigEntry.Gui.Tooltip
    public boolean healthBarEnabled = true;
    @ConfigEntry.Gui.Tooltip
    public int healthBarX = 160;
    @ConfigEntry.Gui.Tooltip
    public int healthBarY = -35;

    @ConfigEntry.Gui.Tooltip
    public boolean manaBarEnabled = true;
    @ConfigEntry.Gui.Tooltip
    public int manaBarX = 160;
    @ConfigEntry.Gui.Tooltip
    public int manaBarY = -45;

    @ConfigEntry.Gui.Tooltip
    public boolean defenceBarEnabled = true;
    @ConfigEntry.Gui.Tooltip
    public int defenceBarX = 255;
    @ConfigEntry.Gui.Tooltip
    public int defenceBarY = -55;

    @ConfigEntry.Gui.Tooltip
    public boolean expBarEnabled = true;
    @ConfigEntry.Gui.Tooltip
    public int expBarX = 255;
    @ConfigEntry.Gui.Tooltip
    public int expBarY = -45;

    @ConfigEntry.Gui.Tooltip
    public boolean speedBarEnabled = true;
    @ConfigEntry.Gui.Tooltip
    public int speedBarX = 255;
    @ConfigEntry.Gui.Tooltip
    public int speedBarY = -35;
}
