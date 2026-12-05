package engine.cli;

import engine.combat.GameState;

final class CliCombatSession {
    private static final long TICK_NS = 1_000_000_000L / 60;
    private final CliGameContext game;
    private final TerminalInput terminal;

    CliCombatSession(CliGameContext game, TerminalInput terminal) {
        this.game = game;
        this.terminal = terminal;
    }

    void run() {
        if (game.party.getActiveParty().isEmpty()) {
            CliOutput.notice(terminal, "Pasang setidaknya satu Attacker sebelum bertarung."); return;
        }
        if (game.enemies.isEmpty() && !game.stage.isBossActive()) game.spawnCreeps();
        long nextTick = System.nanoTime(), nextRender = 0, moveUntil = 0;
        movementDeadline = moveUntil;
        boolean retreat = false;
        while (!retreat) {
            retreat = readActions();
            moveUntil = movementDeadline;
            if (retreat) break;
            long now = System.nanoTime();
            if (now < nextTick) {
                if (!sleep(nextTick - now)) return;
                continue;
            }
            if (now > moveUntil) stopMovement();
            GameState state = game.combat.updateCombat(game.party, game.stage, game.profile,
                    game.input, game.enemies, game::spawnCreeps);
            clearActionKeys();
            nextTick = advanceTick(nextTick, now);
            if (state != GameState.BATTLE) { finish(state); return; }
            if (now >= nextRender) {
                CliArenaRenderer.render(game, null);
                nextRender = now + 100_000_000L;
            }
        }
        stopMovement();
        System.out.println("Mundur ke Command Hub.");
    }

    private long movementDeadline;

    private boolean readActions() {
        int key;
        while ((key = terminal.poll()) >= 0) {
            char c = Character.toLowerCase((char) key);
            if (c == 27 || c == 'x') return true;
            if ("wasd".indexOf(c) >= 0) {
                game.input.up = c == 'w'; game.input.left = c == 'a';
                game.input.down = c == 's'; game.input.right = c == 'd';
                movementDeadline = System.nanoTime() + 150_000_000L;
            } else if (c == 'q') game.input.skillCast = true;
            else if (c == 'r') game.input.ultCast = true;
            else if (c == 'b') game.input.bossChallengeKey = true;
            else if (c >= '1' && c <= '5') game.input.selectedHeroSlot = c - '1';
        }
        return false;
    }

    private long advanceTick(long nextTick, long now) {
        nextTick += TICK_NS;
        return nextTick < now ? now + TICK_NS : nextTick;
    }

    private boolean sleep(long remaining) {
        try { Thread.sleep(remaining / 1_000_000L, (int) (remaining % 1_000_000L)); return true; }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); return false; }
    }

    private void finish(GameState state) {
        String message = state == GameState.VICTORY ? "BOSS DEFEATED — VICTORY" : "SQUAD FALLEN — GAME OVER";
        CliArenaRenderer.render(game, message);
        if (state == GameState.VICTORY) game.save();
        terminal.readLine("Tekan Enter untuk kembali ke hub...");
        game.party.reviveAllParty();
        game.stage.resetStageEncounter();
        game.spawnCreeps();
    }

    private void clearActionKeys() {
        game.input.skillCast = game.input.ultCast = game.input.bossChallengeKey = false;
    }

    private void stopMovement() {
        game.input.up = game.input.down = game.input.left = game.input.right = false;
    }
}
