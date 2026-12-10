package engine.terminal;

import engine.GameCanvas;
import view.component.CyberUIEffects;

import java.util.List;

final class TerminalSettingsView {
    private TerminalSettingsView() { }

    static void show(TerminalTextFrame frame, GameCanvas game) {
        frame.show("SYSTEM SETTINGS", "Terminal display and commander save options", List.of(
                "[1] Toggle visual effects: " + (CyberUIEffects.vfxEnabled ? "ENABLED" : "DISABLED"),
                "[2] Save progress now",
                "[3] Switch Commander profile",
                "[4] Exclusive fullscreen (GUI only)",
                "[5] Window resolution (GUI only)",
                "",
                "Resize the terminal window to change how much of this screen is visible.",
                "Commander: " + game.getProfile().getPlayerName() + "  |  Stage " + game.getStage().getCurrentStage()),
                "1 VFX  |  2 SAVE  |  3 SWITCH PROFILE  |  4-5 DISPLAY INFO  |  ESC BACK");
    }

    static void result(TerminalTextFrame frame, GameCanvas game, boolean victory) {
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
