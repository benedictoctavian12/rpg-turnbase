package engine.terminal;

/** Routes each terminal page to the shared vertical layout renderer. */
final class TerminalScreenRenderer {
    private final TerminalPageRenderer pages;
    TerminalScreenRenderer(boolean ansi) { pages = new TerminalPageRenderer(ansi); }
    void render(TerminalGameSession game) { pages.render(game); }
}
