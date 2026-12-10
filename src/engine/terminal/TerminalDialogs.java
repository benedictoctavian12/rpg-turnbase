package engine.terminal;

/** Routes modal game prompts to the active terminal session when the CLI is running. */
public final class TerminalDialogs {
    public interface Prompt {
        String readLine(String message, String initialValue);
        boolean confirm(String message);
        void showMessage(String message);
        void exit();
    }

    private static volatile Prompt prompt;

    private TerminalDialogs() { }

    public static void bind(Prompt activePrompt) { prompt = activePrompt; }
    public static boolean isActive() { return prompt != null; }

    public static String readLine(String message, String initialValue) {
        Prompt active = prompt;
        return active == null ? null : active.readLine(message, initialValue);
    }

    public static boolean confirm(String message) {
        Prompt active = prompt;
        return active != null && active.confirm(message);
    }

    public static void showMessage(String message) {
        Prompt active = prompt;
        if (active != null) active.showMessage(message);
    }

    public static void exit() {
        Prompt active = prompt;
        if (active != null) active.exit();
    }
}
