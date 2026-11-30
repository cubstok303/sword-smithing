package com.example;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("swordsmithing")
public interface SwordSmithingConfig extends Config
{
    enum ThresholdType
    {
        ABSOLUTE,
        PERCENTAGE
    }

    // All settings are edited in the sidebar panel.
    // hidden = true keeps them saved without showing them on the gear screen.

    @ConfigItem(keyName = "swordPrice", name = "Sword price", description = "", hidden = true)
    @Range(min = 0)
    default int swordPrice()
    {
        return 0;
    }

    @ConfigItem(keyName = "barPrice", name = "Bar price", description = "", hidden = true)
    @Range(min = 0)
    default int barPrice()
    {
        return 0;
    }

    @ConfigItem(keyName = "thresholdType", name = "Threshold type", description = "", hidden = true)
    default ThresholdType thresholdType()
    {
        return ThresholdType.ABSOLUTE;
    }

    @ConfigItem(keyName = "thresholdAbsolute", name = "Threshold (gp)", description = "", hidden = true)
    @Range(min = 0)
    default int thresholdAbsolute()
    {
        return 10;
    }

    @ConfigItem(keyName = "thresholdPercent", name = "Threshold (%)", description = "", hidden = true)
    @Range(min = 0)
    default double thresholdPercent()
    {
        return 0;
    }

    @ConfigItem(keyName = "accounts", name = "Smithing accounts", description = "", hidden = true)
    @Range(min = 1, max = 5)
    default int accounts()
    {
        return 3;
    }

    @ConfigItem(keyName = "mainSmithing", name = "Main smithing", description = "", hidden = true)
    default boolean mainSmithing()
    {
        return true;
    }
}