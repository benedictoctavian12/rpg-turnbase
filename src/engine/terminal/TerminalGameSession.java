package engine.terminal;

import engine.GameInputState;
import engine.GameState;
import engine.combat.Arena;
import engine.combat.CombatEngine;
import engine.combat.enemy.EnemyCombatProcessor;
import engine.handlers.GachaHandler;
import model.characters.Attacker;
import model.characters.Hero;
import model.npc.Enemy;
import service.GachaService;
import service.PartyManager;
import service.PlayerProfile;
import service.SaveManager;
import service.SaveManager.ProfileSummary;
import service.StageManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** Headless game state and simulation owned by the terminal application. */
public final class TerminalGameSession {
    private TerminalPage page = TerminalPage.PROFILE_LIST;
    private TerminalPage feedbackReturn = TerminalPage.HUB;
    private final PartyManager party = new PartyManager();
    private final StageManager stage = new StageManager();
    private final PlayerProfile profile = new PlayerProfile("Commander");
    private final GachaService gacha = new GachaService();
    private final GameInputState input = new GameInputState();
    private final List<Enemy> enemies = new ArrayList<>();
    private final CombatEngine combat = new CombatEngine();
    private final GachaHandler gachaHandler = new GachaHandler();
    private List<ProfileSummary> profiles = Collections.emptyList();
    private int profilePage, inventoryPage, pickerPage;
    private int selectedProfileIndex = -1, targetSlot;
    private boolean editingVanguard = true;
    private Hero selectedHero;
    private String recruitName = "", recruitRole = "";
    private String feedbackTitle = "", feedbackContext = "";
    private List<String> feedbackInfo = Collections.emptyList();
    private boolean feedbackSuccess;
    private boolean colorAccents = true;
    private boolean colorSupported;
    private boolean profileActive;
    private boolean autoSaveFailed;
    private boolean unsavedChanges;
    private boolean lastMutationRolledBack;
    private String persistenceError = "";
    private int lastGachaCost;
    private String battleNotice = "";
    private long battleNoticeUntil;

    public TerminalGameSession() { refreshProfiles(); spawnCreeps(); }

    void refreshProfiles() { profiles = SaveManager.listProfileSummaries(); }
    void spawnCreeps() {
        enemies.clear();
        if (stage.isBossActive()) {
            enemies.add(new Enemy(Arena.WIDTH / 2.0f, Arena.HEIGHT / 2.0f - 60f, true, stage.getCurrentStage()));
        } else EnemyCombatProcessor.spawnCreepWave(enemies, stage.getCurrentStage());
    }

    synchronized boolean autoSave() {
        if (!profileActive || page == TerminalPage.PROFILE_LIST || page == TerminalPage.PROFILE_DETAIL
                || page == TerminalPage.PROFILE_DELETE_CONFIRM) return false;
        if (!unsavedChanges) return false;
        boolean previousFailure = autoSaveFailed;
        boolean previousUnsaved = unsavedChanges;
        boolean saved = SaveManager.saveGame(profile, party, stage, gacha);
        autoSaveFailed = !saved;
        unsavedChanges = !saved;
        persistenceError = saved ? "" : SaveManager.getLastSaveError();
        if (saved) refreshProfiles();
        return previousFailure != autoSaveFailed || previousUnsaved != unsavedChanges;
    }

    synchronized boolean saveOnExit() {
        if (!profileActive) return false;
        boolean saved = SaveManager.saveGame(profile, party, stage, gacha);
        autoSaveFailed = !saved;
        unsavedChanges = !saved;
        persistenceError = saved ? "" : SaveManager.getLastSaveError();
        if (saved) refreshProfiles();
        return saved;
    }

    String getAutoSaveStatus() {
        if (autoSaveFailed) return "Auto-save gagal: " + persistenceError;
        return unsavedChanges ? "Perubahan belum tersimpan - mencoba lagi otomatis." : "Tersimpan - auto-save memeriksa perubahan tiap 15 detik.";
    }
    boolean hasActiveProfile() { return profileActive; }

