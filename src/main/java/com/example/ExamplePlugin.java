package com.example;

import com.google.inject.Inject;
import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import net.runelite.api.Client;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
		name = "Sword Smithing",
		description = "Trade, GE, and splitter helper for rune 2h swords"
)
public class ExamplePlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private ConfigManager configManager;

	@Inject
	private SwordSmithingConfig config;

	@Inject
	private OverlayManager overlayManager;

	// One shared state object, created here and handed to both the panel and the overlay
	private final SwordSmithingState state = new SwordSmithingState();
	private SwordSmithingOverlay overlay;
	private NavigationButton navButton;

	@Override
	protected void startUp()
	{
		navButton = NavigationButton.builder()
				.tooltip("Sword Smithing")
				.icon(new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB))
				.priority(7)
				.panel(new SwordSmithingPanel(state, config, configManager))
				.build();
		clientToolbar.addNavigation(navButton);

		overlay = new SwordSmithingOverlay(client, config, state);
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		clientToolbar.removeNavigation(navButton);
		overlayManager.remove(overlay);
	}

	@Provides
	SwordSmithingConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(SwordSmithingConfig.class);
	}
}