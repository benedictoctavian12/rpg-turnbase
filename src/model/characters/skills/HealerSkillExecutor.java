package model.characters.skills;

import model.characters.Healer;
import model.characters.Hero;
import view.component.DamageText;
import view.component.VFXEffect;

import java.awt.Color;
import java.util.List;

public class HealerSkillExecutor {
    private static final Color COL_DRUID = new Color(46, 204, 113);
    private static final Color COL_CLERIC = new Color(39, 174, 96);

    public static void executeResonance(Healer healer, Hero vanguard,
                                        List<VFXEffect> vfxList, List<DamageText> damageTexts) {
        if ("Druid Renewal".equals(healer.getSubRole())) {
            int healAmount = (int) (healer.getMaxHp() * 0.18f);
            vanguard.heal(healAmount);
            vfxList.add(new VFXEffect(vanguard.getX(), vanguard.getY(), 40, COL_DRUID));
            damageTexts.add(new DamageText(vanguard.getX(), vanguard.getY() - 20, "RENEWAL +" + healAmount, COL_DRUID));
        } else {
            int healAmount = (int) (healer.getMaxHp() * 0.35f);
            vanguard.heal(healAmount);
            vfxList.add(new VFXEffect(vanguard.getX(), vanguard.getY(), 55, COL_CLERIC));
            damageTexts.add(new DamageText(vanguard.getX(), vanguard.getY() - 20, "CLERIC GRACE +" + healAmount, COL_CLERIC));
        }
    }
}
