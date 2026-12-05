package engine.combat;

import model.characters.Hero;
import model.npc.Enemy;
import service.PartyManager;
import service.PlayerProfile;
import service.StageManager;

import java.util.List;

/** Advances one real-time combat tick using the shared combat models. */
public class CombatEngine {
    public int victoryGems;
    public int victoryCredits;
    public String latestEvent = "";
    public int eventTicks;
    private final SupportResonanceEngine resonance = new SupportResonanceEngine();

    public GameState updateCombat(PartyManager party, StageManager stage, PlayerProfile profile,
                                  InputHandler input, List<Enemy> enemies, Runnable onRespawnCreeps) {
        party.tickAllCooldowns();
        if (eventTicks > 0) eventTicks--;
        if (input.selectedHeroSlot >= 0) {
            party.switchHero(input.selectedHeroSlot);
            input.selectedHeroSlot = -1;
        }

        Hero hero = party.getActiveHero();
        if (hero == null || party.isAllPartyDead()) return GameState.GAME_OVER;
        String resonanceEvent = resonance.updateResonance(party, hero);
        if (!resonanceEvent.isEmpty()) setEvent("Resonance: " + resonanceEvent);

        float speed = hero.getSpeed();
        hero.setVx((input.left ? -speed : 0f) + (input.right ? speed : 0f));
        hero.setVy((input.up ? -speed : 0f) + (input.down ? speed : 0f));
        hero.updatePhysics();

        if (input.skillCast && hero.getSkillCdCurrent() == 0) {
            hero.castSkill(enemies);
            setEvent(hero.getSubRole() + " skill cast!");
        }
        if (input.ultCast && hero.getUltCdCurrent() == 0) {
            hero.castUltimate(enemies);
            setEvent("Ultimate Burst!");
        }

        if (input.bossChallengeKey && stage.canChallengeBoss(party.getActiveParty()) && !stage.isBossActive()) {
            enemies.clear();
            enemies.add(new Enemy(Arena.WIDTH / 2f, Arena.HEIGHT / 2f - 60f, true, stage.getCurrentStage()));
            stage.startBossBattle();
            setEvent("Stage Boss has entered the arena!");
        }

        GameState result = EnemyCombatProcessor.processEnemies(this, hero, party, stage, profile, enemies);
        if (result != GameState.BATTLE) return result;
        if (enemies.isEmpty() && !stage.isBossActive()) onRespawnCreeps.run();
        return GameState.BATTLE;
    }

    public void setEvent(String message) {
        latestEvent = message;
        eventTicks = 150;
    }
}
