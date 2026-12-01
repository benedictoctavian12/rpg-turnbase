package view.screen.gacha;

import model.characters.Hero;
import view.component.CyberUIEffects;
import view.component.SpriteRenderer;
import view.component.UITheme;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;

public class GachaSingleCardRenderer {

    public static void drawSinglePullCard(Graphics2D g2, Hero c, float scale, int revealTick) {
        if (c == null) return;

        AffineTransform old = g2.getTransform();
        Stroke oldStroke = g2.getStroke();

        g2.translate(960, 480);
        g2.scale(scale, scale);

        Color rarityColor = SpriteRenderer.getRarityColor(c.getRarity());
        int cardW = 360, cardH = 480;
        int cardX = -cardW / 2, cardY = -cardH / 2;

        if (revealTick < 18) {
            int ringR = 120 + revealTick * 12;
            g2.setColor(rarityColor);
            g2.setStroke(UITheme.STROKE_2_5);
            g2.drawOval(-ringR, -ringR, ringR * 2, ringR * 2);
        }

        CyberUIEffects.drawGlassCard(g2, cardX, cardY, cardW, cardH, rarityColor, true);

        g2.setColor(rarityColor);
        g2.setFont(UITheme.FONT_HEADER_SM);
        String badge = "★ " + c.getRarity() + " ★";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(badge, -fm.stringWidth(badge) / 2, cardY + 48);

        SpriteRenderer.drawHero(g2, c, 0, cardY + 160, 2.4f);

        g2.setColor(Color.WHITE);
        g2.setFont(UITheme.FONT_HEADER_SM);
        fm = g2.getFontMetrics();
        g2.drawString(c.getName(), -fm.stringWidth(c.getName()) / 2, cardY + 260);

        g2.setColor(UITheme.CYAN_ACCENT);
        g2.setFont(UITheme.FONT_BOLD_18);
        String roleText = c.getRole() + " • " + c.getSubRole();
        fm = g2.getFontMetrics();
        g2.drawString(roleText, -fm.stringWidth(roleText) / 2, cardY + 295);

        g2.setColor(UITheme.TEXT_SECONDARY);
        g2.setFont(UITheme.FONT_PLAIN_18);
        g2.drawString("Base HP  : " + c.getMaxHp(), cardX + 45, cardY + 345);
        g2.drawString("Base ATK : " + c.getAttack(), cardX + 45, cardY + 380);
        g2.drawString("Base DEF : " + c.getDefense(), cardX + 45, cardY + 415);

        g2.setColor(c.isVanguardEligible() ? UITheme.CRIMSON_SOFT : UITheme.EMERALD_SOFT);
        g2.setFont(UITheme.FONT_BOLD_16);
        String squadType = c.isVanguardEligible() ? "[ACTIVE DPS SQUAD]" : "[INACTIVE AUTO-SUPPORT]";
        fm = g2.getFontMetrics();
        g2.drawString(squadType, -fm.stringWidth(squadType) / 2, cardY + 455);

        g2.setStroke(oldStroke);
        g2.setTransform(old);
    }
}
