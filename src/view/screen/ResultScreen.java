package view.screen;

import engine.GameCanvas;
import service.StageManager;
import view.component.CyberUIEffects;
import view.component.UIButton;
import view.component.UITheme;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

public class ResultScreen {
    public static void render(Graphics2D g2, boolean victory, StageManager stage,
                              int gems, int credits, UIButton btnReturn) {
        CyberUIEffects.drawCyberBackground(g2, false);

        int centerX = GameCanvas.BASE_WIDTH / 2;
        int cardW = 760;
        int cardH = 440;
        int cardX = centerX - cardW / 2;
        int cardY = 220;

        Color accent = victory ? UITheme.EMERALD : UITheme.CRIMSON;
        CyberUIEffects.drawGlassCard(g2, cardX, cardY, cardW, cardH, accent, true);

        g2.setFont(UITheme.FONT_TITLE_LG);
        FontMetrics fm = g2.getFontMetrics();

        if (victory) {
            g2.setColor(UITheme.EMERALD);
            String header = "STAGE CLEARED!";
            g2.drawString(header, centerX - fm.stringWidth(header) / 2, cardY + 90);

            g2.setColor(Color.WHITE);
            g2.setFont(UITheme.FONT_PLAIN_20);
            fm = g2.getFontMetrics();
            String desc = "Overlord Stage Boss berhasil ditumbangkan!";
            g2.drawString(desc, centerX - fm.stringWidth(desc) / 2, cardY + 150);

            g2.setFont(UITheme.FONT_HEADER_SM);
            fm = g2.getFontMetrics();
            g2.setColor(UITheme.CYAN_NEON);
            String gemStr = "◈ +" + gems + " Cyber Gems";
            g2.drawString(gemStr, centerX - fm.stringWidth(gemStr) / 2, cardY + 230);

            g2.setColor(UITheme.GOLD);
            String credStr = "⬡ +" + credits + " Credits";
            g2.drawString(credStr, centerX - fm.stringWidth(credStr) / 2, cardY + 280);

            g2.setColor(UITheme.EMERALD_SOFT);
            g2.setFont(UITheme.FONT_BOLD_20);
            fm = g2.getFontMetrics();
            String nextStr = "Stage Berikutnya Terbuka: STAGE " + stage.getCurrentStage();
            g2.drawString(nextStr, centerX - fm.stringWidth(nextStr) / 2, cardY + 360);
        } else {
            g2.setColor(UITheme.CRIMSON);
            String header = "SQUAD DEFEATED!";
            g2.drawString(header, centerX - fm.stringWidth(header) / 2, cardY + 100);

            g2.setColor(UITheme.TEXT_SECONDARY);
            g2.setFont(UITheme.FONT_PLAIN_20);
            fm = g2.getFontMetrics();
            String desc = "Seluruh anggota Active DPS Squad telah gugur.";
            g2.drawString(desc, centerX - fm.stringWidth(desc) / 2, cardY + 190);

            g2.setColor(UITheme.GOLD);
            g2.setFont(UITheme.FONT_BOLD_18);
            fm = g2.getFontMetrics();
            String tip = "Tip: Pasang Healer & Defender di Inactive Support Squad atau Upgrade Level Hero!";
            g2.drawString(tip, centerX - fm.stringWidth(tip) / 2, cardY + 265);
        }

        btnReturn.draw(g2);
    }
}
