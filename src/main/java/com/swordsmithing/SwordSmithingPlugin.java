package com.swordsmithing;

import com.google.inject.Inject;
import com.google.inject.Provides;
import javax.swing.SwingUtilities;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.InventoryID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.WidgetClosed;
import net.runelite.api.events.WidgetLoaded;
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
public class SwordSmithingPlugin extends Plugin
{
	// No gameval exists for the noted rune 2h sword
	private static final int NOTED_RUNE_2H_SWORD = 1320;
	// No gameval exists for the noted runite bar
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

	// Set by widget load and close events
	private boolean offerOpen;
	private boolean confirmOpen;

	@Override
	protected void startUp()
	{
		// Apply the saved unnoted-bar setting before any inventory reads
		state.setIncludeUnnoted(config.includeUnnoted());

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
		offerOpen = false;
		confirmOpen = false;
	}

	@Subscribe
	public void onWidgetLoaded(WidgetLoaded event)
	{
		if (event.getGroupId() == TradeReader.TRADE_MAIN)
		{
			offerOpen = true;
		}
		else if (event.getGroupId() == TradeReader.TRADE_CONFIRM)
		{
			confirmOpen = true;
		}
		else if (event.getGroupId() == InterfaceID.WELCOME_SCREEN)
		{
			state.setWelcomeOpen(true);
		}
	}

	// Only sets flags here. Values are cleared on the game tick, after
	// the confirmation screen's load event has had a chance to run.
	@Subscribe
	public void onWidgetClosed(WidgetClosed event)
	{
		if (event.getGroupId() == TradeReader.TRADE_MAIN)
		{
			offerOpen = false;
		}
		else if (event.getGroupId() == TradeReader.TRADE_CONFIRM)
		{
			confirmOpen = false;
		}
		else if (event.getGroupId() == InterfaceID.WELCOME_SCREEN)
		{
			state.setWelcomeOpen(false);
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (offerOpen)
		{
			// Offer quantities change without a widget event, so the offer screen is read each tick
			TradeReader.TradeOffers offers = tradeReader.read();
			if (offers != null)
			{
				state.setReadTrade(offers.coins, offers.swords);
			}
		}
		else if (!confirmOpen)
		{
			// Neither trade screen is open: clear the trade values
			state.setTradeWindowClosed();
		}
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
		long unnoted = 0;
		long noted = 0;

		for (Item item : inventory.getItems())
		{
			int id = item.getId();
			int quantity = item.getQuantity();

			if (id == NOTED_RUNE_2H_SWORD)
			{
				swords += quantity;
			}
			else if (id == ItemID.COINS)
			{
				coins += quantity;
			}
			else if (id == ItemID.RUNITE_BAR)
			{
				unnoted += quantity;
			}
			else if (id == NOTED_RUNE_BAR)
			{
				noted += quantity;
			}
		}

		state.setInventory(swords, coins, unnoted, noted);
	}

	// Trade values clear on logout. Splitter hold and overrides are kept.
	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN)
		{
			offerOpen = false;
			confirmOpen = false;
			state.setWelcomeOpen(false);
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