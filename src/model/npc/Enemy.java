package model.npc;

import model.Combatant;
import model.npc.ai.EnemyAIEngine;
import view.component.SpriteRenderer;

import java.awt.Graphics2D;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Enemy combatant (Creep or Stage Boss) inheriting common attributes and combat behavior
 * from abstract parent class Combatant.
 */
public final class Enemy extends Combatant {
    public static final int CHARGE_MAX = 90;

    private final int expReward;
    private final boolean boss;
    private final float telegraphRadius = 130f;

    private boolean charging = false;
    private int chargeTimer = 0;
    private boolean burstReady = false;
    private int aiTick = ThreadLocalRandom.current().nextInt(120);
    private int dashCooldown = 0;

    public Enemy(float x, float y, boolean isBoss, int stageLevel) {
        super(
                isBoss ? ("BOSS_S" + stageLevel) : ("CREEP_S" + stageLevel),
                isBoss ? "Overlord Stage Boss" : "Void Drone Creep",
                isBoss ? (6000 * stageLevel) : (450 + stageLevel * 120),
                isBoss ? (180 + stageLevel * 40) : (40 + stageLevel * 10),
                isBoss ? (15 + stageLevel * 8) : (5 + stageLevel * 3),
                x,
                y,
                isBoss ? 1.3f : 2.0f,
                isBoss ? 54 : 26
        );
        this.boss = isBoss;
        this.expReward = isBoss ? (500 * stageLevel) : (45 * stageLevel);
    }

    public void updateAI(float targetX, float targetY) {
        aiTick++;
        if (dashCooldown > 0) dashCooldown--;

        float dx = targetX - getX();
        float dy = targetY - getY();
        float dist = (float) Math.hypot(dx, dy);

        if (boss) {
            EnemyAIEngine.updateBossAI(this, dx, dy, dist);
        } else {
            EnemyAIEngine.updateCreepAI(this, dx, dy, dist, aiTick);
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        SpriteRenderer.drawEnemy(g2, this);
    }

    @Override
    public String getRole() {
        return boss ? "Boss" : "Creep";
    }

    public int getExpReward() { return expReward; }
    public boolean isBoss() { return boss; }
    public float getTelegraphRadius() { return telegraphRadius; }

    public boolean isCharging() { return charging; }
    public void setCharging(boolean charging) { this.charging = charging; }
    public int getChargeTimer() { return chargeTimer; }
    public void setChargeTimer(int chargeTimer) { this.chargeTimer = chargeTimer; }
    public boolean isBurstReady() { return burstReady; }
    public void setBurstReady(boolean burstReady) { this.burstReady = burstReady; }
    public int getDashCooldown() { return dashCooldown; }
    public void setDashCooldown(int dashCooldown) { this.dashCooldown = dashCooldown; }
}
