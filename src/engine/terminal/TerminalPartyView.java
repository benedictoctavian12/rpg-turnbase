package engine.terminal;

import engine.GameCanvas;
import model.characters.Hero;
import service.PartyManager;
import view.screen.PartyScreen;

import java.util.ArrayList;
import java.util.List;

final class TerminalPartyView {
    private TerminalPartyView() { }

    static void show(TerminalTextFrame frame, GameCanvas game) {
        PartyManager party = game.getParty();
        List<String> rows = new ArrayList<>();
        rows.add("GEMS " + game.getProfile().getCyberGems() + "    CREDITS " + game.getProfile().getCredits()
                + "    SORT " + party.getCurrentSortCriteria().getLabel() + (party.isSortAscending() ? " ASC" : " DESC"));
        rows.add("ACTIVE VANGUARD SQUAD");
        addSlots(rows, party.getActiveParty(), "A");
        rows.add("RESONANCE SUPPORT SQUAD");
        addSlots(rows, party.getInactiveParty(), "S");
        rows.add("");
        rows.add("INVENTORY  //  SEARCH: " + (party.getSearchQuery().isEmpty() ? "(none)" : party.getSearchQuery())
                + "  //  PAGE " + (PartyScreen.inventoryPage + 1));
        rows.add("DEPLOY TARGET SLOT: " + (PartyScreen.selectedActiveSlot < 5
                ? "ACTIVE " + (PartyScreen.selectedActiveSlot + 1) : "SUPPORT " + (PartyScreen.selectedActiveSlot - 4)));
        List<Hero> inventory = party.getFilteredAndSortedHeroes(game.getProfile().getOwnedHeroes());
        int first = PartyScreen.inventoryPage * 10;
        for (int i = 0; i < 10; i++) {
            int index = first + i;
            if (index >= inventory.size()) break;
            Hero hero = inventory.get(index);
            rows.add("[" + digit(i) + "] " + hero.getName() + "  [" + hero.getRarity() + " " + hero.getRole()
                    + "/" + hero.getSubRole() + "] Lv." + hero.getLevel() + "  ATK " + hero.getAttack()
                    + "  HP " + hero.getCurrentHp() + "/" + hero.getMaxHp()
                    + (party.isInAnyParty(hero) ? "  <IN SQUAD>" : ""));
        }
        Hero selected = PartyScreen.selectedHero;
        rows.add("");
        rows.add(selected == null ? "SELECTED HERO: none" : "SELECTED: " + TerminalHubView.hero(selected)
                + "  NEXT UPGRADE " + selected.getUpgradeCost() + " CREDITS");
        frame.show("PARTY & INVENTORY", "Manage vanguard, resonance slots, and owned heroes", rows,
                "1-0 HERO  G SLOT  E EQUIP  U UPGRADE  R RENAME  D DISMISS  P RECRUIT  F FIND  C CLEAR  N/L/V/Y SORT  O ORDER  [ ] PAGE");
    }

    private static void addSlots(List<String> rows, List<Hero> heroes, String prefix) {
        if (heroes.isEmpty()) rows.add("  (empty)");
        for (int i = 0; i < heroes.size(); i++) {
            Hero hero = heroes.get(i);
            rows.add("  " + prefix + (i + 1) + "  " + hero.getName() + " [" + hero.getRarity() + " "
                    + hero.getSubRole() + "] Lv." + hero.getLevel() + "  HP " + hero.getCurrentHp() + "/" + hero.getMaxHp());
        }
    }

    private static char digit(int zeroBased) { return zeroBased == 9 ? '0' : (char) ('1' + zeroBased); }
}
