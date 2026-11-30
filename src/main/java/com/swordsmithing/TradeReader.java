package com.swordsmithing;

import net.runelite.api.Client;
import net.runelite.api.ItemID;
import net.runelite.api.widgets.Widget;

// Reads the offers on the trade screen. Read-only.
public class TradeReader
{
    private static final int TRADE_GROUP = 335;
    private static final int CONFIRM_GROUP = 334;
    private static final int NOTED_RUNE_2H_SWORD = 1320;

    private enum Side { NONE, OURS, THEIRS }

    public static class TradeOffers
    {
        public long coins;   // partner's coins
        public long swords;  // your noted swords offered
        boolean foundOurs;
        boolean foundTheirs;
        Side side = Side.NONE;
    }

    private final Client client;

    public TradeReader(Client client)
    {
        this.client = client;
    }

    // Returns null when the trade screen is not open
    public TradeOffers read()
    {
        for (int child = 0; child < 100; child++)
        {
            Widget root = client.getWidget(TRADE_GROUP, child);
            if (root == null || root.isHidden())
            {
                continue;
            }

            TradeOffers offers = new TradeOffers();
            scan(root, offers, 0);
            if (offers.foundOurs && offers.foundTheirs)
            {
                return offers;
            }
        }
        return null;
    }

    // Walks the widget tree in the same order the labels and items appear,
    // so each item is counted for whichever side's label came before it
    private void scan(Widget widget, TradeOffers offers, int depth)
    {
        if (widget == null || widget.isHidden() || depth > 6)
        {
            return;
        }

        String text = clean(widget.getText());
        if (text.startsWith("Your offer") || text.startsWith("You offer"))
        {
            offers.side = Side.OURS;
            offers.foundOurs = true;
        }
        else if (text.contains(" offers:"))
        {
            offers.side = Side.THEIRS;
            offers.foundTheirs = true;
        }

        int itemId = widget.getItemId();
        if (itemId != -1)
        {
            int qty = widget.getItemQuantity();
            if (offers.side == Side.OURS && itemId == NOTED_RUNE_2H_SWORD)
            {
                offers.swords += qty;
            }
            else if (offers.side == Side.THEIRS && itemId == ItemID.COINS_995)
            {
                offers.coins += qty;
            }
        }

        Widget[] dynamic = widget.getDynamicChildren();
        if (dynamic != null)
        {
            for (Widget w : dynamic)
            {
                scan(w, offers, depth + 1);
            }
        }

        Widget[] stat = widget.getStaticChildren();
        if (stat != null)
        {
            for (Widget w : stat)
            {
                scan(w, offers, depth + 1);
            }
        }
    }

    // True while the confirmation screen is open after both sides accept
    public boolean isConfirmOpen()
    {
        for (int child = 0; child < 60; child++)
        {
            Widget w = client.getWidget(CONFIRM_GROUP, child);
            if (w != null && !w.isHidden())
            {
                return true;
            }
        }
        return false;
    }

    // Removes the color and line-break tags the game puts in trade text
    private static String clean(String text)
    {
        if (text == null)
        {
            return "";
        }
        return text.replaceAll("<[^>]*>", "").replace("\u00a0", " ").trim();
    }
}