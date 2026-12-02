package ui;

import engine.GameEngine;
import util.SoundEngine;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/**
 * Animated cartoon title / menu screen.
 * Shows ZERO HUNTER title, pulsing start button, high score, and instructions.
 */
public class MenuPanel extends JPanel implements ActionListener {

    public interface MenuListener { void onStartGame(); void onHowToPlay(); }

    private final MenuListener listener;
    private final Timer animTimer;
    private float titleBounce = 0;
    private float bgHue       = 0;
    private int   starTick    = 0;

    // Floating stars state
    private final float[] starX = new float[18];
    private final float[] starY = new float[18];
    private final float[] starS = new float[18];
    private final float[] starP = new float[18]; // phase

    // Buttons
    private final JButton startBtn;
    private final JButton howBtn;

    public MenuPanel(MenuListener listener) {
        this.listener = listener;
        setLayout(null);
        setOpaque(true);

        java.util.Random rng = new java.util.Random(42);
        for (int i=0; i<starX.length; i++) {
            starX[i] = rng.nextFloat();
            starY[i] = rng.nextFloat();
            starS[i] = 8 + rng.nextFloat()*14;
            starP[i] = rng.nextFloat()*6.28f;
        }

        startBtn = makeBtn("▶  PLAY NOW!", Theme.YELLOW, Theme.TEXT_DARK, 28);
        howBtn   = makeBtn("❓  How To Play", Theme.BLUE,   Color.WHITE,    18);

        startBtn.addActionListener(e -> { SoundEngine.playUIClick(); listener.onStartGame(); });
        howBtn.addActionListener(e -> { SoundEngine.playUIClick(); listener.onHowToPlay(); });

        add(startBtn); add(howBtn);

        animTimer = new Timer(16, this);
        animTimer.start();
    }

    private JButton makeBtn(String text, Color bg, Color fg, int fontSize) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg.darker());
                g2.fillRoundRect(0, 5, getWidth(), getHeight()-5, 22, 22);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight()-5, 22, 22);
                g2.setColor(fg);
                g2.setFont(Theme.fontBig(fontSize));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2 - 3);
                g2.dispose();
            }
        };
        btn.setOpaque(false); btn.setContentAreaFilled(false);
        btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        titleBounce = (titleBounce + 0.06f) % (float)(Math.PI * 2);
        bgHue       = (bgHue + 0.002f) % 1f;
        starTick++;
        repaint();
    }

    @Override
    public void doLayout() {
        super.doLayout();
        int W = getWidth(), H = getHeight();
        startBtn.setBounds(W/2 - 160, H/2 + 60,  320, 64);
        howBtn  .setBounds(W/2 - 110, H/2 + 142, 220, 46);
    }

    @Override
    protected void paintComponent(Graphics g) {
        int W = getWidth(), H = getHeight();
        Graphics2D g2 = (Graphics2D)g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Gradient background
        Color top = Color.getHSBColor(bgHue, 0.65f, 1.0f);
        Color bot = Color.getHSBColor((bgHue+0.3f)%1f, 0.55f, 1.0f);
        GradientPaint gp = new GradientPaint(0,0,top, 0,H,bot);
        g2.setPaint(gp);
        g2.fillRect(0,0,W,H);

        // Floating stars
        for (int i=0; i<starX.length; i++) {
            float px = starX[i]*W;
            float py = (float)(starY[i]*H + Math.sin(starTick*0.03+starP[i])*18);
            float s  = starS[i];
            g2.setColor(new Color(1f,1f,1f,0.5f));
            drawStar(g2, px, py, s*0.4f, s, 5);
        }

        // Big title
        int bounce = (int)(Math.sin(titleBounce) * 10);
        String title = "ZERO HUNTER";
        g2.setFont(new Font("SansSerif", Font.BOLD, 72));
        FontMetrics fm = g2.getFontMetrics();
        int tx = (W - fm.stringWidth(title)) / 2;
        int ty = H/2 - 110 + bounce;

        // Shadow
        g2.setColor(new Color(0,0,0,60));
        g2.drawString(title, tx+5, ty+8);
        // Outline
        g2.setColor(new Color(60,20,120));
        g2.drawString(title, tx+2, ty+2);
        // Fill gradient
        GradientPaint titleGrad = new GradientPaint(tx, ty-60, Theme.YELLOW, tx, ty, Theme.ORANGE);
        g2.setPaint(titleGrad);
        g2.drawString(title, tx, ty);

        // Subtitle
        g2.setFont(Theme.fontBig(20));
        g2.setColor(new Color(60,20,100,220));
        String sub = "Find the Longest Zero-Sum Subarray!";
        g2.drawString(sub, (W - g2.getFontMetrics().stringWidth(sub))/2, ty+40);

        // Tagline
        g2.setFont(Theme.fontItalic(15));
        g2.setColor(new Color(80,40,120,200));
        String tag = "Race the clock · Build combos · Power-ups · 10 Levels";
        g2.drawString(tag, (W - g2.getFontMetrics().stringWidth(tag))/2, ty+65);

        g2.dispose();
    }

    private void drawStar(Graphics2D g2, float cx, float cy, float inner, float outer, int pts) {
        int total = pts*2;
        int[] xs = new int[total], ys = new int[total];
        for (int i=0;i<total;i++) {
            double ang = Math.PI/pts*i - Math.PI/2;
            float r = (i%2==0) ? outer : inner;
            xs[i] = (int)(cx + Math.cos(ang)*r);
            ys[i] = (int)(cy + Math.sin(ang)*r);
        }
        g2.fillPolygon(xs, ys, total);
    }

    public void stop() { animTimer.stop(); }
}
