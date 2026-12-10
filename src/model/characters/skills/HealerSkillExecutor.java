package model.characters.skills;

import model.characters.Healer;
import model.characters.Hero;

public class HealerSkillExecutor {
    public static void executeResonance(Healer healer, Hero vanguard) {
        if ("Druid Renewal".equals(healer.getSubRole())) {
            int healAmount = (int) (healer.getMaxHp() * 0.18f);
            vanguard.heal(healAmount);
        } else {
            int healAmount = (int) (healer.getMaxHp() * 0.35f);
            vanguard.heal(healAmount);
        }
    }
}
