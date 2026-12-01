package model.characters.skills;

import model.characters.Attacker;
import model.npc.Enemy;

import java.util.List;

public class AttackerSkillExecutor {
    public static void executeSkill(Attacker hero, List<Enemy> enemies) {
        int atk = hero.getAttack();
        switch (hero.getSubRole()) {
            case "Blade Dancer": {
                int dmg = (int) (atk * 1.6f);
                for (Enemy en : enemies) {
                    if (hero.distanceTo(en) < 140f) en.takeDamage(dmg);
                }
                break;
            }
            case "Ranger": {
                Enemy target = null;
                float minD = Float.MAX_VALUE;
                for (Enemy en : enemies) {
                    float d = hero.distanceTo(en);
                    if (d < minD) {
                        minD = d;
                        target = en;
                    }
                }
                if (target != null) target.takeDamage((int) (atk * 3.2f));
                break;
            }
            case "Berserker": {
                float multi = 1.5f + (1.0f - (float) hero.getCurrentHp() / hero.getMaxHp()) * 2.0f;
                int dmg = (int) (atk * multi);
                for (Enemy en : enemies) {
                    if (hero.distanceTo(en) < 100f) en.takeDamage(dmg);
                }
                break;
            }
            case "Spellcaster": {
                int dmg = (int) (atk * 1.8f);
                for (Enemy en : enemies) {
                    if (hero.distanceTo(en) < 220f) en.takeDamage(dmg);
                }
                break;
            }
            case "Artillery": {
                int dmg = (int) (atk * 2.0f);
                for (Enemy en : enemies) {
                    if (hero.distanceTo(en) < 180f) {
                        en.translate((en.getX() - hero.getX()) * 1.2f, (en.getY() - hero.getY()) * 1.2f);
                        en.takeDamage(dmg);
                    }
                }
                break;
            }
            default: {
                for (Enemy en : enemies) {
                    if (hero.distanceTo(en) < 120f) en.takeDamage(atk);
                }
                break;
            }
        }
    }
}