    private synchronized boolean persistCurrent() {
        unsavedChanges = true;
        boolean saved = SaveManager.saveGame(profile, party, stage, gacha);
        autoSaveFailed = !saved;
        unsavedChanges = !saved;
        persistenceError = saved ? "" : SaveManager.getLastSaveError();
        if (saved) refreshProfiles();
        return saved;
    }

    private synchronized boolean persistMutation() {
        lastMutationRolledBack = false;
        String selectedHeroId = selectedHero == null ? null : selectedHero.getId();
        boolean saved = persistCurrent();
        if (saved) return true;
        String failedReason = persistenceError;
        if (SaveManager.profileExists(profile.getPlayerName())
                && SaveManager.loadGame(profile.getPlayerName(), profile, party, stage, gacha)) {
            lastMutationRolledBack = true;
            autoSaveFailed = true;
            unsavedChanges = true;
            persistenceError = failedReason;
            selectedHero = findHeroById(selectedHeroId);
            if (selectedHero == null) selectedHero = party.getActiveHero();
            spawnCreeps();
            refreshProfiles();
        }
        return false;
    }

    private Hero findHeroById(String id) {
        if (id == null) return null;
        for (Hero hero : profile.getOwnedHeroes()) if (id.equals(hero.getId())) return hero;
        return null;
    }

    private String mutationSaveFailure(String action) {
        String outcome = lastMutationRolledBack
                ? action + " dibatalkan. State dipulihkan dari save terakhir."
                : action + " belum tersimpan. Perubahan tetap di sesi ini dan auto-save akan mencoba lagi.";
        return outcome + (persistenceError.isEmpty() ? "" : "\n" + persistenceError);
    }

    synchronized void updateState() {
        if (page == TerminalPage.PARTY_OVERVIEW || page == TerminalPage.FORMATION
                || page == TerminalPage.SLOT_SELECT || page == TerminalPage.SLOT_ACTION || page == TerminalPage.SLOT_REMOVE_CONFIRM
                || page == TerminalPage.HERO_PICK || page == TerminalPage.INVENTORY
                || page == TerminalPage.INVENTORY_SEARCH || page == TerminalPage.INVENTORY_SORT
                || page == TerminalPage.HERO_DETAIL || page == TerminalPage.UPGRADE_CONFIRM
                || page == TerminalPage.DISMISS_CONFIRM || page == TerminalPage.RECRUIT_NAME
                || page == TerminalPage.RECRUIT_ROLE || page == TerminalPage.RECRUIT_CONFIRM) {
            if (input.consumeTextChanged()) {
                party.setSearchQuery(input.getTextInput());
                inventoryPage = 0;
            }
        }
        if (page != TerminalPage.BATTLE) return;
        if (input.escPressed) { input.escPressed = false; page = TerminalPage.HUB; return; }
        GameState result = combat.updateCombat(party, stage, profile, input, enemies, this::spawnCreeps);
        unsavedChanges = true;
        if (result == GameState.VICTORY) {
            persistCurrent();
            page = TerminalPage.VICTORY;
        } else if (result == GameState.GAME_OVER) {
            page = TerminalPage.GAME_OVER;
        }
    }

    synchronized void returnToHub() {
        party.reviveAllParty(); stage.resetStageEncounter(); spawnCreeps(); page = TerminalPage.HUB;
        if (profileActive) persistCurrent();
    }
    void setBattleNotice(String message) { battleNotice = message == null ? "" : message; battleNoticeUntil = System.nanoTime() + 2_000_000_000L; }
    String getBattleNotice() { return System.nanoTime() < battleNoticeUntil ? battleNotice : ""; }
    boolean canChallengeBoss() { return !stage.isBossActive() && stage.canChallengeBoss(party.getActiveParty()); }
    void backTo(TerminalPage target) { page = target; }
    synchronized void setPage(TerminalPage target) { page = target; }
    synchronized void selectProfile(int index) { selectedProfileIndex = index; page = TerminalPage.PROFILE_DETAIL; }
    synchronized void loadSelectedProfile() {
        ProfileSummary summary = getSelectedProfile();
        if (summary == null) return;
        if (SaveManager.loadGame(summary.getName(), profile, party, stage, gacha)) {
            profileActive = true; autoSaveFailed = false; unsavedChanges = false;
            selectedHero = party.getActiveHero(); spawnCreeps(); page = TerminalPage.TITLE;
        } else showFeedback(false, "PROFIL GAGAL DIMUAT", "Data profil tidak dapat digunakan.",
                List.of("Profil", summary.getName(), "Alasan", SaveManager.getLastSaveError(),
                        "Data permainan yang sedang aktif tetap dipertahankan."), TerminalPage.PROFILE_DETAIL);
    }

