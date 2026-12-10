package engine.terminal;

import java.util.function.BooleanSupplier;

/** Runs real-time simulation at 60 Hz and refreshes the battle page at terminal pace. */
final class TerminalGameLoop {
    private static final long TICK_NS = 1_000_000_000L / 60;
    private static final long FRAME_NS = 1_000_000_000L / 18;
    private static final long AUTOSAVE_NS = 15_000_000_000L;
    private final TerminalGameSession game;
    private final TerminalKeyboard keyboard;
    private final TerminalController controls;
    private final BooleanSupplier running;
    private final TerminalRenderer renderer;

    TerminalGameLoop(TerminalGameSession game, TerminalKeyboard keyboard,
                     TerminalController controls, BooleanSupplier running) {
        this.game = game; this.keyboard = keyboard; this.controls = controls; this.running = running;
        renderer = new TerminalRenderer(keyboard.isRaw());
    }

    void run() {
        long nextTick = System.nanoTime(), nextFrame = 0, nextAutoSave = nextTick + AUTOSAVE_NS;
        boolean firstFrame = true, dirty = true, wasPromptOpen = false;
        while (running.getAsBoolean()) {
            if (TerminalDialogs.isPromptOpen()) { wasPromptOpen = true; pause(15); continue; }
            if (wasPromptOpen) { wasPromptOpen = false; dirty = true; }
            dirty |= controls.poll(game.getPage());
            long now = System.nanoTime(); controls.expireKeys(now);
            if (now >= nextAutoSave) {
                dirty |= game.autoSave();
                nextAutoSave = now + AUTOSAVE_NS;
            }
            while (now >= nextTick) {
                TerminalPage previous = game.getPage(); game.updateState();
                if (game.getPage() != previous) dirty = true;
                nextTick += TICK_NS;
                if (now - nextTick > TICK_NS * 4) nextTick = now + TICK_NS;
            }
            boolean render = firstFrame || dirty || game.getPage() == TerminalPage.BATTLE && now >= nextFrame;
            if (render) {
                renderer.render(game); nextFrame = now + FRAME_NS; firstFrame = false; dirty = false;
            }
            pause(keyboard.isRaw() ? 2 : 8);
        }
    }

    private static void pause(long millis) {
        try { Thread.sleep(millis); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
