package com.swordsmithing;

import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;

public class SwordSmithingOverlay extends OverlayPanel
{
    private static final String INPUT = "Input Values";

    private final Client client;
    private final SwordSmithingConfig config;
    private final SwordSmithingState state;

    public SwordSmithingOverlay(Client client, SwordSmithingConfig config, SwordSmithingState state)
    {
        this.client = client;
        this.config = config;
        this.state = state;
        setPosition(OverlayPosition.BOTTOM_RIGHT);
        // Draw above interface windows such as the Grand Exchange
        setLayer(OverlayLayer.ALWAYS_ON_TOP);
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
// Hide on the "Click here to play" screen, which uses its own interface
        Player player = client.getLocalPlayer();
        if (client.getGameState() != GameState.LOGGED_IN || player == null || state.isWelcomeOpen())
        {
            return null;
        }

        panelComponent.getChildren().clear();
        panelComponent.setPreferredSize(new Dimension(220, 0));

        // Dividers appear only between sections that are actually shown
        boolean first = true;

        // Sword Stack is hidden when "Hide if empty" is ticked and no noted swords are held
        boolean swordStackVisible = config.showSwordStack()
                && (!config.showSwordStackOnlyWithSwords() || state.getSwordStack() > 0);
        if (swordStackVisible)
        {
            renderSwordStack();
            first = false;
        }

        // Trade is hidden when "Hide if empty" is ticked and there are no noted swords,
        // unless a trade is open or the trade override is on
        boolean tradeVisible = config.showTrade()
                && (!config.showTradeOnlyWithSwords()
                || state.getSwordStack() > 0
                || state.isTradeActive()
                || state.isTradeOverride());
        if (tradeVisible)
        {
            if (!first) divider();
            renderTrade();
            first = false;
        }

        if (config.showGrandExchange() && state.getCoins() > 0)
        {
            if (!first) divider();
            renderGrandExchange();
            first = false;
        }

        // Splitter is hidden when there are no bars, or when the override box is blank
        long splitBars = state.getSplitBars();
        int accounts = config.accounts();
        if (config.showSplitter() && splitBars > 0 && accounts >= 1)
        {
            if (!first) divider();
            renderSplitter(splitBars, accounts);
            first = false;
        }

        if (first)
        {
            return null;
        }

        return super.render(graphics);
    }

    private void renderSwordStack()
    {
        long price = config.swordPrice();
        long amount = state.getSwordStack();

        title("Sword Stack");
        addRow("Price", price > 0 ? fmt(price) : INPUT, Color.WHITE);

        // Amount and Cost appear only when noted swords are in inventory
        if (amount > 0)
        {
            addRow("Amount", fmt(amount), Color.WHITE);
            addRow("Cost", price > 0 ? fmt(price * amount) : INPUT, Color.WHITE);
        }
    }

    private void renderTrade()
    {
        title("Trade");

        // With the override off, show a centered message when no trade window is open
        if (!state.isTradeOverride() && !state.isTradeActive())
        {
            panelComponent.getChildren().add(
                    TitleComponent.builder().text("No active trade.").color(Color.WHITE).build());
            return;
        }

        long price = config.swordPrice();
        long coins = state.getBuyerCoins();
        long traded = state.getTradedSwords();

        addRow("Buyer's Coins", coins > 0 ? fmt(coins) : INPUT, Color.WHITE);
        addRow("Traded Swords", traded > 0 ? fmt(traded) : INPUT, Color.WHITE);

        // Max Buy depends on coins and sword price
        if (coins > 0 && price > 0)
        {
            addRow("Max Buy", fmt(SwordMath.maxBuy(coins, price)), Color.WHITE);
        }
        else
        {
            addRow("Max Buy", INPUT, Color.WHITE);
        }

        // Check row: label is always "Check", value shows Over, Under, or Even
        if (coins > 0 && price > 0 && traded > 0)
        {
            long over = SwordMath.overpay(coins, price, traded);
            if (over > 0)
            {
                addRow("Check", "Over (" + fmt(over) + ")", Color.GREEN);
            }
            else if (over < 0)
            {
                addRow("Check", "Under (" + fmt(-over) + ")", Color.RED);
            }
            else
            {
                addRow("Check", "Even", Color.YELLOW);
            }
        }
        else
        {
            addRow("Check", INPUT, Color.WHITE);
        }

        // Equivalent Price depends on coins and traded swords only
        if (coins > 0 && traded > 0)
        {
            addRow("Equivalent Price", fmt(SwordMath.equivalentPrice(coins, traded)), Color.WHITE);
        }
        else
        {
            addRow("Equivalent Price", INPUT, Color.WHITE);
        }
    }

