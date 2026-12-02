package ui;

import engine.GameEngine;
import engine.GameEngine.*;
import util.ParticleSystem;
import util.SoundEngine;
import util.Theme;

import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

/**
 * Core gameplay panel.
 * Renders the array blocks, HUD (score/lives/timer/combo),
 * power-up buttons, event log, and handles all player input.
 */
public class GamePanel extends JPanel implements ActionListener {

    public interface GameListener {
        void onGameOver(GameState state);
        void onLevelComplete(int level, int score);
    }

    // ── State ─────────────────────────────────────────────────────
    private final GameEngine  engine;
    private final GameListener listener;
    private final GameState   state;
    private Level currentLevel;

    private int   selStart = -1;   // player's selection start index
    private int   selEnd   = -1;   // player's selection end index (drag/click)
    private int   hoverIdx = -1;

    // Timer
    private final Timer gameTimer;   // 1-second countdown
    private final Timer animTimer;   // 60fps animation
    private int   timeRemaining;
    private boolean levelOver = false;
    private boolean showResult = false;
    private String  resultMsg  = "";
    private Color   resultColor = Theme.GREEN;
    private int     resultAlpha = 0;

    // Particles
    private final ParticleSystem particles = new ParticleSystem();

    // Array blocks layout (computed in paintComponent)
    private int blockSize   = 68;
    private int blockGap    = 10;
    private int arrayOriginX = 0;
    private int arrayOriginY = 0;

    // Power-up buttons
    private final JButton[] powerBtns = new JButton[GameEngine.PowerUp.values().length];
    private final int[]     powerCharges = {1, 1, 0, 1}; // freeze, reveal, life, 2x
    private int hintIndex = -1;  // revealed block index

    // Combo shake
    private int   shakeFrames = 0;
    private float shakeAmt    = 0;

    public GamePanel(GameEngine engine, GameState state, GameListener listener) {
        this.engine   = engine;
        this.state    = state;
        this.listener = listener;
        setLayout(null);
        setOpaque(true);

        // 1-second game timer
        gameTimer = new Timer(1000, e -> tickTimer());

        // 60fps animation timer
        animTimer = new Timer(16, this);
        animTimer.start();

        // Power-up buttons
        GameEngine.PowerUp[] pups = GameEngine.PowerUp.values();
        for (int i=0; i<pups.length; i++) {
            final int idx = i;
            final GameEngine.PowerUp p = pups[i];
            JButton btn = makePowerBtn(p.label, i);
            btn.addActionListener(e -> usePowerUp(idx, p));
            powerBtns[i] = btn;
            add(btn);
        }

        // "No Zero Sum" button
        JButton noneBtn = makePowerBtn("🚫  No Zero Sum!", -1);
        noneBtn.addActionListener(e -> submitAnswer(-1, -1));
        add(noneBtn);
        // Store it at index 4
        powerBtns[0].putClientProperty("noneBtn", noneBtn);

        setupMouseInput();
    }

    // ── Level loading ─────────────────────────────────────────────
    public void loadLevel(int levelNumber) {
        currentLevel = engine.getLevel(levelNumber);
        state.level  = levelNumber;
        timeRemaining = currentLevel.timeLimitSec;
        selStart = selEnd = hoverIdx = hintIndex = -1;
        levelOver = false; showResult = false;
        shakeFrames = 0;
        gameTimer.start();
        relayoutButtons();
        repaint();
    }

    private void relayoutButtons() {
        int W = getWidth(); int H = getHeight();
        GameEngine.PowerUp[] pups = GameEngine.PowerUp.values();
        int btnW = 155, btnH = 40, gap = 10;
        int totalW = pups.length * btnW + (pups.length-1) * gap;
        int startX = (W - totalW) / 2;
        int btnY   = H - 112;
        for (int i=0; i<pups.length; i++) {
            powerBtns[i].setBounds(startX + i*(btnW+gap), btnY, btnW, btnH);
        }
        // "No Zero Sum" button
        JButton noneBtn = (JButton) powerBtns[0].getClientProperty("noneBtn");
        if (noneBtn != null) noneBtn.setBounds(W/2-110, H-62, 220, 46);
    }

