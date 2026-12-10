package model;

import java.awt.Graphics2D;

/**
 * Abstract base class representing all living combat entities in the arena (Heroes and Enemies).
 * Demonstrates Abstraction and Encapsulation as the root of the combat entity hierarchy.
 */
public abstract class Combatant {
    private final String id;
    private String name;
    private int maxHp;
    private int currentHp;
    private int attack;
    private int defense;

    private float x;
    private float y;
    private float vx;
    private float vy;
    private float speed;
    private int size;

    protected Combatant(String id, String name, int maxHp, int attack, int defense,
                        float x, float y, float speed, int size) {
        this.id = (id != null && !id.isBlank()) ? id : "UNIT_UNKNOWN";
        this.name = sanitizeName(name, "Unknown Unit");
        this.maxHp = Math.max(1, maxHp);
        this.currentHp = this.maxHp;
        this.attack = Math.max(0, attack);
        this.defense = Math.max(0, defense);
        this.x = x;
        this.y = y;
        this.speed = Math.max(0f, speed);
        this.size = Math.max(1, size);
    }

    public static String sanitizeName(String candidate, String fallback) {
        if (candidate == null) return fallback;
        String cleaned = candidate.replace(";", "").trim();
        return cleaned.isEmpty() ? fallback : cleaned;
    }

    public static int calculateMitigatedDamage(int rawDamage, int totalDef) {
        return Math.max(5, rawDamage - (totalDef / 3));
    }

    public int takeDamage(int rawDamage) {
        if (rawDamage <= 0 || !isAlive()) return 0;
        int mitigated = calculateMitigatedDamage(rawDamage, getDefense());
        this.currentHp = Math.max(0, this.currentHp - mitigated);
        return mitigated;
    }

    public void heal(int amount) {
        if (amount <= 0 || !isAlive()) return;
        this.currentHp = Math.min(this.maxHp, this.currentHp + amount);
    }

    public void restoreFullHp() {
        this.currentHp = this.maxHp;
    }

    protected void addBaseStats(int hpDelta, int atkDelta, int defDelta) {
        this.maxHp = Math.max(1, this.maxHp + hpDelta);
        this.currentHp = this.maxHp;
        this.attack = Math.max(0, this.attack + atkDelta);
        this.defense = Math.max(0, this.defense + defDelta);
    }

    public float distanceTo(Combatant other) {
        if (other == null) return Float.MAX_VALUE;
        return distanceTo(other.x, other.y);
    }

    public float distanceTo(float targetX, float targetY) {
        return (float) Math.hypot(targetX - this.x, targetY - this.y);
    }

    public void translate(float dx, float dy) {
        this.x += dx;
        this.y += dy;
    }

    public void clampPosition(float minX, float maxX, float minY, float maxY) {
        this.x = Math.max(minX, Math.min(maxX, this.x));
        this.y = Math.max(minY, Math.min(maxY, this.y));
    }

    public boolean isAlive() {
        return currentHp > 0;
    }

    public abstract void draw(Graphics2D g2);

    public abstract String getRole();

    public String getId() { return id; }

    public String getName() { return name; }

    public boolean setName(String newName) {
        String cleaned = sanitizeName(newName, "");
        if (cleaned.isEmpty()) return false;
        this.name = cleaned;
        return true;
    }

    public int getMaxHp() { return maxHp; }
    public int getCurrentHp() { return currentHp; }
    public int getBaseAttack() { return attack; }
    public int getBaseDefense() { return defense; }
    public int getAttack() { return attack; }
    public int getDefense() { return defense; }

    public float getX() { return x; }
    public void setX(float x) { this.x = x; }
    public float getY() { return y; }
    public void setY(float y) { this.y = y; }
    public float getVx() { return vx; }
    public void setVx(float vx) { this.vx = vx; }
    public float getVy() { return vy; }
    public void setVy(float vy) { this.vy = vy; }
    public float getSpeed() { return speed; }
    protected final void setSpeed(float speed) { this.speed = Math.max(0f, speed); }
    public int getSize() { return size; }
    protected final void setSize(int size) { this.size = Math.max(1, size); }
}
