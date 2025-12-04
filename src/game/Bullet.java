package game;

import java.awt.*;

public class Bullet {

    public enum Type {
        NORMAL,   // default green laser
        LASER,    // power-up-1 strong beam
        ORB,      // power-up-3 energy ball (piercing)
        ENEMY     // enemy bullet
    }

    private int x, y;
    private int dx, dy;
    private boolean active = false;

    private Type type = Type.NORMAL;

    // hitbox only
    private int width = 6;
    private int height = 18;

    public Bullet() {}

    public void activate(int x, int y, int dx, int dy, Type type) {
        this.x = x;
        this.y = y;
        this.dx = dx;
        this.dy = dy;
        this.type = type;
        this.active = true;

        switch (type) {
            case NORMAL:
                width = 4;
                height = 14;
                break;
            case LASER:
                width = 5;
                height = 28;
                break;
            case ORB:
                width = 26;
                height = 26;
                break;
            case ENEMY:
                width = 6;
                height = 10;
                break;
        }
    }

    public void deactivate() {
        active = false;
    }

    public boolean isActive() { return active; }
    public int getDy() { return dy; }
    public Type getType() { return type; }

    public void update() {
        if (!active) return;

        x += dx;
        y += dy;

        if (y < -50 || y > GamePanel.HEIGHT + 50 || x < -50 || x > GamePanel.WIDTH + 50) {
            active = false;
        }
    }

    public void draw(Graphics2D g) {
        if (!active) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        switch (type) {

            // NORMAL – thin green beam
            case NORMAL: {
                int laserHeight = height;

                g2.setColor(new Color(0, 255, 80, 120));
                g2.setStroke(new BasicStroke(6f));
                g2.drawLine(x, y, x, y - laserHeight);

                g2.setColor(new Color(0, 255, 0));
                g2.setStroke(new BasicStroke(3f));
                g2.drawLine(x, y, x, y - laserHeight);
                break;
            }

            // LASER – “braided” green beam
            case LASER: {
                double t2 = (y / 600.0);
                int amp = 5;
                int len = 18;

                g2.setColor(new Color(120, 255, 120, 220));
                for (int i = 0; i < len; i++) {
                    int off = (int)(Math.sin(t2 + i * 0.35) * amp);
                    g2.fillOval(x + off - 2, y - i * 4, 5, 5);
                }

                g2.setColor(new Color(60, 220, 60, 200));
                for (int i = 0; i < len; i++) {
                    int off = (int)(Math.cos(t2 + i * 0.35) * amp);
                    g2.fillOval(x + off + 2, y - i * 4, 5, 5);
                }

                g2.setColor(new Color(255, 255, 255, 180));
                g2.fillOval(x - 2, y - len * 4, 4, 10);
                break;
            }

            // ORB – glowing ball
            case ORB: {
                g2.setColor(new Color(120, 255, 120, 80));
                g2.fillOval(x - 18, y - 18, 36, 36);

                g2.setColor(new Color(180, 255, 180, 160));
                g2.fillOval(x - 12, y - 12, 24, 24);

                g2.setColor(new Color(255, 255, 255, 255));
                g2.fillOval(x - 6, y - 6, 12, 12);
                break;
            }

            // ENEMY bullet
            case ENEMY:
    // soft outer glow
    g2.setColor(new Color(255, 80, 80, 120));
    g2.fillOval(x - 6, y - 6, 12, 12);

    // mid glow
    g2.setColor(new Color(255, 50, 50, 200));
    g2.fillOval(x - 4, y - 4, 8, 8);

    // bright red core
    g2.setColor(new Color(255, 0, 0));
    g2.fillOval(x - 2, y - 2, 4, 4);
    break;
        }

        g2.dispose();
    }

    public Rectangle getBounds() {
        return new Rectangle(x - width / 2, y - height / 2, width, height);
    }
}
