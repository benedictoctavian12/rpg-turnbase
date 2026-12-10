package engine.terminal;

import service.SaveManager.ProfileSummary;

import java.util.ArrayList;
import java.util.List;

final class TerminalProfileView {
    private TerminalProfileView() { }

    static void show(TerminalTextFrame frame, TerminalGameSession game) {
        List<ProfileSummary> profiles = game.getSavedProfiles();
        int pages = Math.max(1, (profiles.size() + 3) / 4);
        game.setProfilePage(Math.min(game.getProfilePage(), pages - 1));
        int first = game.getProfilePage() * 4;
        List<String> rows = new ArrayList<>();
        rows.add("PERSISTENT SAVE  /  LOCAL COMMANDER DATA");
        rows.add("PAGE " + (game.getProfilePage() + 1) + " / " + pages + "     PROFILES " + profiles.size());
        if (!game.getNotice().isEmpty()) rows.add("NOTICE: " + game.getNotice());
        rows.add("");
        if (profiles.isEmpty()) rows.add("Belum ada profil tersimpan. Tekan N untuk membuat Commander baru.");
        for (int slot = 0; slot < 4 && first + slot < profiles.size(); slot++) {
            ProfileSummary profile = profiles.get(first + slot);
            rows.add("[" + (slot + 1) + "] COMMANDER: " + profile.getName() + "     STAGE " + profile.getStage());
            rows.add("    HERO " + profile.getHeroCount() + "   |   " + profile.getGems() + " GEMS   |   " + profile.getCredits() + " CREDITS");
            rows.add("    Press the profile number to load  |  R rename  |  D delete");
            rows.add("");
        }
        frame.show("PROFILE SELECT", "Choose or manage a saved Commander", rows,
                "1-4 LOAD PROFILE  |  R/D then profile number  |  N CREATE  |  [ / ] PAGE  |  X EXIT");
    }
}
