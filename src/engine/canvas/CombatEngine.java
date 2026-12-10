package engine.canvas;

import engine.GameCanvas;
import engine.GameState;
import engine.InputHandler;
import engine.canvas.combat.EnemyCombatProcessor;
import model.characters.Hero;
import model.npc.Enemy;
import service.PartyManager;
import service.PlayerProfile;
import service.StageManager;
import view.component.CyberUIEffects;
import view.component.DamageText;
import view.component.UITheme;
import view.component.VFXEffect;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class CombatEngine {
    public int victoryGems = 0;
    public int victoryCredits = 0;
    public final List<DamageText> damageTexts = new ArrayList<>(64);
    public final List<VFXEffect> vfxList = new ArrayList<>(32);
    private final SupportResonanceEngine resonance = new SupportResonanceEngine();

    public GameState updateCombat(PartyManager party, StageManager stage, PlayerProfile profile,
                                  InputHandler input, List<Enemy> enemies, Runnable onRespawnCreeps) {
        party.tickAllCooldowns();

        // Switch Active DPS Hero with keys [1] - [5]
        if (input.selectedHeroSlot >= 0) {
            int oldIdx = party.getActiveIndex();
            party.switchHero(input.selectedHeroSlot);
            if (party.getActiveIndex() != oldIdx) {
                Hero switched = party.getActiveHero();
                if (switched != null) {
                    vfxList.add(new VFXEffect(switched.getX(), switched.getY(), 60, UITheme.CYAN_ACCENT));
                    damageTexts.add(new DamageText(switched.getX() - 20, switched.getY() - 35,
                            "TAG IN: " + switched.getName(), UITheme.CYAN_NEON));
                }
            }
            input.selectedHeroSlot = -1;
        }

        Hero hero = party.getActiveHero();
        if (hero == null || party.isAllPartyDead()) return GameState.GAME_OVER;

        resonance.updateResonance(party, hero, vfxList, damageTexts);

        // Movement WASD
        float speed = hero.getSpeed();
        hero.setVx((input.left ? -speed : 0f) + (input.right ? speed : 0f));
        hero.setVy((input.up ? -speed : 0f) + (input.down ? speed : 0f));
        hero.updatePhysics();

        // Cast Skill [Q]
        if (input.skillCast && hero.getSkillCdCurrent() == 0) {
            vfxList.add(new VFXEffect(hero.getX(), hero.getY(), 85, Color.CYAN));
            hero.castSkill(enemies);
            damageTexts.add(new DamageText(hero.getX() - 20, hero.getY() - 30,
                    hero.getSubRole().toUpperCase() + " SKILL!", Color.CYAN));
            CyberUIEffects.triggerShake(6, 3.5f);
            input.skillCast = false;
        }

        // Cast Ultimate [R]
        if (input.ultCast && hero.getUltCdCurrent() == 0) {
            vfxList.add(new VFXEffect(hero.getX(), hero.getY(), 165, Color.YELLOW));
            hero.castUltimate(enemies);
            damageTexts.add(new DamageText(hero.getX() - 30, hero.getY() - 45, "ULTIMATE BURST!", Color.YELLOW));
            CyberUIEffects.triggerShake(16, 8.0f);
            input.ultCast = false;
        }

        // Summon Stage Boss [B]
        if (input.bossChallengeKey && stage.canChallengeBoss(party.getActiveParty()) && !stage.isBossActive()) {
            enemies.clear();
            float bossSpawnX = GameCanvas.BASE_WIDTH / 2.0f;
            float bossSpawnY = GameCanvas.BASE_HEIGHT / 2.0f - 60f;

            enemies.add(new Enemy(bossSpawnX, bossSpawnY, true, stage.getCurrentStage()));
            stage.startBossBattle();
            vfxList.add(new VFXEffect(bossSpawnX, bossSpawnY, 220, Color.RED));
            CyberUIEffects.triggerShake(18, 9.0f);
            input.bossChallengeKey = false;
        }

        GameState result = EnemyCombatProcessor.processEnemies(this, hero, party, stage, profile, enemies);
        if (result != GameState.BATTLE) return result;

        // Efficient in-place Iterator cleanup without per-frame list allocations
        Iterator<DamageText> dtIt = damageTexts.iterator();
        while (dtIt.hasNext()) {
            DamageText dt = dtIt.next();
            dt.update();
            if (dt.isExpired()) dtIt.remove();
        }

        Iterator<VFXEffect> vfxIt = vfxList.iterator();
        while (vfxIt.hasNext()) {
            VFXEffect vfx = vfxIt.next();
            vfx.update();
            if (vfx.isExpired()) vfxIt.remove();
        }

        if (enemies.isEmpty() && !stage.isBossActive()) {
            onRespawnCreeps.run();
        }
        return GameState.BATTLE;
    }
}
