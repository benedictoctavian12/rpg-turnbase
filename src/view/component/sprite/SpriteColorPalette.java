package view.component.sprite;

import java.awt.Color;

public class SpriteColorPalette {
    public static final Color RARITY_SSR = new Color(255, 215, 0);
    public static final Color RARITY_SR  = new Color(185, 95, 255);
    public static final Color RARITY_R   = new Color(52, 162, 235);

    public static final Color ROLE_ATTACKER = new Color(210, 55, 50);
    public static final Color ROLE_DEFENDER = new Color(41, 128, 185);
    public static final Color ROLE_HEALER   = new Color(39, 174, 96);
    public static final Color ROLE_SUPPORT  = new Color(215, 160, 20);

    public static final Color ACCENT_SPELLCASTER = new Color(190, 110, 255);
    public static final Color ACCENT_RANGER      = new Color(80, 240, 180);
    public static final Color ACCENT_ARTILLERY   = new Color(255, 150, 50);
    public static final Color ACCENT_ATTACKER    = new Color(255, 95, 85);
    public static final Color ACCENT_DEFENDER    = new Color(100, 210, 255);
    public static final Color ACCENT_HEALER      = new Color(110, 255, 165);
    public static final Color ACCENT_SUPPORT     = new Color(255, 230, 90);

    public static Color getRarityColor(String rarity) {
        if ("SSR".equals(rarity)) return RARITY_SSR;
        if ("SR".equals(rarity)) return RARITY_SR;
        return RARITY_R;
    }

    public static Color getRolePrimaryColor(String role) {
        if ("Attacker".equals(role)) return ROLE_ATTACKER;
        if ("Defender".equals(role)) return ROLE_DEFENDER;
        if ("Healer".equals(role)) return ROLE_HEALER;
        return ROLE_SUPPORT;
    }

    public static Color getRoleAccentColor(String role, String subRole) {
        if ("Attacker".equals(role)) {
            if ("Spellcaster".equals(subRole)) return ACCENT_SPELLCASTER;
            if ("Ranger".equals(subRole)) return ACCENT_RANGER;
            if ("Artillery".equals(subRole)) return ACCENT_ARTILLERY;
            return ACCENT_ATTACKER;
        }
        if ("Defender".equals(role)) return ACCENT_DEFENDER;
        if ("Healer".equals(role)) return ACCENT_HEALER;
        return ACCENT_SUPPORT;
    }
}