    private void renderGrandExchange()
    {
        long cash = state.getCoins();
        long barPrice = config.barPrice();
        boolean ready = cash > 0 && barPrice > 0;

        title("Grand Exchange");
        addRow("Cash Stack", fmt(cash), Color.WHITE);
        addRow("Bar Price", barPrice > 0 ? fmt(barPrice) : INPUT, Color.WHITE);

        if (!ready)
        {
            addRow("Bars Affordable", INPUT, Color.WHITE);
            addRow("Cost", INPUT, Color.WHITE);
            addRow("Leftover Coins", INPUT, Color.WHITE);
            return;
        }

        long bars = SwordMath.barsAffordable(cash, barPrice);
        long cost = bars * barPrice;
        addRow("Bars Affordable", fmt(bars), Color.WHITE);
        addRow("Cost", fmt(cost), Color.WHITE);

        // Price for 3 More: the bar price at which 3 more bars become affordable
        long target = SwordMath.priceForThreeMore(cash, bars);
        long gap = barPrice - target;
        if (withinThreshold(gap, barPrice))
        {
            addRow("Price for 3 More", fmt(target) + " (-" + fmt(gap) + " gp)", Color.WHITE);
        }

        addRow("Leftover Coins", fmt(cash - cost), Color.WHITE);
    }

    private void renderSplitter(long bars, int accounts)
    {
        boolean main = config.mainSmithing();
        SwordMath.Split s = SwordMath.split(bars, accounts, main);

        title("Bar Splitter");
        addRow("Smithing Accounts", accounts + (main ? " (with main)" : " (no main)"), Color.WHITE);

        if (main)
        {
            // Alts each get an equal share. Main keeps the rest.
            int alts = accounts - 1;
            if (alts > 0 && s.perAccount > 0)
            {
                addRow(accountsLabel(alts), fmt(s.perAccount), Color.WHITE);
            }
            if (s.leftOnMain > 0)
            {
                addRow("Bars for main", fmt(s.leftOnMain), Color.WHITE);
            }
            return;
        }

        // Main not smithing: all bars go to alts, and any remainder goes to one alt
        if (s.extraOneAlt > 0)
        {
            if (s.perAccount > 0)
            {
                addRow(accountsLabel(accounts - 1), fmt(s.perAccount), Color.WHITE);
            }
            addRow(accountsLabel(1), fmt(s.perAccount + s.extraOneAlt), Color.WHITE);
        }
        else if (s.perAccount > 0)
        {
            addRow(accountsLabel(accounts), fmt(s.perAccount), Color.WHITE);
        }

        if (s.leftOnMain > 0)
        {
            addRow("Bars for main", fmt(s.leftOnMain), Color.WHITE);
        }
    }

    private boolean withinThreshold(long gap, long barPrice)
    {
        if (gap <= 0)
        {
            return false;
        }

        if (config.thresholdType() == SwordSmithingConfig.ThresholdType.ABSOLUTE)
        {
            return config.thresholdAbsolute() > 0 && gap <= config.thresholdAbsolute();
        }

        return config.thresholdPercent() > 0 && gap * 100.0 / barPrice <= config.thresholdPercent();
    }

    private static String accountsLabel(int n)
    {
        return "Bars for " + (n == 1 ? "1 account" : n + " accounts");
    }

    private void title(String text)
    {
        panelComponent.getChildren().add(
                TitleComponent.builder().text(text).color(Color.WHITE).build());
    }

    private void divider()
    {
        panelComponent.getChildren().add(LineComponent.builder().left(" ").build());
    }

    private void addRow(String left, String right, Color rightColor)
    {
        panelComponent.getChildren().add(
                LineComponent.builder().left(left).right(right).rightColor(rightColor).build());
    }

    private static String fmt(long value)
    {
        return String.format("%,d", value);
    }
}