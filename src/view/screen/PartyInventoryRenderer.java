package view.screen;

import model.characters.Hero;
import service.GachaService;
import service.PartyManager;
import service.PartyManager.SortCriteria;
import view.component.CyberUIEffects;
import view.component.SpriteRenderer;
import view.component.UITheme;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.List;

public class PartyInventoryRenderer {
    public static final int TOOLBAR_Y     = 392;
    public static final int TOOLBAR_H     = 40;
    public static final int SEARCH_X      = 60;
    public static final int SEARCH_W      = 425;
    public static final int CLEAR_X       = 493;
    public static final int CLEAR_W       = 74;

    public static final int SORT_NAME_X   = 640;
    public static final int SORT_LEVEL_X  = 740;
    public static final int SORT_ATK_X    = 840;
    public static final int SORT_RARITY_X = 940;
    public static final int SORT_BTN_W    = 92;
    public static final int SORT_RARITY_W = 100;
    public static final int SORT_DIR_X    = 1050;
    public static final int SORT_DIR_W    = 118;

    public static final int RECRUIT_X     = 1184;
    public static final int RECRUIT_W     = 196;

    public static final int PREV_X        = 1630;
    public static final int PAGE_BTN_W    = 105;
    public static final int NEXT_X        = 1745;
    public static final int NEXT_BTN_W    = 115;

    public static final int GRID_START_X  = 60;
    public static final int GRID_START_Y  = 444;
    public static final int INV_CARD_W    = 330;
    public static final int INV_CARD_H    = 172;
    public static final int INV_GAP_X     = 30;
    public static final int INV_GAP_Y     = 16;

    private static final Color SEARCH_BG_IDLE    = new Color(22, 28, 42);
    private static final Color SEARCH_BG_FOCUSED = new Color(28, 40, 62);
    private static final Color SORT_ACTIVE_BG    = new Color(0, 145, 195);
    private static final Color SORT_DIR_BG       = new Color(135, 70, 170);
    private static final Color IN_PARTY_BADGE_BG = new Color(36, 62, 54);

