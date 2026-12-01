package service;

import model.Combatant;
import model.characters.Hero;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class PlayerProfile {
    private String playerName;
    private int cyberGems;
    private int credits;
    private final List<Hero> ownedHeroes;

    public PlayerProfile(String name) {
        this.playerName = Combatant.sanitizeName(name, "Commander");
        this.cyberGems = 1600;
        this.credits = 10000;
        this.ownedHeroes = new CopyOnWriteArrayList<>();
    }

    public void addHero(Hero hero) {
        if (hero != null) {
            ownedHeroes.add(hero);
        }
    }

    public boolean removeHero(Hero hero) {
        return hero != null && ownedHeroes.remove(hero);
    }

    public boolean spendGems(int amount) {
        if (amount >= 0 && cyberGems >= amount) {
            cyberGems -= amount;
            return true;
        }
        return false;
    }

    public boolean spendCredits(int amount) {
        if (amount >= 0 && credits >= amount) {
            credits -= amount;
            return true;
        }
        return false;
    }

    public void addGems(int amount) {
        this.cyberGems = Math.max(0, this.cyberGems + amount);
    }

    public void addCredits(int amount) {
        this.credits = Math.max(0, this.credits + amount);
    }

    public String getPlayerName() { return playerName; }

    public void setPlayerName(String name) {
        this.playerName = Combatant.sanitizeName(name, "Commander");
    }

    public void setGems(int gems) { this.cyberGems = Math.max(0, gems); }
    public void setCredits(int credits) { this.credits = Math.max(0, credits); }
    public int getCyberGems() { return cyberGems; }
    public int getCredits() { return credits; }
    public List<Hero> getOwnedHeroes() { return ownedHeroes; }
}
