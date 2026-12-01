package view.screen;

import engine.GameState;
import service.SaveManager.ProfileSummary;
import view.component.CyberUIEffects;
import view.component.UIButton;
import view.component.UITheme;
import view.component.cyber.StaticScreenCache;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.List;

public class ProfileSelectScreen {
    public enum ProfileCardAction {
        NONE, LOAD, RENAME, DELETE, PAGE_PREV, PAGE_NEXT
    }

    public static class ProfileClickResult {
        public final ProfileCardAction action;
        public final int profileIndex;

        public ProfileClickResult(ProfileCardAction action, int profileIndex) {
            this.action = action;
            this.profileIndex = profileIndex;
        }
    }

    private static final int CARDS_PER_PAGE = 4;
    private static final int CARD_X = 440;
    private static final int CARD_W = 1040;
    private static final int CARD_H = 106;
    private static final int CARD_START_Y = 225;
    private static final int CARD_STEP_Y = 124;

    private static final Color EMPTY_BORDER = new Color(90, 105, 130);
    private static final Color BTN_RENAME   = new Color(211, 135, 18);

    public static int profilePage = 0;

    public static void render(Graphics2D g2, List<ProfileSummary> profiles, UIButton btnNewProfile, UIButton btnQuit) {
        StaticScreenCache.drawStaticScreen(g2, GameState.PROFILE_SELECT, CyberUIEffects.vfxEnabled);

        int total = (profiles != null) ? profiles.size() : 0;
        int maxPage = Math.max(0, (total - 1) / CARDS_PER_PAGE);
        if (profilePage > maxPage) profilePage = maxPage;

        if (total == 0) {
            CyberUIEffects.drawGlassCard(g2, 460, 310, 1000, 210, EMPTY_BORDER, false);
            g2.setColor(UITheme.TEXT_SECONDARY);
            g2.setFont(UITheme.FONT_ITALIC_22);
            FontMetrics fm = g2.getFontMetrics();
            String emptyMsg = "Belum ada profil tersimpan. Klik [+ CREATE NEW] di bawah!";
            g2.drawString(emptyMsg, 960 - fm.stringWidth(emptyMsg) / 2, 422);
        } else {
            int startIdx = profilePage * CARDS_PER_PAGE;
            for (int slot = 0; slot < CARDS_PER_PAGE && (startIdx + slot) < total; slot++) {
                ProfileSummary p = profiles.get(startIdx + slot);
                int cardY = CARD_START_Y + (slot * CARD_STEP_Y);

                CyberUIEffects.drawGlassCard(g2, CARD_X, cardY, CARD_W, CARD_H, UITheme.ROYAL_BLUE, false);

                g2.setColor(UITheme.CYAN_ACCENT);
                g2.fillRect(CARD_X + 28, cardY + 28, 18, 18);

                g2.setColor(Color.WHITE);
                g2.setFont(UITheme.FONT_HEADER_SM);
                String nameLabel = p.getName().length() > 22 ? p.getName().substring(0, 21) + "…" : p.getName();
                g2.drawString("COMMANDER: " + nameLabel, CARD_X + 62, cardY + 46);

                g2.setColor(UITheme.TEXT_SECONDARY);
                g2.setFont(UITheme.FONT_PLAIN_16);
                String meta = "Stage " + p.getStage()
                        + "   •   Heroes: " + p.getHeroCount()
                        + "   •   ◈ " + p.getGems() + " Gems"
                        + "   •   ⬡ " + p.getCredits() + " Credits";
                g2.drawString(meta, CARD_X + 62, cardY + 80);

                drawMiniActionBtn(g2, CARD_X + 585, cardY + 27, 140, 52, "▶ LOAD", UITheme.EMERALD_DARK);
                drawMiniActionBtn(g2, CARD_X + 737, cardY + 27, 145, 52, "✎ RENAME", BTN_RENAME);
                drawMiniActionBtn(g2, CARD_X + 894, cardY + 27, 126, 52, "🗑 DELETE", UITheme.CRIMSON_DARK);
            }

            if (total > CARDS_PER_PAGE) {
                drawMiniActionBtn(g2, 740, 740, 130, 40, "< PREV",
                        profilePage > 0 ? UITheme.ROYAL_BLUE_DK : UITheme.BTN_DISABLED);
                g2.setColor(UITheme.TEXT_SECONDARY);
                g2.setFont(UITheme.FONT_BOLD_16);
                String pgText = "Page " + (profilePage + 1) + " / " + (maxPage + 1);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(pgText, 960 - fm.stringWidth(pgText) / 2, 766);
                drawMiniActionBtn(g2, 1050, 740, 130, 40, "NEXT >",
                        profilePage < maxPage ? UITheme.ROYAL_BLUE_DK : UITheme.BTN_DISABLED);
            }
        }

        btnNewProfile.draw(g2);
        btnQuit.draw(g2);
    }

    private static void drawMiniActionBtn(Graphics2D g2, int x, int y, int w, int h, String label, Color bg) {
        g2.setColor(bg);
        g2.fillRect(x, y, w, h);
        g2.setColor(UITheme.CYAN_LINE);
        g2.drawRect(x, y, w, h);
        g2.setColor(Color.WHITE);
        g2.setFont(UITheme.FONT_BOLD_15);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label, x + (w - fm.stringWidth(label)) / 2, y + (h - fm.getHeight()) / 2 + fm.getAscent());
    }

    public static ProfileClickResult resolveClick(Point p, int totalProfiles) {
        if (p == null || totalProfiles <= 0) {
            return new ProfileClickResult(ProfileCardAction.NONE, -1);
        }
        int maxPage = Math.max(0, (totalProfiles - 1) / CARDS_PER_PAGE);
        if (profilePage > maxPage) profilePage = maxPage;

        if (totalProfiles > CARDS_PER_PAGE && p.y >= 740 && p.y <= 780) {
            if (p.x >= 740 && p.x <= 870 && profilePage > 0) {
                return new ProfileClickResult(ProfileCardAction.PAGE_PREV, -1);
            }
            if (p.x >= 1050 && p.x <= 1180 && profilePage < maxPage) {
                return new ProfileClickResult(ProfileCardAction.PAGE_NEXT, -1);
            }
        }

        int startIdx = profilePage * CARDS_PER_PAGE;
        for (int slot = 0; slot < CARDS_PER_PAGE && (startIdx + slot) < totalProfiles; slot++) {
            int cardY = CARD_START_Y + (slot * CARD_STEP_Y);
            if (p.x >= CARD_X && p.x <= CARD_X + CARD_W && p.y >= cardY && p.y <= cardY + CARD_H) {
                int idx = startIdx + slot;
                int btnY = cardY + 27;
                if (p.y >= btnY && p.y <= btnY + 52) {
                    if (p.x >= CARD_X + 737 && p.x <= CARD_X + 882) {
                        return new ProfileClickResult(ProfileCardAction.RENAME, idx);
                    }
                    if (p.x >= CARD_X + 894 && p.x <= CARD_X + 1020) {
                        return new ProfileClickResult(ProfileCardAction.DELETE, idx);
                    }
                }
                return new ProfileClickResult(ProfileCardAction.LOAD, idx);
            }
        }
        return new ProfileClickResult(ProfileCardAction.NONE, -1);
    }
}
