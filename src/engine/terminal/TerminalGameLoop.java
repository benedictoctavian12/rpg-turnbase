package engine.terminal;

import engine.GameState;
import java.util.function.BooleanSupplier;

/** Advances gameplay at 60 Hz and refreshes terminal output independently. */
final class TerminalGameLoop {
    private static final long TICK_NS = 1_000_000_000L / 60;
    private static final long FRAME_NS = 1_000_000_000L / 18;
    private final TerminalGameSession game;
    private final TerminalKeyboard keyboard;
    private final TerminalController controls;
    private final BooleanSupplier running;
    private final TerminalRenderer renderer;

    TerminalGameLoop(TerminalGameSession game, TerminalKeyboard keyboard,
                     TerminalController controls, BooleanSupplier running) {
        this.game = game;
        this.keyboard = keyboard;
        this.controls = controls;
        this.running = running;
        renderer = new TerminalRenderer(keyboard.isRaw());
    }

    void run() {
        long nextTick = System.nanoTime(), nextFrame = 0;
        boolean firstFrame = true, dirty = true, wasPromptOpen = false;
        while (running.getAsBoolean()) {
            boolean promptOpen = TerminalDialogs.isPromptOpen();
            if (promptOpen) {
                wasPromptOpen = true;
                pause(15);
                continue;
            }
            if (wasPromptOpen) {
                wasPromptOpen = false;
                dirty = true;
            }

            dirty |= controls.poll(game.getCurrentState());
            long now = System.nanoTime();
            controls.expireKeys(now);
            while (now >= nextTick) {
                GameState previous = game.getCurrentState();
                game.updateState();
                if (game.getCurrentState() != previous) dirty = true;
                nextTick += TICK_NS;
                if (now - nextTick > TICK_NS * 4) nextTick = now + TICK_NS;
            }
            boolean render = keyboard.isRaw() ? now >= nextFrame
                    : firstFrame || dirty || game.getCurrentState() == GameState.BATTLE && now >= nextFrame;
            if (render) {
                renderer.render(game, controls.controlHint(game.getCurrentState()));
                nextFrame = now + FRAME_NS;
                firstFrame = false;
                dirty = false;
            }
            if (!keyboard.isRaw() && game.getCurrentState() == GameState.BATTLE) nextFrame = now + FRAME_NS;
            pause(keyboard.isRaw() ? 2 : 8);
        }
    }

    private static void pause(long millis) {
        try { Thread.sleep(millis); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
