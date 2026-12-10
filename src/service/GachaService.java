package service;

import model.Combatant;
import model.characters.Attacker;
import model.characters.Defender;
import model.characters.Healer;
import model.characters.Hero;
import model.characters.Support;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

public class GachaService {
    public static final int RECRUIT_CREDIT_COST = 500;

    private final Random rand = new Random();
    private int pityCounter = 0;
    private Hero lastPulledHero = null;
    private final List<Hero> lastPulledBatch = new CopyOnWriteArrayList<>();

    private static final String[] ATTACKER_SUB_ROLES = {"Blade Dancer", "Ranger", "Berserker", "Spellcaster", "Artillery"};
    private static final String[] DEFENDER_SUB_ROLES = {"Guardian Shield", "Paladin Aegis"};
    private static final String[] HEALER_SUB_ROLES   = {"Cleric Grace", "Druid Renewal"};
    private static final String[] SUPPORT_SUB_ROLES  = {"Commander Aura", "Chronomancer"};

    public void startNewBatch() {
        lastPulledBatch.clear();
    }

    public Hero roll() {
        pityCounter++;
        String rarity;

        if (pityCounter >= 50) {
            rarity = "SSR";
            pityCounter = 0;
        } else if (pityCounter % 10 == 0) {
            int rollSr = rand.nextInt(100);
            rarity = (rollSr < 15) ? "SSR" : "SR";
            if ("SSR".equals(rarity)) pityCounter = 0;
        } else {
            int rollVal = rand.nextInt(100);
            if (rollVal < 3) {
                rarity = "SSR";
                pityCounter = 0;
            } else if (rollVal < 18) {
                rarity = "SR";
            } else {
                rarity = "R";
            }
        }

        int roleType = rand.nextInt(4);
        Hero pulled = buildHeroByRoleIndex(roleType, rarity, null);
        this.lastPulledHero = pulled;
        this.lastPulledBatch.add(pulled);
        return pulled;
    }

    /**
     * Direct Mercenary Recruit (Create operation in PartyScreen) with custom nickname and chosen role.
     */
    public Hero recruitMercenary(String customName, String roleName) {
        String rarity = (rand.nextInt(100) < 25) ? "SR" : "R";
        int roleIdx = 0;
        if ("Defender".equalsIgnoreCase(roleName)) roleIdx = 1;
        else if ("Healer".equalsIgnoreCase(roleName)) roleIdx = 2;
        else if ("Support".equalsIgnoreCase(roleName)) roleIdx = 3;

        return buildHeroByRoleIndex(roleIdx, rarity, customName);
    }

    private Hero buildHeroByRoleIndex(int roleType, String rarity, String customName) {
        int hpBase = 1000, atkBase = 100, defBase = 30;
        if ("SSR".equals(rarity)) {
            hpBase = 2200; atkBase = 260; defBase = 70;
        } else if ("SR".equals(rarity)) {
            hpBase = 1500; atkBase = 170; defBase = 45;
        }

        String heroId = "HERO_" + UUID.randomUUID();
        if (roleType == 0) {
            String sub = ATTACKER_SUB_ROLES[rand.nextInt(ATTACKER_SUB_ROLES.length)];
            String finalName = Combatant.sanitizeName(customName, rarity + " " + sub);
            return new Attacker(heroId, finalName, rarity, sub, (int) (hpBase * 0.9), (int) (atkBase * 1.4), defBase);
        } else if (roleType == 1) {
            String sub = DEFENDER_SUB_ROLES[rand.nextInt(DEFENDER_SUB_ROLES.length)];
            String finalName = Combatant.sanitizeName(customName, rarity + " " + sub);
            return new Defender(heroId, finalName, rarity, sub, (int) (hpBase * 1.5), (int) (atkBase * 0.8), (int) (defBase * 1.8));
        } else if (roleType == 2) {
            String sub = HEALER_SUB_ROLES[rand.nextInt(HEALER_SUB_ROLES.length)];
            String finalName = Combatant.sanitizeName(customName, rarity + " " + sub);
            return new Healer(heroId, finalName, rarity, sub, (int) (hpBase * 1.1), atkBase, defBase);
        } else {
            String sub = SUPPORT_SUB_ROLES[rand.nextInt(SUPPORT_SUB_ROLES.length)];
            String finalName = Combatant.sanitizeName(customName, rarity + " " + sub);
            return new Support(heroId, finalName, rarity, sub, hpBase, atkBase, defBase);
        }
    }

    public int getPityCounter() { return pityCounter; }
    public Hero getLastPulledHero() { return lastPulledHero; }
    public List<Hero> getLastPulledBatch() { return lastPulledBatch; }
    public void setPityCounter(int pity) {
        if (pity < 0 || pity >= 50) throw new IllegalArgumentException("Pity counter must be between 0 and 49");
        this.pityCounter = pity;
    }
}
