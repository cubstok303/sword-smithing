package com.swordsmithing;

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
    @Range(min = 1)
    default int accounts()
    {
        return 3;
    }

    @ConfigItem(keyName = "mainSmithing", name = "Main smithing", description = "", hidden = true)
    default boolean mainSmithing()
    {
        return true;
    }

    @ConfigItem(keyName = "includeUnnoted", name = "Include unnoted bars", description = "", hidden = true)
    default boolean includeUnnoted()
    {
        return true;
    }

    @ConfigItem(keyName = "showSwordStack", name = "Show Sword Stack", description = "", hidden = true)
    default boolean showSwordStack()
    {
        return true;
    }

    @ConfigItem(keyName = "showTrade", name = "Show Trade", description = "", hidden = true)
    default boolean showTrade()
    {
        return true;
    }

    @ConfigItem(keyName = "showGrandExchange", name = "Show Grand Exchange", description = "", hidden = true)
    default boolean showGrandExchange()
    {
        return true;
    }

    @ConfigItem(keyName = "showSplitter", name = "Show Bar Splitter", description = "", hidden = true)
    default boolean showSplitter()
    {
        return true;
    }

    @ConfigItem(keyName = "showSwordStackOnlyWithSwords", name = "Show Sword Stack only with swords", description = "", hidden = true)
    default boolean showSwordStackOnlyWithSwords()
    {
        return true;
    }

    @ConfigItem(keyName = "showTradeOnlyWithSwords", name = "Show Trade only with swords", description = "", hidden = true)
    default boolean showTradeOnlyWithSwords()
    {
        return true;
    }
}