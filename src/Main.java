import game.ZeroHunterGame;

import javax.swing.*;

/** Entry point for ZERO HUNTER — the Longest Zero-Sum Subarray Arcade Game. */
public class Main {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
            catch (Exception ignored) {}

            ZeroHunterGame game = new ZeroHunterGame();
            game.setVisible(true);
        });
    }
}
