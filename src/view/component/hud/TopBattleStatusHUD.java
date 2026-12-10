package view.component.hud;

import model.characters.Hero;
import model.npc.Enemy;
import service.PartyManager;
import service.StageManager;
import view.component.CyberUIEffects;
import view.component.UITheme;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.List;

public class TopBattleStatusHUD {
    private static final Color HP_BAR_BG     = new Color(30, 35, 48);
    private static final Color BOSS_BAR_BG   = new Color(35, 20, 25);
    private static final Color BOSS_BAR_FILL = new Color(231, 50, 60);
    private static final Color ATK_BADGE_BG  = new Color(215, 135, 15);
    private static final Color PULSE_ORANGE  = new Color(255, 110, 50);

    private static float displayedHpRatio = 1.0f;
    private static float displayedBossHpRatio = 1.0f;

    private static String formatSecondsTenths(int ticks) {
        int tenths = (ticks * 10) / 60;
        return (tenths / 10) + "." + (tenths % 10) + "s";
    }

    public static void drawTopPanels(Graphics2D g2, Hero activeHero, PartyManager partyManager, StageManager stageManager, List<Enemy> enemies) {
        CyberUIEffects.drawGlassCard(g2, 30, 34, 580, 178, UITheme.CYAN_BORDER, false);

        g2.setFont(UITheme.FONT_BOLD_18);
        g2.setColor(UITheme.CYAN_NEON);
        g2.drawString("STAGE " + stageManager.getCurrentStage() + "  |  CREEPS: "
                + stageManager.getCreepsDefeated() + " / " + stageManager.getCreepsRequired(), 55, 68);

        if (activeHero != null) {
            g2.setColor(Color.WHITE);
            g2.setFont(UITheme.FONT_SUBTITLE);
            g2.drawString(activeHero.getName() + " [" + activeHero.getRarity() + " Lv." + activeHero.getLevel() + "]", 55, 100);

            float targetRatio = Math.max(0f, Math.min(1f, (float) activeHero.getCurrentHp() / activeHero.getMaxHp()));
            displayedHpRatio += (targetRatio - displayedHpRatio) * 0.2f;

            g2.setColor(HP_BAR_BG);
            g2.fillRect(55, 112, 360, 20);
            g2.setColor(UITheme.EMERALD);
            g2.fillRect(55, 112, (int) (360 * displayedHpRatio), 20);

            g2.setColor(Color.WHITE);
            g2.setFont(UITheme.FONT_BOLD_16);
            g2.drawString(activeHero.getCurrentHp() + "/" + activeHero.getMaxHp(), 430, 128);

            int badgeX = 55;
            if (activeHero.getBonusDefTimer() > 0) {
                g2.setColor(UITheme.ROYAL_BLUE_DK);
                g2.fillRect(badgeX, 140, 165, 24);
                g2.setColor(Color.WHITE);
                g2.setFont(UITheme.FONT_BOLD_14);
                g2.drawString("DEF +" + activeHero.getBonusDefAmount() + " (" + formatSecondsTenths(activeHero.getBonusDefTimer()) + ")",
                        badgeX + 8, 157);
                badgeX += 175;
            }
            if (activeHero.getBonusAtkTimer() > 0) {
                g2.setColor(ATK_BADGE_BG);
                g2.fillRect(badgeX, 140, 165, 24);
                g2.setColor(Color.WHITE);
                g2.setFont(UITheme.FONT_BOLD_14);
                g2.drawString("ATK +" + activeHero.getBonusAtkAmount() + " (" + formatSecondsTenths(activeHero.getBonusAtkTimer()) + ")",
                        badgeX + 8, 157);
            }

            g2.setFont(UITheme.FONT_BOLD_16);
            int qCd = activeHero.getSkillCdCurrent();
            int rCd = activeHero.getUltCdCurrent();
            String qText = qCd == 0 ? "[Q] SKILL READY" : ("[Q] CD " + formatSecondsTenths(qCd));
            String rText = rCd == 0 ? "[R] ULT READY" : ("[R] CD " + formatSecondsTenths(rCd));

            g2.setColor(qCd == 0 ? Color.CYAN : UITheme.TEXT_MUTED);
            g2.drawString(qText, 55, 192);

            g2.setColor(rCd == 0 ? UITheme.GOLD : UITheme.TEXT_MUTED);
            g2.drawString(rText, 280, 192);
        }

        for (Enemy en : enemies) {
            if (en.isBoss()) {
                CyberUIEffects.drawGlassCard(g2, 660, 25, 600, 80, UITheme.CRIMSON, true);

                float bossTarget = Math.max(0f, Math.min(1f, (float) en.getCurrentHp() / en.getMaxHp()));
                displayedBossHpRatio += (bossTarget - displayedBossHpRatio) * 0.2f;

                g2.setColor(BOSS_BAR_BG);
                g2.fillRect(685, 62, 550, 22);

                g2.setColor(BOSS_BAR_FILL);
                g2.fillRect(685, 62, (int) (550 * displayedBossHpRatio), 22);

                g2.setColor(UITheme.GOLD_SOFT);
                g2.setFont(UITheme.FONT_BOLD_18);
                g2.drawString("⚠ OVERLORD STAGE BOSS  —  " + en.getCurrentHp() + " / " + en.getMaxHp(), 690, 52);
                break;
            }
        }

        if (!stageManager.isBossActive()) {
            boolean ready = stageManager.canChallengeBoss(partyManager.getActiveParty());
            long pulse = (System.currentTimeMillis() / 200) % 2;

            g2.setColor(ready ? (pulse == 0 ? UITheme.GOLD : PULSE_ORANGE) : UITheme.TEXT_SECONDARY);
            g2.setFont(ready ? UITheme.FONT_BOLD_20 : UITheme.FONT_PLAIN_18);

            String msg = ready ? "★ TEKAN [B] UNTUK MEMANGGIL STAGE BOSS! ★"
                    : "Kalahkan " + stageManager.getCreepsRequired() + " Creeps untuk menantang Boss Stage [B]";

            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, 960 - fm.stringWidth(msg) / 2, 65);
        }
    }
}
