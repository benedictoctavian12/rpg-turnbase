package model.characters.skills;

import model.characters.Healer;
import model.characters.Hero;

public final class HealerSkillExecutor {
    public static void executeResonance(Healer healer, Hero vanguard) {
        float healRatio = "Druid Renewal".equals(healer.getSubRole()) ? 0.18f : 0.35f;
        vanguard.heal((int) (healer.getMaxHp() * healRatio));
    }
}
