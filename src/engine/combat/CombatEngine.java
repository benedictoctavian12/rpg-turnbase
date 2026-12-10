package engine.combat;

import engine.GameState;
import engine.GameInputState;
import engine.combat.enemy.EnemyCombatProcessor;
import model.characters.Hero;
import model.npc.Enemy;
import service.PartyManager;
import service.PlayerProfile;
import service.StageManager;
import java.util.List;

public class CombatEngine {
    public int victoryGems = 0;
    public int victoryCredits = 0;
    private final SupportResonanceEngine resonance = new SupportResonanceEngine();

    public GameState updateCombat(PartyManager party, StageManager stage, PlayerProfile profile,
                                  GameInputState input, List<Enemy> enemies, Runnable onRespawnCreeps) {
        party.tickAllCooldowns();

        // Switch Active DPS Hero with keys [1] - [5]
        if (input.selectedHeroSlot >= 0) {
            party.switchHero(input.selectedHeroSlot);
            // getActiveHero() below resolves the new vanguard after the switch.
            input.selectedHeroSlot = -1;
        }

        Hero hero = party.getActiveHero();
        if (hero == null || party.isAllPartyDead()) return GameState.GAME_OVER;

        resonance.updateResonance(party, hero);

        // Movement WASD
        float speed = hero.getSpeed();
        hero.setVx((input.left ? -speed : 0f) + (input.right ? speed : 0f));
        hero.setVy((input.up ? -speed : 0f) + (input.down ? speed : 0f));
        hero.updatePhysics();

        // Cast Skill [Q]
        if (input.skillCast && hero.getSkillCdCurrent() == 0) {
            hero.castSkill(enemies);
            input.skillCast = false;
        }

        // Cast Ultimate [R]
        if (input.ultCast && hero.getUltCdCurrent() == 0) {
            hero.castUltimate(enemies);
            input.ultCast = false;
        }

        // Summon Stage Boss [B]
        if (input.bossChallengeKey && stage.canChallengeBoss(party.getActiveParty()) && !stage.isBossActive()) {
            enemies.clear();
            float bossSpawnX = Arena.WIDTH / 2.0f;
            float bossSpawnY = Arena.HEIGHT / 2.0f - 60f;

            enemies.add(new Enemy(bossSpawnX, bossSpawnY, true, stage.getCurrentStage()));
            stage.startBossBattle();
            input.bossChallengeKey = false;
        }

        GameState result = EnemyCombatProcessor.processEnemies(this, hero, party, stage, profile, enemies);
        if (result != GameState.BATTLE) return result;

        if (enemies.isEmpty() && !stage.isBossActive()) {
            onRespawnCreeps.run();
        }
        return GameState.BATTLE;
    }
}
