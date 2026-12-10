package model.npc.ai;

import engine.GameCanvas;
import model.npc.Enemy;

import java.util.concurrent.ThreadLocalRandom;

public class EnemyAIEngine {

    public static void updateBossAI(Enemy boss, float dx, float dy, float dist) {
        boolean enraged = boss.getCurrentHp() < boss.getMaxHp() * 0.5f;
        float bossSpeed = enraged ? boss.getSpeed() * 1.45f : boss.getSpeed();
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        if (boss.isCharging()) {
            int nextTimer = boss.getChargeTimer() + (enraged ? 2 : 1);
            if (nextTimer >= Enemy.CHARGE_MAX) {
                boss.setBurstReady(true);
                boss.setCharging(false);
                boss.setChargeTimer(0);
            } else {
                boss.setChargeTimer(nextTimer);
            }
            return;
        }

        if (dist < 190f && rng.nextDouble() < (enraged ? 0.025 : 0.015)) {
            boss.setCharging(true);
            boss.setChargeTimer(0);
            return;
        }

        if (dist > 140f && dist < 280f && boss.getDashCooldown() == 0 && rng.nextDouble() < 0.02) {
            boss.translate((dx / dist) * 28f, (dy / dist) * 28f);
            boss.setDashCooldown(120);
        }

        if (dist > 2f) {
            boss.translate((dx / dist) * bossSpeed, (dy / dist) * bossSpeed);
        }
    }

    public static void updateCreepAI(Enemy creep, float dx, float dy, float dist, int aiTick) {
        if (dist > 2f) {
            float dirX = dx / dist;
            float dirY = dy / dist;
            float strafe = (float) Math.sin(aiTick * 0.08f + (creep.hashCode() & 7)) * 0.45f;
            float moveX = dirX - dirY * strafe;
            float moveY = dirY + dirX * strafe;

            float boost = (dist < 110f && creep.getDashCooldown() == 0) ? 2.2f : 1.0f;
            if (boost > 1.5f) {
                creep.setDashCooldown(90);
            }

            creep.translate(moveX * creep.getSpeed() * boost, moveY * creep.getSpeed() * boost);
            creep.clampPosition(60f, GameCanvas.BASE_WIDTH - 60f, 200f, GameCanvas.BASE_HEIGHT - 200f);
        }
    }
}
