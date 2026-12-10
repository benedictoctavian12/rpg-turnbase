package engine.terminal;

import model.characters.Hero;
import service.PartyManager;
import service.SaveManager.ProfileSummary;

import java.util.List;

/** Routes numbered selections to page transitions and game actions. */
final class TerminalMenuActions {
    private final TerminalGameSession game;
    private final Runnable exit;
    TerminalMenuActions(TerminalGameSession game, Runnable exit) { this.game = game; this.exit = exit; }

    boolean handle(int key, TerminalPage page) {
        switch (page) {
            case PROFILE_LIST: return profileList(key);
            case PROFILE_DETAIL: return profileDetail(key);
            case PROFILE_DELETE_CONFIRM: return profileDelete(key);
            case TITLE: return title(key);
            case HUB: return hub(key);
            case PARTY_OVERVIEW: return partyOverview(key);
            case FORMATION: return formation(key);
            case SLOT_SELECT: return slotSelect(key);
            case SLOT_ACTION: return slotAction(key);
            case SLOT_REMOVE_CONFIRM: return slotRemoveConfirm(key);
            case HERO_PICK: return heroPick(key);
            case INVENTORY: return inventory(key);
            case INVENTORY_SEARCH: return inventorySearch(key);
            case INVENTORY_SORT: return inventorySort(key);
            case HERO_DETAIL: return heroDetail(key);
            case UPGRADE_CONFIRM: return upgradeConfirm(key);
            case DISMISS_CONFIRM: return dismissConfirm(key);
            case RECRUIT_NAME: return recruitName(key);
            case RECRUIT_ROLE: return recruitRole(key);
            case RECRUIT_CONFIRM: return recruitConfirm(key);
            case GACHA: return gacha(key);
            case GACHA_RESULT: return gachaResult(key);
            case SETTINGS: return settings(key);
            case HELP: return help(key);
            case BATTLE: return battle(key);
            case VICTORY: case GAME_OVER: return result(key);
            case FEEDBACK: if (key == '0') { game.dismissFeedback(); return true; } return false;
            default: return false;
        }
    }

    private boolean profileList(int key) {
        List<ProfileSummary> profiles = game.getSavedProfiles();
        int profilesPerPage = 2;
        int start = game.getProfilePage() * profilesPerPage;
        if (key >= '1' && key <= '2') {
            int idx = start + key - '1';
            if (idx < profiles.size()) { game.selectProfile(idx); return true; }
            return false;
        }
        if (key == '4') {
            String name = TerminalDialogs.readLine("Nama Commander baru", "");
            if (name != null) game.createProfile(name);
            return true;
        }
        if (key == '5' && profiles.size() > profilesPerPage) {
            int pages = (profiles.size() + profilesPerPage - 1) / profilesPerPage;
            game.setProfilePage(game.getProfilePage() + (game.getProfilePage() + 1 < pages ? 1 : -1));
            return true;
        }
        if (key == '0') { exit.run(); return true; }
        return false;
    }

    private boolean profileDetail(int key) {
        ProfileSummary selected = game.getSelectedProfile();
        if (selected == null) { game.setPage(TerminalPage.PROFILE_LIST); return true; }
        if (key == '1') { game.loadSelectedProfile(); return true; }
        if (key == '2') {
            String value = TerminalDialogs.readLine("Nama baru untuk " + selected.getName(), selected.getName());
            if (value != null) game.renameSelectedProfile(value);
            return true;
        }
        if (key == '3') { game.setPage(TerminalPage.PROFILE_DELETE_CONFIRM); return true; }
        if (key == '0') { game.setPage(TerminalPage.PROFILE_LIST); return true; }
        return false;
    }
    private boolean profileDelete(int key) {
        if (key == '1') game.deleteSelectedProfile();
        else if (key == '2' || key == '0') game.setPage(TerminalPage.PROFILE_DETAIL);
        else return false;
        return true;
    }

    private boolean title(int key) {
        if (key == '1') { game.setPage(TerminalPage.HUB); return true; }
        if (key == '2') { game.refreshProfiles(); game.setPage(TerminalPage.PROFILE_LIST); return true; }
        if (key == '3') { exit.run(); return true; }
        if (key == '0') { game.setPage(TerminalPage.PROFILE_LIST); return true; }
        return false;
    }
    private boolean hub(int key) {
        switch (key) {
            case '1': game.startBattle(); return true;
            case '2': game.setPage(TerminalPage.PARTY_OVERVIEW); return true;
            case '3': game.setPage(TerminalPage.GACHA); return true;
            case '4': game.setPage(TerminalPage.SETTINGS); return true;
            case '5': game.saveCurrentProfile(); return true;
            case '6': game.switchProfile(); return true;
            case '0': exit.run(); return true;
            default: return false;
        }
    }

