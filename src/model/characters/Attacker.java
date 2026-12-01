package model.characters;

import model.characters.skills.AttackerSkillExecutor;
import model.npc.Enemy;

import java.util.List;

public final class Attacker extends Hero {
    public Attacker(String id, String name, String rarity, String subRole, int maxHp, int attack, int defense) {
        super(id, name, rarity, subRole, maxHp, attack, defense);
        if ("Blade Dancer".equals(subRole)) {
            setSpeed(5.2f);
            setSkillCdMax(90);
        } else if ("Ranger".equals(subRole)) {
            setSpeed(4.2f);
            setSkillCdMax(160);
        } else if ("Berserker".equals(subRole)) {
            setSpeed(4.0f);
            setSkillCdMax(180);
        } else if ("Spellcaster".equals(subRole)) {
            setSpeed(3.6f);
            setSkillCdMax(200);
        } else if ("Artillery".equals(subRole)) {
            setSpeed(3.2f);
            setSkillCdMax(240);
        }
    }

    @Override
    public void castSkill(List<Enemy> enemies) {
        resetSkillCooldown();
        AttackerSkillExecutor.executeSkill(this, enemies);
    }

    @Override
    public void castUltimate(List<Enemy> enemies) {
        resetUltCooldown();
        int ultDmg = (int) (getAttack() * 4.5f);
        for (Enemy en : enemies) {
            en.takeDamage(ultDmg);
        }
    }

    @Override
    public String getRole() {
        return "Attacker";
    }

    @Override
    public boolean isVanguardEligible() {
        return true;
    }

    @Override
    public String getSkillDescription() {
        switch (getSubRole()) {
            case "Blade Dancer": return "Rapid AoE Katana Slash (160% ATK, Fast CD)";
            case "Ranger":       return "Precision Snipe Nearest Target (320% ATK)";
            case "Berserker":    return "Low-HP Fury Cleave (150%-350% ATK)";
            case "Spellcaster":  return "Wide Arcane Nova (180% ATK, Radius 220)";
            case "Artillery":    return "Knockback Plasma Blast (200% ATK)";
            default:             return "Vanguard Strike (100% ATK)";
        }
    }
}
