package model.characters.skills;

import model.characters.Defender;
import model.characters.Hero;

public class DefenderSkillExecutor {
    public static void executeResonance(Defender defender, Hero vanguard) {
        if ("Paladin Aegis".equals(defender.getSubRole())) {
            int shieldBonus = (int) (defender.getDefense() * 0.5f);
            vanguard.applyDefBuff(shieldBonus, 300);
        } else {
            int shieldBonus = (int) (defender.getDefense() * 0.9f);
            vanguard.applyDefBuff(shieldBonus, 240);
        }
    }
}
