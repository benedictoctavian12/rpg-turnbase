package engine.cli;

import java.util.Locale;

final class CliLobbyMenu {
    private final CliGameContext game;
    private final TerminalInput terminal;

    CliLobbyMenu(CliGameContext game, TerminalInput terminal) {
        this.game = game;
        this.terminal = terminal;
    }

    String chooseAction() {
        CliOutput.clear();
        CliOutput.heading("COMMAND HUB — " + game.profile.getPlayerName());
        CliOutput.wallet(game.profile);
        System.out.println("Stage " + game.stage.getCurrentStage() + " | Vanguard: " + CliOutput.heroLabel(game.party.getActiveHero()));
        System.out.println("1) Battle  2) Gacha  3) Party & Inventory  4) Training");
        System.out.println("5) Settings / Save  6) Ganti profil  Q) Keluar");
        switch (terminal.readLine("> ").toLowerCase(Locale.ROOT)) {
            case "1": return "battle";
            case "2": return "gacha";
            case "3": return "party";
            case "4": return "train";
            case "5": return "settings";
            case "6": return "profiles";
            case "q": return "quit";
            default: return "";
        }
    }
}
