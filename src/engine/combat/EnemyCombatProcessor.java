package engine.combat;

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
            Enemy enemy = it.next();
            enemy.updateAI(hero.getX(), hero.getY());
            enemy.clampPosition(60f, Arena.WIDTH - 60f, 200f, Arena.HEIGHT - 200f);

            if (enemy.isBoss() && enemy.isBurstReady()) {
                enemy.setBurstReady(false);
                if (enemy.distanceTo(hero) <= enemy.getTelegraphRadius()) {
                    int damage = hero.takeDamage(enemy.getAttack() * 2);
                    if (damage > 0) combat.setEvent("Boss burst hit: -" + damage + " HP");
                } else {
                    combat.setEvent("Boss burst missed.");
                }
            }

            float hitRadius = (enemy.getSize() + hero.getSize()) * 0.5f;
            if (enemy.distanceTo(hero) < hitRadius) {
                int damage = hero.takeDamage(enemy.getAttack());
                if (damage > 0) combat.setEvent(enemy.getRole() + " collision: -" + damage + " HP");
            }

            if (!enemy.isAlive()) {
                if (hero.gainExp(enemy.getExpReward())) party.invalidateInventoryCache();
                int gems = enemy.isBoss() ? 300 : 20;
                int credits = enemy.isBoss() ? 1500 : 120;
                profile.addGems(gems);
                profile.addCredits(credits);
                combat.setEvent(enemy.getName() + " defeated: +" + enemy.getExpReward() + " EXP, +" + gems + " Gems");
                it.remove();
                if (enemy.isBoss()) {
                    combat.victoryGems = gems;
                    combat.victoryCredits = credits;
                    stage.onBossDefeated();
                    return GameState.VICTORY;
                }
                stage.onCreepKilled();
            }
        }
        return GameState.BATTLE;
    }
}