    private boolean partyOverview(int key) {
        if (key == '1') { game.setPage(TerminalPage.FORMATION); return true; }
        if (key == '2') { game.setInventoryPage(0); game.setPage(TerminalPage.INVENTORY); return true; }
        if (key == '3') { game.beginRecruitName(); return true; }
        if (key == '0') { game.setPage(TerminalPage.HUB); return true; }
        return false;
    }
    private boolean formation(int key) {
        if (key == '1' || key == '2') {
            game.setEditingVanguard(key == '1'); game.setPage(TerminalPage.SLOT_SELECT); return true;
        }
        if (key == '3') { game.showFormationDetails(); return true; }
        if (key == '0') { game.setPage(TerminalPage.PARTY_OVERVIEW); return true; }
        return false;
    }
    private boolean slotSelect(int key) {
        if (key == '0') { game.setPage(TerminalPage.FORMATION); return true; }
        if (key < '1' || key > '5') return false;
        int slot = (game.isEditingVanguard() ? 0 : 5) + key - '1';
        int size = game.getSquadSize(slot < 5 ? 0 : 5);
        if (key - '1' > size) {
            game.showFeedback(false, "SLOT BELUM TERSEDIA", "Isi slot sebelumnya terlebih dahulu agar target formasi tidak bergeser.",
                    List.of("Slot yang dipilih", game.slotLabel(slot), "Slot berikutnya yang dapat diisi", game.slotLabel((slot < 5 ? 0 : 5) + size)),
                    TerminalPage.SLOT_SELECT);
            return true;
        }
        game.setTargetSlot(slot); game.setPage(TerminalPage.SLOT_ACTION); return true;
    }
    private boolean slotAction(int key) {
        if (key == '1') { game.setPickerPage(0); game.setPage(TerminalPage.HERO_PICK); return true; }
        if (key == '2' && game.getHeroAtSlot(game.getTargetSlot()) != null) { game.setPage(TerminalPage.SLOT_REMOVE_CONFIRM); return true; }
        if (key == '0') { game.setPage(TerminalPage.SLOT_SELECT); return true; }
        return false;
    }
    private boolean slotRemoveConfirm(int key) {
        if (key == '1') { game.removeTargetHero(); return true; }
        if (key == '2' || key == '0') { game.setPage(TerminalPage.SLOT_ACTION); return true; }
        return false;
    }
    private boolean heroPick(int key) {
        List<Hero> heroes = game.getEligibleCandidates();
        int start = game.getPickerPage() * 4;
        if (key >= '1' && key <= '4') {
            int idx = start + key - '1';
            if (idx < heroes.size()) { game.setSelectedHero(heroes.get(idx)); game.assignSelectedHero(); return true; }
            return false;
        }
        if (key == '5' && start + 4 < heroes.size()) { game.setPickerPage(game.getPickerPage() + 1); return true; }
        if (key == '6' && game.getPickerPage() > 0) { game.setPickerPage(game.getPickerPage() - 1); return true; }
        if (key == '0') { game.setPage(TerminalPage.SLOT_ACTION); return true; }
        return false;
    }

