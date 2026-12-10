package model.characters.skills;

import model.characters.Defender;
import model.characters.Hero;
import view.component.DamageText;
import view.component.VFXEffect;

import java.awt.Color;
import java.util.List;

public class DefenderSkillExecutor {
    private static final Color COL_PALADIN = new Color(241, 196, 15);
    private static final Color COL_GUARDIAN = new Color(52, 152, 219);

    public static void executeResonance(Defender defender, Hero vanguard,
                                        List<VFXEffect> vfxList, List<DamageText> damageTexts) {
        if ("Paladin Aegis".equals(defender.getSubRole())) {
            int shieldBonus = (int) (defender.getDefense() * 0.5f);
            vanguard.applyDefBuff(shieldBonus, 300);
            vfxList.add(new VFXEffect(vanguard.getX(), vanguard.getY(), 50, COL_PALADIN));
            damageTexts.add(new DamageText(vanguard.getX(), vanguard.getY() - 20, "AEGIS SHIELD +" + shieldBonus, COL_PALADIN));
        } else {
            int shieldBonus = (int) (defender.getDefense() * 0.9f);
            vanguard.applyDefBuff(shieldBonus, 240);
            vfxList.add(new VFXEffect(vanguard.getX(), vanguard.getY(), 45, COL_GUARDIAN));
            damageTexts.add(new DamageText(vanguard.getX(), vanguard.getY() - 20, "GUARDIAN SHIELD +" + shieldBonus, COL_GUARDIAN));
        }
    }
}
