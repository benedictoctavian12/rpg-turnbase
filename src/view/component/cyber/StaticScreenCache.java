package view.component.cyber;

import engine.GameCanvas;
import engine.GameState;
import view.component.CyberUIEffects;
import view.component.UITheme;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.awt.image.VolatileImage;
import java.util.EnumMap;
import java.util.Map;

/**
 * Pre-renders static chrome (headers, panel frames, slot containers, labels, dividers)
 * for each screen once into GPU VRAM VolatileImages (with OPAQUE BufferedImage fallback
 * in headless mode) so scaled 60+ FPS blits execute directly on the GPU.
 */
public final class StaticScreenCache {
    private static final Map<GameState, VolatileImage> VRAM_CACHE = new EnumMap<>(GameState.class);
    private static final Map<GameState, BufferedImage> FALLBACK_CACHE = new EnumMap<>(GameState.class);
    private static GraphicsConfiguration cachedConfig = null;

    private StaticScreenCache() {}

    public static synchronized void drawStaticScreen(Graphics2D g2, GameState state, boolean vfxEnabled) {
        GraphicsConfiguration gc = (g2 != null) ? g2.getDeviceConfiguration() : null;
        if (gc != cachedConfig) {
            for (VolatileImage vi : VRAM_CACHE.values()) {
                if (vi != null) vi.flush();
            }
            VRAM_CACHE.clear();
            FALLBACK_CACHE.clear();
            cachedConfig = gc;
        }

        int w = GameCanvas.BASE_WIDTH;
        int h = GameCanvas.BASE_HEIGHT;

        if (gc != null && !GraphicsEnvironment.isHeadless()) {
            VolatileImage vImg = VRAM_CACHE.get(state);
            boolean needsPaint = false;
            if (vImg == null) {
                vImg = gc.createCompatibleVolatileImage(w, h, Transparency.OPAQUE);
                needsPaint = true;
            } else {
                int status = vImg.validate(gc);
                if (status == VolatileImage.IMAGE_INCOMPATIBLE) {
                    vImg.flush();
                    vImg = gc.createCompatibleVolatileImage(w, h, Transparency.OPAQUE);
                    needsPaint = true;
                } else if (status == VolatileImage.IMAGE_RESTORED || vImg.contentsLost()) {
                    needsPaint = true;
                }
            }
            if (vImg != null) {
                if (needsPaint) {
                    Graphics2D vg = vImg.createGraphics();
                    paintStaticLayerContents(vg, state, w, h);
                    vg.dispose();
                }
                VRAM_CACHE.put(state, vImg);
                g2.drawImage(vImg, 0, 0, null);
                CyberBackgroundRenderer.drawAmbientParticles(g2, vfxEnabled);
                return;
            }
        }

        BufferedImage img = FALLBACK_CACHE.get(state);
        if (img == null) {
            img = CyberBackgroundRenderer.createCompatibleOpaqueImage(g2, w, h);
            Graphics2D bg = img.createGraphics();
            paintStaticLayerContents(bg, state, w, h);
            bg.dispose();
            FALLBACK_CACHE.put(state, img);
        }
        g2.drawImage(img, 0, 0, null);
        CyberBackgroundRenderer.drawAmbientParticles(g2, vfxEnabled);
    }

    private static void paintStaticLayerContents(Graphics2D g, GameState state, int w, int h) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        CyberBackgroundRenderer.drawBaseMenuBackgroundOnly(g);

