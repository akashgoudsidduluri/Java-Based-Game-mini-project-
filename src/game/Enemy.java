package game;

import utils.ResourceLoader;
import java.awt.*;
import java.awt.image.BufferedImage;

public class Enemy {

    public enum Variant { STANDARD, FAST, HEAVY, AGGRESSIVE, STEALTH }

    // ----------------------------------------------------------
    // BASIC FIELDS
    // ----------------------------------------------------------
    protected int x, y;
    protected int width = 32, height = 28;
    protected int dx = 0, dy = 1;

    protected int health = 1;
    protected int pointValue = 100;

    protected boolean destroyed = false;

    protected int baseY;
    protected int swayCounter = 0;
    protected int oscillationCounter = 0;

    protected Variant variant = Variant.STANDARD;
    protected Color tintColor = Color.WHITE;

    protected BulletPool bulletPool;

    // SHOOT CONTROL
    private int shootCooldown;       // internal cooldown timer
    private boolean wantsToShoot = false;

    protected static BufferedImage sprite = ResourceLoader.loadImage("enemy.png");

    // ----------------------------------------------------------
    // CONSTRUCTOR
    // ----------------------------------------------------------
    public Enemy(int x, int y, BulletPool bulletPool) {
        this.x = x;
        this.y = y;
        this.baseY = y;
        this.bulletPool = bulletPool;

        // 30–90 frame cooldown (random)
        this.shootCooldown = (int)(Math.random() * 60 + 30);
    }

    // ----------------------------------------------------------
    // VARIANT + COLOR
    // ----------------------------------------------------------
    public void setVariant(Variant v) {
        this.variant = v;
        applyVariantDefaults();
    }

    public void setColor(Color c) {
        this.tintColor = c;
    }

    private void applyVariantDefaults() {
        switch (variant) {
            case FAST:
                this.health = 1;
                this.pointValue = 150;
                this.width = 28;
                this.height = 24;
                break;

            case HEAVY:
                this.health = 3;
                this.pointValue = 300;
                this.width = 40;
                this.height = 32;
                break;

            case AGGRESSIVE:
                this.health = 1;
                this.pointValue = 200;
                this.shootCooldown = (int)(Math.random() * 30 + 15);
                break;

            case STEALTH:
                this.health = 2;
                this.pointValue = 250;
                this.width = 28;
                this.height = 26;
                break;

            default: // STANDARD
                this.health = 1;
                this.pointValue = 100;
                this.width = 32;
                this.height = 28;
        }
    }

    // ----------------------------------------------------------
    // UPDATE
    // ----------------------------------------------------------
    public void update() {
        if (destroyed) return;

        swayCounter++;
        oscillationCounter++;

        // Movement based on variant
        switch (variant) {
            case FAST:
                dy = 2;
                dx = (int)(Math.sin(swayCounter * 0.08) * 3);
                break;

            case HEAVY:
                dy = 1;
                dx = (int)(Math.sin(swayCounter * 0.04) * 1);
                break;

            case AGGRESSIVE:
                dy = 1;
                dx = (int)(Math.sin(swayCounter * 0.07) * 2);
                break;

            case STEALTH:
                dy = 1;
                dx = (int)(Math.sin(swayCounter * 0.05) * 2);
                break;

            default:
                dy = 1;
                dx = (int)(Math.sin(swayCounter * 0.06) * 2);
        }

        // horizontal sway
        x += dx;

        // vertical oscillation
        y = baseY + (int)(Math.sin(oscillationCounter * 0.03) * 3);

        // off-screen = destroy
        if (y > GamePanel.HEIGHT + 50) {
            destroyed = true;
        }

        // SHOOT LOGIC
        shootCooldown--;
        if (shootCooldown <= 0) {
            wantsToShoot = true;
        }
    }

    // ----------------------------------------------------------
    // SHOOT — public so EnemyManager can call it
    // ----------------------------------------------------------
    public void shoot() {
        if (destroyed || bulletPool == null) return;

        Bullet b = bulletPool.obtainBullet();
        if (b != null) {
            b.activate(x + width / 2, y + height, 0, 3, Bullet.Type.ENEMY);
        }

        // Reset cooldown depending on variant
        shootCooldown = (variant == Variant.AGGRESSIVE)
                ? (int)(Math.random() * 35 + 15)
                : (int)(Math.random() * 75 + 45);

        wantsToShoot = false;
    }

    // ----------------------------------------------------------
    // DELAY SHOOT (used when too many enemies shoot)
    // ----------------------------------------------------------
    public void delayShoot() {
        shootCooldown = 20 + (int)(Math.random() * 20);
        wantsToShoot = false;
    }

    // ----------------------------------------------------------
    // ACCESS FOR ENEMYMANAGER
    // ----------------------------------------------------------
    public boolean isReadyToShoot() {
        return wantsToShoot;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    // ----------------------------------------------------------
    // DAMAGE & DESTROY
    // ----------------------------------------------------------
    public void takeDamage(int dmg) {
        health -= dmg;
        if (health <= 0) destroy();
    }

    public void destroy() {
        destroyed = true;
    }

    // ----------------------------------------------------------
    // DRAWING
    // ----------------------------------------------------------
    public void draw(Graphics2D g) {
        if (destroyed) return;

        if (sprite != null) {
            g.drawImage(sprite, x, y, width, height, null);
        } else {
            g.setColor(tintColor);
            g.fillRect(x, y, width, height);
            g.setColor(Color.WHITE);
            g.drawRect(x, y, width, height);
        }

        if (variant == Variant.HEAVY) {
            drawHealthBar(g);
        }

        drawVariantIndicator(g);
    }

    private void drawHealthBar(Graphics2D g) {
        g.setColor(Color.RED);
        g.fillRect(x, y - 8, (int)(width * (health / 3.0)), 4);
        g.setColor(Color.WHITE);
        g.drawRect(x, y - 8, width, 4);
    }

    private void drawVariantIndicator(Graphics2D g) {
        switch (variant) {
            case FAST:
                g.setColor(new Color(0, 150, 255));
                g.fillOval(x + 2, y + 2, 6, 6);
                break;

            case HEAVY:
                g.setColor(new Color(255, 150, 0));
                g.fillRect(x + width/2 - 4, y + 4, 8, 8);
                break;

            case AGGRESSIVE:
                g.setColor(new Color(255, 50, 50));
                g.fillPolygon(
                        new int[]{x + width / 2, x + 2, x + width - 2},
                        new int[]{y + 2, y + 12, y + 12},
                        3
                );
                break;

            case STEALTH:
                g.setColor(new Color(150, 150, 200));
                g.drawOval(x + 2, y + 2, width - 4, height - 4);
                break;
        }
    }

    // ----------------------------------------------------------
    // BOUNDS
    // ----------------------------------------------------------
    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public int getPointValue() { return pointValue; }
    public int getCenterX() { return x + width / 2; }
    public int getCenterY() { return y + height / 2; }
}
