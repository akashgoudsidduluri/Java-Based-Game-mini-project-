package game;

import java.util.*;

public class EnemyManager {

    private final List<Enemy> enemies;
    private final int panelW, panelH;
    private final BulletPool bulletPool;
    private final Random rng = new Random();

    public EnemyManager(List<Enemy> enemies, int w, int h, BulletPool pool) {
        this.enemies = enemies;
        this.panelW = w;
        this.panelH = h;
        this.bulletPool = pool;
    }

    public void startWave(int wave) {

        enemies.clear();

        if (wave%13==0) {
            enemies.add(new Boss(panelW / 2 - 60, 100, bulletPool));
            return;
        }

        int formation = (wave - 1) % 6 + 1;
        spawnFormation(formation);
    }

    private void spawnFormation(int type) {

        switch (type) {

            case 1: { // Straight rows — 10 enemies max
                for (int y = 40; y <= 90; y += 50) {
                    for (int x = 70; x <= panelW - 70; x += 75) {
                        enemies.add(new Enemy(x, y, bulletPool));
                    }
                }
                break;
            }

            case 2: { // V shape
                int mid = panelW / 2;

                enemies.add(new Enemy(mid, 60, bulletPool));

                enemies.add(new Enemy(mid - 40, 110, bulletPool));
                enemies.add(new Enemy(mid + 40, 110, bulletPool));

                enemies.add(new Enemy(mid - 80, 160, bulletPool));
                enemies.add(new Enemy(mid + 80, 160, bulletPool));

                enemies.add(new Enemy(mid - 120, 210, bulletPool));
                enemies.add(new Enemy(mid + 120, 210, bulletPool));
                break;
            }

            case 3: { // Diagonal stairs
                int px = 80, py = 60;
                for (int i = 0; i < 7; i++) {
                    enemies.add(new Enemy(px, py, bulletPool));
                    px += 45;
                    py += 35;
                }
                break;
            }

            case 4: { // X shape
                int cx = panelW / 2;

                enemies.add(new Enemy(cx, 60, bulletPool));

                enemies.add(new Enemy(cx - 60, 100, bulletPool));
                enemies.add(new Enemy(cx + 60, 100, bulletPool));

                enemies.add(new Enemy(cx - 110, 150, bulletPool));
                enemies.add(new Enemy(cx + 110, 150, bulletPool));

                enemies.add(new Enemy(cx - 60, 200, bulletPool));
                enemies.add(new Enemy(cx + 60, 200, bulletPool));

                enemies.add(new Enemy(cx, 240, bulletPool));
                break;
            }

            case 5: { // Pyramid
                int cx = panelW / 2;

                enemies.add(new Enemy(cx, 60, bulletPool));

                enemies.add(new Enemy(cx - 50, 120, bulletPool));
                enemies.add(new Enemy(cx + 50, 120, bulletPool));

                enemies.add(new Enemy(cx - 90, 180, bulletPool));
                enemies.add(new Enemy(cx - 30, 180, bulletPool));
                enemies.add(new Enemy(cx + 30, 180, bulletPool));
                enemies.add(new Enemy(cx + 90, 180, bulletPool));

                enemies.add(new Enemy(cx - 60, 240, bulletPool));
                enemies.add(new Enemy(cx,     240, bulletPool));
                enemies.add(new Enemy(cx + 60, 240, bulletPool));
                break;
            }

            case 6: { // Circular
                int cx = panelW / 2;
                int cy = 150;
                int r = 90;

                for (int angle = 0; angle < 360; angle += 40) {
                    int ex = cx + (int)(Math.cos(Math.toRadians(angle)) * r);
                    int ey = cy + (int)(Math.sin(Math.toRadians(angle)) * r);
                    enemies.add(new Enemy(ex, ey, bulletPool));
                }
                break;
            }
        }
    }

    // ==========================================================
    // UPDATE ALL ENEMIES — FIXED SHOOT CONTROL
    // ==========================================================
    public void updateAll() {

        // Pick max 4–5 random shooting enemies (controlled fire)
        List<Enemy> shooters = new ArrayList<>();
        for (Enemy e : enemies) {
            if (!e.isDestroyed()) {
                shooters.add(e);
            }
        }

        Collections.shuffle(shooters);

        int shootersAllowed = Math.min(4, shooters.size());

        // Each shooter has a very small chance to fire
        for (int i = 0; i < shootersAllowed; i++) {
            Enemy e = shooters.get(i);
            if (Math.random() < 0.005) {  // Very low fire rate
                e.shoot();
            }
        }

        // Regular movement update
        for (Enemy e : enemies) {
            if (!e.isDestroyed()) {
                e.update();
            }
        }
    }
}
