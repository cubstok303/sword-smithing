package com.example;

import com.google.inject.Singleton;

@Singleton
public class SwordSmithingState
{
    // Trade inputs (typed in the sidebar)
    private long buyerCoins;
    private long tradedSwords;

    // Inventory counts (read from the game)
    private long swordStack;
    private long coins;
    private long bars;

    // Splitter basis: held until the bar count reaches 0 or rises
    private long heldBars;
    private boolean holding;

    public long getBuyerCoins() { return buyerCoins; }
    public void setBuyerCoins(long value) { buyerCoins = Math.max(0, value); }

    public long getTradedSwords() { return tradedSwords; }
    public void setTradedSwords(long value) { tradedSwords = Math.max(0, value); }

    public void resetTrade()
    {
        buyerCoins = 0;
        tradedSwords = 0;
    }

    public long getSwordStack() { return swordStack; }
    public long getCoins() { return coins; }
    public long getBars() { return bars; }

    // Bars the splitter works from. Zero when no hold is active.
    public long getSplitBars() { return holding ? heldBars : 0; }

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

        // Start a new hold from the current count
        if (!holding && bars > 0)
        {
            heldBars = bars;
            holding = true;
        }
    }
}