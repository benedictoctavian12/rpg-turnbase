package engine;

import java.awt.Component;
import java.awt.Point;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.concurrent.atomic.AtomicBoolean;

public class InputHandler extends KeyAdapter {
    private static final int MAX_SEARCH_LENGTH = 26;

    // Movement & Battle Action State
    public volatile boolean up, down, left, right;
    public volatile boolean skillCast, ultCast, bossChallengeKey;
    public volatile int selectedHeroSlot = -1;
    public volatile boolean escPressed = false;

    // FPS & Frame-Time Overlay Toggle [F3] (enabled by default for easy verification)
    private volatile boolean showFpsOverlay = true;

    // Reusable Mouse State (thread-safe between EDT/Terminal thread and GameLoop)
    private final Point mousePosition = new Point(0, 0);
    private final AtomicBoolean mouseClickedFlag = new AtomicBoolean(false);
    public volatile boolean mouseClicked = false;

    // Interactive Search Bar Text Input State (thread-safe between EDT and GameLoop)
    private boolean textInputActive = false;
    private final StringBuilder textBuffer = new StringBuilder(32);
    private boolean textChanged = false;

    public MouseAdapter getMouseListener() {
        return new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                synchronized (mousePosition) {
                    mousePosition.setLocation(e.getX(), e.getY());
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                synchronized (mousePosition) {
                    mousePosition.setLocation(e.getX(), e.getY());
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                Component src = e.getComponent();
                if (src != null && !src.hasFocus()) {
                    src.requestFocusInWindow();
                }
                synchronized (mousePosition) {
                    mousePosition.setLocation(e.getX(), e.getY());
                }
                mouseClickedFlag.set(true);
                mouseClicked = true;
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                // Jangan matikan klik yang belum diproses oleh GameCanvas
            }
        };
    }

    public void copyMousePosition(Point target) {
        synchronized (mousePosition) {
            target.setLocation(mousePosition.x, mousePosition.y);
        }
    }

    public void setMousePosition(int x, int y) {
        synchronized (mousePosition) {
            mousePosition.setLocation(x, y);
        }
    }

    /** Sets mouse position directly in 1920x1080 virtual coordinates for terminal pointer actions. */
    public void setVirtualMousePosition(int baseX, int baseY, int actualWidth, int actualHeight) {
        int w = actualWidth > 0 ? actualWidth : GameCanvas.BASE_WIDTH;
        int h = actualHeight > 0 ? actualHeight : GameCanvas.BASE_HEIGHT;
        int sx = (int) Math.round(baseX * ((double) w / GameCanvas.BASE_WIDTH));
        int sy = (int) Math.round(baseY * ((double) h / GameCanvas.BASE_HEIGHT));
        setMousePosition(sx, sy);
    }

    public void clickAtCurrentMousePosition() {
        mouseClickedFlag.set(true);
        mouseClicked = true;
    }

    public boolean consumeMouseClick() {
        boolean clicked = mouseClickedFlag.getAndSet(false) || mouseClicked;
        mouseClicked = false;
        return clicked;
    }

    public boolean isShowFpsOverlay() {
        return showFpsOverlay;
    }

    public synchronized boolean isTextInputActive() {
        return textInputActive;
    }

    public synchronized void setTextInputActive(boolean active) {
        this.textInputActive = active;
        if (active) {
            clearMovementKeys();
        }
    }

    public synchronized String getTextInput() {
        return textBuffer.toString();
    }

    public synchronized void clearTextInput() {
        if (textBuffer.length() > 0) {
            textBuffer.setLength(0);
            textChanged = true;
        }
    }

    public synchronized void appendTerminalText(char ch) {
        if (textInputActive && ch >= 32 && ch != 127 && ch != ';' && textBuffer.length() < MAX_SEARCH_LENGTH) {
            textBuffer.append(ch);
            textChanged = true;
        }
    }

    public synchronized void deleteTerminalText() {
        if (textInputActive && textBuffer.length() > 0) {
            textBuffer.deleteCharAt(textBuffer.length() - 1);
            textChanged = true;
        }
    }

    public synchronized boolean consumeTextChanged() {
        if (!textChanged) return false;
        textChanged = false;
        return true;
    }

    private void clearMovementKeys() {
        up = false;
        down = false;
        left = false;
        right = false;
        skillCast = false;
        ultCast = false;
        bossChallengeKey = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
        synchronized (this) {
            if (!textInputActive) return;
            char ch = e.getKeyChar();
            if (ch >= 32 && ch != 127 && ch != ';' && textBuffer.length() < MAX_SEARCH_LENGTH) {
                textBuffer.append(ch);
                textChanged = true;
            }
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_F3) {
            showFpsOverlay = !showFpsOverlay;
            return;
        }

        synchronized (this) {
            if (textInputActive) {
                if (code == KeyEvent.VK_BACK_SPACE || code == KeyEvent.VK_DELETE) {
                    if (textBuffer.length() > 0) {
                        textBuffer.deleteCharAt(textBuffer.length() - 1);
                        textChanged = true;
                    }
                } else if (code == KeyEvent.VK_ENTER || code == KeyEvent.VK_ESCAPE) {
                    textInputActive = false;
                }
                return;
            }
        }

        if (code == KeyEvent.VK_W) up = true;
        if (code == KeyEvent.VK_S) down = true;
        if (code == KeyEvent.VK_A) left = true;
        if (code == KeyEvent.VK_D) right = true;

        if (code == KeyEvent.VK_Q) skillCast = true;
        if (code == KeyEvent.VK_R) ultCast = true;
        if (code == KeyEvent.VK_B) bossChallengeKey = true;
        if (code == KeyEvent.VK_ESCAPE) escPressed = true;

        if (code >= KeyEvent.VK_1 && code <= KeyEvent.VK_5) {
            selectedHeroSlot = code - KeyEvent.VK_1;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_W) up = false;
        if (code == KeyEvent.VK_S) down = false;
        if (code == KeyEvent.VK_A) left = false;
        if (code == KeyEvent.VK_D) right = false;

        if (code == KeyEvent.VK_Q) skillCast = false;
        if (code == KeyEvent.VK_R) ultCast = false;
        if (code == KeyEvent.VK_B) bossChallengeKey = false;
        if (code == KeyEvent.VK_ESCAPE) escPressed = false;
    }
}