    synchronized void createProfile(String name) {
        String clean = SaveManager.sanitizeProfileName(name);
        if (clean.isEmpty() || SaveManager.profileExists(clean)) {
            showFeedback(false, "PROFIL TIDAK DIBUAT", "Nama kosong atau sudah digunakan.", List.of("Nama", clean.isEmpty() ? "(kosong)" : clean), TerminalPage.PROFILE_LIST);
            return;
        }
        profile.setPlayerName(clean); profile.setGems(1600); profile.setCredits(2500);
        profileActive = true; autoSaveFailed = false; unsavedChanges = true;
        profile.getOwnedHeroes().clear(); party.resetForProfileLoad(); stage.setCurrentStage(1);
        gacha.setPityCounter(0); gacha.startNewBatch();
        Attacker starter = new Attacker("HERO_" + UUID.randomUUID(),
                "Dawn Blade Dancer", "SR", "Blade Dancer", 1600, 180, 50);
        profile.addHero(starter); party.addHeroToParty(starter); selectedHero = starter;
        boolean saved = persistCurrent();
        refreshProfiles();
        if (!saved) {
            showFeedback(false, "PROFIL DIBUAT TANPA SAVE", "Profil tersedia untuk sesi ini, tetapi file save gagal ditulis.",
                    List.of("Commander", clean, "Save path", "saves/" + clean + ".save"), TerminalPage.TITLE);
        } else {
            showFeedback(true, "PROFIL BERHASIL DIBUAT", "Commander baru siap dimainkan.",
                    List.of("Commander", clean, "Hero awal", starter.getName(), "Gems", "1.600", "Kredit", "2.500"), TerminalPage.TITLE);
        }
    }

    synchronized void renameSelectedProfile(String newName) {
        ProfileSummary selected = getSelectedProfile();
        String clean = SaveManager.sanitizeProfileName(newName);
        if (selected == null || clean.isEmpty() || !SaveManager.renameProfile(selected.getName(), clean)) {
            showFeedback(false, "NAMA PROFIL TIDAK BERUBAH", "Nama tidak valid atau sudah digunakan.",
                    List.of("Nama baru", clean.isEmpty() ? "(kosong)" : clean), TerminalPage.PROFILE_DETAIL);
            return;
        }
        if (selected.getName().equalsIgnoreCase(profile.getPlayerName())) profile.setPlayerName(clean);
        refreshProfiles();
        selectedProfileIndex = findProfile(clean);
        showFeedback(true, "PROFIL BERHASIL DIGANTI NAMA", "Perubahan nama sudah disimpan.",
                List.of("Nama baru", clean), TerminalPage.PROFILE_DETAIL);
    }

    synchronized void deleteSelectedProfile() {
        ProfileSummary selected = getSelectedProfile();
        if (selected == null || !SaveManager.deleteProfile(selected.getName())) {
            showFeedback(false, "PROFIL TIDAK TERHAPUS", "File profil tidak dapat dihapus.",
                    selected == null ? List.of() : List.of("Profil", selected.getName()), TerminalPage.PROFILE_DETAIL);
            return;
        }
        refreshProfiles(); selectedProfileIndex = -1;
        if (selected.getName().equalsIgnoreCase(profile.getPlayerName())) profileActive = false;
        showFeedback(true, "PROFIL DIHAPUS", "File save profil sudah dihapus.",
                List.of("Profil", selected.getName()), TerminalPage.PROFILE_LIST);
    }

