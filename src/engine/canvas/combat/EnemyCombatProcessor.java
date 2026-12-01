package engine.canvas.combat;

import engine.GameCanvas;
import engine.GameState;
import engine.canvas.CombatEngine;
import model.characters.Hero;
import model.npc.Enemy;
import service.PartyManager;
import service.PlayerProfile;
import service.StageManager;
import view.component.CyberUIEffects;
import view.component.DamageText;
import view.component.VFXEffect;

import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class EnemyCombatProcessor {

    public static void spawnCreepWave(List<Enemy> enemies, int stageLevel) {
        enemies.clear();
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        for (int i = 0; i < 8; i++) {
            float spawnX = 200f + rng.nextFloat() * (GameCanvas.BASE_WIDTH - 400f);
            float spawnY = 220f + rng.nextFloat() * (GameCanvas.BASE_HEIGHT - 460f);
            enemies.add(new Enemy(spawnX, spawnY, false, stageLevel));
        }
    }

    public static GameState processEnemies(CombatEngine combat, Hero hero, PartyManager party,
                                           StageManager stage, PlayerProfile profile, List<Enemy> enemies) {
        Iterator<Enemy> it = enemies.iterator();
        while (it.hasNext()) {
            Enemy en = it.next();
            en.updateAI(hero.getX(), hero.getY());
            en.clampPosition(60f, GameCanvas.BASE_WIDTH - 60f, 200f, GameCanvas.BASE_HEIGHT - 200f);

            // Boss Telegraph Burst Attack
            if (en.isBoss() && en.isBurstReady()) {
                en.setBurstReady(false);
                combat.vfxList.add(new VFXEffect(en.getX(), en.getY(), en.getTelegraphRadius(), Color.RED));
                CyberUIEffects.triggerShake(14, 7.5f);
                if (en.distanceTo(hero) <= en.getTelegraphRadius()) {
                    int dealt = hero.takeDamage(en.getAttack() * 2);
                    if (dealt > 0) {
                        combat.damageTexts.add(new DamageText(hero.getX(), hero.getY() - 25, "BURST HIT! -" + dealt, Color.MAGENTA));
                    }
                }
            }

            // Bounding-Circle Collision Detection
            float hitRadius = (en.getSize() + hero.getSize()) * 0.5f;
            if (en.distanceTo(hero) < hitRadius) {
                int dealt = hero.takeDamage(en.getAttack());
                if (dealt > 0) {
                    combat.damageTexts.add(new DamageText(hero.getX(), hero.getY() - 15, "-" + dealt, Color.RED));
                    CyberUIEffects.triggerShake(5, 3.0f);
                }
            }

            // Enemy Elimination
            if (!en.isAlive()) {
                combat.vfxList.add(new VFXEffect(en.getX(), en.getY(), en.isBoss() ? 140 : 45, Color.ORANGE));
                combat.damageTexts.add(new DamageText(en.getX(), en.getY() - 10,
                        "ELIMINATED! +" + en.getExpReward() + " EXP", Color.ORANGE));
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
