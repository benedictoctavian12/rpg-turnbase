package view.component.sprite;

import model.npc.Enemy;
import view.component.UITheme;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

public class CreepSpriteRenderer {
    private static final Color SHADOW_COLOR  = new Color(8, 10, 16);
    private static final Color LEG_COLOR     = new Color(160, 50, 70);
    private static final Color HULL_COLOR    = new Color(48, 52, 68);
    private static final Color EYE_COLOR     = new Color(255, 45, 65);
    private static final Color HP_BG_COLOR   = new Color(18, 22, 32);
    private static final Color HP_BOSS_COLOR = new Color(235, 45, 65);
    private static final Color HP_BORDER     = new Color(135, 150, 175);

    private static final Polygon HULL_POLY = new Polygon(new int[]{0, 12, 12, 0, -12, -12}, new int[]{-13, -6, 6, 13, 6, -6}, 6);

    public static void drawCreepBody(Graphics2D g2, Enemy en, long tick) {
        float bob = (float) Math.sin(tick * 0.2 + (en.hashCode() & 7)) * 2.5f;
        g2.setColor(SHADOW_COLOR);
        g2.fillOval(-13, 10, 26, 7);

        g2.translate(0, bob);

        int legSwing = (int) (Math.sin(tick * 0.35 + (en.hashCode() & 7)) * 3);
        g2.setColor(LEG_COLOR);
        g2.setStroke(UITheme.STROKE_2_0);
        g2.drawLine(-10, -4, -17, -9 + legSwing);
        g2.drawLine(-10, 4, -17, 9 - legSwing);
        g2.drawLine(10, -4, 17, -9 - legSwing);
        g2.drawLine(10, 4, 17, 9 + legSwing);

        g2.setColor(HULL_COLOR);
        g2.fillPolygon(HULL_POLY);
        g2.setColor(UITheme.CRIMSON);
        g2.setStroke(UITheme.STROKE_1_5);
        g2.drawPolygon(HULL_POLY);

        g2.setColor(EYE_COLOR);
        g2.fillOval(-5, -5, 10, 10);
        g2.setColor(Color.WHITE);
        g2.fillRect(-2, -3, 4, 4);
    }

    public static void drawEnemyHealthBar(Graphics2D g2, Enemy en) {
        int barW = en.getSize() + 20;
        int barH = 6;
        int barX = (int) (en.getX() - barW / 2.0f);
        int barY = (int) (en.getY() - en.getSize() / 2.0f - 15);

        g2.setColor(HP_BG_COLOR);
        g2.fillRect(barX - 1, barY - 1, barW + 2, barH + 2);
        float hpRatio = Math.max(0f, Math.min(1f, (float) en.getCurrentHp() / en.getMaxHp()));
        g2.setColor(en.isBoss() ? HP_BOSS_COLOR : UITheme.EMERALD);
        g2.fillRect(barX, barY, (int) (barW * hpRatio), barH);
        g2.setColor(HP_BORDER);
        g2.setStroke(UITheme.STROKE_1_0);
        g2.drawRect(barX - 1, barY - 1, barW + 2, barH + 2);
    }
}