    synchronized void saveCurrentProfile() {
        boolean saved = persistCurrent();
        refreshProfiles();
        showFeedback(saved, saved ? "PROGRESS TERSIMPAN" : "SAVE GAGAL",
                saved ? "Data Commander berhasil disimpan." : "File save tidak berhasil diperbarui.",
                List.of("Commander", profile.getPlayerName(), "Stage", String.valueOf(stage.getCurrentStage()),
                        "File", "saves/" + profile.getPlayerName() + ".save"), TerminalPage.HUB);
    }

    synchronized void switchProfile() {
        TerminalPage returnPage = page == TerminalPage.SETTINGS ? TerminalPage.SETTINGS : TerminalPage.HUB;
        if (!persistCurrent()) {
            showFeedback(false, "PROFIL TIDAK DIGANTI", "Progress aktif gagal disimpan.",
                    List.of("Commander aktif", profile.getPlayerName()), returnPage);
            return;
        }
        refreshProfiles(); page = TerminalPage.PROFILE_LIST;
        profileActive = false;
    }

    synchronized void startBattle() {
        if (party.getActiveParty().isEmpty()) {
            showFeedback(false, "BATTLE TIDAK DIMULAI", "Pasang setidaknya satu Vanguard sebelum masuk arena.",
                    List.of("Langkah", "Kelola Party", "Lihat Formasi", "Atur Vanguard"), TerminalPage.HUB);
            return;
        }
        page = TerminalPage.BATTLE;
    }

    void beginRecruitName() { recruitName = ""; page = TerminalPage.RECRUIT_NAME; }
    void setRecruitName(String value) { recruitName = value == null ? "" : value.trim(); page = TerminalPage.RECRUIT_ROLE; }
    void setRecruitRole(String role) { recruitRole = role; page = TerminalPage.RECRUIT_CONFIRM; }
    synchronized void confirmRecruit() {
        int cost = GachaService.RECRUIT_CREDIT_COST;
        if (profile.getCredits() < cost) {
            showFeedback(false, "REKRUT GAGAL", "Kredit tidak mencukupi.",
                    List.of("Biaya", cost + " Kredit", "Saldo saat ini", profile.getCredits() + " Kredit",
                            "Kekurangan", (cost - profile.getCredits()) + " Kredit"), TerminalPage.PARTY_OVERVIEW);
            return;
        }
        if (!profile.spendCredits(cost)) return;
        Hero hero = gacha.recruitMercenary(recruitName, recruitRole);
        profile.addHero(hero); party.addHeroToParty(hero); party.invalidateInventoryCache();
        boolean saved = persistMutation(); refreshProfiles();
        showFeedback(saved, saved ? "MERCENARY DIREKRUT" : (lastMutationRolledBack ? "REKRUT DIBATALKAN" : "REKRUT BELUM TERSIMPAN"),
                saved ? "Hero baru ditambahkan ke Inventory." : mutationSaveFailure("Rekrut Mercenary"),
                List.of("Hero", hero.getName(), "Role", hero.getRole(), "Biaya", cost + " Kredit",
                        "Saldo", profile.getCredits() + " Kredit"), TerminalPage.PARTY_OVERVIEW);
    }

    synchronized void pullGacha(int count) {
        int cost = count * 160;
        int balance = profile.getCyberGems();
        if (!profile.spendGems(cost)) {
            showFeedback(false, "SUMMON GAGAL", "Cyber Gems tidak mencukupi.",
                    List.of("Biaya", cost + " Gems", "Saldo saat ini", balance + " Gems",
                            "Kekurangan", Math.max(0, cost - balance) + " Gems"), TerminalPage.GACHA);
            return;
        }
        lastGachaCost = cost;
        gachaHandler.handlePaidPull(count, profile, gacha, party);
        boolean saved = persistMutation(); refreshProfiles();
        if (!saved && lastMutationRolledBack) {
            showFeedback(false, "SUMMON DIBATALKAN", mutationSaveFailure("Summon"),
                    List.of("Biaya yang dipilih", cost + " Gems", "Saldo yang dipulihkan", profile.getCyberGems() + " Gems"), TerminalPage.GACHA);
        } else {
            if (!saved) gachaHandler.setLastNotice("Summon belum tersimpan; auto-save akan mencoba lagi.");
            page = TerminalPage.GACHA_RESULT;
        }
    }

