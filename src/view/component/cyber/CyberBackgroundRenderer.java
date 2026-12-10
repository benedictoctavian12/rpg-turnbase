package view.component.cyber;

import engine.GameCanvas;
import view.component.UITheme;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Stroke;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.awt.image.VolatileImage;

/**
 * Pre-renders 1920x1080 static gradients, grids, scanlines, and arena rings once into
 * GPU VRAM VolatileImages (with compatible OPAQUE BufferedImage fallback for headless mode).
 */
public class CyberBackgroundRenderer {
    private static final Color CARD_BG_NORMAL    = new Color(18, 23, 36);
    private static final Color CARD_BG_HIGHLIGHT = new Color(25, 33, 52);
    private static final Color CARD_TOP_GLOSS    = new Color(35, 45, 68);
    private static final Color PARTICLE_CYAN     = new Color(0, 175, 215);
    private static final Color PARTICLE_PURPLE   = new Color(145, 75, 210);

    private static GraphicsConfiguration lastConfig = null;
    private static VolatileImage vMenuBg = null;
    private static VolatileImage vBattleBg = null;
    private static BufferedImage fallbackMenuBg = null;
    private static BufferedImage fallbackBattleBg = null;

    public static BufferedImage createCompatibleOpaqueImage(Graphics2D g2, int w, int h) {
        GraphicsConfiguration gc = (g2 != null) ? g2.getDeviceConfiguration() : null;
        if (gc != null) {
            return gc.createCompatibleImage(w, h, Transparency.OPAQUE);
        }
        return new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
    }

    private static void paintMenuSurface(Graphics2D mg, int w, int h) {
        mg.setPaint(new GradientPaint(0, 0, new Color(11, 14, 24), 0, h, new Color(24, 15, 38)));
        mg.fillRect(0, 0, w, h);

        mg.setColor(new Color(14, 34, 52));
        for (int x = 0; x < w; x += 48) {
            mg.drawLine(x, 0, x, h);
        }
        for (int y = 0; y < h; y += 48) {
            mg.drawLine(0, y, w, y);
        }
        mg.setColor(new Color(18, 22, 36));
        for (int y = 0; y < h; y += 6) {
            mg.drawLine(0, y, w, y);
        }
    }

    private static void paintBattleSurface(Graphics2D bg, int w, int h) {
        bg.setPaint(new GradientPaint(0, 0, new Color(13, 17, 27), 0, h, new Color(21, 15, 33)));
        bg.fillRect(0, 0, w, h);

        bg.setColor(new Color(15, 42, 60));
        for (int x = 0; x < w; x += 50) {
            bg.drawLine(x, 0, x, h);
        }
        for (int y = 0; y < h; y += 50) {
            bg.drawLine(0, y, w, y);
        }

        int cx = w / 2;
        int cy = h / 2;
        bg.setColor(new Color(18, 62, 86));
        bg.setStroke(UITheme.STROKE_2_0);
        bg.drawOval(cx - 250, cy - 250, 500, 500);
        bg.drawOval(cx - 130, cy - 130, 260, 260);
        bg.drawLine(cx - 280, cy, cx + 280, cy);
        bg.drawLine(cx, cy - 280, cx, cy + 280);
    }

    private static synchronized Image getHardwareOrCompatibleBg(Graphics2D g2, boolean battle) {
        int w = GameCanvas.BASE_WIDTH;
        int h = GameCanvas.BASE_HEIGHT;
        GraphicsConfiguration gc = (g2 != null) ? g2.getDeviceConfiguration() : null;

        if (gc != lastConfig) {
            if (vMenuBg != null) { vMenuBg.flush(); vMenuBg = null; }
            if (vBattleBg != null) { vBattleBg.flush(); vBattleBg = null; }
            fallbackMenuBg = null;
            fallbackBattleBg = null;
            lastConfig = gc;
        }

        if (gc != null && !GraphicsEnvironment.isHeadless()) {
            VolatileImage target = battle ? vBattleBg : vMenuBg;
            boolean needsPaint = false;
            if (target == null) {
                target = gc.createCompatibleVolatileImage(w, h, Transparency.OPAQUE);
                needsPaint = true;
            } else {
                int val = target.validate(gc);
                if (val == VolatileImage.IMAGE_INCOMPATIBLE) {
                    target.flush();
                    target = gc.createCompatibleVolatileImage(w, h, Transparency.OPAQUE);
                    needsPaint = true;
                } else if (val == VolatileImage.IMAGE_RESTORED || target.contentsLost()) {
                    needsPaint = true;
                }
            }
            if (target != null) {
                if (needsPaint) {
                    Graphics2D vg = target.createGraphics();
                    if (battle) paintBattleSurface(vg, w, h);
                    else paintMenuSurface(vg, w, h);
                    vg.dispose();
                }
                if (battle) vBattleBg = target;
                else vMenuBg = target;
                return target;
            }
        }

        if (battle) {
            if (fallbackBattleBg == null) {
                fallbackBattleBg = createCompatibleOpaqueImage(g2, w, h);
                Graphics2D bg = fallbackBattleBg.createGraphics();
                paintBattleSurface(bg, w, h);
                bg.dispose();
            }
            return fallbackBattleBg;
        } else {
            if (fallbackMenuBg == null) {
                fallbackMenuBg = createCompatibleOpaqueImage(g2, w, h);
                Graphics2D mg = fallbackMenuBg.createGraphics();
                paintMenuSurface(mg, w, h);
                mg.dispose();
            }
            return fallbackMenuBg;
        }
    }

    public static void drawBaseMenuBackgroundOnly(Graphics2D g2) {
        paintMenuSurface(g2, GameCanvas.BASE_WIDTH, GameCanvas.BASE_HEIGHT);
    }

    public static void drawAmbientParticles(Graphics2D g2, boolean vfxEnabled) {
        if (!vfxEnabled) return;
        long tick = System.currentTimeMillis() / 24;
        int width = GameCanvas.BASE_WIDTH;
        int height = GameCanvas.BASE_HEIGHT;

        for (int i = 0; i < 22; i++) {
            int px = (int) ((i * 173 + tick * (1 + (i & 1))) % width);
            int py = height - 1 - (int) ((i * 113 + tick * (1 + (i % 3))) % height);
            int size = 2 + (i & 1);
            g2.setColor((i & 1) == 0 ? PARTICLE_CYAN : PARTICLE_PURPLE);
            g2.fillRect(px, py, size, size);
        }
    }

    public static void drawCyberBackground(Graphics2D g2, boolean isBattleArena, boolean vfxEnabled) {
        Image bg = getHardwareOrCompatibleBg(g2, isBattleArena);
        g2.drawImage(bg, 0, 0, null);
        drawAmbientParticles(g2, vfxEnabled);
    }

    public static void drawGlassCard(Graphics2D g2, int x, int y, int w, int h, Color borderColor, boolean highlighted) {
        Stroke oldStroke = g2.getStroke();

        g2.setColor(highlighted ? CARD_BG_HIGHLIGHT : CARD_BG_NORMAL);
        g2.fillRect(x, y, w, h);

        g2.setColor(CARD_TOP_GLOSS);
        g2.fillRect(x + 2, y + 2, w - 4, 4);

        g2.setColor(borderColor);
        if (highlighted) {
            g2.setStroke(UITheme.STROKE_2_0);
            g2.drawRect(x, y, w, h);
            g2.drawRect(x - 2, y - 2, w + 4, h + 4);
        } else {
            g2.setStroke(UITheme.STROKE_1_0);
            g2.drawRect(x, y, w, h);
        }

        g2.setStroke(oldStroke);
    }
}
