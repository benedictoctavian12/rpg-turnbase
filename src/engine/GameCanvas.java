package engine;

import engine.canvas.CombatEngine;
import engine.canvas.combat.EnemyCombatProcessor;
import engine.handlers.CanvasButtonManager;
import engine.handlers.CanvasClickHandler;
import engine.handlers.CanvasRenderer;
import engine.handlers.GachaHandler;
import model.npc.Enemy;
import service.GachaService;
import service.PartyManager;
import service.PlayerProfile;
import service.SaveManager;
import service.SaveManager.ProfileSummary;
import service.StageManager;
import view.component.CyberUIEffects;
import view.component.UITheme;
import view.screen.PartyScreen;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

public final class GameCanvas extends JPanel {
    private static final long serialVersionUID = 1L;
    public static final int BASE_WIDTH = 1920;
    public static final int BASE_HEIGHT = 1080;

    private static final boolean IS_LINUX;
    static {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        IS_LINUX = os.contains("linux") || os.contains("nix") || os.contains("nux");
    }

    private static final Color LETTERBOX_BG = new Color(7, 9, 15);
    private static final Color FPS_BG       = new Color(10, 14, 22);

    private volatile GameState currentState = GameState.PROFILE_SELECT;
    private final transient PartyManager party;
    private final transient StageManager stage;
    private final transient PlayerProfile profile;
    private final transient GachaService gacha;
    private final transient InputHandler input;

    private final transient Object combatLock = new Object();
    private final transient List<Enemy> enemies = new ArrayList<>(16);
    private volatile transient List<ProfileSummary> savedProfiles = Collections.emptyList();

    private final Point rawMouseBuffer = new Point(0, 0);
    private final Point virtualMouse = new Point(0, 0);
    private final AtomicBoolean renderPending = new AtomicBoolean(false);

    // FPS & Render Frame-Time Telemetry (updated every 500ms, zero per-frame String allocation)
    private long fpsWindowStartNs = System.nanoTime();
    private int renderedFramesInWindow = 0;
    private long accumulatedRenderNs = 0L;
    private String fpsOverlayText = "FPS: 60 | Frame: 1.0 ms [F3]";

    private final transient CanvasButtonManager btn = new CanvasButtonManager();
    private final transient CombatEngine combat = new CombatEngine();
    private final transient GachaHandler gachaHandler = new GachaHandler();

    public GameCanvas(PartyManager party, StageManager stage, PlayerProfile profile, GachaService gacha, InputHandler input) {
        this.party = party;
        this.stage = stage;
        this.profile = profile;
        this.gacha = gacha;
        this.input = input;

        setPreferredSize(new Dimension(1280, 720));
        setMinimumSize(new Dimension(960, 540));
        setBackground(LETTERBOX_BG);
        setOpaque(true);
        setDoubleBuffered(true);
        setFocusable(true);
        addKeyListener(input);

        MouseAdapter mouse = input.getMouseListener();
        addMouseListener(mouse);
        addMouseMotionListener(mouse);

        refreshProfiles();
        spawnCreeps();
    }

    public void requestRenderFrame() {
        if (renderPending.compareAndSet(false, true)) {
            repaint();
        }
    }

    public void refreshProfiles() {
        this.savedProfiles = Collections.unmodifiableList(SaveManager.listProfileSummaries());
    }

    public void spawnCreeps() {
        synchronized (combatLock) {
            combat.damageTexts.clear();
            combat.vfxList.clear();
            EnemyCombatProcessor.spawnCreepWave(enemies, stage.getCurrentStage());
        }
    }

    /**
     * Maps logical panel mouse coordinates to 1920x1080 virtual coordinates while preserving
     * 16:9 aspect ratio (letterbox/pillarbox) and Windows HiDPI display scaling compatibility.
     */
    private Point updateVirtualMousePoint() {
        input.copyMousePosition(rawMouseBuffer);

        int panelW = Math.max(1, getWidth());
        int panelH = Math.max(1, getHeight());

        double scale = Math.min((double) panelW / BASE_WIDTH, (double) panelH / BASE_HEIGHT);
        int viewW = (int) Math.round(BASE_WIDTH * scale);
        int viewH = (int) Math.round(BASE_HEIGHT * scale);
        int offsetX = (panelW - viewW) / 2;
        int offsetY = (panelH - viewH) / 2;

        int localX = rawMouseBuffer.x - offsetX;
        int localY = rawMouseBuffer.y - offsetY;
        if (localX < 0 || localY < 0 || localX > viewW || localY > viewH) {
            virtualMouse.setLocation(-1, -1);
        } else {
            virtualMouse.setLocation(
                    (int) (localX / scale),
                    (int) (localY / scale)
            );
        }
        return virtualMouse;
    }