    synchronized void confirmUpgrade() {
        if (selectedHero == null) return;
        int cost = selectedHero.getUpgradeCost(), balance = profile.getCredits();
        int oldLevel = selectedHero.getLevel();
        if (!party.upgradeHero(selectedHero, profile)) {
            showFeedback(false, "UPGRADE GAGAL", "Kredit tidak mencukupi.",
                    List.of("Hero", selectedHero.getName(), "Biaya upgrade", cost + " Kredit",
                            "Saldo saat ini", balance + " Kredit", "Kekurangan", (cost - balance) + " Kredit"), TerminalPage.HERO_DETAIL);
            return;
        }
        boolean saved = persistMutation(); refreshProfiles();
        showFeedback(saved, saved ? "UPGRADE BERHASIL" : (lastMutationRolledBack ? "UPGRADE DIBATALKAN" : "UPGRADE BELUM TERSIMPAN"),
                saved ? "Level Hero meningkat." : mutationSaveFailure("Upgrade"),
                List.of("Hero", selectedHero.getName(), "Level sebelumnya", String.valueOf(oldLevel),
                        "Level sekarang", String.valueOf(selectedHero.getLevel()), "Biaya", cost + " Kredit",
                        "Saldo", profile.getCredits() + " Kredit"), TerminalPage.HERO_DETAIL);
    }

    synchronized void confirmDismiss() {
        if (selectedHero == null) return;
        String reason = party.validateDismissHero(selectedHero, profile.getOwnedHeroes());
        if (reason != null) {
            showFeedback(false, "HERO TIDAK DAPAT DIHAPUS", reason, List.of("Hero", selectedHero.getName()), TerminalPage.HERO_DETAIL);
            return;
        }
        String name = selectedHero.getName(); int refund = selectedHero.getDismissRefund();
        if (!party.dismissHero(selectedHero, profile)) return;
        selectedHero = party.getActiveHero();
        boolean saved = persistMutation(); refreshProfiles();
        showFeedback(saved, saved ? "HERO DIHAPUS" : (lastMutationRolledBack ? "DISMISS DIBATALKAN" : "DISMISS BELUM TERSIMPAN"),
                saved ? "Refund sudah ditambahkan ke saldo." : mutationSaveFailure("Dismiss Hero"),
                List.of("Hero", name, "Refund", refund + " Kredit", "Saldo", profile.getCredits() + " Kredit"), TerminalPage.INVENTORY);
    }

    synchronized void assignSelectedHero() {
        if (selectedHero == null) return;
        boolean assigned = party.assignHeroToSlot(targetSlot, selectedHero);
        if (!assigned) {
            showFeedback(false, "HERO TIDAK DIPASANG", "Role Hero tidak cocok dengan slot yang dipilih.",
                    List.of("Hero", selectedHero.getName(), "Role", selectedHero.getRole(), "Target", slotLabel(targetSlot)), TerminalPage.HERO_PICK);
            return;
        }
        boolean saved = persistMutation(); refreshProfiles();
        showFeedback(saved, saved ? "FORMASI DIPERBARUI" : (lastMutationRolledBack ? "PERUBAHAN FORMASI DIBATALKAN" : "FORMASI BELUM TERSIMPAN"),
                saved ? "Hero sudah dipasang pada slot yang dipilih." : mutationSaveFailure("Perubahan formasi"),
                List.of("Hero", selectedHero.getName(), "Posisi", slotLabel(targetSlot)), TerminalPage.FORMATION);
    }

