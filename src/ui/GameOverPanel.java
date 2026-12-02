package ui;

import engine.GameEngine.GameState;
import util.ParticleSystem;
import util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;

/**
 * Game Over screen — shows final score, stats, and high score.
 * Also doubles as the Win/Completion screen if all levels cleared.
 */
public class GameOverPanel extends JPanel implements ActionListener {

    public interface GameOverListener {
        void onPlayAgain();
        void onMainMenu();
    }

    private final GameOverListener listener;
    private final GameState state;
    private final boolean won;

    private final Timer       animTimer;
    private final ParticleSystem particles = new ParticleSystem();
    private float titleBounce = 0f;
    private int   tick = 0;

    private final JButton playAgainBtn;
    private final JButton menuBtn;

    public GameOverPanel(GameState state, boolean won, GameOverListener listener) {
        this.state = state;
        this.won   = won;
        this.listener = listener;
        setLayout(null);
        setOpaque(true);

        playAgainBtn = makeBtn("▶ Play Again", Theme.GREEN, Color.WHITE, 20);
        menuBtn      = makeBtn("🏠 Main Menu", Theme.BLUE,  Color.WHITE, 18);

        playAgainBtn.addActionListener(e -> listener.onPlayAgain());
        menuBtn     .addActionListener(e -> listener.onMainMenu());

        add(playAgainBtn); add(menuBtn);

        animTimer = new Timer(16, this);
        animTimer.start();

        // Start with a confetti burst if won
        if (won) {
            javax.swing.SwingUtilities.invokeLater(() ->
                particles.burstConfetti(getWidth()/2, getHeight()/2, 90));
        }
    }

    @Override public void doLayout() {
        super.doLayout();
        int W = getWidth(), H = getHeight();
        playAgainBtn.setBounds(W/2-170, H/2+120, 160, 52);
        menuBtn     .setBounds(W/2+10,  H/2+120, 160, 52);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        titleBounce = (titleBounce + 0.05f) % (float)(Math.PI*2);
        tick++;
        particles.update();
        if (won && tick % 90 == 0) {
            particles.burstConfetti(getWidth()/2, 80, 30);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        int W = getWidth(), H = getHeight();
        Graphics2D g2 = (Graphics2D)g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Background
        Color top = won ? new Color(180,255,200) : new Color(255,180,180);
        Color bot = won ? new Color(80, 220,160) : new Color(220, 80, 80);
        g2.setPaint(new GradientPaint(0,0,top,0,H,bot));
        g2.fillRect(0,0,W,H);

        // Central card
        int cw=560, ch=460, cx=(W-cw)/2, cy=(H-ch)/2-20;
        g2.setColor(new Color(255,255,255,230));
        g2.fillRoundRect(cx,cy,cw,ch,30,30);
        g2.setColor(won ? new Color(0,160,80) : new Color(200,40,40));
        g2.setStroke(new BasicStroke(4f));
        g2.drawRoundRect(cx,cy,cw,ch,30,30);

        // Title
        int bounce = (int)(Math.sin(titleBounce)*8);
        String title = won ? "🏆  YOU WIN!" : "💀  GAME OVER";
        g2.setFont(new Font("SansSerif", Font.BOLD, 48));
        FontMetrics fm = g2.getFontMetrics();
        int tx = cx + (cw-fm.stringWidth(title))/2;
        int ty = cy + 70 + bounce;
        // Shadow
        g2.setColor(new Color(0,0,0,40));
        g2.drawString(title, tx+3, ty+5);
        // Fill
        g2.setColor(won ? new Color(20,120,50) : new Color(160,20,20));
        g2.drawString(title, tx, ty);

        // Score & Stats
        int row = cy+120;
        drawStat(g2, cx+40, row,     "Final Score",   String.valueOf(state.score),    Theme.PURPLE);
        drawStat(g2, cx+40, row+60,  "Levels Cleared", String.valueOf(state.levelsWon), Theme.BLUE);
        drawStat(g2, cx+40, row+120, "Max Combo",      state.maxCombo + "×",           Theme.ORANGE);
        drawStat(g2, cx+300, row,    "Lives Left",     state.lives + " ❤",             Theme.RED);
        drawStat(g2, cx+300, row+60, "Highest Level",  "Lvl " + state.level,           new Color(0,160,160));
        drawStat(g2, cx+300, row+120,"Result",          won ? "WINNER! 🎉":"Try again 💪",won?Theme.GREEN:Theme.RED);

        // Event log snippet
        g2.setFont(Theme.fontItalic(12));
        g2.setColor(new Color(80,60,100,200));
        int logY = cy+300;
        g2.drawString("Last actions:", cx+40, logY);
        int shown = Math.min(state.eventLog.size(), 4);
        g2.setFont(Theme.fontMed(12));
        for (int i=0;i<shown;i++) {
            g2.setColor(new Color(60,40,80,(int)(200-i*35)));
            g2.drawString(state.eventLog.get(i), cx+40, logY+18+i*17);
        }

        particles.draw(g2);
        g2.dispose();
    }

    private void drawStat(Graphics2D g2, int x, int y, String label, String value, Color accent) {
        g2.setFont(Theme.fontMed(12));
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawString(label, x, y);
        g2.setFont(Theme.fontBig(22));
        g2.setColor(accent);
        g2.drawString(value, x, y+26);
    }

    private JButton makeBtn(String text, Color bg, Color fg, int size) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg.darker());
                g2.fillRoundRect(0,4,getWidth(),getHeight()-4,18,18);
                g2.setColor(bg);
                g2.fillRoundRect(0,0,getWidth(),getHeight()-4,18,18);
                g2.setFont(Theme.fontBig(size));
                g2.setColor(fg);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2-3);
                g2.dispose();
            }
        };
        btn.setOpaque(false); btn.setContentAreaFilled(false);
        btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void stop() { animTimer.stop(); }
}
