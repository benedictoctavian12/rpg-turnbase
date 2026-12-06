package engine.cli;

/** Coordinates menus and combat; feature details live in their own CLI classes. */
public final class CliApplication {
    private final CliGameContext game = new CliGameContext();
    private final TerminalInput terminal = new TerminalInput();

    public void run() {
        terminal.start();
        try {
            CliProfileMenu profiles = new CliProfileMenu(game, terminal);
            if (!profiles.selectProfile()) return;
            if (!profiles.showTitle()) return;
            while (true) {
                String action = new CliLobbyMenu(game, terminal).chooseAction();
                if ("quit".equals(action)) break;
                if ("battle".equals(action)) new CliCombatSession(game, terminal).run();
                if ("gacha".equals(action)) new CliGachaMenu(game, terminal).run();
                if ("party".equals(action)) new CliPartyMenu(game, terminal).run();
                if ("train".equals(action)) new CliLobbyActions(game, terminal).trainActive();
                if ("settings".equals(action)) new CliLobbyActions(game, terminal).settings();
                if ("profiles".equals(action)) {
                    game.save();
                    if (!profiles.selectProfile()) break;
                    if (!profiles.showTitle()) break;
                }
            }
        } finally {
            game.save();
            terminal.close();
            System.out.println("Terima kasih sudah bermain Cyber-Chrono.");
        }
    }
}
