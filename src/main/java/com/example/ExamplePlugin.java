package com.example;

import com.google.inject.Inject;
import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.ItemID;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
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
	// Noted rune 2h sword. Unnoted is ItemID.RUNE_2H_SWORD (1319), so noted is 1320.
	private static final int NOTED_RUNE_2H_SWORD = 1320;
	private static final int RUNE_BAR = 2363;
	private static final int NOTED_RUNE_BAR = 2364;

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

	private final SwordSmithingState state = new SwordSmithingState();
	private SwordSmithingOverlay overlay;
	private SwordSmithingPanel panel;
	private TradeReader tradeReader;
	private NavigationButton navButton;

	@Override
	protected void startUp()
	{
		panel = new SwordSmithingPanel(state, config, configManager);

		navButton = NavigationButton.builder()
				.tooltip("Sword Smithing")
				.icon(SwordIcon.create())
				.priority(7)
				.panel(panel)
				.build();
		clientToolbar.addNavigation(navButton);

		tradeReader = new TradeReader(client);
		overlay = new SwordSmithingOverlay(client, config, state);
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		clientToolbar.removeNavigation(navButton);
		overlayManager.remove(overlay);
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		if (event.getContainerId() != InventoryID.INVENTORY.getId())
		{
			return;
		}

		ItemContainer inventory = event.getItemContainer();
		if (inventory == null)
		{
			return;
		}

		long swords = 0;
		long coins = 0;
		long bars = 0;

		for (Item item : inventory.getItems())
		{
			int id = item.getId();
			int quantity = item.getQuantity();

			if (id == NOTED_RUNE_2H_SWORD)
			{
				swords += quantity;
			}
			else if (id == ItemID.COINS_995)
			{
				coins += quantity;
			}
			else if (id == RUNE_BAR || id == NOTED_RUNE_BAR)
			{
				bars += quantity;
			}
		}

		state.setInventory(swords, coins, bars);
	}

	// Copies the trade offers into state while the offer screen is open.
	// On the confirmation screen the last offer values are kept.
	@Subscribe
	public void onGameTick(GameTick event)
	{
		TradeReader.TradeOffers offers = tradeReader.read();
		if (offers != null)
		{
			state.setReadTrade(offers.coins, offers.swords);
		}
		else if (!tradeReader.isConfirmOpen())
		{
			// Neither the offer screen nor the confirmation screen is open
			state.setTradeWindowClosed();
		}
	}

	// Trade values clear on logout. Splitter hold and overrides are kept.
	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN)
		{
			state.clearTrade();
			SwingUtilities.invokeLater(panel::clearTradeFields);
		}
	}

	@Provides
	SwordSmithingConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(SwordSmithingConfig.class);
	}
}