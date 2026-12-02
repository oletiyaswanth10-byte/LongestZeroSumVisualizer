package util;

import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Manages floating particle effects: confetti bursts, star pops, and
 * floating "+score" labels. Call update() on every game tick, draw() in paintComponent.
 */
public class ParticleSystem {

    private static final Random RNG = new Random();

    private static class Particle {
        float x, y, vx, vy, life, maxLife, size;
        Color color;
        String text;   // null for shape particles
        boolean isText;

        Particle(float x, float y, float vx, float vy, float life, float size, Color c) {
            this.x=x; this.y=y; this.vx=vx; this.vy=vy;
            this.life=life; this.maxLife=life; this.size=size; this.color=c;
        }
        static Particle text(float x, float y, String txt, Color c) {
            Particle p = new Particle(x, y, RNG.nextFloat()*2-1, -2.5f, 60, 0, c);
            p.text=txt; p.isText=true; return p;
        }
    }

    private final List<Particle> particles = new ArrayList<>();

    public void burstConfetti(int cx, int cy, int count) {
        Color[] palette = {Theme.YELLOW, Theme.ORANGE, Theme.GREEN, Theme.BLUE, Theme.PINK, Theme.PURPLE};
        for (int i=0; i<count; i++) {
            float angle = (float)(Math.random() * Math.PI * 2);
            float speed = 3f + RNG.nextFloat() * 7f;
            particles.add(new Particle(cx, cy,
                (float)Math.cos(angle)*speed,
                (float)Math.sin(angle)*speed - 4f,
                50 + RNG.nextInt(30),
                6 + RNG.nextFloat()*8,
                palette[RNG.nextInt(palette.length)]));
        }
    }

    public void burstWrong(int cx, int cy) {
        for (int i=0; i<12; i++) {
            float angle = (float)(Math.random() * Math.PI * 2);
            float speed = 2f + RNG.nextFloat() * 4f;
            particles.add(new Particle(cx, cy,
                (float)Math.cos(angle)*speed,
                (float)Math.sin(angle)*speed - 2f,
                30 + RNG.nextInt(20), 7, Theme.RED));
        }
    }

    public void floatScore(int cx, int cy, String text, Color color) {
        particles.add(Particle.text(cx, cy, text, color));
    }

    public void update() {
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.x  += p.vx;
            p.y  += p.vy;
            p.vy += 0.18f;  // gravity
            p.life--;
            if (p.life <= 0) it.remove();
        }
    }

    public void draw(Graphics2D g2) {
        for (Particle p : particles) {
            float alpha = p.life / p.maxLife;
            Color c = new Color(p.color.getRed(), p.color.getGreen(), p.color.getBlue(),
                                (int)(alpha*255));
            g2.setColor(c);
            if (p.isText) {
                g2.setFont(Theme.fontBig(16));
                g2.drawString(p.text, (int)p.x, (int)p.y);
            } else {
                g2.fillOval((int)(p.x - p.size/2), (int)(p.y - p.size/2),
                            (int)p.size, (int)p.size);
            }
        }
    }

    public boolean hasParticles() { return !particles.isEmpty(); }
}
