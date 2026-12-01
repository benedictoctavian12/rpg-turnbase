package model.characters.stats;

import engine.GameCanvas;
import model.Combatant;
import model.characters.Hero;

public class CharacterCombatHelper {

    public static void tickTimers(Hero hero) {
        if (hero != null) {
            hero.decrementBuffAndCdTimers();
        }
    }

    public static void clampArenaBounds(Hero hero) {
        if (hero == null) return;
        hero.translate(hero.getVx(), hero.getVy());
        hero.clampPosition(80f, GameCanvas.BASE_WIDTH - 80f, 220f, GameCanvas.BASE_HEIGHT - 220f);
    }

    public static int calculateMitigatedDamage(int rawDamage, int totalDef) {
        return Combatant.calculateMitigatedDamage(rawDamage, totalDef);
    }
}
