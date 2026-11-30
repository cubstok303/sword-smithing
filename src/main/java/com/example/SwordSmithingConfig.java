package com.example;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup("swordsmithing")
public interface SwordSmithingConfig extends Config
{
    enum ThresholdType
    {
        ABSOLUTE,
        PERCENTAGE
    }

    @ConfigSection(name = "Sword Stack", description = "Sword price", position = 0, closedByDefault = true)
    String swordSection = "swordSection";

    @ConfigSection(name = "Trade", description = "Trade inputs", position = 1, closedByDefault = true)
    String tradeSection = "tradeSection";

    @ConfigSection(name = "Grand Exchange", description = "Bar price and threshold", position = 2, closedByDefault = true)
    String geSection = "geSection";

    @ConfigSection(name = "Bar Splitter", description = "Accounts and main smithing", position = 3, closedByDefault = true)
    String splitterSection = "splitterSection";

    @ConfigItem(keyName = "swordPrice", name = "Sword price", description = "Price you set per sword", position = 0, section = swordSection)
    @Range(min = 0)
    default int swordPrice()
    {
        return 0;
    }

    @ConfigItem(keyName = "barPrice", name = "Bar price", description = "GE price per bar", position = 0, section = geSection)
    @Range(min = 0)
    default int barPrice()
    {
        return 0;
    }

    @ConfigItem(keyName = "thresholdType", name = "Threshold type", description = "Absolute gp or percentage of bar price", position = 1, section = geSection)
    default ThresholdType thresholdType()
    {
        return ThresholdType.ABSOLUTE;
    }

    @ConfigItem(keyName = "thresholdAbsolute", name = "Threshold (gp)", description = "Show Price for 3 More within this many gp", position = 2, section = geSection)
    @Range(min = 0)
    default int thresholdAbsolute()
    {
        return 10;
    }

    @ConfigItem(keyName = "thresholdPercent", name = "Threshold (%)", description = "Show Price for 3 More within this percentage", position = 3, section = geSection)
    @Range(min = 0)
    default double thresholdPercent()
    {
        return 0;
    }

    @ConfigItem(keyName = "accounts", name = "Smithing accounts", description = "Number of smithing accounts (includes main if smithing)", position = 0, section = splitterSection)
    @Range(min = 1, max = 5)
    default int accounts()
    {
        return 3;
    }

    @ConfigItem(keyName = "mainSmithing", name = "Main smithing", description = "Tick if the main account is smithing", position = 1, section = splitterSection)
    default boolean mainSmithing()
    {
        return true;
    }
}