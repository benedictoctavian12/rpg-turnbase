package view.component;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;

/**
 * Centralized cache of shared Fonts, Opaque Hardware-Friendly Colors, and Solid Strokes
 * to eliminate object allocations and software alpha-blending bottlenecks in 60+ FPS loops.
 */
public final class UITheme {
    private UITheme() {}

    // Fonts
    public static final Font FONT_TITLE_XL   = new Font("SansSerif", Font.BOLD, 54);
    public static final Font FONT_TITLE_LG   = new Font("SansSerif", Font.BOLD, 42);
    public static final Font FONT_HEADER_LG  = new Font("SansSerif", Font.BOLD, 34);
    public static final Font FONT_HEADER_MD  = new Font("SansSerif", Font.BOLD, 28);
    public static final Font FONT_HEADER_SM  = new Font("SansSerif", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE   = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_BOLD_20    = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_BOLD_18    = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_BOLD_16    = new Font("SansSerif", Font.BOLD, 16);
    public static final Font FONT_BOLD_15    = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_BOLD_14    = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BOLD_13    = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_BOLD_12    = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_BOLD_11    = new Font("SansSerif", Font.BOLD, 11);

    public static final Font FONT_PLAIN_20   = new Font("SansSerif", Font.PLAIN, 20);
    public static final Font FONT_PLAIN_18   = new Font("SansSerif", Font.PLAIN, 18);
    public static final Font FONT_PLAIN_16   = new Font("SansSerif", Font.PLAIN, 16);
    public static final Font FONT_PLAIN_15   = new Font("SansSerif", Font.PLAIN, 15);
    public static final Font FONT_PLAIN_14   = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_PLAIN_13   = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_PLAIN_12   = new Font("SansSerif", Font.PLAIN, 12);

    public static final Font FONT_ITALIC_22  = new Font("SansSerif", Font.ITALIC, 22);
    public static final Font FONT_ITALIC_16  = new Font("SansSerif", Font.ITALIC, 16);
    public static final Font FONT_ITALIC_13  = new Font("SansSerif", Font.ITALIC, 13);

    // Opaque Cyber Palette Colors (Opaque RGB avoids Java2D software alpha read-back!)
    public static final Color CYAN_NEON      = new Color(0, 225, 255);
    public static final Color CYAN_ACCENT    = new Color(0, 215, 255);
    public static final Color CYAN_BORDER    = new Color(0, 175, 215);
    public static final Color CYAN_LINE      = new Color(28, 92, 125);
    public static final Color GOLD           = new Color(255, 215, 0);
    public static final Color GOLD_SOFT      = new Color(255, 225, 90);
    public static final Color EMERALD        = new Color(46, 204, 113);
    public static final Color EMERALD_DARK   = new Color(34, 158, 86);
    public static final Color EMERALD_SOFT   = new Color(100, 245, 165);
    public static final Color CRIMSON        = new Color(231, 76, 60);
    public static final Color CRIMSON_DARK   = new Color(182, 52, 40);
    public static final Color CRIMSON_SOFT   = new Color(255, 120, 110);
    public static final Color ROYAL_BLUE     = new Color(52, 152, 219);
    public static final Color ROYAL_BLUE_DK  = new Color(36, 114, 168);
    public static final Color PURPLE_PORTAL  = new Color(138, 66, 172);
    public static final Color PURPLE_NEON    = new Color(185, 95, 255);
    public static final Color AMBER          = new Color(243, 156, 18);

    public static final Color TEXT_PRIMARY   = Color.WHITE;
    public static final Color TEXT_SECONDARY = new Color(200, 215, 235);
    public static final Color TEXT_MUTED     = new Color(135, 150, 175);
    public static final Color TEXT_DISABLED  = new Color(105, 115, 135);
    public static final Color SHADOW_DARK    = new Color(6, 8, 14);

    public static final Color PANEL_DARK     = new Color(13, 17, 27);
    public static final Color SLOT_BG_DARK   = new Color(24, 30, 44);
    public static final Color BTN_DISABLED   = new Color(40, 46, 62);

    // Solid Strokes (No dashed strokes in hot render loops)
    public static final BasicStroke STROKE_1_0 = new BasicStroke(1.0f);
    public static final BasicStroke STROKE_1_2 = new BasicStroke(1.2f);
    public static final BasicStroke STROKE_1_5 = new BasicStroke(1.5f);
    public static final BasicStroke STROKE_1_8 = new BasicStroke(1.8f);
    public static final BasicStroke STROKE_2_0 = new BasicStroke(2.0f);
    public static final BasicStroke STROKE_2_2 = new BasicStroke(2.2f);
    public static final BasicStroke STROKE_2_5 = new BasicStroke(2.5f);
    public static final BasicStroke STROKE_3_5 = new BasicStroke(3.5f);
}
