package game;

import engine.GameEngine;
import engine.GameEngine.*;
import ui.*;
import util.SoundEngine;

import javax.swing.*;
import java.awt.*;

/**
 * Top-level game controller / JFrame.
 * Owns the CardLayout and routes between Menu, Game, and GameOver screens.
 */
public class ZeroHunterGame extends JFrame
        implements MenuPanel.MenuListener,
                   GamePanel.GameListener,
                   GameOverPanel.GameOverListener {

    private static final String SCREEN_MENU     = "MENU";
    private static final String SCREEN_GAME     = "GAME";
    private static final String SCREEN_GAMEOVER = "GAMEOVER";

    private final CardLayout   cards;
    private final JPanel       root;
    private final GameEngine   engine;

    private MenuPanel     menuPanel;
    private GamePanel     gamePanel;
    private GameOverPanel gameOverPanel;
    private GameState     gameState;
    private int           currentLevel = 1;

    public ZeroHunterGame() {
        super("🎮 ZERO HUNTER — Longest Zero-Sum Subarray Game");
        engine = new GameEngine();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 680);
        setMinimumSize(new Dimension(780, 580));
        setLocationRelativeTo(null);

        cards = new CardLayout();
        root  = new JPanel(cards);

        // Build & register screens
        menuPanel = new MenuPanel(this);
        root.add(menuPanel, SCREEN_MENU);

        // Game and GameOver panels are created fresh each game
        add(root);
        showMenu();
    }

    // ── Screen transitions ────────────────────────────────────────

    private void showMenu() {
        cards.show(root, SCREEN_MENU);
        setTitle("🎮 ZERO HUNTER");
    }

    private void startNewGame() {
        gameState    = new GameState();
        currentLevel = 1;
        launchLevel(currentLevel);
    }

    private void launchLevel(int level) {
        // Remove old game panel if exists
        if (gamePanel != null) {
            gamePanel.stop();
            root.remove(gamePanel);
        }
        gamePanel = new GamePanel(engine, gameState, this);
        root.add(gamePanel, SCREEN_GAME);
        cards.show(root, SCREEN_GAME);
        gamePanel.requestFocusInWindow();
        gamePanel.loadLevel(level);
        setTitle("🎮 ZERO HUNTER — Level " + level);
    }

    private void showGameOver(boolean won) {
        if (gameOverPanel != null) {
            gameOverPanel.stop();
            root.remove(gameOverPanel);
        }
        gameOverPanel = new GameOverPanel(gameState, won, this);
        root.add(gameOverPanel, SCREEN_GAMEOVER);
        cards.show(root, SCREEN_GAMEOVER);
        setTitle(won ? "🏆 ZERO HUNTER — YOU WIN!" : "💀 ZERO HUNTER — Game Over");
    }

    // ── MenuPanel.MenuListener ────────────────────────────────────

    @Override public void onStartGame()  { menuPanel.stop(); startNewGame(); }
    @Override public void onHowToPlay() {
        HowToPlayDialog dlg = new HowToPlayDialog(this);
        dlg.setVisible(true);
    }

    // ── GamePanel.GameListener ────────────────────────────────────

    @Override
    public void onLevelComplete(int level, int score) {
        SoundEngine.playLevelComplete();
        currentLevel = level + 1;
        if (currentLevel > engine.totalLevels()) {
            showGameOver(true);
        } else {
            showLevelBanner(currentLevel, () -> launchLevel(currentLevel));
        }
    }

    @Override
    public void onGameOver(GameState state) {
        SoundEngine.playGameOver();
        showGameOver(false);
    }

    // ── GameOverPanel.GameOverListener ────────────────────────────

    @Override public void onPlayAgain() { gameOverPanel.stop(); startNewGame(); }
    @Override public void onMainMenu()  {
        if (gameOverPanel != null) gameOverPanel.stop();
        if (gamePanel     != null) gamePanel.stop();
        menuPanel = new MenuPanel(this);
        root.add(menuPanel, SCREEN_MENU);
        showMenu();
    }

    // ── Level transition banner ───────────────────────────────────

    private void showLevelBanner(int nextLevel, Runnable onDone) {
        JPanel banner = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,new Color(60,20,120),0,getHeight(),new Color(20,120,60)));
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.dispose();
            }
        };
        JLabel lbl = new JLabel("<html><center><span style='font-size:36px;'>✅ Level Cleared!</span><br>" +
                "<span style='font-size:28px; color:#FFD700;'>→ Level " + nextLevel + "</span></center></html>");
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 32));
        banner.add(lbl);

        root.add(banner, "BANNER");
        cards.show(root, "BANNER");

        Timer t = new Timer(1200, e -> { root.remove(banner); onDone.run(); });
        t.setRepeats(false); t.start();
    }
}
