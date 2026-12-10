package engine.terminal;

import java.util.concurrent.atomic.AtomicBoolean;

/** Routes modal game prompts to the active terminal session when the CLI is running. */
public final class TerminalDialogs {
    public interface Prompt {
        String readLine(String message, String initialValue);
        boolean confirm(String message);
        void showMessage(String message);
        void exit();
    }

    private static volatile Prompt prompt;
    private static final AtomicBoolean PROMPT_OPEN = new AtomicBoolean(false);

    private TerminalDialogs() { }

    public static void bind(Prompt activePrompt) {
        prompt = activePrompt;
        PROMPT_OPEN.set(false);
    }

    public static boolean isActive() { return prompt != null; }
    public static boolean isPromptOpen() { return PROMPT_OPEN.get(); }

    public static String readLine(String message, String initialValue) {
        Prompt active = prompt;
        if (active == null) return null;
        PROMPT_OPEN.set(true);
        try {
            return active.readLine(message, initialValue);
        } finally {
            PROMPT_OPEN.set(false);
        }
    }

    public static boolean confirm(String message) {
        Prompt active = prompt;
        if (active == null) return false;
        PROMPT_OPEN.set(true);
        try {
            return active.confirm(message);
        } finally {
            PROMPT_OPEN.set(false);
        }
    }

    public static void showMessage(String message) {
        Prompt active = prompt;
        if (active == null) return;
        PROMPT_OPEN.set(true);
        try {
            active.showMessage(message);
        } finally {
            PROMPT_OPEN.set(false);
        }
    }

    public static void exit() {
        Prompt active = prompt;
        if (active != null) active.exit();
    }
}