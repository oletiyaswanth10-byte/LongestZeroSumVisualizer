package engine;

import java.util.*;

/**
 * Core game engine: level generation, answer validation,
 * scoring, power-ups, lives, and difficulty scaling.
 */
public class GameEngine {

    // ── Difficulty ────────────────────────────────────────────────
    public enum Difficulty { EASY, MEDIUM, HARD, INSANE }

    // ── Power-up types ────────────────────────────────────────────
    public enum PowerUp {
        FREEZE_TIME("❄ Freeze Time", "Stops the timer for 5 seconds!"),
        REVEAL_ONE ("💡 Reveal One",  "Highlights one correct block!"),
        EXTRA_LIFE ("❤ Extra Life",   "Gain one extra life!"),
        DOUBLE_SCORE("✦ 2× Score",   "Next correct answer scores double!");

        public final String label, description;
        PowerUp(String label, String description) {
            this.label = label; this.description = description;
        }
    }

    // ── Level data ────────────────────────────────────────────────
    public static class Level {
        public final int    levelNumber;
        public final int[]  array;
        public final int    answerStart;   // inclusive
        public final int    answerEnd;     // inclusive
        public final int    answerLength;
        public final int    timeLimitSec;
        public final int    pointsBase;
        public final Difficulty difficulty;
        public final String challengeLabel;

        Level(int lvl, int[] arr, int start, int end,
              int secs, int pts, Difficulty diff, String label) {
            this.levelNumber   = lvl;
            this.array         = arr;
            this.answerStart   = start;
            this.answerEnd     = end;
            this.answerLength  = (start >= 0) ? end - start + 1 : 0;
            this.timeLimitSec  = secs;
            this.pointsBase    = pts;
            this.difficulty    = diff;
            this.challengeLabel = label;
        }
    }

    // ── Game state ────────────────────────────────────────────────
    public static class GameState {
        public int  score        = 0;
        public int  lives        = 3;
        public int  level        = 1;
        public int  combo        = 0;
        public int  maxCombo     = 0;
        public int  levelsWon    = 0;
        public boolean doubleScoreActive = false;
        public boolean freezeActive      = false;
        public long freezeEndTime        = 0;
        public final List<String> eventLog = new ArrayList<>();

        public void log(String msg) { eventLog.add(0, msg); if (eventLog.size() > 12) eventLog.remove(eventLog.size()-1); }
    }

    // ── Validation result ─────────────────────────────────────────
    public static class ValidationResult {
        public final boolean correct;
        public final int     pointsAwarded;
        public final String  feedback;
        public final int     correctStart, correctEnd;
        ValidationResult(boolean c, int pts, String fb, int s, int e) {
            correct=c; pointsAwarded=pts; feedback=fb; correctStart=s; correctEnd=e;
        }
    }

    // ── Predefined level pool ─────────────────────────────────────
    private static final Level[] LEVEL_POOL = {
        make(1,  new int[]{1,2,-2,4,-4},          1, 4,  30, 100, Difficulty.EASY,   "Classic Warm-Up"),
        make(2,  new int[]{0,0,0},                 0, 2,  25, 150, Difficulty.EASY,   "Triple Zero"),
        make(3,  new int[]{3,-1,-2},               0, 2,  25, 150, Difficulty.EASY,   "Full Sum Zero"),
        make(4,  new int[]{15,-2,2,-8,1,7,10,23},  1, 5,  22, 200, Difficulty.MEDIUM, "Needle in Haystack"),
        make(5,  new int[]{1,2,3,4},              -1,-1,  20, 200, Difficulty.MEDIUM, "No Zero Sum!"),
        make(6,  new int[]{-3,1,2,-4,3,1,-2,4,-1,-1}, 0, 9, 20, 250, Difficulty.MEDIUM,"Full Span"),
        make(7,  new int[]{6,3,-1,-3,4,-2,2,4,6,-12,-7}, 2, 9, 18, 300, Difficulty.HARD,"Deep Dive"),
        make(8,  new int[]{1,-1,1,-1,1,-1,1,-1},   0, 7,  18, 300, Difficulty.HARD,   "Alternating Madness"),
        make(9,  new int[]{5,0,-5,10,-10,3,-3,0},  0, 7,  15, 400, Difficulty.HARD,   "Multi-Zero Field"),
        make(10, new int[]{2,-2,2,-2,2,-2,0,2,-2}, 0, 8,  12, 500, Difficulty.INSANE, "INSANE Mode"),
    };

    private static Level make(int lvl, int[] arr, int s, int e,
                               int secs, int pts, Difficulty d, String label) {
        return new Level(lvl, arr, s, e, secs, pts, d, label);
    }

    private final Random random = new Random();

    // ── Public API ────────────────────────────────────────────────

