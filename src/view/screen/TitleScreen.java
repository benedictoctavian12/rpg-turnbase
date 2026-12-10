package view.screen;

import view.component.CyberUIEffects;
import view.component.UIButton;
import view.component.UITheme;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;

public class TitleScreen {
    private static final Color RING_CYAN   = new Color(18, 92, 128);
    private static final Color RING_PURPLE = new Color(92, 48, 138);

    public static void render(Graphics2D g2, UIButton btnStart, UIButton btnQuit) {
        CyberUIEffects.drawCyberBackground(g2, false);
        long tick = System.currentTimeMillis() / 16;

        int centerX = 960;
        int centerY = 320;

        // Rotating Cyber Chrono Emblem using solid arc segments (avoids slow Java2D Dasher stroker)
        AffineTransform old = g2.getTransform();
        Stroke oldStroke = g2.getStroke();

        g2.translate(centerX, centerY);
        g2.rotate(tick * 0.015);
        g2.setColor(RING_CYAN);
        g2.setStroke(UITheme.STROKE_2_0);
        for (int a = 0; a < 360; a += 30) {
            g2.drawArc(-220, -220, 440, 440, a, 18);
        }

        g2.rotate(-tick * 0.03);
        g2.setColor(RING_PURPLE);
        g2.drawRect(-140, -140, 280, 280);

        g2.setTransform(old);
        g2.setStroke(oldStroke);

        CyberUIEffects.drawGlassCard(g2, centerX - 450, centerY - 130, 900, 260, UITheme.CYAN_BORDER, true);

        int floatY = (int) (Math.sin(tick * 0.08) * 6);

        g2.setFont(UITheme.FONT_TITLE_XL);
        FontMetrics fm = g2.getFontMetrics();
        String title = "CYBER - CHRONO";
        int titleX = centerX - fm.stringWidth(title) / 2;

        g2.setColor(UITheme.SHADOW_DARK);
        g2.drawString(title, titleX + 4, centerY - 20 + floatY + 4);
        g2.setColor(UITheme.CYAN_NEON);
        g2.drawString(title, titleX, centerY - 20 + floatY);

        g2.setColor(UITheme.GOLD);
        g2.setFont(UITheme.FONT_SUBTITLE);
        fm = g2.getFontMetrics();
        String subTitle = "DUAL-SQUAD 2D REALTIME ARPG GACHA ENGINE";
        g2.drawString(subTitle, centerX - fm.stringWidth(subTitle) / 2, centerY + 40);

        g2.setColor(UITheme.TEXT_SECONDARY);
        g2.setFont(UITheme.FONT_PLAIN_16);
        fm = g2.getFontMetrics();
        String desc = "5 Active DPS Vanguard  •  5 Auto-Resonance Off-Field Supports";
        g2.drawString(desc, centerX - fm.stringWidth(desc) / 2, centerY + 80);

        btnStart.draw(g2);
        btnQuit.draw(g2);
    }
}
