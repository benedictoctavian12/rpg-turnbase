package engine.terminal;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import service.SaveManager;

/** Starts the terminal-only game front end. */
public final class TerminalApplication {
    private final TerminalKeyboard keyboard = new TerminalKeyboard();
    private volatile boolean running = true;

    public void run() {
        configureUtf8();
        keyboard.start();
        bindPrompts();
        if (keyboard.isRaw()) System.out.print("\033[?1049h\033[?25l\033[2J\033[H");
        AtomicReference<TerminalGameSession> activeSession = new AtomicReference<>();
        Thread shutdownSave = new Thread(() -> {
            running = false;
            TerminalGameSession game = activeSession.get();
            if (game != null) game.saveOnExit();
        }, "CyberChronoFinalSave");
        Runtime.getRuntime().addShutdownHook(shutdownSave);
        try {
            TerminalGameSession game = new TerminalGameSession();
            activeSession.set(game);
            game.setColorSupported(keyboard.isRaw());
            TerminalController controls = new TerminalController(keyboard, game, () -> running = false);
            new TerminalGameLoop(game, keyboard, controls, () -> running).run();
        } catch (Exception error) {
            System.err.println("Terminal UI gagal dimulai: " + error.getMessage());
            error.printStackTrace(System.err);
        } finally {
            try {
                Runtime.getRuntime().removeShutdownHook(shutdownSave);
                TerminalGameSession game = activeSession.get();
                if (game != null && game.hasActiveProfile()) {
                    if (game.saveOnExit()) System.out.println("Progress tersimpan otomatis.");
                    else System.out.println("Auto-save gagal. Progress terakhir mungkin belum tersimpan. "
                            + SaveManager.getLastSaveError());
                }
            } catch (IllegalStateException ignored) {
                // JVM shutdown has started; the registered hook performs the final save.
            }
            TerminalDialogs.bind(null);
            keyboard.close();
            System.out.print("\033[0m\033[?25h\033[?1049l\033[2J\033[H");
            System.out.println("Terima kasih sudah bermain Cyber-Chrono.");
        }
    }

    private void bindPrompts() {
        TerminalDialogs.bind(new TerminalDialogs.Prompt() {
            public String readLine(String message, String initial) { return keyboard.readLine(message, initial); }
            public boolean confirm(String message) { return keyboard.readChoice(message) == 1; }
            public void showMessage(String message) {
                System.out.println("\n" + message);
                keyboard.readChoice("Tekan Y lalu Enter untuk lanjut");
            }
            public void exit() { running = false; }
        });
    }

    private static void configureUtf8() {
        if (System.getProperty("os.name", "").toLowerCase().contains("win") && System.console() != null) {
            try {
                Process codePage = new ProcessBuilder("cmd.exe", "/c", "chcp 65001")
                        .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                        .redirectError(ProcessBuilder.Redirect.DISCARD).start();
                codePage.waitFor();
            } catch (Exception ignored) { }
        }
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(new FileOutputStream(FileDescriptor.err), true, StandardCharsets.UTF_8));
    }

}
