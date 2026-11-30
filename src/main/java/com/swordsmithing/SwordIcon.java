package com.swordsmithing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

// Original 16x16 sidebar icon. Not a copy of any game sprite.
public final class SwordIcon
{
    private SwordIcon() {}

    public static BufferedImage create()
    {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color blade = new Color(0x435B65);
        Color bladeLight = new Color(0x7FA3B3);
        Color gold = new Color(0xD4A72C);
        Color grip = new Color(0x8B5A2B);

        // Grip, running from the hilt down to the bottom-left
        g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(grip);
        g.drawLine(6, 9, 2, 13);

        // Crossguard, across the hilt
        g.setColor(gold);
        g.drawLine(4, 7, 8, 11);

        // Blade, tip pointing to the top-right corner
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g.setColor(blade);
        g.drawLine(7, 8, 14, 1);

        // Blade tip
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(14, 1, 15, 0);

        // Blade highlight along one edge
        g.setStroke(new BasicStroke(1f));
        g.setColor(bladeLight);
        g.drawLine(8, 7, 13, 2);

        // Pommel
        g.setColor(gold);
        g.fillOval(0, 12, 3, 3);

        g.dispose();
        return img;
    }
}