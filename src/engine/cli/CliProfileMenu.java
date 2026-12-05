package engine.cli;

import service.SaveManager;
import service.SaveManager.ProfileSummary;

import java.util.List;

final class CliProfileMenu {
    private final CliGameContext game;
    private final TerminalInput terminal;
    private final CliProfileActions actions;

    CliProfileMenu(CliGameContext game, TerminalInput terminal) {
        this.game = game;
        this.terminal = terminal;
        this.actions = new CliProfileActions(game, terminal);
    }

    boolean selectProfile() {
        while (true) {
            CliOutput.clear();
            CliOutput.heading("PILIH PROFIL KOMANDAN");
            List<ProfileSummary> profiles = SaveManager.listProfileSummaries();
            showProfiles(profiles);
            String[] command = terminal.readLine("> ").split("\\s+", 3);
            if (command[0].equalsIgnoreCase("q")) return false;
            if (command[0].equalsIgnoreCase("n")) {
                if (actions.create()) return true;
            } else if (command[0].equalsIgnoreCase("r") && command.length == 3) {
                actions.rename(profiles, command);
            } else if (command[0].equalsIgnoreCase("d")) {
                actions.delete(profiles, command);
            } else if (actions.load(profiles, command[0])) {
                return true;
            } else {
                CliOutput.notice(terminal, "Profil tidak dapat dibuka atau perintah tidak valid.");
            }
        }
    }

    private void showProfiles(List<ProfileSummary> profiles) {
        if (profiles.isEmpty()) System.out.println("Belum ada profil tersimpan.");
        for (int i = 0; i < profiles.size(); i++) {
            ProfileSummary p = profiles.get(i);
            System.out.printf("%d) %-20s Stage %d | Hero %d | Gems %d | Credits %d%n",
                    i + 1, p.getName(), p.getStage(), p.getHeroCount(), p.getGems(), p.getCredits());
        }
        System.out.println("N) Baru   R <nomor> <nama> Rename   D <nomor> Hapus   Q) Keluar");
    }

    boolean showTitle() {
        while (true) {
            CliOutput.clear();
            CliOutput.heading("CYBER-CHRONO ARPG");
            System.out.println("Komandan " + game.profile.getPlayerName() + " siap bertempur.");
            System.out.println("1) Masuk Command Hub   2) Ganti profil   Q) Keluar");
            String choice = terminal.readLine("> ");
            if (choice.equals("1") || choice.isEmpty()) return true;
            if (choice.equals("2")) return selectProfile();
            if (choice.equalsIgnoreCase("q")) return false;
        }
    }
}
