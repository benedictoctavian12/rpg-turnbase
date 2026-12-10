package view.component;

import view.component.cyber.CyberButtonRenderer;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;

public class UIButton {
    private static final int RAMP_STEPS = 16;

    private final int x;
    private final int y;
    private final int width;
    private final int height;
    private String text;
    private boolean hovered;
    private float hoverAnim = 0.0f;

    // Pre-computed opaque color ramps (zero Color or GradientPaint allocation in render loop!)
    private final Color[] bodyRamp = new Color[RAMP_STEPS + 1];
    private final Color[] topGlossRamp = new Color[RAMP_STEPS + 1];
    private final Color[] bottomShadeRamp = new Color[RAMP_STEPS + 1];

    public UIButton(int x, int y, int width, int height, String text, Color baseColor, Color hoverColor) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.text = text;
        this.hovered = false;

        for (int i = 0; i <= RAMP_STEPS; i++) {
            float t = (float) i / RAMP_STEPS;
            int r = clamp((int) (baseColor.getRed() + (hoverColor.getRed() - baseColor.getRed()) * t));
            int g = clamp((int) (baseColor.getGreen() + (hoverColor.getGreen() - baseColor.getGreen()) * t));
            int b = clamp((int) (baseColor.getBlue() + (hoverColor.getBlue() - baseColor.getBlue()) * t));
            bodyRamp[i] = new Color(r, g, b);
            topGlossRamp[i] = new Color(clamp(r + 26), clamp(g + 26), clamp(b + 26));
            bottomShadeRamp[i] = new Color(clamp(r - 28), clamp(g - 28), clamp(b - 28));
        }
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }

    public boolean contains(Point p) {
        return p != null && p.x >= x && p.x <= x + width && p.y >= y && p.y <= y + height;
    }

    public void checkHover(Point mousePos) {
        this.hovered = contains(mousePos);
        if (hovered) {
            hoverAnim = Math.min(1.0f, hoverAnim + 0.20f);
        } else {
            hoverAnim = Math.max(0.0f, hoverAnim - 0.18f);
        }
    }

    public void setText(String text) {
        this.text = text;
    }

    public void draw(Graphics2D g2) {
        int idx = Math.max(0, Math.min(RAMP_STEPS, Math.round(hoverAnim * RAMP_STEPS)));
        CyberButtonRenderer.drawCyberButton(
                g2, x, y, width, height, text, hoverAnim,
                bodyRamp[idx], topGlossRamp[idx], bottomShadeRamp[idx]);
    }

    public String getText() { return text; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
}
