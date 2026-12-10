package engine.terminal;


/** Renders semantic game screens with readable terminal text and colored block accents. */
final class TerminalRenderer {
    private final TerminalScreenRenderer screens;
    TerminalRenderer(boolean ansi) { screens = new TerminalScreenRenderer(ansi); }
    void render(TerminalGameSession game, String controls) { screens.render(game, controls); }
}
