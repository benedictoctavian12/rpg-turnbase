package engine.terminal;

import engine.GameState;
import view.screen.PartyInventoryRenderer;
import view.screen.PartyScreen;
import view.screen.party.PartyInspectorRenderer;

/** Maps readable terminal menu shortcuts onto the original GUI action handlers. */
final class TerminalMenuActions {
    private final TerminalPointer pointer;
    private final Runnable exit;
    TerminalMenuActions(TerminalPointer pointer, Runnable exit) { this.pointer = pointer; this.exit = exit; }

    boolean handle(int key, GameState state) {
        if (state == GameState.PROFILE_SELECT) return profile(key);
        if (state == GameState.TITLE) {
            if (key == '1' || key == '\n' || key == '\r') return click(960, 612);
            if (key == '2') { exit.run(); return true; }
        }
        if (state == GameState.LOBBY) return lobby(key);
        if (state == GameState.GACHA) return gacha(key);
        if (state == GameState.PARTY) return party(key);
        if (state == GameState.SETTINGS) return settings(key);
        if (state == GameState.VICTORY || state == GameState.GAME_OVER)
            return key == '1' || key == '\n' || key == '\r' ? click(960, 752) : false;
        return false;
    }

    private boolean profile(int key) {
        if (key == 'n') return click(790, 857);
        if (key == '[') return click(805, 760);
        if (key == ']') return click(1115, 760);
        if (key >= '1' && key <= '4') return profileAction(key - '1', 1000);
        if (key == 'r' || key == 'd') {
            String row = TerminalDialogs.readLine("Nomor profil yang akan " + (key == 'r' ? "diubah" : "dihapus") + " (1-4)", "1");
            if (row == null || row.isEmpty()) return true;
            try { return profileAction(Math.max(0, Math.min(3, Integer.parseInt(row) - 1)), key == 'r' ? 1320 : 1395); }
            catch (NumberFormatException ignored) { return true; }
        }
        return false;
    }

    private boolean profileAction(int slot, int x) { return click(x, 225 + slot * 124 + 53); }

    private boolean lobby(int key) {
        int[][] buttons = {{330, 917}, {720, 917}, {1110, 917}, {1500, 917}, {960, 710}};
        return key >= '1' && key <= '5' && click(buttons[key - '1'][0], buttons[key - '1'][1]);
    }

    private boolean gacha(int key) {
        if (key == '1') return click(600, 945);
        if (key == '2') return click(1140, 945);
        if (key == '0') return click(1680, 57);
        return false;
    }

    private boolean settings(int key) {
        int[][] buttons = {{960, 496}, {960, 591}, {960, 671}, {960, 305}, {960, 385}};
        return key >= '1' && key <= '5' && click(buttons[key - '1'][0], buttons[key - '1'][1]);
    }

    private boolean party(int key) {
        if (key >= '1' && key <= '9') return selectInventory(key - '1');
        if (key == '0') return selectInventory(9);
        if (key == 'e') return click(PartyInspectorRenderer.BTN_EQUIP_X + 180, PartyInspectorRenderer.BTN_ROW1_Y + 37);
        if (key == 'u') return click(PartyInspectorRenderer.BTN_UPGRADE_X + 190, PartyInspectorRenderer.BTN_ROW1_Y + 37);
        if (key == 'r') return click(PartyInspectorRenderer.BTN_RENAME_X + 180, PartyInspectorRenderer.BTN_ROW2_Y + 37);
        if (key == 'd') return click(PartyInspectorRenderer.BTN_DISMISS_X + 190, PartyInspectorRenderer.BTN_ROW2_Y + 37);
        if (key == 'p') return click(1282, PartyInventoryRenderer.TOOLBAR_Y + 20);
        if (key == 'f') return click(PartyInventoryRenderer.SEARCH_X + 200, PartyInventoryRenderer.TOOLBAR_Y + 20);
        if (key == 'c') return click(PartyInventoryRenderer.CLEAR_X + 35, PartyInventoryRenderer.TOOLBAR_Y + 20);
        if (key == 'n') return click(PartyInventoryRenderer.SORT_NAME_X + 45, PartyInventoryRenderer.TOOLBAR_Y + 20);
        if (key == 'l') return click(PartyInventoryRenderer.SORT_LEVEL_X + 45, PartyInventoryRenderer.TOOLBAR_Y + 20);
        if (key == 'v') return click(PartyInventoryRenderer.SORT_ATK_X + 45, PartyInventoryRenderer.TOOLBAR_Y + 20);
        if (key == 'y') return click(PartyInventoryRenderer.SORT_RARITY_X + 50, PartyInventoryRenderer.TOOLBAR_Y + 20);
        if (key == 'o') return click(PartyInventoryRenderer.SORT_DIR_X + 55, PartyInventoryRenderer.TOOLBAR_Y + 20);
        if (key == 'g') { PartyScreen.selectedActiveSlot = (PartyScreen.selectedActiveSlot + 1) % 10; return true; }
        if (key == ']') return click(PartyInventoryRenderer.NEXT_X + 55, PartyInventoryRenderer.TOOLBAR_Y + 20);
        if (key == '[') return click(PartyInventoryRenderer.PREV_X + 50, PartyInventoryRenderer.TOOLBAR_Y + 20);
        return false;
    }

    private boolean selectInventory(int item) {
        int col = item % 5, row = item / 5;
        int x = PartyInventoryRenderer.GRID_START_X + col * (PartyInventoryRenderer.INV_CARD_W + PartyInventoryRenderer.INV_GAP_X)
                + PartyInventoryRenderer.INV_CARD_W / 2;
        int y = PartyInventoryRenderer.GRID_START_Y + row * (PartyInventoryRenderer.INV_CARD_H + PartyInventoryRenderer.INV_GAP_Y)
                + PartyInventoryRenderer.INV_CARD_H / 2;
        return click(x, y);
    }

    private boolean click(int baseX, int baseY) { pointer.clickVirtual(baseX, baseY); return true; }
}
