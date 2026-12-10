package view.component.sprite;

import model.characters.Hero;
import view.component.UITheme;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

public class CharacterBodyRenderer {
    private static final Color SHADOW_COLOR   = new Color(8, 10, 16);
    private static final Color SSR_ORB_COLOR  = new Color(255, 230, 80);
    private static final Color DEF_RING_COLOR = new Color(90, 200, 255);
    private static final Color ATK_RING_COLOR = new Color(255, 190, 40);
    private static final Color LEG_COLOR      = new Color(30, 35, 48);
    private static final Color HEAD_COLOR     = new Color(40, 46, 62);

    private static final Polygon CAPE_POLY  = new Polygon(new int[]{-8, 8, 14, -14}, new int[]{-4, -4, 14, 14}, 4);
    private static final Polygon CREST_POLY = new Polygon(new int[]{0, -5, 0, 5}, new int[]{-28, -20, -22, -20}, 4);

    public static void drawAuraAndShadow(Graphics2D g2, Hero h, Color rarityColor, float bob, long tick) {
        g2.setColor(SHADOW_COLOR);
        g2.fillOval(-18, 12, 36, 10);

        g2.setColor(rarityColor);
        g2.setStroke(UITheme.STROKE_1_5);
        g2.drawOval(-20, 10, 40, 12);

        if ("SSR".equals(h.getRarity())) {
            double angle = (tick * 0.05) % (Math.PI * 2);
            int orbX = (int) (Math.cos(angle) * 20);
            int orbY = 16 + (int) (Math.sin(angle) * 6);
            g2.setColor(SSR_ORB_COLOR);
            g2.fillRect(orbX - 3, orbY - 3, 6, 6);
        }

        if (h.getBonusDefTimer() > 0) {
            g2.setColor(DEF_RING_COLOR);
            g2.setStroke(UITheme.STROKE_1_5);
            int baseAng = (int) ((tick * 4) % 360);
            int oy = -24 + (int) bob;
            for (int a = 0; a < 360; a += 90) {
                g2.drawArc(-24, oy, 48, 48, baseAng + a, 55);
            }
        }
        if (h.getBonusAtkTimer() > 0) {
            g2.setColor(ATK_RING_COLOR);
            g2.setStroke(UITheme.STROKE_1_5);
            int auraR = 21 + (int) (Math.sin(tick * 0.25) * 2);
            g2.drawOval(-auraR, -auraR + (int) bob, auraR * 2, auraR * 2);
        }
    }

    public static void drawChibiBody(Graphics2D g2, Color primary, Color accent, Color rarityColor, boolean moving, long tick) {
        g2.setColor(primary);
        g2.fillPolygon(CAPE_POLY);

        int legOffset = moving ? (int) (Math.sin(tick * 0.4) * 4) : 0;
        g2.setColor(LEG_COLOR);
        g2.fillRect(-9, 7 + legOffset, 6, 9);
        g2.fillRect(3, 7 - legOffset, 6, 9);

        g2.setColor(primary);
        g2.fillRect(-11, -7, 22, 16);
        g2.setColor(accent);
        g2.setStroke(UITheme.STROKE_1_5);
        g2.drawRect(-11, -7, 22, 16);

        g2.setColor(Color.WHITE);
        g2.fillRect(-3, -2, 6, 6);
        g2.setColor(accent);
        g2.drawRect(-4, -3, 8, 8);

        g2.setColor(HEAD_COLOR);
        g2.fillRect(-15, -7, 6, 8);
        g2.fillRect(9, -7, 6, 8);
        g2.setColor(accent);
        g2.drawRect(-15, -7, 6, 8);
        g2.drawRect(9, -7, 6, 8);

        g2.setColor(HEAD_COLOR);
        g2.fillOval(-10, -22, 20, 17);
        g2.setColor(primary);
        g2.fillArc(-11, -23, 22, 14, 0, 180);

        g2.setColor(rarityColor);
        g2.fillPolygon(CREST_POLY);

        g2.setColor(accent);
        g2.fillRect(-7, -15, 14, 4);
        g2.setColor(Color.WHITE);
        g2.fillRect(-5, -14, 4, 2);
        g2.fillRect(2, -14, 4, 2);
    }
}
