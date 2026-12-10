package view.screen.party;

import model.characters.Hero;
import view.component.CyberUIEffects;
import view.component.SpriteRenderer;
import view.component.UITheme;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

public class SquadSlotCardRenderer {
    private static final Color EMPTY_BORDER = new Color(70, 80, 100);
    private static final Color UNEQUIP_BG   = new Color(165, 45, 45);

    public static void drawSquadSlotCard(Graphics2D g2, int x, int y, int w, int h,
                                         String slotTitle, Hero c, boolean isSelected,
                                         boolean canUnequip, Color themeColor) {
        Color border = isSelected ? UITheme.GOLD : (c != null ? themeColor : EMPTY_BORDER);
        CyberUIEffects.drawGlassCard(g2, x, y, w, h, border, isSelected);

        g2.setColor(isSelected ? UITheme.GOLD_SOFT : UITheme.TEXT_SECONDARY);
        g2.setFont(UITheme.FONT_BOLD_12);
        g2.drawString(slotTitle, x + 12, y + 20);

        if (c != null) {
            Color rarCol = SpriteRenderer.getRarityColor(c.getRarity());
            g2.setColor(rarCol);
            g2.setFont(UITheme.FONT_BOLD_13);
            int rarRightOffset = canUnequip ? 78 : 50;
            g2.drawString("★" + c.getRarity(), x + w - rarRightOffset, y + 20);

            if (canUnequip) {
                int ux = x + w - 32;
                int uy = y + 6;
                g2.setColor(UNEQUIP_BG);
                g2.fillRect(ux, uy, 24, 22);
                g2.setColor(Color.WHITE);
                g2.setFont(UITheme.FONT_BOLD_13);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("×", ux + (24 - fm.stringWidth("×")) / 2, uy + 16);
            }

            SpriteRenderer.drawHero(g2, c, x + 38, y + 62, 1.05f);

            g2.setColor(Color.WHITE);
            g2.setFont(UITheme.FONT_BOLD_14);
            g2.drawString(trimText(c.getName(), 20), x + 76, y + 42);

            g2.setColor(SpriteRenderer.getRoleAccentColor(c.getRole(), c.getSubRole()));
            g2.setFont(UITheme.FONT_PLAIN_13);
            g2.drawString(c.getRole() + " • " + c.getSubRole(), x + 76, y + 60);

            g2.setColor(UITheme.TEXT_SECONDARY);
            g2.setFont(UITheme.FONT_PLAIN_12);
            g2.drawString("Lv." + c.getLevel() + "  |  HP: " + c.getMaxHp(), x + 76, y + 78);
            g2.drawString("ATK: " + c.getAttack() + "  |  DEF: " + c.getDefense(), x + 76, y + 94);
        } else {
            g2.setColor(UITheme.TEXT_DISABLED);
            g2.setFont(UITheme.FONT_ITALIC_16);
            g2.drawString("[ EMPTY SLOT ]", x + 95, y + 58);
            g2.setFont(UITheme.FONT_PLAIN_12);
            g2.drawString("Klik slot lalu pilih Hero di bawah", x + 72, y + 80);
        }
    }

    private static String trimText(String s, int maxLen) {
        return s.length() <= maxLen ? s : s.substring(0, maxLen - 1) + "…";
    }
}
