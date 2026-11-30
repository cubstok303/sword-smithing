package com.swordsmithing;

public final class SwordMath
{
    private SwordMath() {}

    // Trade section
    public static long maxBuy(long coins, long swordPrice)
    {
        if (coins <= 0 || swordPrice <= 0) return 0;
        return coins / swordPrice;
    }

    public static long overpay(long coins, long swordPrice, long traded)
    {
        return coins - traded * swordPrice;
    }

    public static long equivalentPrice(long coins, long traded)
    {
        return Math.round((double) coins / traded);
    }

    // GE section
    public static long barsAffordable(long cash, long barPrice)
    {
        if (cash <= 0 || barPrice <= 0) return 0;
        return (cash / barPrice / 3) * 3;
    }

    public static long leftoverCoins(long cash, long barPrice, long bars)
    {
        return cash - bars * barPrice;
    }

    public static long priceForThreeMore(long cash, long bars)
    {
        return cash / (bars + 3);
    }

    // Splitter section
    public static final class Split
    {
        public final long perAccount;   // bars each receiving account gets
        public final long extraOneAlt;  // main not smithing: remainder groups added to one alt
        public final long tradeToAlts;  // total bars leaving main
        public final long leftOnMain;   // bars that stay on main

        Split(long perAccount, long extraOneAlt, long tradeToAlts, long leftOnMain)
        {
            this.perAccount = perAccount;
            this.extraOneAlt = extraOneAlt;
            this.tradeToAlts = tradeToAlts;
            this.leftOnMain = leftOnMain;
        }
    }

    public static Split split(long bars, int accounts, boolean mainSmithing)
    {
        if (bars <= 0 || accounts < 1) return new Split(0, 0, 0, 0);

        long groups = bars / 3;
        long per = (groups / accounts) * 3;

        if (mainSmithing)
        {
            // Main is one of the accounts and keeps its share plus any leftover
            long toAlts = (accounts - 1) * per;
            return new Split(per, 0, toAlts, bars - toAlts);
        }

        // Main is not smithing: all full groups go to alts, leftover groups go to one alt
        long extra = (groups % accounts) * 3;
        long toAlts = groups * 3;
        return new Split(per, extra, toAlts, bars % 3);
    }
}