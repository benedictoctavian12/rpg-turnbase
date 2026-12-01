package view.component.sprite;

import view.component.UITheme;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.AffineTransform;

public class CharacterWeaponRenderer {
    private static final Color SHIELD_FILL  = new Color(36, 114, 168);
    private static final Color STAFF_SHAFT  = new Color(220, 230, 210);
    private static final Color ARCANE_SHAFT = new Color(140, 100, 60);
    private static final Color CANNON_BODY  = new Color(55, 65, 82);
    private static final Color AXE_SHAFT    = new Color(180, 180, 195);

    private static final Polygon SHIELD_POLY = new Polygon(new int[]{0, 8, 8, 0, -5, -5}, new int[]{-12, -7, 5, 11, 5, -7}, 6);
    private static final Polygon AXE_POLY    = new Polygon(new int[]{2, 13, 11, 2}, new int[]{-15, -18, -4, -6}, 4);

    public static void drawRoleWeapon(Graphics2D g2, String role, String subRole, Color accent, Color rarityColor, float swing, long tick) {
        AffineTransform old = g2.getTransform();
        g2.translate(13, 0);
        g2.rotate(swing);

        if ("Attacker".equals(role)) {
            drawAttackerWeapon(g2, subRole, accent, rarityColor);
        } else if ("Defender".equals(role)) {
            g2.setColor(SHIELD_FILL);
            g2.fillPolygon(SHIELD_POLY);
            g2.setColor(accent);
            g2.setStroke(UITheme.STROKE_2_0);
            g2.drawPolygon(SHIELD_POLY);
        } else if ("Healer".equals(role)) {
            g2.setColor(STAFF_SHAFT);
            g2.setStroke(UITheme.STROKE_2_0);
            g2.drawLine(2, -12, 2, 12);
            g2.setColor(UITheme.EMERALD);
            g2.fillOval(-3, -18, 10, 10);
            g2.setColor(Color.WHITE);
            g2.drawLine(2, -16, 2, -10);
            g2.drawLine(-1, -13, 5, -13);
        } else {
            g2.rotate(tick * 0.06);
            g2.setColor(accent);
            g2.setStroke(UITheme.STROKE_1_8);
            g2.drawOval(-7, -7, 14, 14);
            g2.setColor(Color.WHITE);
            g2.fillRect(-2, -2, 5, 5);
        }

        g2.setTransform(old);
    }

    private static void drawAttackerWeapon(Graphics2D g2, String subRole, Color accent, Color rarityColor) {
        if ("Ranger".equals(subRole)) {
            g2.setColor(accent);
            g2.setStroke(UITheme.STROKE_2_2);
            g2.drawArc(-6, -14, 14, 28, -75, 150);
            g2.setColor(Color.WHITE);
            g2.setStroke(UITheme.STROKE_1_0);
            g2.drawLine(0, -13, 0, 13);
        } else if ("Spellcaster".equals(subRole)) {
            g2.setColor(ARCANE_SHAFT);
            g2.setStroke(UITheme.STROKE_2_5);
            g2.drawLine(2, -14, 2, 12);
            g2.setColor(accent);
            g2.fillOval(-3, -21, 10, 10);
            g2.setColor(Color.WHITE);
            g2.fillRect(-1, -19, 4, 4);
        } else if ("Artillery".equals(subRole)) {
            g2.setColor(CANNON_BODY);
            g2.fillRect(-2, -6, 16, 9);
            g2.setColor(accent);
            g2.fillRect(12, -5, 4, 7);
        } else if ("Berserker".equals(subRole)) {
            g2.setColor(AXE_SHAFT);
            g2.setStroke(UITheme.STROKE_2_5);
            g2.drawLine(2, -16, 2, 12);
            g2.setColor(accent);
            g2.fillPolygon(AXE_POLY);
            g2.setColor(Color.WHITE);
            g2.drawPolygon(AXE_POLY);
        } else {
            g2.setColor(accent);
            g2.setStroke(UITheme.STROKE_2_5);
            g2.drawLine(2, 4, 16, -18);
            g2.setColor(Color.WHITE);
            g2.setStroke(UITheme.STROKE_1_0);
            g2.drawLine(2, 4, 16, -18);
            g2.setColor(rarityColor);
            g2.fillRect(-1, 2, 7, 3);
        }
    }
}
