package engine.cli;

import model.characters.Hero;
import service.PlayerProfile;

final class CliOutput {
    private CliOutput() { }

    static void clear() { System.out.print("\033[H\033[2J"); System.out.flush(); }
    static void heading(String title) { System.out.println("=== " + title + " ==="); }
    static void wallet(PlayerProfile profile) {
        System.out.println("Cyber Gems: " + profile.getCyberGems() + " | Credits: " + profile.getCredits());
    }
    static String heroLabel(Hero hero) {
        return hero == null ? "-" : "[" + hero.getRarity() + "] " + hero.getName();
    }
    static void notice(TerminalInput terminal, String message) {
        System.out.println(message);
        terminal.readLine("Enter untuk lanjut...");
    }
}
