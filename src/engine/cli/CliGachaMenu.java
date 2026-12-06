package engine.cli;

import model.characters.Hero;

final class CliGachaMenu {
    private final CliGameContext game;
    private final TerminalInput terminal;

    CliGachaMenu(CliGameContext game, TerminalInput terminal) {
        this.game = game;
        this.terminal = terminal;
    }

    void run() {
        while (true) {
            CliOutput.clear();
            CliOutput.heading("STELLAR PORTAL — GACHA");
            CliOutput.wallet(game.profile);
            System.out.println("Pity: " + game.gacha.getPityCounter() + "/50");
            System.out.println("1) Summon x1 (160 Gems)  2) Summon x10 (1600 Gems)  B) Kembali");
            int count = pullCount(terminal.readLine("> "));
            if (count == 0) return;
            if (!game.profile.spendGems(count * 160)) {
                CliOutput.notice(terminal, "Cyber Gems tidak cukup. Dibutuhkan " + count * 160 + ".");
                continue;
            }
            summon(count);
        }
    }

    private int pullCount(String choice) {
        return choice.equals("1") ? 1 : choice.equals("2") ? 10 : 0;
    }

    private void summon(int count) {
        game.gacha.startNewBatch();
        int ssr = 0, sr = 0;
        for (int i = 0; i < count; i++) {
            Hero hero = game.gacha.roll();
            game.profile.addHero(hero);
            game.party.addHeroToParty(hero);
            if (hero.getRarity().equals("SSR")) ssr++;
            else if (hero.getRarity().equals("SR")) sr++;
            System.out.printf("%2d. [%s] %-24s %-9s %s%n", i + 1, hero.getRarity(), hero.getName(), hero.getRole(), hero.getSubRole());
        }
        game.party.invalidateInventoryCache();
        System.out.printf("Hasil: SSR %d | SR %d | R %d%nPity sekarang %d/50%n", ssr, sr, count - ssr - sr, game.gacha.getPityCounter());
        game.save();
        terminal.readLine("Enter untuk melanjutkan...");
    }
}
