package view.component.cyber;

import view.component.UITheme;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Stroke;

public class CyberButtonRenderer {
    private static final Color DROP_SHADOW  = new Color(6, 8, 14);
    private static final Color BORDER_IDLE  = new Color(165, 205, 230);
    private static final Color BORDER_HOVER = new Color(235, 250, 255);

    public static void drawCyberButton(Graphics2D g2, int x, int y, int width, int height,
                                       String text, float hoverAnim,
                                       Color bodyColor, Color topGlossColor, Color bottomShadeColor) {
        Stroke oldStroke = g2.getStroke();
        boolean hovered = hoverAnim > 0.05f;
        int expandX = hovered ? (int) (hoverAnim * 4) : 0;
        int expandY = hovered ? (int) (hoverAnim * 2) : 0;
        int drawX = x - expandX / 2;
        int drawY = y - expandY / 2 - (hovered ? (int) (hoverAnim * 2) : 0);
        int drawW = width + expandX;
        int drawH = height + expandY;

        // Opaque drop shadow
        g2.setColor(DROP_SHADOW);
        g2.fillRect(drawX + 3, drawY + 4, drawW, drawH);

        // Opaque 3-band hardware-accelerated bevel fill (zero GradientPaint rasterization!)
        g2.setColor(bodyColor);
        g2.fillRect(drawX, drawY, drawW, drawH);

        int topBand = Math.max(4, drawH / 3);
        g2.setColor(topGlossColor);
        g2.fillRect(drawX + 2, drawY + 2, drawW - 4, topBand);

        g2.setColor(bottomShadeColor);
        g2.fillRect(drawX + 2, drawY + drawH - topBand, drawW - 4, topBand - 2);

        // Crisp cyber border
        g2.setColor(hovered ? BORDER_HOVER : BORDER_IDLE);
        g2.setStroke(hovered ? UITheme.STROKE_2_0 : UITheme.STROKE_1_0);
        g2.drawRect(drawX, drawY, drawW, drawH);

        // Neon corner accents
        g2.setColor(hovered ? UITheme.GOLD : UITheme.CYAN_NEON);
        g2.setStroke(UITheme.STROKE_2_0);
        g2.drawLine(drawX, drawY + 8, drawX, drawY);
        g2.drawLine(drawX, drawY, drawX + 10, drawY);
        g2.drawLine(drawX + drawW, drawY + drawH - 8, drawX + drawW, drawY + drawH);
        g2.drawLine(drawX + drawW, drawY + drawH, drawX + drawW - 10, drawY + drawH);

        // Centered label
        g2.setFont(UITheme.FONT_BOLD_14);
        FontMetrics fm = g2.getFontMetrics();
        int textX = drawX + (drawW - fm.stringWidth(text)) / 2;
        int textY = drawY + (drawH - fm.getHeight()) / 2 + fm.getAscent();

        g2.setColor(DROP_SHADOW);
        g2.drawString(text, textX + 1, textY + 1);
        g2.setColor(Color.WHITE);
        g2.drawString(text, textX, textY);

        g2.setStroke(oldStroke);
    }
}