    public static void renderInventory(Graphics2D g2, List<Hero> filteredHeroes, int totalOwned,
                                       PartyManager partyManager, Hero selectedHero,
                                       int selectedSlot, int page, boolean searchFocused, String rawInputText) {
        // Dark inventory background & SORT: label are already blitted via StaticScreenCache!

        // 1. Interactive Search Bar
        g2.setColor(searchFocused ? SEARCH_BG_FOCUSED : SEARCH_BG_IDLE);
        g2.fillRect(SEARCH_X, TOOLBAR_Y, SEARCH_W, TOOLBAR_H);
        g2.setColor(searchFocused ? UITheme.CYAN_NEON : UITheme.CYAN_LINE);
        g2.setStroke(searchFocused ? UITheme.STROKE_2_0 : UITheme.STROKE_1_0);
        g2.drawRect(SEARCH_X, TOOLBAR_Y, SEARCH_W, TOOLBAR_H);
        g2.setStroke(UITheme.STROKE_1_0);

        String displayQuery = (rawInputText != null) ? rawInputText : partyManager.getSearchQuery();
        if (displayQuery.isEmpty() && !searchFocused) {
            g2.setColor(UITheme.TEXT_MUTED);
            g2.setFont(UITheme.FONT_ITALIC_13);
            g2.drawString("🔍 Klik untuk cari Nama / Role (Attacker, Healer...) / Rarity", SEARCH_X + 14, TOOLBAR_Y + 25);
        } else {
            g2.setColor(Color.WHITE);
            g2.setFont(UITheme.FONT_BOLD_15);
            String cursor = (searchFocused && (System.currentTimeMillis() / 450) % 2 == 0) ? "|" : "";
            g2.drawString("🔍 " + displayQuery + cursor, SEARCH_X + 14, TOOLBAR_Y + 26);
        }

        boolean hasQuery = !displayQuery.isEmpty();
        drawToolbarBtn(g2, CLEAR_X, TOOLBAR_Y, CLEAR_W, TOOLBAR_H, "CLEAR",
                hasQuery ? UITheme.CRIMSON_DARK : UITheme.BTN_DISABLED, false);

        // 2. Sort Controls
        SortCriteria activeSort = partyManager.getCurrentSortCriteria();
        drawToolbarBtn(g2, SORT_NAME_X, TOOLBAR_Y, SORT_BTN_W, TOOLBAR_H, "NAME",
                activeSort == SortCriteria.NAME ? SORT_ACTIVE_BG : UITheme.BTN_DISABLED, activeSort == SortCriteria.NAME);
        drawToolbarBtn(g2, SORT_LEVEL_X, TOOLBAR_Y, SORT_BTN_W, TOOLBAR_H, "LEVEL",
                activeSort == SortCriteria.LEVEL ? SORT_ACTIVE_BG : UITheme.BTN_DISABLED, activeSort == SortCriteria.LEVEL);
        drawToolbarBtn(g2, SORT_ATK_X, TOOLBAR_Y, SORT_BTN_W, TOOLBAR_H, "ATK",
                activeSort == SortCriteria.ATTACK ? SORT_ACTIVE_BG : UITheme.BTN_DISABLED, activeSort == SortCriteria.ATTACK);
        drawToolbarBtn(g2, SORT_RARITY_X, TOOLBAR_Y, SORT_RARITY_W, TOOLBAR_H, "RARITY",
                activeSort == SortCriteria.RARITY ? SORT_ACTIVE_BG : UITheme.BTN_DISABLED, activeSort == SortCriteria.RARITY);

        String dirLabel = partyManager.isSortAscending() ? "▲ ASC" : "▼ DESC";
        drawToolbarBtn(g2, SORT_DIR_X, TOOLBAR_Y, SORT_DIR_W, TOOLBAR_H, dirLabel, SORT_DIR_BG, true);

        // 3. Direct Hero Recruit (Create) Button
        drawToolbarBtn(g2, RECRUIT_X, TOOLBAR_Y, RECRUIT_W, TOOLBAR_H,
                "+ RECRUIT (" + GachaService.RECRUIT_CREDIT_COST + " Cr)", UITheme.EMERALD_DARK, false);

        // 4. Filtered Count & Pagination Controls
        int filteredSize = filteredHeroes.size();
        int maxPage = Math.max(0, (filteredSize - 1) / 10);

        g2.setColor(UITheme.TEXT_SECONDARY);
        g2.setFont(UITheme.FONT_BOLD_14);
        String countInfo = filteredSize + "/" + totalOwned + "  •  P." + (page + 1) + "/" + (maxPage + 1);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(countInfo, PREV_X - fm.stringWidth(countInfo) - 14, TOOLBAR_Y + 26);

        drawToolbarBtn(g2, PREV_X, TOOLBAR_Y, PAGE_BTN_W, TOOLBAR_H, "< PREV",
                page > 0 ? UITheme.ROYAL_BLUE_DK : UITheme.BTN_DISABLED, false);
        drawToolbarBtn(g2, NEXT_X, TOOLBAR_Y, NEXT_BTN_W, TOOLBAR_H, "NEXT >",
                page < maxPage ? UITheme.ROYAL_BLUE_DK : UITheme.BTN_DISABLED, false);

        // 5. Render 5x2 Hero Cards Grid
        if (filteredHeroes.isEmpty()) {
            CyberUIEffects.drawGlassCard(g2, 460, 520, 1000, 180, UITheme.CYAN_LINE, false);
            g2.setColor(UITheme.TEXT_SECONDARY);
            g2.setFont(UITheme.FONT_ITALIC_22);
            String emptyMsg = "Tidak ada Hero yang cocok dengan pencarian \"" + partyManager.getSearchQuery() + "\".";
            fm = g2.getFontMetrics();
            g2.drawString(emptyMsg, 960 - fm.stringWidth(emptyMsg) / 2, 605);
            g2.setColor(UITheme.GOLD_SOFT);
            g2.setFont(UITheme.FONT_PLAIN_16);
            String hintMsg = "Klik tombol [CLEAR] atau tekan [ESC] untuk menampilkan seluruh koleksi Hero.";
            fm = g2.getFontMetrics();
            g2.drawString(hintMsg, 960 - fm.stringWidth(hintMsg) / 2, 645);
            return;
        }

        int startIdx = page * 10;
        for (int i = 0; i < 10 && (startIdx + i) < filteredSize; i++) {
            int col = i % 5;
            int row = i / 5;
            int x = GRID_START_X + col * (INV_CARD_W + INV_GAP_X);
            int y = GRID_START_Y + row * (INV_CARD_H + INV_GAP_Y);

            Hero hHero = filteredHeroes.get(startIdx + i);
            boolean isSelected = (hHero == selectedHero);
            boolean inActive = partyManager.getActiveParty().contains(hHero);
            boolean inInactive = partyManager.getInactiveParty().contains(hHero);
            boolean inParty = inActive || inInactive;

            Color rarCol = SpriteRenderer.getRarityColor(hHero.getRarity());
            Color borderCol = isSelected ? UITheme.GOLD : (inParty ? UITheme.EMERALD : rarCol);
            CyberUIEffects.drawGlassCard(g2, x, y, INV_CARD_W, INV_CARD_H, borderCol, isSelected || inParty);

            SpriteRenderer.drawHero(g2, hHero, x + 48, y + 76, 1.45f);

            g2.setColor(rarCol);
            g2.setFont(UITheme.FONT_BOLD_14);
            g2.drawString("★ " + hHero.getRarity() + "  •  " + hHero.getRole(), x + 98, y + 28);

            g2.setColor(Color.WHITE);
            g2.setFont(UITheme.FONT_BOLD_16);
            String name = hHero.getName();
            if (name.length() > 19) name = name.substring(0, 18) + "…";
            g2.drawString(name, x + 98, y + 52);

            g2.setColor(SpriteRenderer.getRoleAccentColor(hHero.getRole(), hHero.getSubRole()));
            g2.setFont(UITheme.FONT_PLAIN_13);
            g2.drawString(hHero.getSubRole(), x + 98, y + 72);

            g2.setColor(UITheme.TEXT_SECONDARY);
            g2.setFont(UITheme.FONT_PLAIN_13);
            g2.drawString("Lv." + hHero.getLevel() + "  |  ATK: " + hHero.getAttack(), x + 98, y + 95);
            g2.drawString("HP: " + hHero.getMaxHp() + "  |  DEF: " + hHero.getDefense(), x + 98, y + 115);

            int btnY = y + 134;
            int btnW = INV_CARD_W - 28;
            if (inParty) {
                g2.setColor(IN_PARTY_BADGE_BG);
                g2.fillRect(x + 14, btnY, btnW, 26);
                g2.setColor(UITheme.EMERALD_SOFT);
                g2.setFont(UITheme.FONT_BOLD_12);
                String statusMsg = inActive ? "✓ IN ACTIVE DPS SQUAD" : "✓ IN AUTO-SUPPORT SQUAD";
                fm = g2.getFontMetrics();
                g2.drawString(statusMsg, x + 14 + (btnW - fm.stringWidth(statusMsg)) / 2, btnY + 18);
            } else {
                boolean isDps = hHero.isVanguardEligible();
                g2.setColor(isDps ? UITheme.CRIMSON_DARK : UITheme.EMERALD_DARK);
                g2.fillRect(x + 14, btnY, btnW, 26);
                g2.setColor(Color.WHITE);
                g2.setFont(UITheme.FONT_BOLD_12);
                String targetLabel = isDps
                        ? ("EQUIP DPS SLOT [" + ((selectedSlot < 5 ? selectedSlot : 0) + 1) + "]")
                        : ("EQUIP SUPPORT [S" + ((selectedSlot >= 5 ? selectedSlot - 5 : 0) + 1) + "]");
                fm = g2.getFontMetrics();
                g2.drawString(targetLabel, x + 14 + (btnW - fm.stringWidth(targetLabel)) / 2, btnY + 18);
            }
        }
    }

    private static void drawToolbarBtn(Graphics2D g2, int x, int y, int w, int h,
                                       String text, Color bg, boolean highlightBorder) {
        g2.setColor(bg);
        g2.fillRect(x, y, w, h);
        g2.setColor(highlightBorder ? UITheme.GOLD : UITheme.CYAN_LINE);
        g2.setStroke(highlightBorder ? UITheme.STROKE_2_0 : UITheme.STROKE_1_0);
        g2.drawRect(x, y, w, h);
        g2.setStroke(UITheme.STROKE_1_0);

        g2.setColor(Color.WHITE);
        g2.setFont(UITheme.FONT_BOLD_13);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, x + (w - fm.stringWidth(text)) / 2, y + (h - fm.getHeight()) / 2 + fm.getAscent());
    }
}
