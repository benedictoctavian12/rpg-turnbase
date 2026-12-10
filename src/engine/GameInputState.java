package engine;

/** Gameplay input state populated by the terminal controller. */
public final class GameInputState {
    public volatile boolean up, down, left, right;
    public volatile boolean skillCast, ultCast, bossChallengeKey, escPressed;
    public volatile int selectedHeroSlot = -1;
    private boolean textInputActive;
    private final StringBuilder text = new StringBuilder();
    private boolean textChanged;

    public synchronized boolean isTextInputActive() { return textInputActive; }
    public synchronized void setTextInputActive(boolean active) { textInputActive = active; }
    public synchronized String getTextInput() { return text.toString(); }
    public synchronized void appendTerminalText(char ch) { if (textInputActive && text.length() < 26) { text.append(ch); textChanged = true; } }
    public synchronized void deleteTerminalText() { if (textInputActive && text.length() > 0) { text.deleteCharAt(text.length() - 1); textChanged = true; } }
    public synchronized boolean consumeTextChanged() { boolean changed = textChanged; textChanged = false; return changed; }
}
