package engine.cli;

import model.characters.Hero;
import service.SaveManager;

final class CliLobbyActions {
    private final CliGameContext game;
    private final TerminalInput terminal;

    CliLobbyActions(CliGameContext game, TerminalInput terminal) {
        this.game = game;
        this.terminal = terminal;
    }

    void trainActive() {
        Hero active = game.party.getActiveHero();
        if (active == null) return;
        int cost = active.getUpgradeCost();
        if (game.party.upgradeHero(active, game.profile)) {
            CliOutput.notice(terminal, active.getName() + " naik ke Lv." + active.getLevel() + ".");
            game.save();
        } else CliOutput.notice(terminal, "Credits tidak cukup (butuh " + cost + ").");
    }

    void settings() {
        while (true) {
            CliOutput.clear();
            CliOutput.heading("SETTINGS");
            System.out.println("1) Simpan game  2) Ganti nama profil");
            System.out.println("3) Kontrol  B) Kembali");
            String choice = terminal.readLine("> ");
            if (choice.equals("1")) game.save();
            else if (choice.equals("2")) renameProfile();
            else if (choice.equals("3")) CliOutput.notice(terminal, "WASD gerak | Q skill | R ultimate | B boss | 1-5 tukar Vanguard | ESC mundur");
            else if (choice.equalsIgnoreCase("b")) return;
        }
    }

    private void renameProfile() {
        String name = SaveManager.sanitizeProfileName(terminal.readLine("Nama profil baru: "));
        if (!name.isEmpty() && SaveManager.renameProfile(game.profile.getPlayerName(), name)) {
            game.profile.setPlayerName(name);
            game.save();
        } else CliOutput.notice(terminal, "Nama tidak valid atau sudah digunakan.");
    }
}