    private boolean inventory(int key) {
        List<Hero> heroes = game.getParty().getFilteredAndSortedHeroes(game.getProfile().getOwnedHeroes());
        int start = game.getInventoryPage() * TerminalPageRenderer.PAGE_SIZE;
        if (key >= '1' && key <= '5') {
            int idx = start + key - '1';
            if (idx < heroes.size()) { game.setSelectedHero(heroes.get(idx)); game.setPage(TerminalPage.HERO_DETAIL); return true; }
            return false;
        }
        if (key == '6') { game.setPage(TerminalPage.INVENTORY_SEARCH); return true; }
        if (key == '7') { game.setPage(TerminalPage.INVENTORY_SORT); return true; }
        int maxPage = Math.max(0, (heroes.size() - 1) / TerminalPageRenderer.PAGE_SIZE);
        if (key == '8' && game.getInventoryPage() < maxPage) { game.setInventoryPage(game.getInventoryPage() + 1); return true; }
        if (key == '9' && game.getInventoryPage() > 0) { game.setInventoryPage(game.getInventoryPage() - 1); return true; }
        if (key == '0') { game.setPage(TerminalPage.PARTY_OVERVIEW); return true; }
        return false;
    }
    private boolean inventorySearch(int key) {
        if (key == '1') {
            String query = TerminalDialogs.readLine("Cari Hero berdasarkan nama, role, sub-role, atau rarity", game.getParty().getSearchQuery());
            if (query != null) { game.getParty().setSearchQuery(query); game.setInventoryPage(0); }
            game.setPage(TerminalPage.INVENTORY); return true;
        }
        if (key == '2') { game.getParty().clearSearchQuery(); game.setInventoryPage(0); game.setPage(TerminalPage.INVENTORY); return true; }
        if (key == '0') { game.setPage(TerminalPage.INVENTORY); return true; }
        return false;
    }
    private boolean inventorySort(int key) {
        PartyManager party = game.getParty();
        if (key == '1') party.setSortCriteria(PartyManager.SortCriteria.RARITY);
        else if (key == '2') party.setSortCriteria(PartyManager.SortCriteria.LEVEL);
        else if (key == '3') party.setSortCriteria(PartyManager.SortCriteria.ATTACK);
        else if (key == '4') party.setSortCriteria(PartyManager.SortCriteria.NAME);
        else if (key == '5') party.toggleSortDirection();
        else if (key == '0') { game.setPage(TerminalPage.INVENTORY); return true; }
        else return false;
        game.setInventoryPage(0); game.setPage(TerminalPage.INVENTORY); return true;
    }
    private boolean heroDetail(int key) {
        Hero hero = game.getSelectedHero(); if (hero == null) { game.setPage(TerminalPage.INVENTORY); return true; }
        if (key == '1') {
            game.setEditingVanguard(hero.isVanguardEligible());
            game.setPage(TerminalPage.SLOT_SELECT); return true;
        }
        if (key == '2') { game.setPage(TerminalPage.UPGRADE_CONFIRM); return true; }
        if (key == '3') {
            String value = TerminalDialogs.readLine("Nama baru untuk " + hero.getName(), hero.getName());
            if (value != null) game.renameSelectedHero(value);
            return true;
        }
        if (key == '4') { game.setPage(TerminalPage.DISMISS_CONFIRM); return true; }
        if (key == '0') { game.setPage(TerminalPage.INVENTORY); return true; }
        return false;
    }
    private boolean upgradeConfirm(int key) {
        if (key == '1') { game.confirmUpgrade(); return true; }
        if (key == '2' || key == '0') { game.setPage(TerminalPage.HERO_DETAIL); return true; }
        return false;
    }
    private boolean dismissConfirm(int key) {
        if (key == '1') { game.confirmDismiss(); return true; }
        if (key == '2' || key == '0') { game.setPage(TerminalPage.HERO_DETAIL); return true; }
        return false;
    }
    private boolean recruitName(int key) {
        if (key == '1') {
            String name = TerminalDialogs.readLine("Masukkan nama Hero (kosong untuk nama default)", "");
            if (name != null) game.setRecruitName(name);
            return true;
        }
        if (key == '0') { game.setPage(TerminalPage.PARTY_OVERVIEW); return true; }
        return false;
    }
    private boolean recruitRole(int key) {
        String[] roles = {"Attacker", "Defender", "Healer", "Support"};
        if (key >= '1' && key <= '4') { game.setRecruitRole(roles[key - '1']); return true; }
        if (key == '0') { game.setPage(TerminalPage.RECRUIT_NAME); return true; }
        return false;
    }
    private boolean recruitConfirm(int key) {
        if (key == '1') { game.confirmRecruit(); return true; }
        if (key == '2') { game.setPage(TerminalPage.PARTY_OVERVIEW); return true; }
        if (key == '0') { game.setPage(TerminalPage.RECRUIT_ROLE); return true; }
        return false;
    }

    private boolean gacha(int key) {
        if (key == '1') { game.pullGacha(1); return true; }
        if (key == '2') { game.pullGacha(10); return true; }
        if (key == '0') { game.setPage(TerminalPage.HUB); return true; }
        return false;
    }
    private boolean gachaResult(int key) {
        if (key == '1') { game.pullResultAgain(1); return true; }
        if (key == '2') { game.pullResultAgain(10); return true; }
        if (key == '0') { game.setPage(TerminalPage.HUB); return true; }
        return false;
    }
    private boolean settings(int key) {
        if (key == '1') {
            if (!game.isColorSupported()) return false;
            game.toggleColorAccents();
            game.showFeedback(true, "PENGATURAN TAMPILAN DIPERBARUI", "Aksen warna terminal "
                    + (game.isColorAccents() ? "diaktifkan." : "dinonaktifkan."), List.of(), TerminalPage.SETTINGS);
            return true;
        }
        if (key == '2') { game.saveCurrentProfile(); return true; }
        if (key == '3') { game.switchProfile(); return true; }
        if (key == '4') { game.setPage(TerminalPage.HELP); return true; }
        if (key == '0') { game.setPage(TerminalPage.HUB); return true; }
        return false;
    }
    private boolean help(int key) {
        if (key == '0') { game.setPage(TerminalPage.SETTINGS); return true; }
        if (key == '1') { game.setPage(TerminalPage.HUB); return true; }
        return false;
    }
    private boolean battle(int key) {
        if (key == 27) { game.getInput().escPressed = true; return true; }
        if (key == 'x' || key == 'X') { exit.run(); return true; }
        return false;
    }
    private boolean result(int key) {
        if (key == '0') { game.returnToHub(); return true; }
        return false;
    }
}
