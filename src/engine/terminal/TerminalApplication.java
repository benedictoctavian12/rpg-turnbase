package engine.terminal;

import engine.GameCanvas;
import engine.InputHandler;
import model.characters.Attacker;
import model.characters.Hero;
import service.GachaService;
import service.PartyManager;
import service.PlayerProfile;
import service.StageManager;

import javax.swing.SwingUtilities;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

/** Starts the terminal front end while keeping the original Swing screens available. */
public final class TerminalApplication {
    private static final int WIDTH = 1280, HEIGHT = 720;
    private final TerminalKeyboard keyboard = new TerminalKeyboard();
    private final InputHandler input = new InputHandler();
    private volatile boolean running = true;

    public void run() {
        configureUtf8();
        keyboard.start();
        bindPrompts();
        if (keyboard.isRaw()) System.out.print("\033[?1049h\033[?25l\033[2J\033[H");
        try {
            GameCanvas canvas = createCanvas();
            TerminalController controls = new TerminalController(keyboard, input, () -> running = false);
            new TerminalGameLoop(canvas, keyboard, controls, () -> running).run();
        } catch (Exception error) {
            System.err.println("Terminal UI gagal dimulai: " + error.getMessage());
            error.printStackTrace(System.err);
        } finally {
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

    private GameCanvas createCanvas() throws Exception {
        AtomicReference<GameCanvas> result = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            PlayerProfile profile = new PlayerProfile("Commander");
            PartyManager party = new PartyManager();
            StageManager stage = new StageManager();
            GachaService gacha = new GachaService();
            Hero starter = new Attacker("HERO_STARTER", "Dawn Blade Dancer", "SR", "Blade Dancer", 1600, 180, 50);
            profile.addHero(starter);
            party.addHeroToParty(starter);
            GameCanvas canvas = new GameCanvas(party, stage, profile, gacha, input);
            canvas.setSize(WIDTH, HEIGHT);
            result.set(canvas);
        });
        return result.get();
    }
}