    synchronized void removeTargetHero() {
        Hero removed = getHeroAtSlot(targetSlot);
        if (removed == null) { page = TerminalPage.SLOT_ACTION; return; }
        if (!party.unequipSlot(targetSlot)) {
            showFeedback(false, "HERO TIDAK DILEPAS", "Active Vanguard harus memiliki minimal satu Hero.",
                    List.of("Slot", slotLabel(targetSlot), "Hero", removed.getName()), TerminalPage.SLOT_ACTION);
            return;
        }
        boolean saved = persistMutation(); refreshProfiles();
        showFeedback(saved, saved ? "HERO DILEPAS" : (lastMutationRolledBack ? "LEPAS HERO DIBATALKAN" : "PERUBAHAN SLOT BELUM TERSIMPAN"),
                saved ? "Slot sekarang tersedia." : mutationSaveFailure("Lepas Hero"),
                List.of("Hero", removed.getName(), "Slot", slotLabel(targetSlot)), TerminalPage.FORMATION);
    }
    List<String> getRemovalImpact() {
        List<String> rows = new ArrayList<>();
        Hero target = getHeroAtSlot(targetSlot);
        if (target == null) return rows;
        rows.add("Hero dilepas: " + target.getName());
        int size = getSquadSize(targetSlot < 5 ? 0 : 5);
        if ((targetSlot < 5 ? targetSlot : targetSlot - 5) < size - 1) {
            rows.add("Hero setelah slot ini akan bergeser satu posisi ke atas karena slot disimpan berurutan.");
            int firstShift = targetSlot < 5 ? targetSlot + 1 : targetSlot + 1;
            for (int i = firstShift; i < (targetSlot < 5 ? size : size + 5); i++) {
                Hero shifted = getHeroAtSlot(i);
                if (shifted != null) rows.add(shifted.getName() + "  -  akan bergeser ke slot sebelumnya");
            }
        } else rows.add("Hero lain tidak akan berpindah slot.");
        return rows;
    }

    synchronized void renameSelectedHero(String value) {
        if (selectedHero == null) return;
        String oldName = selectedHero.getName();
        if (!party.renameHero(selectedHero, value)) {
            showFeedback(false, "NAMA HERO TIDAK BERUBAH", "Nama tidak boleh kosong.",
                    List.of("Nama saat ini", oldName), TerminalPage.HERO_DETAIL); return;
        }
        boolean saved = persistMutation(); refreshProfiles();
        showFeedback(saved, saved ? "NAMA HERO DIPERBARUI" : (lastMutationRolledBack ? "GANTI NAMA DIBATALKAN" : "NAMA BELUM TERSIMPAN"),
                saved ? "Nama baru sudah disimpan." : mutationSaveFailure("Ganti nama Hero"),
                List.of("Nama sebelumnya", oldName, "Nama baru", selectedHero.getName()), TerminalPage.HERO_DETAIL);
    }

    void pullResultAgain(int count) { page = TerminalPage.GACHA; pullGacha(count); }
    List<Hero> getEligibleCandidates() {
        boolean wantsVanguard = targetSlot < 5;
        Hero atTarget = getHeroAtSlot(targetSlot);
        List<Hero> matched = new ArrayList<>();
        for (Hero hero : profile.getOwnedHeroes()) {
            if (hero.isVanguardEligible() != wantsVanguard) continue;
            int currentSlot = party.getHeroSlotIndex(hero);
            boolean sameSquad = wantsVanguard ? currentSlot >= 0 : currentSlot >= 5;
            if (!party.isInAnyParty(hero) || hero == atTarget || (targetSlot < getSquadSize(wantsVanguard ? 0 : 5) && sameSquad)) {
                matched.add(hero);
            }
        }
        return party.sortHeroes(matched, party.getCurrentSortCriteria(), party.isSortAscending());
    }
    synchronized void showFormationDetails() {
        List<String> rows = new ArrayList<>();
        rows.add("Vanguard");
        for (int i = 0; i < party.getActiveParty().size(); i++) rows.add("Slot " + (i + 1) + "  -  " + party.getActiveParty().get(i).getName());
        rows.add("Support");
        for (int i = 0; i < party.getInactiveParty().size(); i++) rows.add("Slot " + (i + 1) + "  -  " + party.getInactiveParty().get(i).getName());
        showFeedback(true, "DETAIL FORMASI", "Susunan Vanguard dan Support saat ini.", rows, TerminalPage.FORMATION);
    }
    synchronized void showFeedback(boolean success, String title, String context, List<String> info, TerminalPage back) {
        feedbackSuccess = success; feedbackTitle = title; feedbackContext = context;
        feedbackInfo = new ArrayList<>(info); feedbackReturn = back; page = TerminalPage.FEEDBACK;
    }
    void dismissFeedback() { page = feedbackReturn; }

