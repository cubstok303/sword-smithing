package com.swordsmithing;

import com.google.inject.Singleton;

@Singleton
public class SwordSmithingState
{
    // Trade override: typed boxes are used only while this is on
    private boolean tradeOverride;
    private long typedCoins;
    private long typedSwords;

    // Trade window values, written by the trade reader
    private long readCoins;
    private long readSwords;
    private boolean tradeActive;

    // Splitter override (typed)
    private boolean override;
    private long typedBars;

    // Inventory counts (read from the game)
    private long swordStack;
    private long coins;
    private long bars;

    // Splitter hold: fixed until bars reach 0 or rise
    private long heldBars;
    private boolean holding;

    public boolean isTradeOverride() { return tradeOverride; }
    public void setTradeOverride(boolean on) { tradeOverride = on; }

    public void setTypedBuyerCoins(long value) { typedCoins = Math.max(0, value); }
    public void setTypedTradedSwords(long value) { typedSwords = Math.max(0, value); }

    // The overlay uses typed values when the override is on, otherwise the trade window
    public long getBuyerCoins() { return tradeOverride ? typedCoins : readCoins; }
    public long getTradedSwords() { return tradeOverride ? typedSwords : readSwords; }

    // True while a trade window is open
    public boolean isTradeActive() { return tradeActive; }

    // Called by the trade reader while a trade screen is open
    public void setReadTrade(long coinsOffered, long swordsOffered)
    {
        readCoins = Math.max(0, coinsOffered);
        readSwords = Math.max(0, swordsOffered);
        tradeActive = true;
    }

    // Called when the trade screen closes. Trade window values clear.
    public void setTradeWindowClosed()
    {
        readCoins = 0;
        readSwords = 0;
        tradeActive = false;
    }

    // Trade values clear on logout
    public void clearTrade()
    {
        typedCoins = 0;
        typedSwords = 0;
        readCoins = 0;
        readSwords = 0;
        tradeActive = false;
    }

    public boolean isOverride() { return override; }

    public void setOverride(boolean on)
    {
        override = on;
        if (!on)
        {
            // Unticking switches straight back to the inventory count
            holding = false;
            startHoldIfBars();
        }
    }

    public long getTypedBars() { return typedBars; }
    public void setTypedBars(long value) { typedBars = Math.max(0, value); }

    public void resetAll()
    {
        clearTrade();
        tradeOverride = false;
        override = false;
        typedBars = 0;
        holding = false;
        startHoldIfBars();
    }

    public long getSwordStack() { return swordStack; }
    public long getCoins() { return coins; }

    // Bars the splitter works from
    public long getSplitBars()
    {
        if (override)
        {
            return typedBars;
        }
        return holding ? heldBars : 0;
    }

    public void setInventory(long swords, long coinCount, long barCount)
    {
        swordStack = Math.max(0, swords);
        coins = Math.max(0, coinCount);

        long previous = bars;
        bars = Math.max(0, barCount);

        // Bars reached 0 or rose (new batch): release the hold
        if (bars == 0 || bars > previous)
        {
            holding = false;
        }

        if (!holding)
        {
            startHoldIfBars();
        }
    }

    private void startHoldIfBars()
    {
        if (bars > 0)
        {
            heldBars = bars;
            holding = true;
        }
    }
}