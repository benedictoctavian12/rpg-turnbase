package engine;

import java.util.Locale;

/**
 * High-precision cross-platform 60+ FPS Game Loop for Linux and Windows.
 * Uses fixed 60 Hz logic updates, non-blocking repaint coalescing, Windows 1ms timer daemon,
 * and hybrid Thread.sleep + Thread.onSpinWait() microsecond frame pacing.
 */
public class GameLoop implements Runnable {
    private static final int LOGIC_HZ = 60;
    private static final long LOGIC_STEP_NS = 1_000_000_000L / LOGIC_HZ; // 16.666 ms fixed simulation tick
    private static final long RENDER_STEP_NS = 1_000_000_000L / 62;      // ~16.129 ms (~62 FPS) to guarantee >= 60 FPS
    private static final long SLEEP_THRESHOLD_NS = 2_800_000L;           // Only OS-sleep when > 2.8 ms remains
    private static final int MAX_CATCHUP_STEPS = 3;

    private static final boolean IS_WINDOWS =
            System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    private static volatile boolean winTimerStarted = false;

    private final GameCanvas canvas;
    private volatile boolean running;

    public GameLoop(GameCanvas canvas) {
        this.canvas = canvas;
        this.running = false;
    }

    private static synchronized void ensureWindowsHighResTimer() {
        if (!IS_WINDOWS || winTimerStarted) return;
        winTimerStarted = true;
        Thread timerDaemon = new Thread(() -> {
            try {
                Thread.sleep(Long.MAX_VALUE);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }, "WinHighResTimerDaemon");
        timerDaemon.setDaemon(true);
        timerDaemon.start();
    }

    public synchronized void start() {
        if (running) return;
        ensureWindowsHighResTimer();
        running = true;
        Thread gameThread = new Thread(this, "GameLoopThread");
        gameThread.setPriority(Thread.NORM_PRIORITY + 1);
        gameThread.start();
    }

    public synchronized void stop() {
        running = false;
    }

    @Override
    public void run() {
        long lastLogicTime = System.nanoTime();
        long nextRenderTime = lastLogicTime;

        while (running) {
            long now = System.nanoTime();

            // 1. Fixed 60 Hz logic update with spiral-of-death guard
            int steps = 0;
            while ((now - lastLogicTime) >= LOGIC_STEP_NS && steps < MAX_CATCHUP_STEPS) {
                canvas.updateState();
                lastLogicTime += LOGIC_STEP_NS;
                steps++;
            }
            if ((now - lastLogicTime) > LOGIC_STEP_NS * MAX_CATCHUP_STEPS) {
                lastLogicTime = now;
            }

            // 2. Coalesced render dispatch (prevents Swing EDT queue backlog)
            now = System.nanoTime();
            if (now >= nextRenderTime) {
                canvas.requestRenderFrame();
                nextRenderTime += RENDER_STEP_NS;
                if (now - nextRenderTime > RENDER_STEP_NS) {
                    nextRenderTime = now + RENDER_STEP_NS;
                }
            }

            // 3. Hybrid Sleep + Spin-Wait to next deadline (accurate to microseconds on Windows & Linux)
            long nextWakeNs = Math.min(lastLogicTime + LOGIC_STEP_NS, nextRenderTime);
            while (running) {
                long remainingNs = nextWakeNs - System.nanoTime();
                if (remainingNs <= 0L) {
                    break;
                }
                if (remainingNs > SLEEP_THRESHOLD_NS) {
                    try {
                        Thread.sleep(1L);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                } else {
                    Thread.onSpinWait();
                }
            }
        }
    }
}
