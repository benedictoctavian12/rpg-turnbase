package view.component.hud;

import model.characters.Hero;
import service.PartyManager;
import view.component.CyberUIEffects;
import view.component.UITheme;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.util.List;

public class BottomSquadSlotsHUD {
    private static final Color SLOT_ACTIVE_BG   = new Color(75, 40, 45);
    private static final Color SLOT_IDLE_BG     = new Color(28, 32, 45);
    private static final Color SLOT_IDLE_BORDER = new Color(90, 100, 120);
    private static final Color SUP_SLOT_BG      = new Color(25, 36, 38);
    private static final Color SUP_CD_BORDER    = new Color(80, 110, 130);
    private static final Color SUP_CD_READY_BAR = new Color(0, 230, 180);

    public static void drawBottomSquadPanels(Graphics2D g2, PartyManager partyManager) {
        Stroke oldStroke = g2.getStroke();

        // 1. Bottom-Left: 5 ACTIVE DPS SQUAD SLOTS [1 - 5]
        CyberUIEffects.drawGlassCard(g2, 30, 890, 910, 150, UITheme.CRIMSON_DARK, false);
        g2.setColor(UITheme.CRIMSON_SOFT);
        g2.setFont(UITheme.FONT_BOLD_18);
        g2.drawString("ACTIVE DPS SQUAD (Switch Manual: Tekan Angka [1] - [5])", 50, 922);

        List<Hero> activeParty = partyManager.getActiveParty();
        for (int i = 0; i < 5; i++) {
            int slotX = 50 + (i * 172);
            int slotY = 938;
            boolean isCurrent = (i == partyManager.getActiveIndex());

            g2.setColor(isCurrent ? SLOT_ACTIVE_BG : SLOT_IDLE_BG);
            g2.fillRect(slotX, slotY, 162, 88);

            g2.setColor(isCurrent ? UITheme.GOLD : SLOT_IDLE_BORDER);
            g2.setStroke(isCurrent ? UITheme.STROKE_2_0 : UITheme.STROKE_1_0);
            g2.drawRect(slotX, slotY, 162, 88);

            if (i < activeParty.size()) {
                Hero m = activeParty.get(i);
                g2.setColor(isCurrent ? Color.YELLOW : Color.WHITE);
                g2.setFont(UITheme.FONT_BOLD_16);
                String shortName = m.getSubRole().length() > 11 ? m.getSubRole().substring(0, 11) : m.getSubRole();
                g2.drawString("[" + (i + 1) + "] " + shortName, slotX + 12, slotY + 28);

                float hpR = Math.max(0f, (float) m.getCurrentHp() / m.getMaxHp());
                g2.setColor(Color.DARK_GRAY);
                g2.fillRect(slotX + 12, slotY + 38, 138, 10);
                g2.setColor(m.isAlive() ? UITheme.EMERALD : Color.RED);
                g2.fillRect(slotX + 12, slotY + 38, (int) (138 * hpR), 10);
                g2.setColor(Color.GRAY);
                g2.setStroke(UITheme.STROKE_1_0);
                g2.drawRect(slotX + 12, slotY + 38, 138, 10);

                g2.setColor(UITheme.TEXT_SECONDARY);
                g2.setFont(UITheme.FONT_PLAIN_14);
                int qCd = m.getSkillCdCurrent();
                g2.drawString("Lv." + m.getLevel() + (qCd == 0 ? " Q:RDY" : " Q:" + (qCd / 60 + 1) + "s"), slotX + 12, slotY + 72);
            } else {
                g2.setColor(UITheme.TEXT_DISABLED);
                g2.setFont(UITheme.FONT_PLAIN_15);
                g2.drawString("[" + (i + 1) + "] Empty", slotX + 42, slotY + 52);
            }
        }

        // 2. Bottom-Right: 5 INACTIVE AUTO-SUPPORT SQUAD SLOTS [S1 - S5]
        CyberUIEffects.drawGlassCard(g2, 980, 890, 910, 150, UITheme.EMERALD_DARK, false);
        g2.setColor(UITheme.EMERALD_SOFT);
        g2.setFont(UITheme.FONT_BOLD_18);
        g2.drawString("INACTIVE AUTO-SUPPORT SQUAD (Off-Field Auto Heal & Auto Buff)", 1000, 922);

        List<Hero> supportParty = partyManager.getInactiveParty();
        for (int i = 0; i < 5; i++) {
            int slotX = 1000 + (i * 172);
            int slotY = 938;

            g2.setColor(SUP_SLOT_BG);
            g2.fillRect(slotX, slotY, 162, 88);

            if (i < supportParty.size()) {
                Hero s = supportParty.get(i);
                int sCd = s.getSkillCdCurrent();
                boolean ready = (sCd == 0);

                g2.setColor(ready ? UITheme.EMERALD : SUP_CD_BORDER);
                g2.setStroke(ready ? UITheme.STROKE_2_0 : UITheme.STROKE_1_0);
                g2.drawRect(slotX, slotY, 162, 88);

                g2.setColor(Color.WHITE);
                g2.setFont(UITheme.FONT_BOLD_16);
                String roleText = s.getRole().length() > 8 ? s.getRole().substring(0, 8) : s.getRole();
                g2.drawString("[S" + (i + 1) + "] " + roleText, slotX + 12, slotY + 28);

                float cdRatio = 1.0f - ((float) sCd / Math.max(1, s.getSkillCdMax()));
                g2.setColor(Color.DARK_GRAY);
                g2.fillRect(slotX + 12, slotY + 38, 138, 10);
                g2.setColor(ready ? SUP_CD_READY_BAR : UITheme.GOLD);
                g2.fillRect(slotX + 12, slotY + 38, (int) (138 * cdRatio), 10);
                g2.setColor(Color.GRAY);
                g2.setStroke(UITheme.STROKE_1_0);
                g2.drawRect(slotX + 12, slotY + 38, 138, 10);

                g2.setColor(ready ? UITheme.EMERALD_SOFT : UITheme.TEXT_SECONDARY);
                g2.setFont(UITheme.FONT_PLAIN_14);
                int tenths = (sCd * 10) / 60;
                g2.drawString(ready ? "AUTO: STANDBY" : ("CD: " + (tenths / 10) + "." + (tenths % 10) + "s"),
                        slotX + 12, slotY + 72);
            } else {
                g2.setColor(SLOT_IDLE_BORDER);
                g2.setStroke(UITheme.STROKE_1_0);
                g2.drawRect(slotX, slotY, 162, 88);
                g2.setColor(UITheme.TEXT_DISABLED);
                g2.setFont(UITheme.FONT_PLAIN_15);
                g2.drawString("[S" + (i + 1) + "] Empty", slotX + 42, slotY + 52);
            }
        }
        g2.setStroke(oldStroke);
    }
}