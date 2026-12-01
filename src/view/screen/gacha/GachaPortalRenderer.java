package view.screen.gacha;

import model.characters.Hero;
import view.component.UITheme;
import view.component.sprite.SpriteColorPalette;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.util.List;

public class GachaPortalRenderer {
    private static final Color PORTAL_OUTER_COL = new Color(138, 66, 172);
    private static final Color PORTAL_INNER_COL = new Color(0, 175, 215);

    public static void drawIdlePortal(Graphics2D g2) {
        long tick = System.currentTimeMillis() / 16;
        AffineTransform old = g2.getTransform();
        Stroke oldStroke = g2.getStroke();

        g2.translate(960, 480);

        g2.rotate(tick * 0.02);
        g2.setColor(PORTAL_OUTER_COL);
        g2.setStroke(UITheme.STROKE_3_5);
        for (int a = 0; a < 360; a += 30) {
            g2.drawArc(-180, -180, 360, 360, a, 18);
        }

        g2.rotate(-tick * 0.045);
        g2.setColor(PORTAL_INNER_COL);
        g2.setStroke(UITheme.STROKE_2_5);
        g2.drawOval(-120, -120, 240, 240);

        g2.setTransform(old);
        g2.setStroke(oldStroke);

        g2.setColor(UITheme.TEXT_SECONDARY);
        g2.setFont(UITheme.FONT_SUBTITLE);
        FontMetrics fm = g2.getFontMetrics();
        String text = "PORTAL READY - PILIH 1x ATAU 10x SUMMON";
        g2.drawString(text, 960 - fm.stringWidth(text) / 2, 720);
    }

    public static void drawPortalChargeAnimation(Graphics2D g2, int tick, int maxTick, Color auraColor) {
        float progress = (float) tick / maxTick;
        AffineTransform old = g2.getTransform();
        Stroke oldStroke = g2.getStroke();

        g2.translate(960, 480);

        for (int i = 0; i < 12; i++) {
            double ang = (i * Math.PI / 6.0) + tick * 0.18;
            float dist = (1.0f - progress) * 320f + 15f;
            int px = (int) (Math.cos(ang) * dist);
            int py = (int) (Math.sin(ang) * dist);
            g2.setColor(auraColor);
            g2.fillRect(px - 5, py - 5, 10, 10);
            g2.setColor(Color.WHITE);
            g2.drawLine(px, py, (int) (px * 0.7f), (int) (py * 0.7f));
        }

        int r1 = (int) (70 + progress * 180);
        g2.rotate(tick * 0.22);
        g2.setColor(auraColor);
        g2.setStroke(UITheme.STROKE_3_5);
        g2.drawOval(-r1, -r1, r1 * 2, r1 * 2);

        g2.rotate(-tick * 0.4);
        int r2 = (int) (150 - progress * 80);
        g2.setColor(Color.WHITE);
        g2.setStroke(UITheme.STROKE_2_5);
        g2.drawRect(-r2, -r2, r2 * 2, r2 * 2);

        g2.setTransform(old);
        g2.setStroke(oldStroke);

        g2.setColor(Color.WHITE);
        g2.setFont(UITheme.FONT_HEADER_SM);
        FontMetrics fm = g2.getFontMetrics();
        String text = "MATERIALIZING HERO DATA...";
        g2.drawString(text, 960 - fm.stringWidth(text) / 2, 720);
    }

    public static Color getHighestRarityColor(List<Hero> batch) {
        boolean hasSSR = false, hasSR = false;
        for (Hero c : batch) {
            if ("SSR".equals(c.getRarity())) hasSSR = true;
            else if ("SR".equals(c.getRarity())) hasSR = true;
        }
        if (hasSSR) return SpriteColorPalette.RARITY_SSR;
        if (hasSR) return SpriteColorPalette.RARITY_SR;
        return SpriteColorPalette.RARITY_R;
    }
}
