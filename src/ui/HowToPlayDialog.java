package ui;

import util.Theme;

import javax.swing.*;
import java.awt.*;

/** Brief "How to Play" overlay dialog. */
public class HowToPlayDialog extends JDialog {

    public HowToPlayDialog(JFrame parent) {
        super(parent, "How To Play — Zero Hunter", true);
        setSize(560, 560);
        setLocationRelativeTo(parent);
        setResizable(false);

        JPanel content = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,new Color(255,248,200),0,getHeight(),new Color(220,200,255)));
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.dispose();
            }
        };
        content.setLayout(new BorderLayout(0,10));
        content.setBorder(BorderFactory.createEmptyBorder(20,30,20,30));

        JLabel title = new JLabel("🎮  How To Play Zero Hunter");
        title.setFont(Theme.fontBig(22));
        title.setForeground(Theme.PURPLE);
        content.add(title, BorderLayout.NORTH);

        String[] sections = {
            "🎯  GOAL",
            "Find the LONGEST contiguous subarray that adds up to exactly ZERO.\n"
            + "Example: [1, 2, -2, 4, -4]  →  select [2, -2, 4, -4]  (sum = 0, length = 4)",

            "🖱  CONTROLS",
            "• Click a block to start selection\n"
            + "• Click & drag to select a range of blocks\n"
            + "• The SUM of your selection is shown in real-time\n"
            + "• Press ENTER or double-click to submit your answer\n"
            + "• Click '🚫 No Zero Sum' if no subarray sums to 0",

            "⚡  POWER-UPS",
            "• ❄ Freeze Time  — pause the timer for 5 seconds\n"
            + "• 💡 Reveal One  — highlights the start of the correct answer\n"
            + "• ❤ Extra Life  — gain one additional life\n"
            + "• ✦ 2× Score    — your next correct answer scores double",

            "🏆  SCORING",
            "• Base points per level + combo multiplier (up to 5×)\n"
            + "• Time bonus: 10 pts per second remaining\n"
            + "• Finding the LONGEST subarray earns a 50% bonus!\n"
            + "• Wrong answer = lose one ❤. Reach 0 lives = Game Over."
        };

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        for (int i=0; i<sections.length; i+=2) {
            JLabel head = new JLabel(sections[i]);
            head.setFont(Theme.fontBig(15));
            head.setForeground(Theme.PURPLE);
            head.setBorder(BorderFactory.createEmptyBorder(10,0,2,0));
            list.add(head);

            JTextArea body = new JTextArea(sections[i+1]);
            body.setEditable(false); body.setOpaque(false);
            body.setFont(Theme.fontMed(13));
            body.setForeground(Theme.TEXT_DARK);
            body.setLineWrap(true); body.setWrapStyleWord(true);
            body.setBorder(BorderFactory.createEmptyBorder(0,8,0,0));
            list.add(body);
        }

        JScrollPane scroll = new JScrollPane(list);
        scroll.setOpaque(false); scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        content.add(scroll, BorderLayout.CENTER);

        JButton close = new JButton("Got it! Let's Play ▶") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.YELLOW.darker());
                g2.fillRoundRect(0,4,getWidth(),getHeight()-4,16,16);
                g2.setColor(Theme.YELLOW);
                g2.fillRoundRect(0,0,getWidth(),getHeight()-4,16,16);
                g2.setFont(Theme.fontBig(16));
                g2.setColor(Theme.TEXT_DARK);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2-3);
                g2.dispose();
            }
        };
        close.setOpaque(false); close.setContentAreaFilled(false);
        close.setBorderPainted(false); close.setFocusPainted(false);
        close.setCursor(new Cursor(Cursor.HAND_CURSOR));
        close.setPreferredSize(new Dimension(220,48));
        close.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setOpaque(false);
        btnPanel.add(close);
        content.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(content);
    }
}
