package view.component;

import model.characters.Hero;
import model.npc.Enemy;
import view.component.sprite.BossSpriteRenderer;
import view.component.sprite.CharacterBodyRenderer;
import view.component.sprite.CharacterWeaponRenderer;
import view.component.sprite.CreepSpriteRenderer;
import view.component.sprite.SpriteColorPalette;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;

public class SpriteRenderer {

    public static void drawHero(Graphics2D g2, Hero h, float centerX, float centerY, float scale) {
        if (h == null) return;
        AffineTransform old = g2.getTransform();
        Stroke oldStroke = g2.getStroke();

        long tick = System.currentTimeMillis() / 16;
        boolean moving = Math.abs(h.getVx()) > 0.1f || Math.abs(h.getVy()) > 0.1f;
        float bob = (float) Math.sin(tick * (moving ? 0.35 : 0.1) + (h.hashCode() & 7)) * (moving ? 3.5f : 2.0f);
        float weaponSwing = (h.getSkillCdCurrent() > h.getSkillCdMax() - 18)
                ? (float) Math.sin((h.getSkillCdMax() - h.getSkillCdCurrent()) * 0.4f) * 1.2f
                : (float) Math.sin(tick * 0.08f) * 0.12f;

        g2.translate(centerX, centerY);
        g2.scale(scale, scale);

        Color rarityColor = getRarityColor(h.getRarity());
        CharacterBodyRenderer.drawAuraAndShadow(g2, h, rarityColor, bob, tick);

        g2.translate(0, bob);

        Color primary = getRolePrimaryColor(h.getRole());
        Color accent = getRoleAccentColor(h.getRole(), h.getSubRole());
        CharacterBodyRenderer.drawChibiBody(g2, primary, accent, rarityColor, moving, tick);
        CharacterWeaponRenderer.drawRoleWeapon(g2, h.getRole(), h.getSubRole(), accent, rarityColor, weaponSwing, tick);

        g2.setStroke(oldStroke);
        g2.setTransform(old);
    }

    public static void drawEnemy(Graphics2D g2, Enemy en) {
        if (en == null) return;
        AffineTransform old = g2.getTransform();
        Stroke oldStroke = g2.getStroke();

        long tick = System.currentTimeMillis() / 16;

        BossSpriteRenderer.drawTelegraphZone(g2, en, tick);

        g2.translate(en.getX(), en.getY());
        if (en.isBoss()) {
            BossSpriteRenderer.drawBossBody(g2, en, tick);
        } else {
            CreepSpriteRenderer.drawCreepBody(g2, en, tick);
        }
        g2.setTransform(old);

        CreepSpriteRenderer.drawEnemyHealthBar(g2, en);
        g2.setStroke(oldStroke);
    }

    public static Color getRarityColor(String rarity) {
        return SpriteColorPalette.getRarityColor(rarity);
    }

    public static Color getRolePrimaryColor(String role) {
        return SpriteColorPalette.getRolePrimaryColor(role);
    }

    public static Color getRoleAccentColor(String role, String subRole) {
        return SpriteColorPalette.getRoleAccentColor(role, subRole);
    }
}
