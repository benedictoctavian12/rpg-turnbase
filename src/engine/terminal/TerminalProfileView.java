package engine.terminal;

import service.SaveManager.ProfileSummary;
import view.screen.ProfileSelectScreen;

import java.util.ArrayList;
import java.util.List;

final class TerminalProfileView {
    private TerminalProfileView() { }

    static void show(TerminalTextFrame frame, engine.GameCanvas game) {
        List<ProfileSummary> profiles = game.getSavedProfiles();
        int pages = Math.max(1, (profiles.size() + 3) / 4);
        ProfileSelectScreen.profilePage = Math.max(0, Math.min(ProfileSelectScreen.profilePage, pages - 1));
        int first = ProfileSelectScreen.profilePage * 4;
        List<String> rows = new ArrayList<>();
        rows.add("PERSISTENT SAVE  /  LOCAL COMMANDER DATA");
        rows.add("PAGE " + (ProfileSelectScreen.profilePage + 1) + " / " + pages + "     PROFILES " + profiles.size());
        rows.add("");
        if (profiles.isEmpty()) rows.add("Belum ada profil tersimpan. Tekan N untuk membuat Commander baru.");
        for (int slot = 0; slot < 4 && first + slot < profiles.size(); slot++) {
            ProfileSummary profile = profiles.get(first + slot);
            rows.add("[" + (slot + 1) + "] COMMANDER: " + profile.getName() + "     STAGE " + profile.getStage());
            rows.add("    HERO " + profile.getHeroCount() + "   |   " + profile.getGems() + " GEMS   |   " + profile.getCredits() + " CREDITS");
            rows.add("    Enter/load  |  R rename  |  D delete");
            rows.add("");
        }
        rows.add("N  CREATE NEW    [ / ] PREV/NEXT PAGE    X QUIT");
        frame.show("PROFILE SELECT", "Choose or manage a saved Commander", rows,
                "1-4 LOAD PROFILE  |  R/D then profile number  |  N CREATE  |  X EXIT");
    }
}
