package model.characters;

import model.characters.skills.SupportSkillExecutor;
import model.npc.Enemy;
import view.component.DamageText;
import view.component.VFXEffect;

import java.util.List;

public final class Support extends Hero {
    public Support(String id, String name, String rarity, String subRole, int maxHp, int attack, int defense) {
        super(id, name, rarity, subRole, maxHp, attack, defense);
        setSkillCdMax("Chronomancer".equals(subRole) ? 160 : 200);
    }

    @Override
    public boolean tryTriggerResonance(Hero vanguard, List<VFXEffect> vfxList, List<DamageText> damageTexts) {
        if (vanguard == null || !vanguard.isAlive() || getSkillCdCurrent() > 0) return false;
        if ("Chronomancer".equals(getSubRole())) {
            if (vanguard.getSkillCdCurrent() <= 0 && vanguard.getUltCdCurrent() <= 0) return false;
        } else {
            if (vanguard.getBonusAtkTimer() > 0) return false;
        }
        resetSkillCooldown();
        SupportSkillExecutor.executeResonance(this, vanguard, vfxList, damageTexts);
        return true;
    }

    @Override
    public void castSkill(List<Enemy> enemies) {
        // Off-field Support triggers resonance automatically via tryTriggerResonance
    }

    @Override
    public void castUltimate(List<Enemy> enemies) {
        // Off-field Support buffs Vanguard passively
    }

    @Override
    public String getRole() {
        return "Support";
    }

    @Override
    public boolean isVanguardEligible() {
        return false;
    }

    @Override
    public String getSkillDescription() {
        return "Chronomancer".equals(getSubRole())
                ? "Auto-Resonance: Chrono Recharge (-1.0s Q, -1.5s R)"
                : "Auto-Resonance: Commander War Cry (+50% ATK, 4s)";
    }
}
