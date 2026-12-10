package view.screen;

import engine.GameState;
import engine.InputHandler;
import model.characters.Hero;
import service.PartyManager;
import service.PlayerProfile;
import view.component.CyberUIEffects;
import view.component.UIButton;
import view.component.UITheme;
import view.component.cyber.StaticScreenCache;
import view.screen.party.PartyInspectorRenderer;
import view.screen.party.SquadSlotCardRenderer;

import java.awt.Graphics2D;
import java.util.List;

public class PartyScreen {
    public static final int SLOT_X_START  = 60;
    public static final int SLOT_W        = 330;
    public static final int SLOT_H        = 104;
    public static final int SLOT_GAP_X    = 30;
    public static final int ACTIVE_ROW_Y  = 126;
    public static final int SUPPORT_ROW_Y = 258;

    public static int selectedActiveSlot = 0;
    public static int inventoryPage = 0;
    public static Hero selectedHero = null;

    private static String statusNotice = "";
    private static int statusTicks = 0;

    public static void postNotice(String message) {
        statusNotice = (message != null) ? message : "";
        statusTicks = 210;
    }

    public static void tickStatusNotice() {
        if (statusTicks > 0) statusTicks--;
    }

    public static void render(Graphics2D g2, PartyManager partyManager, PlayerProfile profile,
                              InputHandler input, UIButton btnBack) {
        // Static background, header card, section titles, and dark inventory panel blitted once
        StaticScreenCache.drawStaticScreen(g2, GameState.PARTY, CyberUIEffects.vfxEnabled);
        if (btnBack != null) btnBack.draw(g2);

        // 1. Dynamic Header Stats & Feedback Banner
        g2.setColor(UITheme.CYAN_ACCENT);
        g2.setFont(UITheme.FONT_BOLD_16);
        g2.drawString("◈ Gems: " + profile.getCyberGems(), 88, 82);

        g2.setColor(UITheme.GOLD);
        g2.drawString("⬡ Credits: " + profile.getCredits(), 275, 82);

        String sortInfo = "Active Sort: " + partyManager.getCurrentSortCriteria().getLabel()
                + (partyManager.isSortAscending() ? " (Ascending ▲)" : " (Descending ▼)");
        g2.setColor(UITheme.TEXT_SECONDARY);
        g2.setFont(UITheme.FONT_PLAIN_15);
        g2.drawString(sortInfo, 500, 82);

        if (statusTicks > 0 && !statusNotice.isEmpty()) {
            g2.setColor(UITheme.EMERALD_SOFT);
            g2.setFont(UITheme.FONT_BOLD_16);
            g2.drawString("★ " + statusNotice, 880, 82);
        }

        // 2. Active DPS Squad Row (Slots 0..4)
        List<Hero> activeParty = partyManager.getActiveParty();
        for (int i = 0; i < 5; i++) {
            int x = SLOT_X_START + (i * (SLOT_W + SLOT_GAP_X));
            Hero c = (i < activeParty.size()) ? activeParty.get(i) : null;
            boolean canUnequip = (c != null && activeParty.size() > 1);
            SquadSlotCardRenderer.drawSquadSlotCard(
                    g2, x, ACTIVE_ROW_Y, SLOT_W, SLOT_H,
                    "ACTIVE [" + (i + 1) + "]", c, selectedActiveSlot == i, canUnequip, UITheme.CRIMSON);
        }

        // 3. Inactive Auto-Support Squad Row (Slots 5..9)
        List<Hero> inactiveParty = partyManager.getInactiveParty();
        for (int i = 0; i < 5; i++) {
            int slotIdx = 5 + i;
            int x = SLOT_X_START + (i * (SLOT_W + SLOT_GAP_X));
            Hero c = (i < inactiveParty.size()) ? inactiveParty.get(i) : null;
            SquadSlotCardRenderer.drawSquadSlotCard(
                    g2, x, SUPPORT_ROW_Y, SLOT_W, SLOT_H,
                    "SUPPORT [S" + (i + 1) + "]", c, selectedActiveSlot == slotIdx, c != null, UITheme.EMERALD);
        }

        // 4. Cached Filtered & Sorted Heroes
        List<Hero> owned = profile.getOwnedHeroes();
        List<Hero> filtered = partyManager.getFilteredAndSortedHeroes(owned);
        int maxPage = Math.max(0, (filtered.size() - 1) / 10);
        if (inventoryPage > maxPage) inventoryPage = maxPage;

        if (selectedHero == null || !owned.contains(selectedHero)) {
            selectedHero = !filtered.isEmpty() ? filtered.get(0) : partyManager.getActiveHero();
        }

        boolean searchFocused = (input != null && input.isTextInputActive());
        String rawSearch = (input != null) ? input.getTextInput() : partyManager.getSearchQuery();

        // 5. Inventory Grid + Toolbar
        PartyInventoryRenderer.renderInventory(
                g2, filtered, owned.size(), partyManager, selectedHero,
                selectedActiveSlot, inventoryPage, searchFocused, rawSearch);

        // 6. Selected Hero Inspector + Explicit CRUD Buttons
        PartyInspectorRenderer.renderInspector(g2, selectedHero, partyManager, profile, selectedActiveSlot);
    }
}