    public void updateState() {
        GameState prevState = currentState;
        currentState = CyberUIEffects.updateTransition(currentState);
        if (prevState == GameState.PARTY && currentState != GameState.PARTY) {
            input.setTextInputActive(false);
        }

        Point m = updateVirtualMousePoint();
        btn.updateHover(m);

        if (currentState == GameState.PARTY) {
            PartyScreen.tickStatusNotice();
            if (input.consumeTextChanged()) {
                party.setSearchQuery(input.getTextInput());
                PartyScreen.inventoryPage = 0;
            }
        }

        if (input.consumeMouseClick()) {
            if (!CyberUIEffects.isTransitioning()) {
                CanvasClickHandler.handleClick(
                        currentState, m, btn, input, profile, party, stage,
                        gacha, gachaHandler, savedProfiles, this);
                if ((currentState == GameState.VICTORY || currentState == GameState.GAME_OVER)
                        && btn.btnReturn != null && btn.btnReturn.contains(m)) {
                    party.reviveAllParty();
                    stage.resetStageEncounter();
                    spawnCreeps();
                    CyberUIEffects.startTransition(GameState.LOBBY, "RETURNING TO COMMAND HUB...");
                }
            }
        }

        if (currentState == GameState.BATTLE && !CyberUIEffects.isTransitioning()) {
            if (input.escPressed) {
                input.escPressed = false;
                CyberUIEffects.startTransition(GameState.LOBBY, "RETREATING TO COMMAND HUB...");
                return;
            }
            GameState next;
            synchronized (combatLock) {
                next = combat.updateCombat(party, stage, profile, input, enemies,
                        () -> EnemyCombatProcessor.spawnCreepWave(enemies, stage.getCurrentStage()));
            }
            if (next != GameState.BATTLE) {
                if (next == GameState.VICTORY) {
                    SaveManager.saveGame(profile, party, stage, gacha);
                }
                CyberUIEffects.startTransition(next,
                        next == GameState.VICTORY ? "VICTORY! SYNCHRONIZING REWARDS..." : "SQUAD FALLEN...");
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        renderPending.set(false);
        long startNs = System.nanoTime();

        Graphics2D g2 = (Graphics2D) g;

        // Speed-prioritized rendering hints for >= 60 FPS hardware acceleration on Linux & Windows
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
        g2.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_SPEED);
        g2.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_SPEED);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Preserve base transform (essential for Windows 125% / 150% HiDPI crisp scaling!)
        AffineTransform baseTx = g2.getTransform();

        int panelW = Math.max(1, getWidth());
        int panelH = Math.max(1, getHeight());

        double scale = Math.min((double) panelW / BASE_WIDTH, (double) panelH / BASE_HEIGHT);
        int viewW = (int) Math.round(BASE_WIDTH * scale);
        int viewH = (int) Math.round(BASE_HEIGHT * scale);
        int offsetX = (panelW - viewW) / 2;
        int offsetY = (panelH - viewH) / 2;

        // Paint ONLY letterbox / pillarbox bars if non-16:9 (avoids full-window background overdraw)
        g2.setColor(LETTERBOX_BG);
        if (offsetY > 0) {
            g2.fillRect(0, 0, panelW, offsetY);
            g2.fillRect(0, offsetY + viewH, panelW, panelH - (offsetY + viewH));
        }
        if (offsetX > 0) {
            g2.fillRect(0, offsetY, offsetX, viewH);
            g2.fillRect(offsetX + viewW, offsetY, panelW - (offsetX + viewW), viewH);
        }

        g2.translate(offsetX, offsetY);
        g2.scale(scale, scale);

        synchronized (combatLock) {
            CanvasRenderer.renderCurrentScreen(
                    g2, currentState, savedProfiles, profile, party, stage,
                    gacha, gachaHandler, input, btn, combat, enemies, combatLock);
        }
        CyberUIEffects.drawTransitionOverlay(g2);

        long endRenderNs = System.nanoTime();
        updateAndDrawFpsTelemetry(g2, endRenderNs - startNs, endRenderNs);

        g2.setTransform(baseTx);
        if (IS_LINUX) {
            Toolkit.getDefaultToolkit().sync();
        }
    }

    private void updateAndDrawFpsTelemetry(Graphics2D g2, long frameRenderNs, long nowNs) {
        renderedFramesInWindow++;
        accumulatedRenderNs += frameRenderNs;
        long windowElapsedNs = nowNs - fpsWindowStartNs;

        if (windowElapsedNs >= 500_000_000L) {
            int currentFps = (int) Math.round((renderedFramesInWindow * 1_000_000_000.0) / windowElapsedNs);
            int avgTenthsMs = (int) ((accumulatedRenderNs / Math.max(1, renderedFramesInWindow)) / 100_000L);
            fpsOverlayText = "FPS: " + currentFps + " | Frame: "
                    + (avgTenthsMs / 10) + "." + (avgTenthsMs % 10) + " ms [F3]";
            renderedFramesInWindow = 0;
            accumulatedRenderNs = 0L;
            fpsWindowStartNs = nowNs;
        }

        if (input.isShowFpsOverlay()) {
            g2.setColor(FPS_BG);
            g2.fillRect(12, 6, 248, 24);
            g2.setColor(UITheme.EMERALD_SOFT);
            g2.drawRect(12, 6, 248, 24);
            g2.setFont(UITheme.FONT_BOLD_13);
            g2.drawString(fpsOverlayText, 20, 23);
        }
    }

    public void updateCanvasBounds(int width, int height) {
        revalidate();
        repaint();
    }

    public GameState getCurrentState() {
        return currentState;
    }

    public PlayerProfile getProfile() { return profile; }
    public PartyManager getParty() { return party; }
    public StageManager getStage() { return stage; }
    public GachaService getGacha() { return gacha; }
    public List<ProfileSummary> getSavedProfiles() { return savedProfiles; }
    public List<Enemy> getEnemies() { return enemies; }
    public String getGachaNotice() { return gachaHandler.getLastNotice(); }
    public int getVictoryGems() { return combat.victoryGems; }
    public int getVictoryCredits() { return combat.victoryCredits; }
}