package service.save;

import model.characters.Attacker;
import model.characters.Defender;
import model.characters.Healer;
import model.characters.Hero;
import model.characters.Support;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

public class HeroSaveSerializer {

    private static final int MAX_LEVEL = 10000;
    private static final int MAX_STAT = 1_000_000_000;

    public static String serializeHero(Hero h) {
        validateForSave(h);
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        StringBuilder sb = new StringBuilder(96);
        sb.append("HERO;")
          .append(encode(encoder, h.getId())).append(';')
          .append(encode(encoder, h.getName())).append(';')
          .append(encode(encoder, h.getRarity())).append(';')
          .append(encode(encoder, h.getSubRole())).append(';')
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
        if (d.length != 10 && d.length != 12) {
            throw new IllegalArgumentException("Invalid HERO save line: " + line);
        }
        String id = d[1];
        String name = d[2];
        String rarity = d[3];
        String sub = d[4];
        return deserializeFields(d, id, name, rarity, sub);
    }

    public static Hero deserializeHeroV2(String line) {
        String[] d = line.split(";", -1);
        if (d.length != 12) throw new IllegalArgumentException("Invalid v2 HERO save record");
        Base64.Decoder decoder = Base64.getUrlDecoder();
        return deserializeFields(d, decode(decoder, d[1]), decode(decoder, d[2]),
                decode(decoder, d[3]), decode(decoder, d[4]));
    }

    public static Hero reidentify(Hero source) {
        String id = "HERO_" + UUID.randomUUID();
        int level = source.getLevel();
        int baseHp = source.getMaxHp() - (level - 1) * 250;
        int baseAttack = source.getBaseAttack() - (level - 1) * 40;
        int baseDefense = source.getBaseDefense() - (level - 1) * 15;
        Hero copy;
        switch (source.getRole()) {
            case "Attacker": copy = new Attacker(id, source.getName(), source.getRarity(), source.getSubRole(), baseHp, baseAttack, baseDefense); break;
            case "Defender": copy = new Defender(id, source.getName(), source.getRarity(), source.getSubRole(), baseHp, baseAttack, baseDefense); break;
            case "Healer": copy = new Healer(id, source.getName(), source.getRarity(), source.getSubRole(), baseHp, baseAttack, baseDefense); break;
            default: copy = new Support(id, source.getName(), source.getRarity(), source.getSubRole(), baseHp, baseAttack, baseDefense);
        }
        for (int levelIndex = 1; levelIndex < level; levelIndex++) copy.levelUpManual();
        copy.restoreProgress(source.getCurrentExp(), source.getExpToNextLevel());
        return copy;
    }

    private static Hero deserializeFields(String[] d, String id, String name, String rarity, String sub) {
        String role = d[5];
        int level = Integer.parseInt(d[6].trim());
        int hp = Integer.parseInt(d[7].trim());
        int atk = Integer.parseInt(d[8].trim());
        int def = Integer.parseInt(d[9].trim());
        if (id.isBlank() || id.length() > 128 || name.isBlank() || name.length() > 128
                || sub.isBlank() || sub.length() > 128 || level < 1 || level > MAX_LEVEL
                || hp < 1 || hp > MAX_STAT || atk < 0 || atk > MAX_STAT || def < 0 || def > MAX_STAT
                || !("R".equals(rarity) || "SR".equals(rarity) || "SSR".equals(rarity)))
            throw new IllegalArgumentException("Hero fields outside supported range");
        if (hp - (level - 1) * 250 < 1 || atk - (level - 1) * 40 < 0 || def - (level - 1) * 15 < 0)
            throw new IllegalArgumentException("Hero base stats are inconsistent with level");
        if (!("Attacker".equals(role) || "Defender".equals(role) || "Healer".equals(role) || "Support".equals(role)))
            throw new IllegalArgumentException("Unknown Hero role");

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
            int exp = Integer.parseInt(d[10].trim());
            int expToNext = Integer.parseInt(d[11].trim());
            if (exp < 0 || expToNext < 100 || expToNext > MAX_STAT || exp >= expToNext)
                throw new IllegalArgumentException("Invalid Hero EXP progression");
            h.restoreProgress(exp, expToNext);
        }
        return h;
    }

    private static void validateForSave(Hero h) {
        if (h == null) throw new IllegalArgumentException("Cannot save null Hero");
        if (h.getLevel() < 1 || h.getLevel() > MAX_LEVEL || h.getMaxHp() < 1 || h.getMaxHp() > MAX_STAT
                || h.getBaseAttack() < 0 || h.getBaseAttack() > MAX_STAT
                || h.getBaseDefense() < 0 || h.getBaseDefense() > MAX_STAT
                || h.getCurrentExp() < 0 || h.getExpToNextLevel() < 100
                || h.getExpToNextLevel() > MAX_STAT || h.getCurrentExp() >= h.getExpToNextLevel()
                || h.getMaxHp() - (h.getLevel() - 1) * 250 < 1
                || h.getBaseAttack() - (h.getLevel() - 1) * 40 < 0
                || h.getBaseDefense() - (h.getLevel() - 1) * 15 < 0)
            throw new IllegalArgumentException("Hero state outside supported save range: " + h.getId());
        encode(Base64.getUrlEncoder().withoutPadding(), h.getId());
        encode(Base64.getUrlEncoder().withoutPadding(), h.getName());
        encode(Base64.getUrlEncoder().withoutPadding(), h.getRarity());
        encode(Base64.getUrlEncoder().withoutPadding(), h.getSubRole());
    }

    private static String encode(Base64.Encoder encoder, String value) {
        if (value == null || value.length() > 512) throw new IllegalArgumentException("Invalid Hero text field");
        return encoder.encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(Base64.Decoder decoder, String value) {
        return new String(decoder.decode(value), StandardCharsets.UTF_8);
    }
}
