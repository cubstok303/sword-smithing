package com.example;

public class SwordSmithingState
{
    private long buyerCoins;
    private long tradedSwords;

    public long getBuyerCoins() { return buyerCoins; }
    public void setBuyerCoins(long value) { buyerCoins = Math.max(0, value); }

    public long getTradedSwords() { return tradedSwords; }
    public void setTradedSwords(long value) { tradedSwords = Math.max(0, value); }

    public void resetTrade()
    {
        buyerCoins = 0;
        tradedSwords = 0;
    }
}