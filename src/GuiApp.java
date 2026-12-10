import engine.GameCanvas;
import engine.GameLoop;
import engine.InputHandler;
import model.characters.Attacker;
import model.characters.Hero;
import service.GachaService;
import service.PartyManager;
import service.PlayerProfile;
import service.StageManager;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.awt.Dimension;
import java.util.Locale;

public final class GuiApp {

    /**
     * Must run as the very first call in main() BEFORE any AWT/Swing class loads
     * so Java2D selects the optimal native hardware pipeline per OS.
     */
    private static void configureHardwarePipeline() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("linux") || os.contains("nix") || os.contains("nux")) {
            setPropertyIfAbsent("sun.java2d.opengl", "true");
            setPropertyIfAbsent("sun.java2d.pmoffscreen", "true");
        } else if (os.contains("win")) {
            setPropertyIfAbsent("sun.java2d.d3d", "true");
            setPropertyIfAbsent("sun.java2d.translaccel", "true");
            setPropertyIfAbsent("sun.java2d.ddforcevram", "true");
        }
    }

    private static void setPropertyIfAbsent(String key, String value) {
        if (System.getProperty(key) == null) {
            System.setProperty(key, value);
        }
    }

    public static void main(String[] args) {
        configureHardwarePipeline();

        SwingUtilities.invokeLater(() -> {
            PlayerProfile profile = new PlayerProfile("Commander");
            PartyManager party = new PartyManager();
            StageManager stage = new StageManager();
            GachaService gacha = new GachaService();
            InputHandler input = new InputHandler();

            Hero starterVanguard = new Attacker(
                    "HERO_STARTER",
                    "Dawn Blade Dancer",
                    "SR",
                    "Blade Dancer",
                    1600,
                    180,
                    50
            );

            profile.addHero(starterVanguard);
            party.addHeroToParty(starterVanguard);

            GameCanvas canvas = new GameCanvas(party, stage, profile, gacha, input);
            GameLoop loop = new GameLoop(canvas);

            JFrame window = new JFrame("Cyber-Chrono ARPG Engine");
            window.setUndecorated(false);
            window.setResizable(true);
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setMinimumSize(new Dimension(960, 540));

            canvas.setPreferredSize(new Dimension(1280, 720));
            window.setContentPane(canvas);
            window.pack();
            window.setLocationRelativeTo(null);
            window.setVisible(true);

            // Fit-to-screen maximized window (keeps OS title bar, taskbar/panel, and Restore to 1280x720)
            window.setExtendedState(window.getExtendedState() | JFrame.MAXIMIZED_BOTH);
            canvas.requestFocusInWindow();

            loop.start();
        });
    }
}
