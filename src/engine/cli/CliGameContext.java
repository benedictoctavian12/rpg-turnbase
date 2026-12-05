package engine.cli;

import engine.combat.InputHandler;
import engine.combat.CombatEngine;
import engine.combat.EnemyCombatProcessor;
import model.characters.Attacker;
import model.npc.Enemy;
import service.GachaService;
import service.PartyManager;
import service.PlayerProfile;
import service.SaveManager;
import service.StageManager;

import java.util.ArrayList;
import java.util.List;

/** Shared game state passed to terminal menus and combat. */
final class CliGameContext {
    final PartyManager party = new PartyManager();
    final StageManager stage = new StageManager();
    final GachaService gacha = new GachaService();
    final PlayerProfile profile = new PlayerProfile("Commander");
    final InputHandler input = new InputHandler();
    final CombatEngine combat = new CombatEngine();
    final List<Enemy> enemies = new ArrayList<>();

    void createProfile(String name) {
        profile.setPlayerName(name);
        profile.setGems(1600);
        profile.setCredits(2500);
        profile.getOwnedHeroes().clear();
        party.resetForProfileLoad();
        stage.setCurrentStage(1);
        gacha.setPityCounter(0);
        Attacker starter = new Attacker("HERO_STARTER", "Dawn Blade Dancer", "SR", "Blade Dancer", 1600, 180, 50);
        profile.addHero(starter);
        party.addHeroToParty(starter);
        enemies.clear();
        save();
    }

    void spawnCreeps() { EnemyCombatProcessor.spawnCreepWave(enemies, stage.getCurrentStage()); }
    void save() {
        if (!profile.getOwnedHeroes().isEmpty()) SaveManager.saveGame(profile, party, stage, gacha);
    }
}
