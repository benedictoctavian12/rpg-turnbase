package view.component;

import java.awt.Color;
import java.awt.Graphics2D;

public class DamageText {
    private static final int MAX_LIFETIME = 42;

    private float x;
    private float y;
    private final String text;
    private final Color color;
    private int lifetime;

    public DamageText(float x, float y, String text, Color color) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.color = (color != null) ? color : Color.WHITE;
        this.lifetime = MAX_LIFETIME;
    }

    public void update() {
        y -= 0.85f;
        lifetime--;
    }

    public boolean isExpired() {
        return lifetime <= 0;
    }

    public void draw(Graphics2D g2) {
        if (lifetime <= 0) return;
        // Fast flicker fade-out in final 8 ticks without AlphaComposite state changes
        if (lifetime < 8 && (lifetime & 1) == 1) return;

        g2.setFont(UITheme.FONT_BOLD_14);
        int ix = (int) x;
        int iy = (int) y;
        g2.setColor(UITheme.SHADOW_DARK);
        g2.drawString(text, ix + 1, iy + 1);
        g2.setColor(color);
        g2.drawString(text, ix, iy);
    }

    public float getX() { return x; }
    public float getY() { return y; }
}
