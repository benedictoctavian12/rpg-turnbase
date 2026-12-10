public final class App {
    private App() { }

    public static void main(String[] args) {
        if (engine.terminal.TerminalLauncher.openIfNeeded(args)) return;
        new engine.terminal.TerminalApplication().run();
    }
}
