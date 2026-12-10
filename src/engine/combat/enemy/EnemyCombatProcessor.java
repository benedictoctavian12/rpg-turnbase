package engine.combat.enemy;

import engine.combat.Arena;
import engine.GameState;
import engine.combat.CombatEngine;
import model.characters.Hero;
import model.npc.Enemy;
import service.PartyManager;
import service.PlayerProfile;
import service.StageManager;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class EnemyCombatProcessor {

    public static void spawnCreepWave(List<Enemy> enemies, int stageLevel) {
        enemies.clear();
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int i = 0; i < 8; i++) {
            float spawnX = 200f + rng.nextFloat() * (Arena.WIDTH - 400f);
            float spawnY = 220f + rng.nextFloat() * (Arena.HEIGHT - 460f);
            enemies.add(new Enemy(spawnX, spawnY, false, stageLevel));
        }
    }

    public static GameState processEnemies(CombatEngine combat, Hero hero, PartyManager party,
                                           StageManager stage, PlayerProfile profile, List<Enemy> enemies) {
        Iterator<Enemy> it = enemies.iterator();
        while (it.hasNext()) {
            Enemy en = it.next();
            en.updateAI(hero.getX(), hero.getY());
            en.clampPosition(60f, Arena.WIDTH - 60f, 200f, Arena.HEIGHT - 200f);

            // Boss Telegraph Burst Attack
            if (en.isBoss() && en.isBurstReady()) {
                en.setBurstReady(false);
                if (en.distanceTo(hero) <= en.getTelegraphRadius()) {
                    hero.takeDamage(en.getAttack() * 2);
                    // Damage is reflected by the hero's live HP in the terminal battle panel.
                }
            }

            // Bounding-Circle Collision Detection
            float hitRadius = (en.getSize() + hero.getSize()) * 0.5f;
            if (en.distanceTo(hero) < hitRadius) {
                hero.takeDamage(en.getAttack());
            }

            // Enemy Elimination
            if (!en.isAlive()) {
                if (hero.gainExp(en.getExpReward())) {
                    party.invalidateInventoryCache();
                }

                int g = en.isBoss() ? 300 : 20;
                int c = en.isBoss() ? 1500 : 120;
                profile.addGems(g);
                profile.addCredits(c);

                it.remove();
                if (en.isBoss()) {
                    combat.victoryGems = g;
                    combat.victoryCredits = c;
                    stage.onBossDefeated();
                    return GameState.VICTORY;
                }
                stage.onCreepKilled();
            }
        }
        return GameState.BATTLE;
    }
}
