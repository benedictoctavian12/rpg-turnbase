package engine.cli;

import java.util.Locale;

final class CliPartyCommands {
    private final CliGameContext game;
    private final CliPartyActions actions;
    private final TerminalInput terminal;

    CliPartyCommands(CliGameContext game, TerminalInput terminal) {
        this.game = game;
        this.terminal = terminal;
        this.actions = new CliPartyActions(game, terminal);
    }

    boolean execute(String line) {
        String[] p = line.split("\\s+", 3);
        try {
            switch (p[0].toLowerCase(Locale.ROOT)) {
                case "b": case "back": game.save(); return false;
                case "equip": actions.equip(number(p, 1) - 1, number(p, 2) - 1); break;
                case "unequip": game.party.unequipSlot(number(p, 1) - 1); game.save(); break;
                case "upgrade": actions.upgrade(number(p, 1) - 1); break;
                case "rename": actions.rename(number(p, 1) - 1, p[2]); break;
                case "dismiss": actions.dismiss(number(p, 1) - 1); break;
                case "recruit": actions.recruit(p.length > 1 ? p[1] : "Attacker", p.length > 2 ? p[2] : ""); break;
                case "search": game.party.setSearchQuery(p.length > 1 ? line.substring(line.indexOf(' ') + 1) : ""); break;
                case "clear": game.party.clearSearchQuery(); break;
                case "order": game.party.toggleSortDirection(); break;
                case "sort": actions.sort(p.length > 1 ? p[1] : "rarity"); break;
                default: break;
            }
        } catch (Exception invalid) {
            CliOutput.notice(terminal, "Format perintah tidak valid.");
        }
        return true;
    }

    private int number(String[] parts, int index) { return Integer.parseInt(parts[index]); }
}
