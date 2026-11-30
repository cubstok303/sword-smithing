package com.example;

import com.google.inject.Provides;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@PluginDescriptor(
		name = "Sword Smithing",
		description = "Trade, GE, and splitter helper for rune 2h swords"
)
public class ExamplePlugin extends Plugin
{
	@Provides
	SwordSmithingConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(SwordSmithingConfig.class);
	}
}