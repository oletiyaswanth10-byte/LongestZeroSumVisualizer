package util;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Shared cartoon color palette and paint helpers. */
public class Theme {

    // Backgrounds
    public static final Color BG_SKY       = new Color(255, 243, 200);
    public static final Color BG_DARK      = new Color(30,  20,  60);
    public static final Color CARD_WHITE   = new Color(255, 255, 255);
    public static final Color CARD_CREAM   = new Color(255, 252, 230);

    // Primary palette
    public static final Color YELLOW       = new Color(255, 214,  10);
    public static final Color ORANGE       = new Color(255, 140,   0);
    public static final Color RED          = new Color(255,  60,  60);
    public static final Color GREEN        = new Color( 50, 200, 100);
    public static final Color BLUE         = new Color( 60, 140, 255);
    public static final Color PURPLE       = new Color(170,  80, 240);
    public static final Color TEAL         = new Color( 20, 210, 200);
    public static final Color PINK         = new Color(255, 100, 180);

    // Block states
    public static final Color BLOCK_DEFAULT  = new Color(255, 255, 255);
    public static final Color BLOCK_HOVER    = new Color(255, 243, 150);
    public static final Color BLOCK_SELECTED = new Color(255, 200,  10);
    public static final Color BLOCK_CORRECT  = new Color( 80, 220, 110);
    public static final Color BLOCK_WRONG    = new Color(255,  80,  80);
    public static final Color BLOCK_RANGE    = new Color(150, 220, 255);
    public static final Color BLOCK_HINT     = new Color(255, 180, 255);

    // HUD
    public static final Color HUD_BG    = new Color(255, 255, 255, 220);
    public static final Color HUD_HEART = new Color(255,  50,  80);
    public static final Color HUD_TIMER_OK   = new Color(50, 190, 100);
    public static final Color HUD_TIMER_WARN = new Color(255, 160,  10);
    public static final Color HUD_TIMER_CRIT = new Color(255,  50,  50);

    // Text
    public static final Color TEXT_DARK  = new Color( 30,  20,  50);
    public static final Color TEXT_WHITE = Color.WHITE;
    public static final Color TEXT_MUTED = new Color(140, 130, 160);

    // Fonts
    public static Font fontBig(int size)   { return new Font("SansSerif", Font.BOLD, size); }
    public static Font fontMed(int size)   { return new Font("SansSerif", Font.PLAIN, size); }
    public static Font fontItalic(int size){ return new Font("SansSerif", Font.ITALIC, size); }

    /** Draw a cartoon-style rounded filled button/badge */
    public static void drawBubble(Graphics2D g2, int x, int y, int w, int h,
                                   Color fill, Color border, int radius) {
        g2.setColor(fill);
        g2.fillRoundRect(x, y, w, h, radius, radius);
        g2.setColor(border);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawRoundRect(x, y, w, h, radius, radius);
    }

    /** Draw text centered in a rect */
    public static void drawCentered(Graphics2D g2, String text, int cx, int cy) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, cx - fm.stringWidth(text)/2, cy + fm.getAscent()/2 - 2);
    }

    /** Draw a soft drop shadow */
    public static void drawShadow(Graphics2D g2, int x, int y, int w, int h, int radius) {
        g2.setColor(new Color(0, 0, 0, 40));
        g2.fillRoundRect(x+4, y+6, w, h, radius, radius);
    }

    /** Interpolate between two colors by t in [0,1] */
    public static Color lerp(Color a, Color b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        return new Color(
            (int)(a.getRed()   + t*(b.getRed()   - a.getRed())),
            (int)(a.getGreen() + t*(b.getGreen() - a.getGreen())),
            (int)(a.getBlue()  + t*(b.getBlue()  - a.getBlue()))
        );
    }
}
