package engine.terminal;


import java.util.List;

final class TerminalSettingsView {
    private TerminalSettingsView() { }

    static void show(TerminalTextFrame frame, TerminalGameSession game) {
        frame.show("SYSTEM SETTINGS", "Terminal display and commander save options", List.of(
                "[1] Colored terminal accents: " + (game.isVfxEnabled() ? "ENABLED" : "DISABLED"),
                "[2] Save progress now",
                "[3] Switch Commander profile",
                "[4] Maximize the terminal window for a larger view",
                "[5] Change terminal font size using the host terminal controls",
                "",
                "Resize the terminal window to change how much of this screen is visible.",
                "Commander: " + game.getProfile().getPlayerName() + "  |  Stage " + game.getStage().getCurrentStage()),
                "1 COLOR ACCENTS  |  2 SAVE  |  3 SWITCH PROFILE  |  4-5 DISPLAY INFO  |  ESC BACK");
    }

    static void result(TerminalTextFrame frame, TerminalGameSession game, boolean victory) {
        if (victory) frame.show("STAGE CLEARED", "OVERLORD DEFEATED // REWARDS SYNCHRONIZED", List.of(
                "+" + game.getVictoryGems() + " CYBER GEMS",
                "+" + game.getVictoryCredits() + " CREDITS",
                "NEXT STAGE UNLOCKED: STAGE " + game.getStage().getCurrentStage(),
                "Squad is ready for the next deployment."), "ENTER / ESC RETURN TO HUB");
        else frame.show("SQUAD DEFEATED", "ALL ACTIVE VANGUARDS HAVE FALLEN", List.of(
                "Seluruh anggota Active DPS Squad telah gugur.",
                "Pasang Healer dan Defender pada Resonance Squad.",
                "Upgrade level hero untuk menaikkan HP, ATK, dan DEF."), "ENTER / ESC RETURN TO HUB");
    }
}
