package engine.terminal;

import engine.GameState;

/** Selects the text layout for the current original game screen. */
final class TerminalScreenRenderer {
    private final TerminalTextFrame frame;
    TerminalScreenRenderer(boolean ansi) { frame = new TerminalTextFrame(ansi); }

    void render(TerminalGameSession game, String controls) {
        frame.setEffectsEnabled(game.isVfxEnabled());
        GameState state = game.getCurrentState();
        switch (state) {
            case PROFILE_SELECT: TerminalProfileView.show(frame, game); break;
            case TITLE: TerminalHubView.title(frame); break;
            case LOBBY: TerminalHubView.lobby(frame, game); break;
            case GACHA: TerminalGachaView.show(frame, game); break;
            case PARTY: TerminalPartyView.show(frame, game); break;
            case BATTLE: TerminalBattleView.show(frame, game); break;
            case SETTINGS: TerminalSettingsView.show(frame, game); break;
            case VICTORY: TerminalSettingsView.result(frame, game, true); break;
            case GAME_OVER: TerminalSettingsView.result(frame, game, false); break;
            default: frame.show("SYSTEM", "INITIALIZING", java.util.Collections.emptyList(), controls);
        }
    }
}
