package view.component.sprite;

import model.npc.Enemy;
import view.component.UITheme;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.AffineTransform;

public class BossSpriteRenderer {
    private static final Color TELEGRAPH_INNER = new Color(255, 110, 45);
    private static final Color TELEGRAPH_OUTER = new Color(255, 45, 60);
    private static final Color SHADOW_COLOR    = new Color(8, 10, 16);
    private static final Color RING_RED        = new Color(200, 60, 50);
    private static final Color RING_GOLD       = new Color(215, 165, 15);
    private static final Color WING_FILL       = new Color(90, 15, 25);
    private static final Color WING_OUTLINE    = new Color(255, 80, 60);
    private static final Color BODY_FILL       = new Color(45, 18, 28);
    private static final Color BODY_OUTLINE    = new Color(255, 200, 50);
    private static final Color CORE_IDLE       = new Color(255, 40, 60);
    private static final Color EYE_RED         = new Color(255, 50, 50);

    private static final Polygon BODY_POLY       = new Polygon(new int[]{0, 22, 16, 0, -16, -22}, new int[]{-26, -10, 18, 26, 18, -10}, 6);
    private static final Polygon LEFT_HORN_POLY  = new Polygon(new int[]{-12, -24, -6}, new int[]{-18, -36, -23}, 3);
    private static final Polygon RIGHT_HORN_POLY = new Polygon(new int[]{12, 24, 6}, new int[]{-18, -36, -23}, 3);
    private static final Polygon LEFT_EYE_POLY   = new Polygon(new int[]{-12, -3, -5}, new int[]{-13, -9, -15}, 3);
    private static final Polygon RIGHT_EYE_POLY  = new Polygon(new int[]{12, 3, 5}, new int[]{-13, -9, -15}, 3);
    private static final Polygon LEFT_WING_BASE  = new Polygon(new int[]{-15, -42, -34, -15}, new int[]{-8, -22, 8, 10}, 4);
    private static final Polygon RIGHT_WING_BASE = new Polygon(new int[]{15, 42, 34, 15}, new int[]{-8, -22, 8, 10}, 4);

    public static void drawTelegraphZone(Graphics2D g2, Enemy en, long tick) {
        if (!en.isBoss() || !en.isCharging()) return;
        float progress = Math.max(0f, Math.min(1f, (float) en.getChargeTimer() / Enemy.CHARGE_MAX));
        float rad = en.getTelegraphRadius();
        int cx = (int) en.getX();
        int cy = (int) en.getY();
        int ox = (int) (cx - rad);
        int oy = (int) (cy - rad);
        int diam = (int) (rad * 2);

        // Segmented outer warning arcs + expanding inner ring (zero AlphaComposite / dashed stroke!)
        g2.setColor(TELEGRAPH_OUTER);
        g2.setStroke(UITheme.STROKE_2_5);
        int rot = (int) ((tick * 3) % 360);
        for (int a = 0; a < 360; a += 60) {
            g2.drawArc(ox, oy, diam, diam, rot + a, 38);
        }

        int innerR = (int) (rad * progress);
        g2.setColor(TELEGRAPH_INNER);
        g2.setStroke(UITheme.STROKE_2_0);
        g2.drawOval(cx - innerR, cy - innerR, innerR * 2, innerR * 2);
        g2.drawLine(cx - 18, cy, cx + 18, cy);
        g2.drawLine(cx, cy - 18, cx, cy + 18);
    }

    public static void drawBossBody(Graphics2D g2, Enemy en, long tick) {
        float hover = (float) Math.sin(tick * 0.08) * 4.0f;
        g2.setColor(SHADOW_COLOR);
        g2.fillOval(-30, 22, 60, 16);

        g2.translate(0, hover);

        AffineTransform preRot = g2.getTransform();
        g2.rotate(tick * 0.03);
        g2.setColor(RING_RED);
        g2.setStroke(UITheme.STROKE_2_0);
        g2.drawRect(-26, -26, 52, 52);
        g2.rotate(Math.PI / 4);
        g2.setColor(RING_GOLD);
        g2.drawRect(-26, -26, 52, 52);
        g2.setTransform(preRot);

        int wingFlap = (int) (Math.sin(tick * 0.18) * 5);
        g2.translate(0, wingFlap * 0.5);
        g2.setColor(WING_FILL);
        g2.fillPolygon(LEFT_WING_BASE);
        g2.fillPolygon(RIGHT_WING_BASE);
        g2.setColor(WING_OUTLINE);
        g2.setStroke(UITheme.STROKE_1_5);
        g2.drawPolygon(LEFT_WING_BASE);
        g2.drawPolygon(RIGHT_WING_BASE);
        g2.translate(0, -wingFlap * 0.5);

        g2.setColor(BODY_FILL);
        g2.fillPolygon(BODY_POLY);
        g2.setColor(BODY_OUTLINE);
        g2.setStroke(UITheme.STROKE_2_5);
        g2.drawPolygon(BODY_POLY);

        g2.setColor(UITheme.GOLD);
        g2.fillPolygon(LEFT_HORN_POLY);
        g2.fillPolygon(RIGHT_HORN_POLY);

        int corePulse = 7 + (int) (Math.sin(tick * 0.25) * 2);
        g2.setColor(en.isCharging() ? Color.YELLOW : CORE_IDLE);
        g2.fillOval(-corePulse, -2, corePulse * 2, corePulse * 2);
        g2.setColor(Color.WHITE);
        g2.fillRect(-3, 2, 6, 6);

        g2.setColor(EYE_RED);
        g2.fillPolygon(LEFT_EYE_POLY);
        g2.fillPolygon(RIGHT_EYE_POLY);
    }
}
