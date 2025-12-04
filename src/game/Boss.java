package game;

import java.awt.*;
import java.awt.image.BufferedImage;
import utils.ResourceLoader;

public class Boss extends Enemy {

    private final BulletPool bullets;

    private double moveTime = 0;
    private int dashCooldown = 120;
    private boolean dashing = false;
    private int dashDir = 1;

    private int patternIndex = 0;
    private int shootCooldown = 0;
    private int patternTimer = 0;

    private int maxHealth;

    private static BufferedImage sprite = ResourceLoader.loadImage("boss.png");

    public Boss(int x, int y, BulletPool pool) {
        super(x, y, pool);

        this.bullets = pool;

        this.width = 240;
        this.height = 140;

        this.health = 1000;
        this.maxHealth = health;

        this.pointValue = 5000;
    }

    @Override
    public void update() {
        if (destroyed) return;
        movePattern();
        attackPattern();
    }

    private void movePattern() {
        moveTime += 0.03;

        if (!dashing) {
            x = (int)(GamePanel.WIDTH / 2 + Math.sin(moveTime) * 140) - width / 2;
            y = 60 + (int)(Math.cos(moveTime * 0.7) * 25);
        }

        if (--dashCooldown <= 0 && !dashing) {
            dashing = true;
            dashDir = Math.random() < 0.5 ? -1 : 1;
            dashCooldown = 200 + (int)(Math.random() * 120);
        }

        if (dashing) {
            x += 12 * dashDir;
            if (x < 20 || x > GamePanel.WIDTH - width - 20) {
                dashing = false;
            }
        }
    }

    private void attackPattern() {
        if (shootCooldown > 0) {
            shootCooldown--;
            return;
        }

        switch (patternIndex) {
            case 0: spiralHell();   break;
            case 1: lightningFork(); break;
            case 2: meteorFall();   break;
            case 3: sweepSpray();   break;
            case 4: enrageBurst();  break;
        }

        shootCooldown = 40;  // global fire rate
        patternTimer++;

        if (patternTimer > 10) {
            patternTimer = 0;
            patternIndex = (patternIndex + 1) % 5;
        }
    }

    // Pattern 0: spiral bullets
    private double spiralAngle = 0;

    private void spiralHell() {
        spiralAngle += 0.25;

        for (int dir = -1; dir <= 1; dir += 2) {
            double angle = spiralAngle * dir;

            int vx = (int)(Math.cos(angle) * 3);
            int vy = (int)(Math.sin(angle) * 3);

            Bullet b = bullets.obtainBullet();
            if (b != null) {
                b.activate(getCenterX(), getCenterY(), vx, vy, Bullet.Type.ENEMY);
            }
        }
    }

    // Pattern 1: forked V-shape
    private void lightningFork() {
        int px = getCenterX();
        int py = getCenterY() + 40;

        int[][] dirs = {
                { 0, 6 },
                { 2, 6 },
                { -2, 6 },
                { 4, 6 },
                { -4, 6 }
        };

        for (int[] d : dirs) {
            Bullet b = bullets.obtainBullet();
            if (b != null) {
                b.activate(px, py, d[0], d[1], Bullet.Type.ENEMY);
            }
        }
    }

    // Pattern 2: slow falling bullets (meteors)
    private void meteorFall() {
        for (int i = 0; i < 3; i++) {
            int rx = 40 + (int)(Math.random() * (GamePanel.WIDTH - 80));
            Bullet b = bullets.obtainBullet();
            if (b != null) {
                b.activate(rx, y + height, 0, 2, Bullet.Type.ENEMY);
            }
        }
    }

    // Pattern 3: horizontal sweeping walls
    private boolean sweepRight = true;

    private void sweepSpray() {
        int px = sweepRight ? x + width : x;

        for (int i = 0; i < 9; i++) {
            Bullet b = bullets.obtainBullet();
            if (b != null) {
                int vx = sweepRight ? 3 : -3;
                b.activate(px, y + 20 + i * 6, vx, 5, Bullet.Type.ENEMY);
            }
        }

        sweepRight = !sweepRight;
    }

    // Pattern 4: circular burst
    private void enrageBurst() {
        int count = 50;
        for (int i = 0; i < count; i++) {
            double ang = (2 * Math.PI / count) * i + (Math.random() * 0.35 - 0.15);
            int vx = (int)(Math.cos(ang) * 4);
            int vy = (int)(Math.sin(ang) * 4);

            Bullet b = bullets.obtainBullet();
            if (b != null) {
                b.activate(getCenterX(), getCenterY(), vx, vy, Bullet.Type.ENEMY);
            }
        }
    }

    @Override
    public void draw(Graphics2D g) {
        if (destroyed) return;

        if (sprite != null) {
            g.drawImage(sprite, x, y, width, height, null);
        } else {
            g.setColor(Color.GREEN);
            g.fillRect(x, y, width, height);
        }

        // HP bar
        g.setColor(Color.BLACK);
        g.fillRect(x, y - 10, width, 7);

        int bar = (int)(width * (health / (double)maxHealth));
        g.setColor(Color.RED);
        g.fillRect(x, y - 10, bar, 7);
    }
}