    Hero getHeroAtSlot(int slot) {
        List<Hero> squad = slot < 5 ? party.getActiveParty() : party.getInactiveParty();
        int index = slot < 5 ? slot : slot - 5;
        return index >= 0 && index < squad.size() ? squad.get(index) : null;
    }
    String slotLabel(int slot) { return (slot < 5 ? "Vanguard Slot " + (slot + 1) : "Support Slot " + (slot - 4)); }
    int findProfile(String name) {
        for (int i = 0; i < profiles.size(); i++) if (profiles.get(i).getName().equalsIgnoreCase(name)) return i;
        return -1;
    }
    ProfileSummary getSelectedProfile() {
        return selectedProfileIndex >= 0 && selectedProfileIndex < profiles.size() ? profiles.get(selectedProfileIndex) : null;
    }
    String getHeroPosition(Hero hero) {
        int slot = party.getHeroSlotIndex(hero);
        return slot < 0 ? "Belum dipasang" : slotLabel(slot);
    }

    TerminalPage getPage() { return page; }
    PlayerProfile getProfile() { return profile; }
    PartyManager getParty() { return party; }
    StageManager getStage() { return stage; }
    GachaService getGacha() { return gacha; }
    GameInputState getInput() { return input; }
    List<ProfileSummary> getSavedProfiles() { return profiles; }
    List<Enemy> getEnemies() { return enemies; }
    String getGachaNotice() { return gachaHandler.getLastNotice(); }
    int getVictoryGems() { return combat.victoryGems; }
    int getVictoryCredits() { return combat.victoryCredits; }
    int getProfilePage() { return profilePage; }
    int getSelectedProfileIndex() { return selectedProfileIndex; }
    int getInventoryPage() { return inventoryPage; }
    int getPickerPage() { return pickerPage; }
    int getTargetSlot() { return targetSlot; }
    Hero getSelectedHero() { return selectedHero; }
    String getRecruitName() { return recruitName; }
    String getRecruitRole() { return recruitRole; }
    String getFeedbackTitle() { return feedbackTitle; }
    String getFeedbackContext() { return feedbackContext; }
    List<String> getFeedbackInfo() { return feedbackInfo; }
    boolean isFeedbackSuccess() { return feedbackSuccess; }
    TerminalPage getFeedbackReturn() { return feedbackReturn; }
    boolean isColorAccents() { return colorAccents; }
    boolean isColorSupported() { return colorSupported; }
    void setColorSupported(boolean supported) { colorSupported = supported; }
    int getLastGachaCost() { return lastGachaCost; }
    void toggleColorAccents() { colorAccents = !colorAccents; }
    void setProfilePage(int value) { profilePage = Math.max(0, value); }
    void setInventoryPage(int value) { inventoryPage = Math.max(0, value); }
    void setPickerPage(int value) { pickerPage = Math.max(0, value); }
    void setSelectedHero(Hero value) { selectedHero = value; }
    void setTargetSlot(int value) { targetSlot = Math.max(0, Math.min(9, value)); pickerPage = 0; }
    void setEditingVanguard(boolean value) { editingVanguard = value; }
    boolean isEditingVanguard() { return editingVanguard; }
    int getSquadSize(int base) { return base == 0 ? party.getActiveParty().size() : party.getInactiveParty().size(); }
    void setSelectedProfileIndex(int value) { selectedProfileIndex = value; }
}
