package game;

import utils.ResourceLoader;
import java.awt.*;
import java.awt.image.BufferedImage;

public class Player {

    private int x, y;
    private int dx, dy;
    private final int speed = 4;
    private int width = 32, height = 32;

    private int lives = 3;
    private boolean firing = false;
    private final BulletPool bullets;
    private int fireCooldown = 0;

    private static BufferedImage sprite = ResourceLoader.loadImage("player.png");

    // powerups
    private boolean shielded = false;
    private int shieldTimer = 0;          // ~ 20s → 1200 frames

    private boolean laserActive = false;  // powerup1
    private int laserTimer = 0;           // ~ 30s → 1800 frames

    private boolean orbActive = false;    // powerup3
    private int orbTimer = 0;             // ~ 10s → 600 frames

    public Player(int x, int y, BulletPool bullets) {
        this.x = x;
        this.y = y;
        this.bullets = bullets;
    }

    public void reset(int nx, int ny) {
        this.x = nx;
        this.y = ny;

        dx = dy = 0;
        lives = 3;
        firing = false;

        shielded = false;
        laserActive = false;
        orbActive = false;

        shieldTimer = 0;
        laserTimer = 0;
        orbTimer = 0;
        fireCooldown = 0;
    }

    public void setDirection(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public void setFiring(boolean firing) {
        this.firing = firing;
    }

    // POWERUP2 – shield
    public void activateShield() {
        shielded = true;
        shieldTimer = 1200; // ~ 20s
    }

    // POWERUP1 – laser
    public void enableLaser() {
        laserActive = true;
        laserTimer = 1800;  // ~ 30s
    }

    // POWERUP3 – orbs
    public void enableOrb() {
        orbActive = true;
        orbTimer = 600;     // ~ 10s
    }

    public void update() {
        x += dx * speed;
        y += dy * speed;

        if (x < 0) x = 0;
        if (x + width > GamePanel.WIDTH) x = GamePanel.WIDTH - width;
        if (y < 0) y = 0;
        if (y + height > GamePanel.HEIGHT) y = GamePanel.HEIGHT - height;

        if (fireCooldown > 0) fireCooldown--;
        tryShoot();

        if (shielded) {
            shieldTimer--;
            if (shieldTimer <= 0) shielded = false;
        }

        if (laserActive) {
            laserTimer--;
            if (laserTimer <= 0) laserActive = false;
        }

        if (orbActive) {
            orbTimer--;
            if (orbTimer <= 0) orbActive = false;
        }
    }

    private void tryShoot() {
        if (!firing || fireCooldown > 0) return;

        if (orbActive) {
            shootOrbPattern();
            fireCooldown = 12; // slower rate
            return;
        }

        if (laserActive) {
            Bullet b = bullets.obtainBullet();
            if (b != null) {
                b.activate(getCenterX(), y, 0, -6, Bullet.Type.LASER);
            }
            fireCooldown = 10;
            return;
        }

        // normal shot
        Bullet b = bullets.obtainBullet();
        if (b != null) {
            b.activate(getCenterX(), y, 0, -8, Bullet.Type.NORMAL);
        }
        fireCooldown = 16; // slow default fire
    }

    // POWERUP3 – vertical orbs only
    private void shootOrbPattern() {
        Bullet center = bullets.obtainBullet();
        if (center != null) {
            center.activate(getCenterX(), y, 0, -5, Bullet.Type.ORB);
        }
    }

    public void draw(Graphics2D g) {
        if (sprite != null) {
            g.drawImage(sprite, x, y, width, height, null);
        } else {
            g.setColor(Color.CYAN);
            g.fillRect(x, y, width, height);
        }

        if (shielded) {
            g.setColor(new Color(255, 180, 0, 110)); // sun-like shield
            g.fillOval(x - 18, y - 18, width + 36, height + 36);
        }

        if (laserActive) {
            g.setColor(new Color(0, 255, 100, 80));
            g.fillOval(x - 10, y - 10, width + 20, height + 20);
        }

        if (orbActive) {
            g.setColor(new Color(180, 255, 180, 70));
            g.drawOval(x - 12, y - 12, width + 24, height + 24);
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public void takeDamage(int dmg) {
        if (shielded) {
            shielded = false;
            shieldTimer = 0;
            return;
        }
        lives -= Math.max(1, dmg);
    }

    public boolean isDead() {
        return lives <= 0;
    }

    public int getLives() { return lives; }
    public int getX() { return x; }
    public int getY() { return y; }
    public int getCenterX() { return x + width / 2; }
    public int getCenterY() { return y + height / 2; }
}