    @Override public void doLayout() { super.doLayout(); relayoutButtons(); }

    // ── Timer ─────────────────────────────────────────────────────
    private void tickTimer() {
        if (levelOver || state.freezeActive) {
            if (state.freezeActive && System.currentTimeMillis() > state.freezeEndTime) {
                state.freezeActive = false;
            }
            return;
        }
        timeRemaining--;
        if (timeRemaining <= 5 && timeRemaining > 0) {
            SoundEngine.playUrgentTick();
        } else if (timeRemaining > 5) {
            SoundEngine.playTick();
        }
        if (timeRemaining <= 0) {
            timeRemaining = 0;
            submitAnswer(selStart, selEnd);
        }
    }

    // ── Mouse Input ───────────────────────────────────────────────
    private void setupMouseInput() {
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (levelOver) { advanceLevel(); return; }
                int idx = blockAt(e.getX(), e.getY());
                if (idx >= 0) { selStart = idx; selEnd = idx; SoundEngine.playBlockClick(); repaint(); }
            }
            @Override public void mouseReleased(MouseEvent e) {
                if (levelOver) return;
                int idx = blockAt(e.getX(), e.getY());
                if (selStart >= 0 && idx >= 0) {
                    selEnd = idx;
                    if (selEnd < selStart) { int t=selStart; selStart=selEnd; selEnd=t; }
                    repaint();
                }
            }
            @Override public void mouseClicked(MouseEvent e) {
                if (levelOver) return;
                int idx = blockAt(e.getX(), e.getY());
                if (idx >= 0 && e.getClickCount() == 2) {
                    // Double-click = instant submit single element
                    selStart = selEnd = idx;
                    submitAnswer(selStart, selEnd);
                }
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                if (levelOver) return;
                int idx = blockAt(e.getX(), e.getY());
                if (idx >= 0 && selStart >= 0) {
                    int prev = selEnd;
                    int a = Math.min(selStart, idx), b = Math.max(selStart, idx);
                    selEnd = (selStart == Math.min(selStart, idx)) ? b : a;
                    if (selEnd != prev) SoundEngine.playSelect();
                    repaint();
                }
            }
            @Override public void mouseMoved(MouseEvent e) {
                int old = hoverIdx;
                hoverIdx = blockAt(e.getX(), e.getY());
                if (hoverIdx != old) repaint();
            }
        });
    }

    // ── Keyboard shortcut: Enter = submit ─────────────────────────
    @Override protected void processKeyEvent(KeyEvent e) {
        super.processKeyEvent(e);
        if (e.getID() == KeyEvent.KEY_PRESSED && e.getKeyCode() == KeyEvent.VK_ENTER) {
            if (levelOver) advanceLevel();
            else submitAnswer(selStart, selEnd);
        }
    }
    @Override public boolean isFocusable() { return true; }

    // ── Submission ────────────────────────────────────────────────
    private void submitAnswer(int s, int e2) {
        if (levelOver) return;
        levelOver = true;
        gameTimer.stop();

        GameEngine.ValidationResult res = engine.validate(currentLevel, s, e2, state);

        // Time bonus for correct answers
        if (res.correct) {
            int tb = engine.timeBonus(timeRemaining);
            state.score += tb;
            state.log("⏱ +" + tb + " time bonus");
        }

        resultMsg   = res.feedback;
        resultColor = res.correct ? Theme.GREEN : Theme.RED;
        showResult  = true;

        int cx = getWidth()/2, cy = getHeight()/2;
        if (res.correct) {
            // Check if it was a perfect (longest) answer
            boolean isPerfect = (selStart == currentLevel.answerStart && selEnd == currentLevel.answerEnd)
                             || (currentLevel.answerStart < 0 && selStart < 0);
            if (isPerfect) SoundEngine.playPerfect();
            else           SoundEngine.playCorrect();
            if (state.combo > 1) SoundEngine.playCombo(state.combo);
            particles.burstConfetti(cx, cy-80, 60);
            particles.floatScore(cx, cy-60, "+" + res.pointsAwarded, Theme.YELLOW);
            if (state.combo > 1) particles.floatScore(cx+80, cy-80, state.combo+"× COMBO!", Theme.ORANGE);
        } else {
            SoundEngine.playWrong();
            particles.burstWrong(cx, cy-80);
            shakeFrames = 20; shakeAmt = 8;
            if (state.lives <= 0) {
                Timer delay = new Timer(900, ev -> listener.onGameOver(state));
                delay.setRepeats(false); delay.start();
                return;
            }
        }

        // Auto-advance after 1.6 s
        Timer adv = new Timer(1600, ev -> advanceLevel());
        adv.setRepeats(false); adv.start();
    }

    private void advanceLevel() {
        if (state.lives <= 0) { listener.onGameOver(state); return; }
        listener.onLevelComplete(currentLevel.levelNumber, state.score);
    }

    // ── Power-ups ─────────────────────────────────────────────────
    private void usePowerUp(int idx, GameEngine.PowerUp p) {
        if (powerCharges[idx] <= 0 || levelOver) return;
        powerCharges[idx]--;
        SoundEngine.playPowerUp();
        switch (p) {
            case FREEZE_TIME:
                SoundEngine.playFreeze();
                state.freezeActive = true;
                state.freezeEndTime = System.currentTimeMillis() + 5000;
                state.log("❄ Timer frozen for 5s!");
                break;
            case REVEAL_ONE:
                if (currentLevel.answerStart >= 0) {
                    hintIndex = currentLevel.answerStart;
                    state.log("💡 Revealed index " + hintIndex);
                }
                break;
            case EXTRA_LIFE:
                state.lives = Math.min(state.lives+1, 5);
                state.log("❤ Extra life!");
                break;
            case DOUBLE_SCORE:
                state.doubleScoreActive = true;
                state.log("✦ Next answer scores 2×!");
                break;
        }
        powerBtns[idx].setEnabled(powerCharges[idx] > 0);
        repaint();
    }

    // ── Animation tick ────────────────────────────────────────────
    @Override public void actionPerformed(ActionEvent e) {
        particles.update();
        if (shakeFrames > 0) { shakeFrames--; shakeAmt *= 0.85f; }
        if (resultAlpha < 255 && showResult) resultAlpha = Math.min(255, resultAlpha+18);
        if (!showResult) resultAlpha = Math.max(0, resultAlpha-12);
        repaint();
    }

    // ── Hit testing ───────────────────────────────────────────────
    private int blockAt(int mx, int my) {
        if (currentLevel == null) return -1;
        int n = currentLevel.array.length;
        for (int i=0; i<n; i++) {
            int bx = arrayOriginX + i*(blockSize+blockGap);
            if (mx >= bx && mx < bx+blockSize && my >= arrayOriginY && my < arrayOriginY+blockSize)
                return i;
        }
        return -1;
    }

    // ── Painting ──────────────────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g) {
        int W = getWidth(), H = getHeight();
        Graphics2D g2 = (Graphics2D)g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,       RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,  RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Shake offset
        int shakeX = (shakeFrames > 0) ? (int)(Math.sin(shakeFrames*1.3)*shakeAmt) : 0;
        g2.translate(shakeX, 0);

        // Background
        GradientPaint bg = new GradientPaint(0,0, new Color(255,245,180), 0,H, new Color(255,210,130));
        g2.setPaint(bg);
        g2.fillRect(0, 0, W, H);

        if (currentLevel == null) { g2.dispose(); return; }

        // ── HUD ────────────────────────────────────────────────────
        drawHUD(g2, W);

        // ── Challenge label ────────────────────────────────────────
        g2.setFont(Theme.fontBig(16));
        g2.setColor(new Color(80,40,0,200));
        String challengeStr = "Level " + currentLevel.levelNumber + ": " + currentLevel.challengeLabel
            + "  [" + currentLevel.difficulty.name() + "]";
        g2.drawString(challengeStr, (W - g2.getFontMetrics().stringWidth(challengeStr))/2, 90);

        // ── Instruction ────────────────────────────────────────────
        g2.setFont(Theme.fontItalic(13));
        g2.setColor(new Color(100,60,0,200));
        String instr = "Click & drag to select a subarray → Press ENTER or double-click to submit";
        g2.drawString(instr, (W - g2.getFontMetrics().stringWidth(instr))/2, 112);

        // ── Sum of selected display ────────────────────────────────
        drawSelectionSumBadge(g2, W);

        // ── Array Blocks ───────────────────────────────────────────
        drawArray(g2, W, H);

        // ── Power-up labels ────────────────────────────────────────
        drawPowerUpLabels(g2, W, H);

        // ── Event log ─────────────────────────────────────────────
        drawEventLog(g2, W, H);

        // ── Result overlay ─────────────────────────────────────────
        if (resultAlpha > 0) drawResultBanner(g2, W, H);

        // ── Particles ─────────────────────────────────────────────
        particles.draw(g2);

        g2.dispose();
    }

    private void drawHUD(Graphics2D g2, int W) {
        // HUD pill background
        int hudH = 60;
        g2.setColor(new Color(255,255,255,210));
        g2.fillRoundRect(10, 8, W-20, hudH, 20, 20);
        g2.setColor(new Color(200,160,0));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRoundRect(10, 8, W-20, hudH, 20, 20);

        // Score
        g2.setFont(Theme.fontBig(12)); g2.setColor(Theme.TEXT_MUTED);
        g2.drawString("SCORE", 28, 28);
        g2.setFont(Theme.fontBig(22)); g2.setColor(new Color(60,20,120));
        g2.drawString(String.valueOf(state.score), 28, 56);

        // Level
        g2.setFont(Theme.fontBig(12)); g2.setColor(Theme.TEXT_MUTED);
        int lvlLabelX = W/2 - 40;
        g2.drawString("LEVEL", lvlLabelX, 28);
        g2.setFont(Theme.fontBig(26)); g2.setColor(Theme.PURPLE);
        String lvlStr = String.valueOf(currentLevel.levelNumber);
        g2.drawString(lvlStr, lvlLabelX + (80-g2.getFontMetrics().stringWidth(lvlStr))/2, 58);

        // Timer
        Color timerColor = timeRemaining > 10 ? Theme.HUD_TIMER_OK
                         : timeRemaining > 5  ? Theme.HUD_TIMER_WARN
                         :                       Theme.HUD_TIMER_CRIT;
        int tX = W - 220;
        g2.setFont(Theme.fontBig(12)); g2.setColor(Theme.TEXT_MUTED);
        g2.drawString("TIME", tX, 28);
        g2.setFont(Theme.fontBig(28)); g2.setColor(timerColor);
        String timeStr = (state.freezeActive ? "❄ " : "") + timeRemaining + "s";
        g2.drawString(timeStr, tX, 58);

        // Lives (hearts)
        int hX = W - 100;
        g2.setFont(Theme.fontBig(12)); g2.setColor(Theme.TEXT_MUTED);
        g2.drawString("LIVES", hX, 28);
        g2.setFont(Theme.fontBig(16)); g2.setColor(Theme.HUD_HEART);
        StringBuilder hearts = new StringBuilder();
        for (int i=0; i<state.lives; i++) hearts.append("❤");
        for (int i=state.lives; i<3; i++) hearts.append("♡");
        g2.drawString(hearts.toString(), hX, 54);

        // Combo badge
        if (state.combo > 1) {
            g2.setColor(Theme.ORANGE);
            g2.fillRoundRect(W/2+60, 14, 90, 36, 14, 14);
            g2.setColor(Color.WHITE);
            g2.setFont(Theme.fontBig(14));
            g2.drawString(state.combo + "× COMBO", W/2+68, 36);
        }

        // 2× active indicator
        if (state.doubleScoreActive) {
            g2.setColor(Theme.YELLOW);
            g2.fillRoundRect(W/2+158, 14, 80, 36, 14, 14);
            g2.setColor(Theme.TEXT_DARK);
            g2.setFont(Theme.fontBig(13));
            g2.drawString("2× ON!", W/2+166, 36);
        }
    }

    private void drawSelectionSumBadge(Graphics2D g2, int W) {
        int[] arr = currentLevel.array;
        if (selStart >= 0 && selEnd >= 0 && selStart < arr.length && selEnd < arr.length) {
            int s = Math.min(selStart, selEnd), e2 = Math.max(selStart, selEnd);
            int sum = 0; for (int i=s; i<=e2; i++) sum += arr[i];
            String badge = "Selected [" + s + ".." + e2 + "]  Sum = " + sum;
            Color bc = sum==0 ? Theme.GREEN : new Color(100,80,0,220);
            g2.setFont(Theme.fontBig(14));
            g2.setColor(bc);
            int bw = g2.getFontMetrics().stringWidth(badge)+24;
            g2.setColor(sum==0 ? new Color(80,220,120,180) : new Color(255,240,180,200));
            g2.fillRoundRect((W-bw)/2, 120, bw, 30, 12, 12);
            g2.setColor(bc);
            g2.setFont(Theme.fontBig(14));
            g2.drawString(badge, (W-g2.getFontMetrics().stringWidth(badge))/2, 141);
        }
    }

    private void drawArray(Graphics2D g2, int W, int H) {
        int[] arr = currentLevel.array;
        int n = arr.length;

        // Compute block size to fit width
        blockSize = Math.min(74, (W - 80) / n - 10);
        blockGap  = Math.min(12, (W - 80 - n*blockSize) / Math.max(1, n-1));
        int totalW = n*blockSize + (n-1)*blockGap;
        arrayOriginX = (W - totalW) / 2;
        arrayOriginY = H/2 - blockSize/2 - 20;

        // Selection range underline
        if (selStart >= 0 && selEnd >= 0) {
            int s = Math.min(selStart, selEnd), e2 = Math.max(selStart, selEnd);
            int rx = arrayOriginX + s*(blockSize+blockGap) - 6;
            int rw = (e2-s+1)*(blockSize+blockGap) - blockGap + 12;
            g2.setColor(new Color(255,220,80,120));
            g2.fillRoundRect(rx, arrayOriginY-10, rw, blockSize+20, 20, 20);
        }

        // Draw each block
        for (int i=0; i<n; i++) {
            int bx = arrayOriginX + i*(blockSize+blockGap);
            int by = arrayOriginY;

            boolean inSel = selStart>=0 && selEnd>=0 && i>=Math.min(selStart,selEnd) && i<=Math.max(selStart,selEnd);
            boolean isHover   = (i == hoverIdx && !levelOver);
            boolean isHint    = (i == hintIndex);
            boolean isCorrect = showResult && currentLevel.answerStart>=0
                             && i>=currentLevel.answerStart && i<=currentLevel.answerEnd;

            Color fill, border;
            if (showResult && isCorrect) {
                fill = Theme.BLOCK_CORRECT; border = Theme.GREEN.darker();
            } else if (showResult && inSel && !isCorrect) {
                fill = Theme.BLOCK_WRONG;   border = Theme.RED.darker();
            } else if (isHint) {
                fill = Theme.BLOCK_HINT;    border = Theme.PINK.darker();
            } else if (inSel) {
                fill = Theme.BLOCK_SELECTED; border = Theme.ORANGE;
            } else if (isHover) {
                fill = Theme.BLOCK_HOVER;   border = new Color(220,180,0);
            } else {
                fill = Theme.BLOCK_DEFAULT; border = new Color(200,180,100);
            }

            // Shadow
            g2.setColor(new Color(0,0,0,30));
            g2.fillRoundRect(bx+4, by+6, blockSize, blockSize, 18, 18);

            // Block face
            g2.setColor(fill);
            g2.fillRoundRect(bx, by, blockSize, blockSize, 18, 18);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(3f));
            g2.drawRoundRect(bx, by, blockSize, blockSize, 18, 18);

            // Value
            g2.setFont(Theme.fontBig(blockSize > 55 ? 20 : 16));
            g2.setColor(Theme.TEXT_DARK);
            String val = String.valueOf(arr[i]);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(val, bx+(blockSize-fm.stringWidth(val))/2,
                               by+(blockSize+fm.getAscent()-fm.getDescent())/2 - 2);

            // Index label below
            g2.setFont(Theme.fontMed(11));
            g2.setColor(new Color(120,80,0,200));
            String idx = "["+i+"]";
            g2.drawString(idx, bx+(blockSize-g2.getFontMetrics().stringWidth(idx))/2, by+blockSize+16);
        }

        // Bracket showing confirmed answer after submission
        if (showResult && currentLevel.answerStart >= 0) {
            int s = currentLevel.answerStart, e2 = currentLevel.answerEnd;
            int x1 = arrayOriginX + s*(blockSize+blockGap) - 4;
            int x2 = arrayOriginX + e2*(blockSize+blockGap) + blockSize + 4;
            int by = arrayOriginY + blockSize + 22;
            g2.setColor(Theme.GREEN);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawLine(x1, by, x2, by);
            g2.drawLine(x1, by-6, x1, by);
            g2.drawLine(x2, by-6, x2, by);
            g2.setFont(Theme.fontBig(12));
            String lbl = "✓ Longest Zero-Sum [" + s + ".." + e2 + "] len=" + currentLevel.answerLength;
            int lw = g2.getFontMetrics().stringWidth(lbl);
            g2.setColor(new Color(0,180,80,230));
            g2.fillRoundRect((x1+x2)/2-lw/2-8, by+2, lw+16, 20, 8, 8);
            g2.setColor(Color.WHITE);
            g2.drawString(lbl, (x1+x2)/2-lw/2, by+16);
        } else if (showResult && currentLevel.answerStart < 0) {
            g2.setFont(Theme.fontBig(16));
            g2.setColor(new Color(60,160,60));
            String msg2 = "✓ Correct — No zero-sum subarray exists!";
            g2.drawString(msg2, (W-g2.getFontMetrics().stringWidth(msg2))/2, arrayOriginY+blockSize+38);
        }
    }

    private void drawPowerUpLabels(Graphics2D g2, int W, int H) {
        g2.setFont(Theme.fontBig(12));
        g2.setColor(new Color(100,60,0));
        String lbl = "⚡ Power-Ups:";
        g2.drawString(lbl, (W-g2.getFontMetrics().stringWidth(lbl))/2, H-120);
    }

    private void drawEventLog(Graphics2D g2, int W, int H) {
        int logX = 12, logY = 90;
        g2.setFont(Theme.fontMed(11));
        int shown = Math.min(state.eventLog.size(), 6);
        for (int i=0; i<shown; i++) {
            String line = state.eventLog.get(i);
            float alpha = 1f - i*0.15f;
            g2.setColor(new Color(60,30,0,(int)(alpha*200)));
            g2.drawString(line, logX, logY + i*18);
        }
    }

    private void drawResultBanner(Graphics2D g2, int W, int H) {
        int bh = 70, by = H/2 - 160;
        g2.setColor(new Color(resultColor.getRed(), resultColor.getGreen(), resultColor.getBlue(), Math.min(resultAlpha, 220)));
        g2.fillRoundRect(W/4, by, W/2, bh, 24, 24);
        g2.setColor(new Color(0,0,0, Math.min(resultAlpha,80)));
        g2.drawRoundRect(W/4, by, W/2, bh, 24, 24);
        g2.setFont(Theme.fontBig(16));
        g2.setColor(new Color(255,255,255,Math.min(resultAlpha,255)));
        FontMetrics fm = g2.getFontMetrics();
        // Truncate if too long
        String msg = resultMsg.length()>60 ? resultMsg.substring(0,57)+"..." : resultMsg;
        g2.drawString(msg, (W-fm.stringWidth(msg))/2, by+bh/2+fm.getAscent()/2-4);
    }

    private JButton makePowerBtn(String text, int idx) {
        Color bg = idx == -1 ? Theme.RED : Theme.PURPLE;
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean en = isEnabled();
                Color face = en ? bg : new Color(180,170,190);
                g2.setColor(face.darker());
                g2.fillRoundRect(0,4,getWidth(),getHeight()-4,14,14);
                g2.setColor(face);
                g2.fillRoundRect(0,0,getWidth(),getHeight()-4,14,14);
                g2.setFont(Theme.fontBig(12));
                g2.setColor(en ? Color.WHITE : new Color(120,120,120));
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

    public void stop() { gameTimer.stop(); animTimer.stop(); }
}
