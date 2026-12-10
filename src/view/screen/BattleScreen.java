package view.screen;

import model.characters.Hero;
import model.npc.Enemy;
import service.PartyManager;
import service.StageManager;
import view.component.CyberUIEffects;
import view.component.DamageText;
import view.component.MainHUD;
import view.component.UIButton;
import view.component.UITheme;
import view.component.VFXEffect;

import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.List;

public class BattleScreen {

    public static void render(Graphics2D g2, List<Enemy> enemies, PartyManager party,
                              StageManager stage, UIButton btnBack,
                              List<DamageText> damageTexts, List<VFXEffect> vfxList) {
        CyberUIEffects.drawCyberBackground(g2, true);

        int shakeX = CyberUIEffects.getShakeOffsetX();
        int shakeY = CyberUIEffects.getShakeOffsetY();
        g2.translate(shakeX, shakeY);

        for (VFXEffect vfx : vfxList) {
            vfx.draw(g2);
        }

        for (Enemy en : enemies) {
            en.draw(g2);
        }

        Hero hero = party.getActiveHero();
        if (hero != null && hero.isAlive()) {
            if (hero.getIFrameTimer() % 4 < 2) {
                hero.draw(g2);
            }
        }

        for (DamageText dt : damageTexts) {
            dt.draw(g2);
        }

        g2.translate(-shakeX, -shakeY);

        MainHUD.draw(g2, hero, party, stage, enemies);
        btnBack.draw(g2);

        g2.setColor(UITheme.TEXT_SECONDARY);
        g2.setFont(UITheme.FONT_PLAIN_14);
        String hint = "WASD: Move  |  [Q] Skill  [R] Ultimate  |  [1-5] Switch Active DPS  |  [B] Summon Boss  |  [F3] FPS  |  [ESC] Retreat";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(hint, 960 - fm.stringWidth(hint) / 2, 875);
    }
}
