package engine.terminal;

import engine.InputHandler;


/** Maps terminal navigation keys to the old GUI's hover and click coordinates. */
final class TerminalPointer {
    private static final int WIDTH = 1280, HEIGHT = 720;
    private final InputHandler input;
    private int x = WIDTH / 2, y = HEIGHT / 2;

    TerminalPointer(InputHandler input) { this.input = input; sync(); }

    void move(int dx, int dy) {
        x = Math.max(0, Math.min(WIDTH, x + dx * 54));
        y = Math.max(0, Math.min(HEIGHT, y + dy * 40));
        sync();
    }

    void moveTo(int newX, int newY) {
        x = newX; y = newY; sync();
    }

    void clickVirtual(int baseX, int baseY) {
        moveTo(baseX * WIDTH / 1920, baseY * HEIGHT / 1080);
        click();
    }

    void click() { input.clickAtCurrentMousePosition(); }

    private void sync() { input.setMousePosition(x, y); }
}
