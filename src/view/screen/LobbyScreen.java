package view.screen;

import engine.GameState;
import model.characters.Hero;
import service.PartyManager;
import service.PlayerProfile;
import view.component.CyberUIEffects;
import view.component.SpriteRenderer;
import view.component.UIButton;
import view.component.UITheme;
import view.component.cyber.StaticScreenCache;
import view.screen.lobby.LobbySquadSidePanelRenderer;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

public class LobbyScreen {
    private static final Color PEDESTAL_FILL   = new Color(18, 52, 74);
    private static final Color PEDESTAL_BORDER = new Color(0, 175, 215);

    public static void render(Graphics2D g2, PlayerProfile profile, PartyManager party,
                              UIButton btnBattle, UIButton btnGacha, UIButton btnParty,
                              UIButton btnTrain, UIButton btnSettings) {
        // Blit pre-rendered static background + economy card + side panel frames & slot boxes
        StaticScreenCache.drawStaticScreen(g2, GameState.LOBBY, CyberUIEffects.vfxEnabled);

        // 1. Top Economy Dynamic Text
        g2.setColor(Color.WHITE);
        g2.setFont(UITheme.FONT_SUBTITLE);
        g2.drawString("COMMANDER: " + profile.getPlayerName(), 300, 76);

        g2.setColor(UITheme.CYAN_NEON);
        g2.drawString("◈ CYBER GEMS: " + profile.getCyberGems(), 1000, 76);

        g2.setColor(UITheme.GOLD);
        g2.drawString("⬡ CREDITS: " + profile.getCredits(), 1370, 76);

        // 2. Center Showcase Card: Active Vanguard Hero
        Hero leader = party.getActiveHero();
        if (leader != null) {
            Color rarCol = SpriteRenderer.getRarityColor(leader.getRarity());
            CyberUIEffects.drawGlassCard(g2, 640, 130, 640, 680, rarCol, true);

            g2.setColor(UITheme.CYAN_NEON);
            g2.setFont(UITheme.FONT_BOLD_18);
            FontMetrics fm = g2.getFontMetrics();
            String subRoleText = "ACTIVE VANGUARD • " + leader.getSubRole().toUpperCase();
            g2.drawString(subRoleText, 960 - fm.stringWidth(subRoleText) / 2, 175);

            g2.setColor(Color.WHITE);
            g2.setFont(UITheme.FONT_HEADER_MD);
            fm = g2.getFontMetrics();
            String title = leader.getName() + " [" + leader.getRarity() + "]";
            g2.drawString(title, 960 - fm.stringWidth(title) / 2, 220);

            g2.setColor(UITheme.TEXT_SECONDARY);
            g2.setFont(UITheme.FONT_PLAIN_18);
            String stats = "Lv." + leader.getLevel() + "  |  HP: " + leader.getMaxHp()
                    + "  |  ATK: " + leader.getAttack() + "  |  DEF: " + leader.getDefense();
            fm = g2.getFontMetrics();
            g2.drawString(stats, 960 - fm.stringWidth(stats) / 2, 260);

            g2.setColor(PEDESTAL_FILL);
            g2.fillOval(840, 560, 240, 48);
            g2.setColor(PEDESTAL_BORDER);
            g2.drawOval(840, 560, 240, 48);

            SpriteRenderer.drawHero(g2, leader, 960, 520, 3.2f);

            g2.setColor(UITheme.GOLD);
            g2.setFont(UITheme.FONT_BOLD_18);
            String upg = "Upgrade Cost: " + leader.getUpgradeCost() + " Credits";
            fm = g2.getFontMetrics();
            g2.drawString(upg, 960 - fm.stringWidth(upg) / 2, 650);

            btnTrain.draw(g2);
        }

        // 3. Dynamic Side Panel Squad Contents (frames/boxes already in StaticScreenCache)
        LobbySquadSidePanelRenderer.drawSquadSidePanels(g2, party);

        // 4. Bottom Navigation Buttons
        btnBattle.draw(g2);
        btnGacha.draw(g2);
        btnParty.draw(g2);
        btnSettings.draw(g2);
    }
}
