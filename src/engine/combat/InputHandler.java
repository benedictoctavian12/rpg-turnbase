package engine.combat;

/** Per-tick keyboard state populated by the terminal controller. */
public final class InputHandler {
    public boolean up, down, left, right;
    public boolean skillCast, ultCast, bossChallengeKey;
    public int selectedHeroSlot = -1;
}
