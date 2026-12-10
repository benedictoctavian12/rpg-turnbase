package model.characters;

import model.Combatant;
import model.characters.skills.SkillAction;
import model.characters.stats.CharacterCombatHelper;

/**
 * Abstract class for all playable/summonable Heroes (renamed from Character to avoid
 * naming collision with java.lang.Character). Extends Combatant and implements SkillAction.
 */
public abstract class Hero extends Combatant implements SkillAction {
    public static final int IFRAME_DURATION = 35;

    private final String rarity;
    private final String subRole;
    private int level = 1;
    private int currentExp = 0;
    private int expToNextLevel = 100;

    private int bonusDefTimer = 0;
    private int bonusDefAmount = 0;
    private int bonusAtkTimer = 0;
    private int bonusAtkAmount = 0;

    private int skillCdMax = 180;
    private int skillCdCurrent = 0;
    private int ultCdMax = 600;
    private int ultCdCurrent = 0;
    private int iFrameTimer = 0;

    protected Hero(String id, String name, String rarity, String subRole, int maxHp, int attack, int defense) {
        super(id, name, maxHp, attack, defense, 960f, 540f, 4.0f, 32);
        this.rarity = (rarity != null && !rarity.isBlank()) ? rarity : "R";
        this.subRole = (subRole != null && !subRole.isBlank()) ? subRole : "Vanguard";
    }

    public void tickCooldown() {
        CharacterCombatHelper.tickTimers(this);
    }

    public void updatePhysics() {
        CharacterCombatHelper.clampArenaBounds(this);
    }

    public void applyDefBuff(int bonus, int durationTicks) {
        this.bonusDefAmount = Math.max(0, bonus);
        this.bonusDefTimer = Math.max(0, durationTicks);
    }

    public void applyAtkBuff(int bonus, int durationTicks) {
        this.bonusAtkAmount = Math.max(0, bonus);
        this.bonusAtkTimer = Math.max(0, durationTicks);
    }

    public boolean gainExp(int amount) {
        if (amount <= 0) return false;
        boolean leveledUp = false;
        currentExp += amount;
        while (currentExp >= expToNextLevel) {
            currentExp -= expToNextLevel;
            expToNextLevel = (int) (expToNextLevel * 1.5);
            levelUpManual();
            leveledUp = true;
        }
        return leveledUp;
    }

    public void levelUpManual() {
        level++;
        addBaseStats(250, 40, 15);
    }

    public int getUpgradeCost() {
        return level * 300;
    }

    public int getDismissRefund() {
        return 120 + (level * 100);
    }

    @Override
    public int takeDamage(int rawDamage) {
        if (iFrameTimer > 0 || !isAlive()) return 0;
        int dealt = super.takeDamage(rawDamage);
        if (dealt > 0) {
            this.iFrameTimer = IFRAME_DURATION;
        }
        return dealt;
    }

    public void reviveFull() {
        restoreFullHp();
        this.iFrameTimer = 0;
        this.bonusDefAmount = 0;
        this.bonusDefTimer = 0;
        this.bonusAtkAmount = 0;
        this.bonusAtkTimer = 0;
    }

    /** Resets temporary combat state at the documented save/load checkpoint boundary. */
    public void resetSessionState() {
        reviveFull();
        skillCdCurrent = 0;
        ultCdCurrent = 0;
        iFrameTimer = 0;
        setX(960f);
        setY(540f);
        setVx(0f);
        setVy(0f);
    }

    /**
     * Polymorphic hook for off-field Resonance support units (Defender, Healer, Support).
     */
    public boolean tryTriggerResonance(Hero vanguard) {
        return false;
    }

    public abstract boolean isVanguardEligible();

    public abstract String getSkillDescription();

    public int getRarityRank() {
        if ("SSR".equalsIgnoreCase(rarity)) return 3;
        if ("SR".equalsIgnoreCase(rarity)) return 2;
        return 1;
    }

    @Override
    public int getAttack() {
        return super.getAttack() + bonusAtkAmount;
    }

    @Override
    public int getDefense() {
        return super.getDefense() + bonusDefAmount;
    }

    public String getRarity() { return rarity; }
    public String getSubRole() { return subRole; }
    public int getLevel() { return level; }
    public int getCurrentExp() { return currentExp; }
    public int getExpToNextLevel() { return expToNextLevel; }

    public void restoreProgress(int savedExp, int savedExpToNextLevel) {
        expToNextLevel = Math.max(100, savedExpToNextLevel);
        currentExp = Math.max(0, Math.min(savedExp, expToNextLevel - 1));
    }

    public int getBonusDefTimer() { return bonusDefTimer; }
    public int getBonusDefAmount() { return bonusDefAmount; }
    public int getBonusAtkTimer() { return bonusAtkTimer; }
    public int getBonusAtkAmount() { return bonusAtkAmount; }

    public void decrementBuffAndCdTimers() {
        if (skillCdCurrent > 0) skillCdCurrent--;
        if (ultCdCurrent > 0) ultCdCurrent--;
        if (iFrameTimer > 0) iFrameTimer--;
        if (bonusDefTimer > 0 && --bonusDefTimer == 0) bonusDefAmount = 0;
        if (bonusAtkTimer > 0 && --bonusAtkTimer == 0) bonusAtkAmount = 0;
    }

    public void reduceCooldowns(int skillReduction, int ultReduction) {
        this.skillCdCurrent = Math.max(0, this.skillCdCurrent - Math.max(0, skillReduction));
        this.ultCdCurrent = Math.max(0, this.ultCdCurrent - Math.max(0, ultReduction));
    }

    public int getSkillCdMax() { return skillCdMax; }
    protected final void setSkillCdMax(int skillCdMax) { this.skillCdMax = Math.max(1, skillCdMax); }
    public int getSkillCdCurrent() { return skillCdCurrent; }
    protected void resetSkillCooldown() { this.skillCdCurrent = this.skillCdMax; }

    public int getUltCdMax() { return ultCdMax; }
    public int getUltCdCurrent() { return ultCdCurrent; }
    protected void resetUltCooldown() { this.ultCdCurrent = this.ultCdMax; }

    public int getIFrameTimer() { return iFrameTimer; }
}
