package com.example;

import com.google.inject.Inject;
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

        renderTrade();

        return super.render(graphics);
    }

    private void renderTrade()
    {
        panelComponent.getChildren().add(
                TitleComponent.builder().text("Trade").color(Color.WHITE).build());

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