        switch (state) {
            case PROFILE_SELECT:
                buildProfileSelectStatic(g);
                break;
            case LOBBY:
                buildLobbyStatic(g);
                break;
            case GACHA:
                buildGachaStatic(g);
                break;
            case PARTY:
                buildPartyStatic(g, w, h);
                break;
            case SETTINGS:
                buildSettingsStatic(g, w);
                break;
            default:
                break;
        }
    }

    private static void buildProfileSelectStatic(Graphics2D g) {
        CyberUIEffects.drawGlassCard(g, 440, 50, 1040, 145, UITheme.CYAN_BORDER, false);

        g.setColor(UITheme.CYAN_NEON);
        g.setFont(UITheme.FONT_TITLE_LG);
        FontMetrics fm = g.getFontMetrics();
        String header = "CHOOSE COMMANDER PROFILE";
        g.drawString(header, 960 - fm.stringWidth(header) / 2, 112);

        g.setColor(UITheme.TEXT_SECONDARY);
        g.setFont(UITheme.FONT_PLAIN_18);
        fm = g.getFontMetrics();
        String sub = "Kelola Profil Komandan (Create, Load/Read, Rename/Update, Delete) untuk memulai.";
        g.drawString(sub, 960 - fm.stringWidth(sub) / 2, 155);
    }

    private static void buildLobbyStatic(Graphics2D g) {
        CyberUIEffects.drawGlassCard(g, 260, 30, 1400, 75, UITheme.CYAN_BORDER, false);

        CyberUIEffects.drawGlassCard(g, 180, 130, 420, 680, UITheme.CRIMSON_DARK, false);
        Color dpsRowBg = new Color(28, 34, 50);
        for (int i = 0; i < 5; i++) {
            g.setColor(dpsRowBg);
            g.fillRect(210, 200 + (i * 115), 360, 95);
        }

        CyberUIEffects.drawGlassCard(g, 1320, 130, 420, 680, UITheme.EMERALD_DARK, false);
        Color supRowBg = new Color(24, 36, 40);
        for (int i = 0; i < 5; i++) {
            g.setColor(supRowBg);
            g.fillRect(1350, 200 + (i * 115), 360, 95);
        }
    }

    private static void buildGachaStatic(Graphics2D g) {
        CyberUIEffects.drawGlassCard(g, 60, 20, 1800, 85, UITheme.PURPLE_PORTAL, false);
        g.setColor(Color.WHITE);
        g.setFont(UITheme.FONT_HEADER_SM);
        g.drawString("SUMMON PORTAL: STELLAR CHRONO", 90, 58);

        g.setColor(new Color(35, 40, 58));
        g.fillRect(1120, 55, 220, 18);
        g.setColor(Color.WHITE);
        g.drawRect(1120, 55, 220, 18);
    }

    private static void buildPartyStatic(Graphics2D g, int w, int h) {
        CyberUIEffects.drawGlassCard(g, 60, 16, 1800, 82, UITheme.ROYAL_BLUE_DK, false);
        g.setColor(Color.WHITE);
        g.setFont(UITheme.FONT_HEADER_SM);
        g.drawString("SQUAD FORMATION & HERO ROSTER MANAGER", 88, 52);

        g.setColor(UITheme.CRIMSON_SOFT);
        g.setFont(UITheme.FONT_BOLD_16);
        g.drawString("▶ ACTIVE DPS SQUAD (Manual [1]-[5]) — Klik slot memilih target, klik [×] melepas Hero", 60, 118);

        g.setColor(UITheme.EMERALD_SOFT);
        g.drawString("▶ INACTIVE AUTO-SUPPORT SQUAD (Off-Field Resonance) — Klik slot memilih target, klik [×] melepas Hero", 60, 250);

        g.setColor(UITheme.PANEL_DARK);
        g.fillRect(0, 378, w, h - 378);
        g.setColor(UITheme.CYAN_LINE);
        g.drawLine(0, 378, w, 378);

        g.setColor(UITheme.TEXT_SECONDARY);
        g.setFont(UITheme.FONT_BOLD_14);
        g.drawString("SORT:", 582, 418);
    }

    private static void buildSettingsStatic(Graphics2D g, int w) {
        int centerX = w / 2;
        int cardW = 820;
        int cardH = 760;
        int cardX = centerX - cardW / 2;
        int cardY = 150;

        CyberUIEffects.drawGlassCard(g, cardX, cardY, cardW, cardH, UITheme.CYAN_BORDER, false);

        g.setColor(UITheme.CYAN_NEON);
        g.setFont(UITheme.FONT_HEADER_MD);
        FontMetrics fm = g.getFontMetrics();
        String title = "ENGINE GRAPHICS & SAVE SYSTEM";
        g.drawString(title, centerX - fm.stringWidth(title) / 2, cardY + 65);

        g.setColor(UITheme.GOLD);
        g.setFont(UITheme.FONT_PLAIN_18);
        fm = g.getFontMetrics();
        String subtitle = "Window mendukung live-scaling 16:9 proporsional & toggle FPS [F3].";
        g.drawString(subtitle, centerX - fm.stringWidth(subtitle) / 2, cardY + 108);

        g.setColor(UITheme.CYAN_LINE);
        g.drawLine(cardX + 60, cardY + 132, cardX + cardW - 60, cardY + 132);

        g.setColor(UITheme.TEXT_SECONDARY);
        g.setFont(UITheme.FONT_ITALIC_16);
        fm = g.getFontMetrics();
        String footerMsg = "Auto-Save aktif setiap selesai Summon, Upgrade, Edit Squad, atau mengalahkan Boss.";
        g.drawString(footerMsg, centerX - fm.stringWidth(footerMsg) / 2, cardY + cardH - 35);
    }
}
