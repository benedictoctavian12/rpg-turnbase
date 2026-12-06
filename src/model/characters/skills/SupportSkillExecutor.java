package model.characters.skills;

import model.characters.Hero;
import model.characters.Support;

public final class SupportSkillExecutor {
    public static void executeResonance(Support support, Hero vanguard) {
        if ("Chronomancer".equals(support.getSubRole())) {
            vanguard.reduceCooldowns(60, 90);
        } else {
            vanguard.applyAtkBuff((int) (support.getAttack() * 0.5f), 240);
        }
    }
}
