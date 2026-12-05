package engine.cli;

import model.characters.Hero;
import service.PartyManager;

import java.util.List;

final class CliPartyMenu {
    private final CliGameContext game;
    private final TerminalInput terminal;
    private final CliPartyCommands commands;

    CliPartyMenu(CliGameContext game, TerminalInput terminal) {
        this.game = game;
        this.terminal = terminal;
        this.commands = new CliPartyCommands(game, terminal);
    }

    void run() {
        while (true) {
            showRoster();
            String command = terminal.readLine("> ");
            if (!commands.execute(command)) return;
        }
    }

    private void showRoster() {
        CliOutput.clear();
        CliOutput.heading("PARTY & HERO INVENTORY");
        CliOutput.wallet(game.profile);
        showSquad("Active squad", game.party.getActiveParty());
        showSquad("Resonance squad", game.party.getInactiveParty());
        List<Hero> heroes = game.party.getFilteredAndSortedHeroes(game.profile.getOwnedHeroes());
        System.out.println("Roster (" + heroes.size() + "):");
        for (int i = 0; i < heroes.size(); i++) System.out.printf("%2d) %s%n", i + 1, describe(heroes.get(i)));
        System.out.println("equip <hero#> <slot 1-10> | unequip <slot> | upgrade <hero#> | rename <hero#> <nama>");
        System.out.println("dismiss <hero#> | recruit <role> [nama] | search <teks> | sort <name|level|attack|rarity> | order | clear | B");
    }

    private void showSquad(String label, List<Hero> heroes) {
        System.out.println(label + ":");
        if (heroes.isEmpty()) System.out.println("  (kosong)");
        for (int i = 0; i < heroes.size(); i++)
            System.out.printf("  %d) %s%n", i + 1, CliOutput.heroLabel(heroes.get(i)));
    }

    private String describe(Hero h) {
        return String.format("[%s] %s | %s/%s | Lv.%d HP %d ATK %d DEF %d XP %d/%d | %s",
                h.getRarity(), h.getName(), h.getRole(), h.getSubRole(), h.getLevel(), h.getMaxHp(), h.getAttack(),
                h.getDefense(), h.getCurrentExp(), h.getExpToNextLevel(), h.getSkillDescription());
    }
}
