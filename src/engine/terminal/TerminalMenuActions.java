package engine.terminal;

import engine.GameState;
import model.characters.Hero;
import service.GachaService;
import service.PartyManager;
import service.SaveManager;

/** Domain actions for the terminal menus; no screen coordinates or synthetic clicks. */
final class TerminalMenuActions {
    private final TerminalGameSession game;
    private final Runnable exit;

    TerminalMenuActions(TerminalGameSession game, Runnable exit) { this.game = game; this.exit = exit; }

    boolean handle(int key, GameState state) {
        if (key >= 'A' && key <= 'Z') key = Character.toLowerCase((char) key);
        switch (state) {
            case PROFILE_SELECT: return profile(key);
            case TITLE:
                if (key == '1' || key == '\n' || key == '\r' || key == ' ') { game.transition(GameState.LOBBY); return true; }
                return key == '2' ? quit() : false;
            case LOBBY: return lobby(key);
            case GACHA: return gacha(key);
            case PARTY: return party(key);
            case SETTINGS: return settings(key);
            case VICTORY: case GAME_OVER:
                if (key == '1' || key == '\n' || key == '\r' || key == ' ') { game.returnToHub(); return true; }
                return false;
            default: return false;
        }
    }

    private boolean profile(int key) {
        int size = game.getSavedProfiles().size();
        int start = game.getProfilePage() * 4;
        if (key == 'n') {
            String name = TerminalDialogs.readLine("Nama Commander baru", "");
            if (name != null) game.createProfile(name);
            game.refreshProfiles(); return true;
        }
        if (key == '[') { game.setProfilePage(game.getProfilePage() - 1); return true; }
        if (key == ']') { game.setProfilePage(game.getProfilePage() + 1); return true; }
        if (key == 'r' || key == 'd') {
            String value = TerminalDialogs.readLine("Nomor profil untuk " + (key == 'r' ? "rename" : "hapus"), "1");
            if (value == null) return true;
            try {
                int idx = start + Integer.parseInt(value.trim()) - 1;
                if (idx < start || idx >= Math.min(start + 4, size)) return true;
                String target = game.getSavedProfiles().get(idx).getName();
                if (key == 'r') {
                    String renamed = TerminalDialogs.readLine("Nama baru untuk " + target, target);
                    String clean = SaveManager.sanitizeProfileName(renamed);
                    if (renamed != null && !clean.isEmpty() && SaveManager.renameProfile(target, clean)) {
                        if (target.equalsIgnoreCase(game.getProfile().getPlayerName())) game.getProfile().setPlayerName(clean);
                        game.refreshProfiles();
                    }
                    else game.setNotice("Rename gagal atau nama tidak valid.");
                } else if (TerminalDialogs.confirm("Hapus profil " + target + " secara permanen?")) {
                    if (SaveManager.deleteProfile(target)) game.refreshProfiles();
                }
            } catch (NumberFormatException ignored) { game.setNotice("Masukkan nomor profil yang valid."); }
            return true;
        }
        if (key < '1' || key > '4') return false;
        int idx = start + key - '1';
        if (idx >= size) return true;
        String name = game.getSavedProfiles().get(idx).getName();
        if (SaveManager.loadGame(name, game.getProfile(), game.getParty(), game.getStage(), game.getGacha())) {
            game.setSelectedHero(game.getParty().getActiveHero()); game.spawnCreeps(); game.transition(GameState.TITLE);
        } else game.setNotice("Save profil tidak valid: " + name);
        return true;
    }

    private boolean lobby(int key) {
        switch (key) {
            case '1': case '\n': game.transition(GameState.BATTLE); return true;
            case '2': game.transition(GameState.GACHA); return true;
            case '3': game.transition(GameState.PARTY); return true;
            case '4': game.transition(GameState.SETTINGS); return true;
            case '5': train(); return true;
            default: return false;
        }
    }

    private boolean gacha(int key) {
        int count = key == '1' ? 1 : key == '2' ? 10 : 0;
        if (count == 0) return false;
        game.getGachaHandler().handlePull(count, count * 160, game.getProfile(), game.getGacha(), game.getParty());
        boolean saved = SaveManager.saveGame(game.getProfile(), game.getParty(), game.getStage(), game.getGacha());
        game.setNotice(saved ? "Pull selesai dan progress disimpan." : "Pull selesai, tetapi save gagal ditulis.");
        game.refreshProfiles();
        return true;
    }

    private boolean settings(int key) {
        switch (key) {
            case '1': game.toggleVfx(); return true;
            case '2':
                boolean saved = SaveManager.saveGame(game.getProfile(), game.getParty(), game.getStage(), game.getGacha());
                game.refreshProfiles(); game.setNotice(saved ? "Progress tersimpan." : "Gagal menyimpan progress."); return true;
            case '3':
                if (!SaveManager.saveGame(game.getProfile(), game.getParty(), game.getStage(), game.getGacha())) {
                    game.setNotice("Gagal menyimpan. Profil tidak diganti."); return true;
                }
                game.refreshProfiles(); game.transition(GameState.PROFILE_SELECT); return true;
            case '4': case '5': game.setNotice("Atur ukuran jendela terminal dari sistem operasi."); return true;
            default: return false;
        }
    }

