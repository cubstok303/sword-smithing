package com.example;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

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
    }

    @Override
    public Dimension render(Graphics2D graphics)
    {
        if (client.getGameState() != GameState.LOGGED_IN)
        {
            return null;
        }

        panelComponent.getChildren().clear();
        panelComponent.setPreferredSize(new Dimension(220, 0));

        // Dividers appear only between sections that are actually shown
        boolean first = true;

        if (config.showSwordStack())
        {
            renderSwordStack();
            first = false;
        }

        if (config.showTrade())
        {
            if (!first) divider();
            renderTrade();
            first = false;
        }

        // Grand Exchange is hidden when there are no coins in inventory
        if (config.showGrandExchange() && state.getCoins() > 0)
        {
            if (!first) divider();
            renderGrandExchange();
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
        long price = config.swordPrice();
        long coins = state.getBuyerCoins();
        long traded = state.getTradedSwords();

        title("Trade");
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

        // Overpay depends on coins, sword price, and traded swords
        if (coins > 0 && price > 0 && traded > 0)
        {
            long over = SwordMath.overpay(coins, price, traded);
            if (over > 0)
            {
                addRow("Over", fmt(over), Color.GREEN);
            }
            else if (over < 0)
            {
                addRow("Short", fmt(-over), Color.RED);
            }
            else
            {
                addRow("Even", "0", Color.YELLOW);
            }
        }
        else
        {
            addRow("Overpay", INPUT, Color.WHITE);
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