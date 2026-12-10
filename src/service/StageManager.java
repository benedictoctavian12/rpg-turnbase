package service;

import model.characters.Hero;

import java.util.List;

public class StageManager {
    private static final int CREEPS_REQUIRED = 8;

    private int currentStage = 1;
    private int creepsDefeated = 0;
    private boolean bossActive = false;

    public boolean canChallengeBoss(List<Hero> party) {
        return party != null && !party.isEmpty() && creepsDefeated >= CREEPS_REQUIRED;
    }

    public void onCreepKilled() {
        creepsDefeated++;
    }

    public void startBossBattle() {
        this.bossActive = true;
    }

    public void onBossDefeated() {
        this.currentStage++;
        this.creepsDefeated = 0;
        this.bossActive = false;
    }

    public void resetStageEncounter() {
        this.creepsDefeated = 0;
        this.bossActive = false;
    }

    public int getCurrentStage() { return currentStage; }
    public int getCreepsDefeated() { return creepsDefeated; }
    public int getCreepsRequired() { return CREEPS_REQUIRED; }
    public boolean isBossActive() { return bossActive; }

    public void restoreEncounterProgress(int defeated, boolean bossActive) {
        this.creepsDefeated = Math.max(0, Math.min(CREEPS_REQUIRED, defeated));
        this.bossActive = bossActive && this.creepsDefeated >= CREEPS_REQUIRED;
    }

    public void setCurrentStage(int stage) {
        this.currentStage = Math.max(1, stage);
        resetStageEncounter();
    }
}