    private boolean party(int key) {
        PartyManager party = game.getParty();
        Hero selected = game.getSelectedHero();
        if (key >= '1' && key <= '9' || key == '0') {
            int row = key == '0' ? 9 : key - '1';
            int idx = game.getInventoryPage() * 10 + row;
            java.util.List<Hero> inventory = party.getFilteredAndSortedHeroes(game.getProfile().getOwnedHeroes());
            if (idx < inventory.size()) game.setSelectedHero(inventory.get(idx));
            return true;
        }
        switch (key) {
            case 'g': game.setSelectedSlot(game.getSelectedSlot() + 1); return true;
            case 'e': if (selected != null) equip(selected); return true;
            case 'u': if (selected != null) upgrade(selected); return true;
            case 'r': if (selected != null) rename(selected); return true;
            case 'd': if (selected != null) dismiss(selected); return true;
            case 'p': recruit(); return true;
            case 'f':
                game.getInput().setTextInputActive(true);
                String query = TerminalDialogs.readLine("Cari hero (kosong = batal)", party.getSearchQuery());
                game.getInput().setTextInputActive(false);
                if (query != null) { party.setSearchQuery(query); game.setInventoryPage(0); }
                return true;
            case 'c': party.clearSearchQuery(); game.setInventoryPage(0); return true;
            case 'n': party.setSortCriteria(PartyManager.SortCriteria.NAME); game.setInventoryPage(0); return true;
            case 'l': party.setSortCriteria(PartyManager.SortCriteria.LEVEL); game.setInventoryPage(0); return true;
            case 'v': party.setSortCriteria(PartyManager.SortCriteria.ATTACK); game.setInventoryPage(0); return true;
            case 'y': party.setSortCriteria(PartyManager.SortCriteria.RARITY); game.setInventoryPage(0); return true;
            case 'o': party.toggleSortDirection(); return true;
            case ']':
                int count = party.getFilteredAndSortedHeroes(game.getProfile().getOwnedHeroes()).size();
                int maxPage = Math.max(0, (count - 1) / 10);
                game.setInventoryPage(Math.min(maxPage, game.getInventoryPage() + 1)); return true;
            case '[': game.setInventoryPage(game.getInventoryPage() - 1); return true;
            default: return false;
        }
    }

    private void equip(Hero hero) {
        PartyManager party = game.getParty();
        if (party.isInAnyParty(hero)) {
            if (!party.unequipHero(hero)) game.setNotice("Minimal 1 hero vanguard harus aktif.");
        } else {
            int slot = game.getSelectedSlot();
            if (hero.isVanguardEligible() != (slot < 5)) slot = hero.isVanguardEligible()
                    ? Math.min(4, party.getActiveParty().size()) : 5 + Math.min(4, party.getInactiveParty().size());
            party.replacePartyMember(slot, hero);
        }
        saveParty();
    }
    private void upgrade(Hero hero) {
        if (game.getParty().upgradeHero(hero, game.getProfile())) { game.setNotice(hero.getName() + " naik ke level " + hero.getLevel()); saveParty(); }
        else game.setNotice("Credits tidak cukup.");
    }
    private void rename(Hero hero) {
        String name = TerminalDialogs.readLine("Nama baru hero", hero.getName());
        if (name != null && game.getParty().renameHero(hero, name)) { game.setNotice("Nama hero diperbarui."); saveParty(); }
    }
    private void dismiss(Hero hero) {
        String reason = game.getParty().validateDismissHero(hero, game.getProfile().getOwnedHeroes());
        if (reason != null) { game.setNotice(reason); return; }
        if (TerminalDialogs.confirm("Hapus " + hero.getName() + " untuk " + hero.getDismissRefund() + " credits?")) {
            game.getParty().dismissHero(hero, game.getProfile()); game.setSelectedHero(game.getParty().getActiveHero()); saveParty();
        }
    }
    private void recruit() {
        if (game.getProfile().getCredits() < GachaService.RECRUIT_CREDIT_COST) { game.setNotice("Credits tidak cukup."); return; }
        String name = TerminalDialogs.readLine("Nama mercenary (kosong = default)", "");
        if (name == null) return;
        String role = TerminalDialogs.readLine("Role: Attacker/Defender/Healer/Support", "Attacker");
        if (role == null || !game.getProfile().spendCredits(GachaService.RECRUIT_CREDIT_COST)) return;
        Hero hero = game.getGacha().recruitMercenary(name, role);
        game.getProfile().addHero(hero); game.getParty().addHeroToParty(hero); game.setSelectedHero(hero); saveParty();
    }
    private void train() {
        Hero hero = game.getParty().getActiveHero();
        if (hero == null) { game.setNotice("Tidak ada Vanguard aktif."); return; }
        upgrade(hero);
    }
    private void saveParty() {
        game.getParty().invalidateInventoryCache();
        boolean saved = SaveManager.saveGame(game.getProfile(), game.getParty(), game.getStage(), game.getGacha());
        if (!saved) game.setNotice("Perubahan dilakukan, tetapi gagal disimpan.");
        game.refreshProfiles();
    }
    private boolean quit() { exit.run(); return true; }
}
