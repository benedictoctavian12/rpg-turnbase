package engine.terminal;

import engine.GameInputState;

/** Applies movement and combat action keys with short repeat windows for raw terminals. */
final class TerminalBattleControls {
    private final GameInputState input;
    private long movementUntil, actionUntil;
    TerminalBattleControls(GameInputState input) { this.input = input; }

    boolean handle(int key) {
        long now = System.nanoTime();
        switch (key) {
            case 'w': input.up = true; break;
            case 's': input.down = true; break;
            case 'a': input.left = true; break;
            case 'd': input.right = true; break;
            case 'q': input.skillCast = true; actionUntil = now + 180_000_000L; break;
            case 'r': input.ultCast = true; actionUntil = now + 180_000_000L; break;
            case 'b': input.bossChallengeKey = true; actionUntil = now + 180_000_000L; break;
            default:
                if (key >= '1' && key <= '5') input.selectedHeroSlot = key - '1';
                else return false;
        }
        movementUntil = now + 130_000_000L;
        return true;
    }

    void expire(long now) {
        if (now >= movementUntil) input.up = input.down = input.left = input.right = false;
        if (now >= actionUntil) input.skillCast = input.ultCast = input.bossChallengeKey = false;
    }
}