    public Level getLevel(int levelNumber) {
        int idx = Math.min(levelNumber - 1, LEVEL_POOL.length - 1);
        if (levelNumber > LEVEL_POOL.length) {
            // Generate a random hard level beyond pool
            return generateRandom(levelNumber);
        }
        return LEVEL_POOL[idx];
    }

    public int totalLevels() { return LEVEL_POOL.length; }

    /**
     * Validate a player's selection [selStart..selEnd] against the level answer.
     * Also handles "No zero-sum" submissions (selStart == -1).
     */
    public ValidationResult validate(Level level, int selStart, int selEnd, GameState state) {
        boolean noZeroExists = (level.answerStart < 0);
        boolean playerSaysNone = (selStart < 0);

        if (noZeroExists && playerSaysNone) {
            // Correct "No zero sum" call
            return award(level, state, true, "Perfect! No zero-sum subarray exists! 🎯");
        }
        if (noZeroExists && !playerSaysNone) {
            return award(level, state, false, "Wrong! No zero-sum subarray exists in this array.");
        }
        if (!noZeroExists && playerSaysNone) {
            return award(level, state, false,
                "Wrong! A zero-sum subarray DOES exist: [" + level.answerStart + ".." + level.answerEnd + "]");
        }

        // Both expect a range — check if the selection is a valid zero-sum subarray
        // (not necessarily the longest — any valid zero-sum subarray gets points,
        // but only the longest gets bonus)
        int[] arr = level.array;
        int sum = 0;
        for (int i = selStart; i <= selEnd; i++) sum += arr[i];

        if (sum != 0) {
            return award(level, state, false,
                "That subarray sums to " + sum + ", not 0! Try again.");
        }

        boolean isLongest = (selStart == level.answerStart && selEnd == level.answerEnd);
        int len = selEnd - selStart + 1;
        int bonus = isLongest ? (int)(level.pointsBase * 0.5) : 0;

        String msg = isLongest
            ? "PERFECT! Longest zero-sum subarray [" + selStart + ".." + selEnd + "] 🏆"
            : "Correct! Found a zero-sum subarray (+" + bonus + " bonus for longest)!";

        return awardWithBonus(level, state, true, msg, bonus);
    }

    private ValidationResult award(Level level, GameState state, boolean correct, String msg) {
        return awardWithBonus(level, state, correct, msg, 0);
    }

    private ValidationResult awardWithBonus(Level level, GameState state,
                                             boolean correct, String msg, int bonus) {
        int pts = 0;
        if (correct) {
            state.combo++;
            state.maxCombo = Math.max(state.maxCombo, state.combo);
            int comboMult = Math.min(state.combo, 5);
            pts = (level.pointsBase + bonus) * comboMult;
            if (state.doubleScoreActive) { pts *= 2; state.doubleScoreActive = false; }
            state.score += pts;
            state.levelsWon++;
            state.log("✅ +" + pts + " pts  " + msg);
        } else {
            state.combo = 0;
            state.lives--;
            state.log("❌ " + msg);
        }
        return new ValidationResult(correct, pts, msg, level.answerStart, level.answerEnd);
    }

    public PowerUp randomPowerUp() {
        PowerUp[] vals = PowerUp.values();
        return vals[random.nextInt(vals.length)];
    }

    /** Compute time bonus points (remaining seconds × 10) */
    public int timeBonus(int remainingSec) { return remainingSec * 10; }

    // ── Random level generator (for levels beyond pool) ──────────
    private Level generateRandom(int levelNumber) {
        int size = 8 + random.nextInt(5);
        int[] arr = new int[size];
        // Build guaranteed zero-sum segment
        int zLen = 3 + random.nextInt(4);
        int zStart = random.nextInt(size - zLen);
        int psum = 0;
        for (int i = 0; i < size; i++) {
            if (i >= zStart && i < zStart + zLen - 1) {
                int v = random.nextInt(19) - 9; arr[i] = (v==0)?2:v; psum += arr[i];
            } else if (i == zStart + zLen - 1) {
                arr[i] = -psum;
            } else {
                int v = random.nextInt(21) - 10; arr[i] = (v==0)?3:v;
            }
        }
        // Find actual longest zero-sum for answer
        int[] ans = longestZeroSum(arr);
        return make(levelNumber, arr, ans[0], ans[1], 12, 600, Difficulty.INSANE, "Random Chaos!");
    }

    private int[] longestZeroSum(int[] arr) {
        Map<Integer,Integer> map = new HashMap<>();
        int sum=0, maxLen=0, start=-1, end=-1;
        for (int i=0;i<arr.length;i++) {
            sum += arr[i];
            if (sum==0 && i+1>maxLen) { maxLen=i+1; start=0; end=i; }
            else if (map.containsKey(sum)) {
                int len=i-map.get(sum);
                if (len>maxLen) { maxLen=len; start=map.get(sum)+1; end=i; }
            } else { map.put(sum,i); }
        }
        return new int[]{start, end};
    }
}
