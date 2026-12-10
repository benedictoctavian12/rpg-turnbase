package service.save;

import model.characters.Attacker;
import model.characters.Defender;
import model.characters.Healer;
import model.characters.Hero;
import model.characters.Support;

public class HeroSaveSerializer {

    public static String serializeHero(Hero h) {
        StringBuilder sb = new StringBuilder(96);
        sb.append("HERO;")
          .append(h.getId()).append(';')
          .append(h.getName()).append(';')
          .append(h.getRarity()).append(';')
          .append(h.getSubRole()).append(';')
          .append(h.getRole()).append(';')
          .append(h.getLevel()).append(';')
          .append(h.getMaxHp()).append(';')
          .append(h.getBaseAttack()).append(';')
          .append(h.getBaseDefense()).append(';')
          .append(h.getCurrentExp()).append(';')
          .append(h.getExpToNextLevel());
        return sb.toString();
    }

    public static Hero deserializeHero(String line) {
        String[] d = line.split(";");
        if (d.length < 10) {
            throw new IllegalArgumentException("Invalid HERO save line: " + line);
        }
        String id = d[1];
        String name = d[2];
        String rarity = d[3];
        String sub = d[4];
        String role = d[5];
        int level = Math.max(1, Integer.parseInt(d[6].trim()));
        int hp = Integer.parseInt(d[7].trim());
        int atk = Integer.parseInt(d[8].trim());
        int def = Integer.parseInt(d[9].trim());

        int baseHp = hp - (level - 1) * 250;
        int baseAtk = atk - (level - 1) * 40;
        int baseDef = def - (level - 1) * 15;

        Hero h;
        if ("Attacker".equals(role)) {
            h = new Attacker(id, name, rarity, sub, baseHp, baseAtk, baseDef);
        } else if ("Defender".equals(role)) {
            h = new Defender(id, name, rarity, sub, baseHp, baseAtk, baseDef);
        } else if ("Healer".equals(role)) {
            h = new Healer(id, name, rarity, sub, baseHp, baseAtk, baseDef);
        } else {
            h = new Support(id, name, rarity, sub, baseHp, baseAtk, baseDef);
        }

        for (int lv = 1; lv < level; lv++) {
            h.levelUpManual();
        }
        if (d.length >= 12) {
            h.restoreProgress(Integer.parseInt(d[10].trim()), Integer.parseInt(d[11].trim()));
        }
        return h;
    }
}
