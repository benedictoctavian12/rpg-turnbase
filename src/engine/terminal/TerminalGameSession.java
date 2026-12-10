package engine.terminal;

import engine.GameState;
import engine.GameInputState;
import engine.combat.CombatEngine;
import engine.combat.enemy.EnemyCombatProcessor;
import engine.handlers.GachaHandler;
import model.characters.Attacker;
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

/** Headless game state and simulation owned by the terminal application. */
public final class TerminalGameSession {
    public static final int BASE_WIDTH = 1920, BASE_HEIGHT = 1080;
    private GameState state = GameState.PROFILE_SELECT;
    private final PartyManager party = new PartyManager();
    private final StageManager stage = new StageManager();
    private final PlayerProfile profile = new PlayerProfile("Commander");
    private final GachaService gacha = new GachaService();
    private final GameInputState input = new GameInputState();
    private final List<Enemy> enemies = new ArrayList<>();
    private final CombatEngine combat = new CombatEngine();
    private final GachaHandler gachaHandler = new GachaHandler();
    private List<ProfileSummary> profiles = Collections.emptyList();
    private int profilePage, inventoryPage, selectedSlot;
    private model.characters.Hero selectedHero;
    private String notice = "";
    private boolean vfxEnabled = true;

    public TerminalGameSession() { refreshProfiles(); spawnCreeps(); }
    void refreshProfiles() { profiles = SaveManager.listProfileSummaries(); }
    void spawnCreeps() { EnemyCombatProcessor.spawnCreepWave(enemies, stage.getCurrentStage()); }
    void updateState() {
        if (state == GameState.PARTY && input.consumeTextChanged()) {
            party.setSearchQuery(input.getTextInput()); inventoryPage = 0;
        }
        if (state != GameState.BATTLE) return;
        if (input.escPressed) { input.escPressed = false; state = GameState.LOBBY; return; }
        GameState next = combat.updateCombat(party, stage, profile, input, enemies, this::spawnCreeps);
        if (next != GameState.BATTLE) {
            if (next == GameState.VICTORY) SaveManager.saveGame(profile, party, stage, gacha);
            state = next;
        }
    }
    void transition(GameState next) { state = next; }
    void returnToHub() { party.reviveAllParty(); stage.resetStageEncounter(); spawnCreeps(); state = GameState.LOBBY; }

    GameState getCurrentState() { return state; }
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
    void setProfilePage(int value) { profilePage = Math.max(0, value); }
    int getInventoryPage() { return inventoryPage; }
    void setInventoryPage(int value) { inventoryPage = Math.max(0, value); }
    int getSelectedSlot() { return selectedSlot; }
    void setSelectedSlot(int value) { selectedSlot = Math.floorMod(value, 10); }
    model.characters.Hero getSelectedHero() { return selectedHero; }
    void setSelectedHero(model.characters.Hero value) { selectedHero = value; }
    String getNotice() { return notice; }
    void setNotice(String value) { notice = value == null ? "" : value; }
    boolean isVfxEnabled() { return vfxEnabled; }
    void toggleVfx() { vfxEnabled = !vfxEnabled; }
    GachaHandler getGachaHandler() { return gachaHandler; }

    void createProfile(String name) {
        String clean = SaveManager.sanitizeProfileName(name);
        if (clean.isEmpty() || SaveManager.profileExists(clean)) { notice = "Nama kosong atau profil sudah digunakan."; return; }
        profile.setPlayerName(clean); profile.setGems(1600); profile.setCredits(2500);
        profile.getOwnedHeroes().clear(); party.resetForProfileLoad(); stage.setCurrentStage(1);
        gacha.setPityCounter(0); gacha.startNewBatch();
        Attacker starter = new Attacker("HERO_" + System.currentTimeMillis() % 10000,
                "Dawn Blade Dancer", "SR", "Blade Dancer", 1600, 180, 50);
        profile.addHero(starter); party.addHeroToParty(starter); selectedHero = starter;
        boolean saved = SaveManager.saveGame(profile, party, stage, gacha);
        notice = saved ? "Profil Commander dibuat dan disimpan." : "Profil dibuat, tetapi save gagal ditulis.";
        refreshProfiles(); state = GameState.TITLE;
    }
}
