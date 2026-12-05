package engine.cli;

import service.SaveManager;
import service.SaveManager.ProfileSummary;

import java.util.List;

final class CliProfileActions {
    private final CliGameContext game;
    private final TerminalInput terminal;

    CliProfileActions(CliGameContext game, TerminalInput terminal) {
        this.game = game;
        this.terminal = terminal;
    }

    boolean create() {
        String name = SaveManager.sanitizeProfileName(terminal.readLine("Nama komandan: "));
        if (name.isEmpty() || SaveManager.profileExists(name)) {
            CliOutput.notice(terminal, "Nama kosong atau profil sudah ada.");
            return false;
        }
        game.createProfile(name);
        return true;
    }

    void rename(List<ProfileSummary> profiles, String[] command) {
        try {
            String oldName = profiles.get(Integer.parseInt(command[1]) - 1).getName();
            String newName = SaveManager.sanitizeProfileName(command[2]);
            if (!SaveManager.renameProfile(oldName, newName))
                CliOutput.notice(terminal, "Nama tidak valid atau sudah digunakan.");
        } catch (Exception invalid) {
            CliOutput.notice(terminal, "Format: R <nomor> <nama baru>.");
        }
    }

    void delete(List<ProfileSummary> profiles, String[] command) {
        try {
            String name = profiles.get(Integer.parseInt(command[1]) - 1).getName();
            if (terminal.readLine("Hapus " + name + "? ketik yes: ").equalsIgnoreCase("yes"))
                SaveManager.deleteProfile(name);
        } catch (Exception invalid) {
            CliOutput.notice(terminal, "Format: D <nomor>.");
        }
    }

    boolean load(List<ProfileSummary> profiles, String selection) {
        try {
            int index = Integer.parseInt(selection) - 1;
            if (index < 0 || index >= profiles.size()) return false;
            boolean loaded = SaveManager.loadGame(profiles.get(index).getName(), game.profile, game.party,
                    game.stage, game.gacha);
            if (loaded) game.enemies.clear();
            return loaded;
        } catch (NumberFormatException invalid) {
            return false;
        }
    }
}
