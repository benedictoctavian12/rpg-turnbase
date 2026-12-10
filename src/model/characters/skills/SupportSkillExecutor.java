package model.characters.skills;

import model.characters.Hero;
import model.characters.Support;
import view.component.DamageText;
import view.component.VFXEffect;

import java.awt.Color;
import java.util.List;

public class SupportSkillExecutor {
    private static final Color COL_CHRONO = new Color(155, 89, 182);
    private static final Color COL_COMMANDER = new Color(241, 196, 15);

    public static void executeResonance(Support support, Hero vanguard,
                                        List<VFXEffect> vfxList, List<DamageText> damageTexts) {
        if ("Chronomancer".equals(support.getSubRole())) {
            vanguard.reduceCooldowns(60, 90);
            vfxList.add(new VFXEffect(vanguard.getX(), vanguard.getY(), 50, COL_CHRONO));
            damageTexts.add(new DamageText(vanguard.getX(), vanguard.getY() - 20, "CHRONO RECHARGE! -CD", COL_CHRONO));
        } else {
            int atkBonus = (int) (support.getAttack() * 0.5f);
            vanguard.applyAtkBuff(atkBonus, 240);
            vfxList.add(new VFXEffect(vanguard.getX(), vanguard.getY(), 55, COL_COMMANDER));
            damageTexts.add(new DamageText(vanguard.getX(), vanguard.getY() - 20, "WAR CRY +" + atkBonus + " ATK", COL_COMMANDER));
        }
    }
}
