package com.swordsmithing;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class SwordMathTest
{
    @Test
    public void tradeMatchesSpreadsheet()
    {
        assertEquals(105, SwordMath.maxBuy(4001500, 37800));
        assertEquals(-5300, SwordMath.overpay(4001500, 37800, 106));
        assertEquals(37750, SwordMath.equivalentPrice(4001500, 106));
    }

    @Test
    public void geMatchesSpreadsheet()
    {
        assertEquals(5811, SwordMath.barsAffordable(70339252, 12100));
        assertEquals(26152, SwordMath.leftoverCoins(70339252, 12100, 5811));
        assertEquals(12098, SwordMath.priceForThreeMore(70339252, 5811));
    }

    @Test
    public void splitMainSmithing()
    {
        SwordMath.Split s = SwordMath.split(3657, 5, true);
        assertEquals(729, s.perAccount);
        assertEquals(2916, s.tradeToAlts);
        assertEquals(741, s.leftOnMain);
    }

    @Test
    public void splitMainNotSmithing()
    {
        SwordMath.Split s = SwordMath.split(3657, 4, false);
        assertEquals(912, s.perAccount);
        assertEquals(9, s.extraOneAlt);
        assertEquals(0, s.leftOnMain);
    }
}