package game;

import java.awt.*;
import java.awt.geom.Ellipse2D;

public class Explosion {
    private final int x;
    private final int y;
    private int life;
    private final int maxLife;
    private final float maxRadius;
    private boolean finished;

    public Explosion(int x, int y, int maxLife, float maxRadius) {
        this.x = x;
        this.y = y;
        this.maxLife = Math.max(1, maxLife);
        this.maxRadius = Math.max(1f, maxRadius);
        this.life = 0;
        this.finished = false;
    }

    public Explosion(int x, int y) {
        this(x, y, 30, 40f);
    }

    public void update() {
        if (finished) return;
        life++;
        if (life >= maxLife) finished = true;
    }

    public void draw(Graphics2D g) {
        if (finished) return;
        float progress = (float) life / (float) maxLife;
        float radius = progress * maxRadius;
        float alpha = 1f - progress;

        Composite oldComp = g.getComposite();
        Color oldColor = g.getColor();

        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
        g.setColor(new Color(1f, 0.6f, 0f, 1f));
        Shape circle = new Ellipse2D.Float(x - radius, y - radius, radius * 2, radius * 2);
        g.fill(circle);

        float coreRadius = Math.max(1f, radius * 0.4f);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha * 1.2f))));
        g.setColor(new Color(1f, 1f, 1f, 1f));
        Shape core = new Ellipse2D.Float(x - coreRadius, y - coreRadius, coreRadius * 2, coreRadius * 2);
        g.fill(core);

        g.setColor(oldColor);
        g.setComposite(oldComp);
    }

    public boolean isFinished() { return finished; }
    public int getX() { return x; }
    public int getY() { return y; }
}