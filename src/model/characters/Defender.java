package model.characters;

import model.characters.skills.DefenderSkillExecutor;
import model.npc.Enemy;
import view.component.DamageText;
import view.component.VFXEffect;

import java.util.List;

public final class Defender extends Hero {
    public Defender(String id, String name, String rarity, String subRole, int maxHp, int attack, int defense) {
        super(id, name, rarity, subRole, maxHp, attack, defense);
        setSkillCdMax("Paladin Aegis".equals(subRole) ? 210 : 180);
    }

    @Override
    public boolean tryTriggerResonance(Hero vanguard, List<VFXEffect> vfxList, List<DamageText> damageTexts) {
        if (vanguard == null || !vanguard.isAlive() || getSkillCdCurrent() > 0) return false;
        if (vanguard.getBonusDefTimer() > 0) return false;
        resetSkillCooldown();
        DefenderSkillExecutor.executeResonance(this, vanguard, vfxList, damageTexts);
        return true;
    }

    @Override
    public void castSkill(List<Enemy> enemies) {
        // Off-field Defender triggers resonance automatically via tryTriggerResonance
    }

    @Override
    public void castUltimate(List<Enemy> enemies) {
        // Off-field Defender supports Vanguard passively
    }

    @Override
    public String getRole() {
        return "Defender";
    }

    @Override
    public boolean isVanguardEligible() {
        return false;
    }

    @Override
    public String getSkillDescription() {
        return "Paladin Aegis".equals(getSubRole())
                ? "Auto-Resonance: Aegis Shield (+50% DEF, 5s)"
                : "Auto-Resonance: Guardian Barrier (+90% DEF, 4s)";
    }
}
