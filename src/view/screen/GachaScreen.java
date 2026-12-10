package view.screen;

import engine.GameCanvas;
import engine.GameState;
import model.characters.Hero;
import service.GachaService;
import service.PlayerProfile;
import view.component.CyberUIEffects;
import view.component.UIButton;
import view.component.UITheme;
import view.component.cyber.StaticScreenCache;
import view.screen.gacha.GachaPortalRenderer;
import view.screen.gacha.GachaSingleCardRenderer;
import view.screen.gacha.GachaTenPullGridRenderer;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.List;

public class GachaScreen {
    private static final int PORTAL_CHARGE_TICKS = 30;

    private static int summonTick = 999;

    public static void triggerSummonAnimation() {
        summonTick = 0;
    }

    public static void render(Graphics2D g2, PlayerProfile profile, GachaService gacha, String notice,
                              UIButton btnBack, UIButton btn1x, UIButton btn10x) {
        StaticScreenCache.drawStaticScreen(g2, GameState.GACHA, CyberUIEffects.vfxEnabled);
        if (summonTick < 999) summonTick++;

        int width = GameCanvas.BASE_WIDTH;
        int height = GameCanvas.BASE_HEIGHT;
        int centerX = width / 2;

        g2.setColor(UITheme.CYAN_ACCENT);
        g2.setFont(UITheme.FONT_BOLD_18);
        g2.drawString("Cyber Gems: " + profile.getCyberGems(), 90, 86);

        int pity = gacha.getPityCounter();
        g2.setColor(UITheme.GOLD);
        g2.drawString("SSR Pity: " + pity + " / 50", 965, 70);

        int fillW = (int) (218 * (pity / 50.0f));
        if (fillW > 0) {
            g2.fillRect(1121, 56, fillW, 16);
        }

        if (btnBack != null) {
            btnBack.draw(g2);
        }

        List<Hero> batch = gacha.getLastPulledBatch();
        Color highestColor = GachaPortalRenderer.getHighestRarityColor(batch);

        if (!batch.isEmpty() && summonTick < PORTAL_CHARGE_TICKS) {
            GachaPortalRenderer.drawPortalChargeAnimation(g2, summonTick, PORTAL_CHARGE_TICKS, highestColor);
        } else if (batch.isEmpty()) {
            GachaPortalRenderer.drawIdlePortal(g2);
        } else if (batch.size() == 1) {
            int revealTick = summonTick - PORTAL_CHARGE_TICKS;
            float scale = Math.min(1.0f, 0.25f + revealTick * 0.08f);
            GachaSingleCardRenderer.drawSinglePullCard(g2, batch.get(0), scale, revealTick);
        } else {
            int revealTick = summonTick - PORTAL_CHARGE_TICKS;
            GachaTenPullGridRenderer.drawTenPullGrid(g2, batch, revealTick);
        }

        // Fast crisp dimensional border flash on summon burst (avoids 2MP alpha blend!)
        if (!batch.isEmpty() && summonTick >= PORTAL_CHARGE_TICKS - 1 && summonTick <= PORTAL_CHARGE_TICKS + 3) {
            g2.setColor(highestColor);
            g2.fillRect(0, 0, width, 10);
            g2.fillRect(0, height - 10, width, 10);
            g2.fillRect(0, 0, 10, height);
            g2.fillRect(width - 10, 0, 10, height);
        }

        if (notice != null && !notice.isEmpty()) {
            g2.setFont(UITheme.FONT_BOLD_20);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(UITheme.GOLD_SOFT);
            g2.drawString(notice, centerX - fm.stringWidth(notice) / 2, 880);
        }

        btn1x.draw(g2);
        btn10x.draw(g2);
    }
}
