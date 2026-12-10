package model.characters;

import model.characters.skills.HealerSkillExecutor;
import model.npc.Enemy;

import java.util.List;

public final class Healer extends Hero {
    public Healer(String id, String name, String rarity, String subRole, int maxHp, int attack, int defense) {
        super(id, name, rarity, subRole, maxHp, attack, defense);
        setSkillCdMax("Druid Renewal".equals(subRole) ? 140 : 190);
    }

    @Override
    public boolean tryTriggerResonance(Hero vanguard) {
        if (vanguard == null || !vanguard.isAlive() || getSkillCdCurrent() > 0) return false;
        if (vanguard.getCurrentHp() >= vanguard.getMaxHp()) return false;
        resetSkillCooldown();
        HealerSkillExecutor.executeResonance(this, vanguard);
        return true;
    }

    @Override
    public void castSkill(List<Enemy> enemies) {
        // Off-field Healer triggers resonance automatically via tryTriggerResonance
    }

    @Override
    public void castUltimate(List<Enemy> enemies) {
        // Off-field Healer supports Vanguard passively
    }

    @Override
    public String getRole() {
        return "Healer";
    }

    @Override
    public boolean isVanguardEligible() {
        return false;
    }

    @Override
    public String getSkillDescription() {
        return "Druid Renewal".equals(getSubRole())
                ? "Auto-Resonance: Rapid Nature Heal (18% Max HP)"
                : "Auto-Resonance: Cleric Burst Heal (35% Max HP)";
    }
}
