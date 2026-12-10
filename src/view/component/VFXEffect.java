package view.component;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;

public class VFXEffect {
    private static final int MAX_LIFETIME = 22;

    private final float x;
    private final float y;
    private float radius;
    private final Color color;
    private int lifetime;

    public VFXEffect(float x, float y, float radius, Color color) {
        this.x = x;
        this.y = y;
        this.radius = Math.max(15f, radius * 0.35f);
        this.color = (color != null) ? color : Color.CYAN;
        this.lifetime = MAX_LIFETIME;
    }

    public void update() {
        radius += 3.4f;
        lifetime--;
    }

    public boolean isExpired() {
        return lifetime <= 0;
    }

    public void draw(Graphics2D g2) {
        if (!CyberUIEffects.vfxEnabled || lifetime <= 0) return;
        Stroke oldStroke = g2.getStroke();

        int d = (int) (radius * 2);
        int ox = (int) (x - radius);
        int oy = (int) (y - radius);

        // Crisp opaque shockwave ring (zero AlphaComposite / large-area alpha fill readback!)
        g2.setColor(color);
        g2.setStroke(lifetime > 11 ? UITheme.STROKE_2_5 : UITheme.STROKE_1_5);
        g2.drawOval(ox, oy, d, d);

        if (lifetime > 6) {
            float innerR = radius * 0.68f;
            g2.setColor(Color.WHITE);
            g2.setStroke(UITheme.STROKE_1_0);
            g2.drawOval((int) (x - innerR), (int) (y - innerR), (int) (innerR * 2), (int) (innerR * 2));

            float ratio = (float) lifetime / MAX_LIFETIME;
            for (int i = 0; i < 6; i++) {
                double ang = (i * Math.PI / 3.0) + (1.0 - ratio) * 0.8;
                int sx = (int) (x + Math.cos(ang) * (radius * 0.85));
                int sy = (int) (y + Math.sin(ang) * (radius * 0.85));
                g2.fillRect(sx - 2, sy - 2, 4, 4);
            }
        }

        g2.setStroke(oldStroke);
    }
}
