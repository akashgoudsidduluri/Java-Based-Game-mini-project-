package game;

import utils.ScoreManager;
import utils.SoundManager;
import utils.ResourceLoader;

import javax.swing.Timer;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    public static final int WIDTH = 480;
    public static final int HEIGHT = 640;

    private final Timer timer;
    private final Player player;
    private final BulletPool bulletPool;
    private final List<Enemy> enemies = new ArrayList<>();
    private final EnemyManager enemyManager;
    private final List<Explosion> explosions = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();

    private boolean left, right, up, down;
    private boolean paused = false;
    private boolean gameOver = false;
    private boolean gameWon = false;     // <--- NEW
    private int score = 0;
    private int wave = 1;

    private final ScoreManager scoreManager;
    private final SoundManager soundManager;

    private BufferedImage background = ResourceLoader.loadImage("background.png");
    private int bgY = 0;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.black);
        setFocusable(true);
        requestFocus();
        addKeyListener(this);

        bulletPool = new BulletPool(100);
        player = new Player(WIDTH / 2 - 16, HEIGHT - 80, bulletPool);
        enemyManager = new EnemyManager(enemies, WIDTH, HEIGHT, bulletPool);

        timer = new Timer(16, this); // ~60 FPS

        scoreManager = new ScoreManager();
        soundManager = new SoundManager();
    }

    public void startGame() {
        enemyManager.startWave(wave);
        timer.start();
    }

    public void restartGame() {
        score = 0;
        wave = 1;
        gameOver = false;
        gameWon = false;
        paused = false;

        player.reset(WIDTH / 2 - 16, HEIGHT - 80);

        enemies.clear();
        explosions.clear();
        powerUps.clear();
        bulletPool.resetAll();

        enemyManager.startWave(wave);
        timer.start();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (paused || gameOver || gameWon) {
            repaint();
            return;
        }

        updateInput();
        player.update();
        bulletPool.updateAll();
        enemyManager.updateAll();
        updateEnemies();
        updatePowerUps();
        updateExplosions();
        checkCollisions();
        repaint();
    }

    private void updateInput() {
        int dx = 0, dy = 0;
        if (left) dx -= 1;
        if (right) dx += 1;
        if (up) dy -= 1;
        if (down) dy += 1;

        player.setDirection(dx, dy);

        // AUTO FIRE ALWAYS ON
        player.setFiring(true);
    }

    private void updateEnemies() {
        boolean allDestroyed = true;
        boolean bossPresent = false;

        for (Enemy en : enemies) {
            if (en instanceof Boss && !en.isDestroyed()) bossPresent = true;
            if (!en.isDestroyed()) allDestroyed = false;
        }

        // Boss defeated → WIN
        if (bossPresent && allDestroyed) {
            gameWon = true;
            timer.stop();
            return;
        }

        // Normal waves → go next
        if (allDestroyed && !enemies.isEmpty()) {
            enemies.clear();
            wave++;
            enemyManager.startWave(wave);
        }
    }

    private void updatePowerUps() {
        Iterator<PowerUp> it = powerUps.iterator();
        while (it.hasNext()) {
            PowerUp p = it.next();
            p.update();
            if (p.getY() > HEIGHT + 20) it.remove();
        }
    }

    private void updateExplosions() {
        Iterator<Explosion> it = explosions.iterator();
        while (it.hasNext()) {
            Explosion ex = it.next();
            ex.update();
            if (ex.isFinished()) it.remove();
        }
    }

    private void checkCollisions() {

        // PLAYER BULLETS → ENEMIES
        for (Bullet b : bulletPool.activeBullets()) {
            if (!b.isActive() || b.getDy() >= 0) continue;

            Rectangle br = b.getBounds();
            boolean piercing = (b.getType() == Bullet.Type.ORB);

            for (Enemy en : enemies) {
                if (en.isDestroyed()) continue;

                if (br.intersects(en.getBounds())) {

                    if (!piercing) b.deactivate();

                    en.takeDamage(1);

                    if (en.isDestroyed()) {
                        score += en.getPointValue();
                        explosions.add(new Explosion(en.getCenterX(), en.getCenterY()));

                        // PowerUp drop logic
                        double r = Math.random();
                        if (r < 0.12)      powerUps.add(new PowerUp1(en.getCenterX(), en.getCenterY()));
                        else if (r < 0.19) powerUps.add(new PowerUp2(en.getCenterX(), en.getCenterY()));
                        else if (r < 0.23) powerUps.add(new PowerUp3(en.getCenterX(), en.getCenterY()));
                    }

                    if (!piercing) break;
                }
            }
        }

        // ENEMY BULLETS → PLAYER
        for (Bullet b : bulletPool.activeBullets()) {
            if (!b.isActive() || b.getDy() <= 0) continue;

            if (b.getBounds().intersects(player.getBounds())) {
                b.deactivate();
                player.takeDamage(1);
                explosions.add(new Explosion(player.getCenterX(), player.getCenterY()));

                if (player.isDead()) {
                    gameOver = true;
                    timer.stop();
                    scoreManager.saveHighScore(score);
                }
            }
        }

        // ENEMY TOUCH → PLAYER
        for (Enemy en : enemies) {
            if (!en.isDestroyed() &&
                en.getBounds().intersects(player.getBounds())) {

                en.destroy();
                explosions.add(new Explosion(en.getCenterX(), en.getCenterY()));
                player.takeDamage(1);

                if (player.isDead()) {
                    gameOver = true;
                    timer.stop();
                    scoreManager.saveHighScore(score);
                }
            }
        }

        // POWERUPS → PLAYER
        Iterator<PowerUp> pit = powerUps.iterator();
        while (pit.hasNext()) {
            PowerUp p = pit.next();
            if (p.getBounds().intersects(player.getBounds())) {
                switch (p.getType()) {
                    case BULLET_STRENGTH: player.enableLaser(); break;
                    case SHIELD:          player.activateShield(); break;
                    case SPECIAL_SHOTS:   player.enableOrb(); break;
                }
                pit.remove();
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // SCROLL BG
        if (background != null) {
            bgY += 2;
            if (bgY >= HEIGHT) bgY = 0;
            g.drawImage(background, 0, bgY - HEIGHT, WIDTH, HEIGHT, null);
            g.drawImage(background, 0, bgY, WIDTH, HEIGHT, null);
        }

        // DRAW OBJECTS
        player.draw(g);
        for (Enemy en : enemies) en.draw(g);
        for (Bullet b : bulletPool.activeBullets()) b.draw(g);
        for (PowerUp p : powerUps) p.draw(g);
        for (Explosion ex : explosions) ex.draw(g);

        drawHUD(g);

        if (paused && !gameOver && !gameWon) drawPauseMenu(g);
        if (gameOver) drawGameOverScreen(g);
        if (gameWon) drawWinScreen(g);

        g.dispose();
    }

    // HUD
    private void drawHUD(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("Score: " + score, 8, 16);
        g.drawString("High: " + scoreManager.getHighScore(), 350, 16);
        g.drawString("Lives: " + player.getLives(), 8, 32);
        g.drawString("Wave: " + wave, 8, 48);
    }

    private void drawPauseMenu(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        g.setColor(Color.CYAN);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        FontMetrics fm = g.getFontMetrics();
        String title = "PAUSED";
        int titleX = (WIDTH - fm.stringWidth(title)) / 2;
        g.drawString(title, titleX, HEIGHT / 2 - 80);

        drawButton(g, "RESUME", WIDTH / 2 - 60, HEIGHT / 2 - 20, 120, 40, Color.GREEN);
        drawButton(g, "EXIT",   WIDTH / 2 - 60, HEIGHT / 2 + 40, 120, 40, Color.RED);
    }

    private void drawGameOverScreen(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 220));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        FontMetrics fm = g.getFontMetrics();
        String text = "GAME OVER";
        g.drawString(text, (WIDTH - fm.stringWidth(text)) / 2, HEIGHT / 2 - 90);

        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.BOLD, 24));
        String s2 = "Final Score: " + score;
        g.drawString(s2, (WIDTH - g.getFontMetrics().stringWidth(s2)) / 2, HEIGHT / 2 - 20);

        drawButton(g, "RESTART", WIDTH / 2 - 70, HEIGHT / 2 + 60, 140, 45, Color.GREEN);
        drawButton(g, "EXIT", WIDTH / 2 - 70, HEIGHT / 2 + 120, 140, 45, Color.RED);
    }

    // ★★★ WIN SCREEN ★★★
    private void drawWinScreen(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 220));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        g.setColor(Color.GREEN);
        g.setFont(new Font("Arial", Font.BOLD, 48));
        FontMetrics fm = g.getFontMetrics();
        String text = "MISSION COMPLETE!";
        g.drawString(text, (WIDTH - fm.stringWidth(text)) / 2, HEIGHT / 2 - 90);

        g.setColor(Color.CYAN);
        g.setFont(new Font("Arial", Font.BOLD, 24));
        String s2 = "Final Score: " + score;
        g.drawString(s2, (WIDTH - g.getFontMetrics().stringWidth(s2)) / 2, HEIGHT / 2 - 20);

        drawButton(g, "PLAY AGAIN", WIDTH / 2 - 80, HEIGHT / 2 + 60, 160, 45, Color.GREEN);
        drawButton(g, "EXIT", WIDTH / 2 - 80, HEIGHT / 2 + 120, 160, 45, Color.RED);
    }

    private void drawButton(Graphics2D g, String text, int x, int y, int width, int height, Color color) {
        g.setColor(color);
        g.fillRect(x, y, width, height);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawRect(x, y, width, height);
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, x + (width - fm.stringWidth(text)) / 2,
                y + ((height - fm.getHeight()) / 2) + fm.getAscent());
    }

    @Override public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();

        if (k == KeyEvent.VK_LEFT  || k == KeyEvent.VK_A) left = true;
        if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) right = true;
        if (k == KeyEvent.VK_UP    || k == KeyEvent.VK_W) up = true;
        if (k == KeyEvent.VK_DOWN  || k == KeyEvent.VK_S) down = true;

        if (k == KeyEvent.VK_P) paused = !paused;

        if (k == KeyEvent.VK_R && (gameOver || gameWon)) restartGame();

        if (k == KeyEvent.VK_Q && (paused || gameOver || gameWon))
            System.exit(0);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_LEFT  || k == KeyEvent.VK_A) left = false;
        if (k == KeyEvent.VK_RIGHT || k == KeyEvent.VK_D) right = false;
        if (k == KeyEvent.VK_UP    || k == KeyEvent.VK_W) up = false;
        if (k == KeyEvent.VK_DOWN  || k == KeyEvent.VK_S) down = false;
    }
}

