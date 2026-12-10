package engine.terminal;

import engine.GameCanvas;
import model.characters.Hero;

import java.util.ArrayList;
import java.util.List;

final class TerminalHubView {
    private TerminalHubView() { }

    static void title(TerminalTextFrame frame) {
        frame.show("TITLE SCREEN", "REAL-TIME CYBER CHRONO // VANGUARD ARENA", List.of(
                "",
                "   C Y B E R   -   C H R O N O",
                "   ================================================",
                "   Vanguard Arena Fighter   /   Off-Field Support Resonance",
                "",
                "   [1] ENTER GAME",
                "   [2] EXIT",
                ""), "ENTER OR 1 START  |  2 / X EXIT");
    }

    static void lobby(TerminalTextFrame frame, GameCanvas game) {
        Hero lead = game.getParty().getActiveHero();
        List<String> rows = new ArrayList<>();
        rows.add("COMMANDER  " + game.getProfile().getPlayerName() + "     STAGE " + game.getStage().getCurrentStage());
        rows.add("GEMS " + game.getProfile().getCyberGems() + "    CREDITS " + game.getProfile().getCredits());
        rows.add("");
        rows.add("VANGUARD");
        rows.add(lead == null ? "  No active Attacker. Deploy one from Party." : "  " + hero(lead));
        rows.add("RESONANCE SQUAD");
        for (Hero support : game.getParty().getInactiveParty())
            rows.add("  " + support.getRole() + " / " + support.getSubRole() + "  " + support.getName());
        rows.add("");
        rows.add("[1] BATTLE ARENA     [2] GACHA PORTAL     [3] PARTY / INVENTORY");
        rows.add("[4] SETTINGS         [5] TRAIN ACTIVE HERO");
        frame.show("COMMAND HUB", "Commander status and deployment options", rows,
                "1 BATTLE  |  2 GACHA  |  3 PARTY  |  4 SETTINGS  |  5 TRAIN  |  X EXIT");
    }

    static String hero(Hero h) {
        return h.getName() + " [" + h.getRarity() + " " + h.getSubRole() + "] Lv." + h.getLevel()
                + "  HP " + h.getCurrentHp() + "/" + h.getMaxHp() + "  ATK " + h.getAttack() + "  DEF " + h.getDefense();
    }
}
