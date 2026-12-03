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

    //welcome ("click here to play") screen is open
    private boolean welcomeOpen;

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

    public synchronized boolean isTradeOverride() { return tradeOverride; }
    public synchronized void setTradeOverride(boolean on) { tradeOverride = on; }

    public synchronized void setTypedBuyerCoins(long value) { typedCoins = Math.max(0, value); }
    public synchronized void setTypedTradedSwords(long value) { typedSwords = Math.max(0, value); }

    // The overlay uses typed values when the override is on, otherwise the trade window
    public synchronized long getBuyerCoins() { return tradeOverride ? typedCoins : readCoins; }
    public synchronized long getTradedSwords() { return tradeOverride ? typedSwords : readSwords; }

    // True while a trade window is open
    public synchronized boolean isTradeActive() { return tradeActive; }
    public boolean isWelcomeOpen() { return welcomeOpen; }
    public void setWelcomeOpen(boolean open) { welcomeOpen = open; }

    // Called by the trade reader while a trade screen is open
    public synchronized void setReadTrade(long coinsOffered, long swordsOffered)
    {
        readCoins = Math.max(0, coinsOffered);
        readSwords = Math.max(0, swordsOffered);
        tradeActive = true;
    }

    // Called when the trade screen closes. Trade window values clear.
    public synchronized void setTradeWindowClosed()
    {
        readCoins = 0;
        readSwords = 0;
        tradeActive = false;
    }

    // Trade values clear on logout
    public synchronized void clearTrade()
    {
        typedCoins = 0;
        typedSwords = 0;
        readCoins = 0;
        readSwords = 0;
        tradeActive = false;
    }

    public synchronized void setOverride(boolean on)
    {
        override = on;
        if (!on)
        {
            // Unticking switches straight back to the inventory count
            holding = false;
            startHoldIfBars();
        }
    }

    public synchronized void setTypedBars(long value) { typedBars = Math.max(0, value); }

    public synchronized void resetAll()
    {
        clearTrade();
        tradeOverride = false;
        override = false;
        typedBars = 0;
        holding = false;
        startHoldIfBars();
    }

    public synchronized long getSwordStack() { return swordStack; }
    public synchronized long getCoins() { return coins; }

    // Bars the splitter works from
    public synchronized long getSplitBars()
    {
        if (override)
        {
            return typedBars;
        }
        return holding ? heldBars : 0;
    }

    public synchronized void setInventory(long swords, long coinCount, long barCount)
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