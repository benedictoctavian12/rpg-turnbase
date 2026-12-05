package model.characters.skills;

import model.characters.Defender;
import model.characters.Hero;

public final class DefenderSkillExecutor {
    public static void executeResonance(Defender defender, Hero vanguard) {
        if ("Paladin Aegis".equals(defender.getSubRole())) {
            vanguard.applyDefBuff((int) (defender.getDefense() * 0.5f), 300);
        } else {
            vanguard.applyDefBuff((int) (defender.getDefense() * 0.9f), 240);
        }
    }
}
