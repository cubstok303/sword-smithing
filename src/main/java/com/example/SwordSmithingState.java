package com.example;

import com.google.inject.Singleton;

@Singleton
public class SwordSmithingState
{
    // Trade inputs (typed in the sidebar)
    private long buyerCoins;
    private long tradedSwords;

    // Splitter override (typed in the sidebar)
    private boolean override;
    private long typedBars;

    // Inventory counts (read from the game)
    private long swordStack;
    private long coins;
    private long bars;

    // Splitter hold: fixed until bars reach 0 or rise
    private long heldBars;
    private boolean holding;

    public long getBuyerCoins() { return buyerCoins; }
    public void setBuyerCoins(long value) { buyerCoins = Math.max(0, value); }

    public long getTradedSwords() { return tradedSwords; }
    public void setTradedSwords(long value) { tradedSwords = Math.max(0, value); }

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
        buyerCoins = 0;
        tradedSwords = 0;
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