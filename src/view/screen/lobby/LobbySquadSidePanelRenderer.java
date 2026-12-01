package view.screen.lobby;

import model.characters.Hero;
import service.PartyManager;
import view.component.SpriteRenderer;
import view.component.UITheme;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.List;

public class LobbySquadSidePanelRenderer {

    public static void drawSquadSidePanels(Graphics2D g2, PartyManager party) {
        // Left Side Panel Dynamic Entries (card & 5 slot boxes pre-rendered in StaticScreenCache)
        g2.setColor(UITheme.CRIMSON_SOFT);
        g2.setFont(UITheme.FONT_BOLD_20);
        List<Hero> actList = party.getActiveParty();
        g2.drawString("ACTIVE DPS SQUAD (" + actList.size() + "/5)", 210, 175);

        for (int i = 0; i < 5; i++) {
            int ry = 200 + (i * 115);
            if (i < actList.size()) {
                Hero c = actList.get(i);
                SpriteRenderer.drawHero(g2, c, 255, ry + 56, 1.35f);

                g2.setColor(Color.WHITE);
                g2.setFont(UITheme.FONT_BOLD_18);
                String name = c.getName().length() > 17 ? c.getName().substring(0, 16) + "…" : c.getName();
                g2.drawString("[" + (i + 1) + "] " + name, 300, ry + 40);

                g2.setColor(UITheme.TEXT_SECONDARY);
                g2.setFont(UITheme.FONT_PLAIN_15);
                g2.drawString("Lv." + c.getLevel() + "  •  ATK " + c.getAttack(), 300, ry + 70);
            } else {
                g2.setColor(UITheme.TEXT_DISABLED);
                g2.setFont(UITheme.FONT_ITALIC_16);
                g2.drawString("[" + (i + 1) + "] Empty DPS Slot", 260, ry + 55);
            }
        }

        // Right Side Panel Dynamic Entries (card & 5 slot boxes pre-rendered in StaticScreenCache)
        g2.setColor(UITheme.EMERALD_SOFT);
        g2.setFont(UITheme.FONT_BOLD_20);
        List<Hero> supList = party.getInactiveParty();
        g2.drawString("AUTO-SUPPORT SQUAD (" + supList.size() + "/5)", 1350, 175);

        for (int i = 0; i < 5; i++) {
            int ry = 200 + (i * 115);
            if (i < supList.size()) {
                Hero c = supList.get(i);
                SpriteRenderer.drawHero(g2, c, 1395, ry + 56, 1.35f);

                g2.setColor(Color.WHITE);
                g2.setFont(UITheme.FONT_BOLD_18);
                String name = c.getName().length() > 17 ? c.getName().substring(0, 16) + "…" : c.getName();
                g2.drawString("[S" + (i + 1) + "] " + name, 1440, ry + 40);

                g2.setColor(UITheme.EMERALD_SOFT);
                g2.setFont(UITheme.FONT_PLAIN_15);
                g2.drawString(c.getRole() + "  •  Lv." + c.getLevel(), 1440, ry + 70);
            } else {
                g2.setColor(UITheme.TEXT_DISABLED);
                g2.setFont(UITheme.FONT_ITALIC_16);
                g2.drawString("[S" + (i + 1) + "] Empty Support Slot", 1390, ry + 55);
            }
        }
    }
}
