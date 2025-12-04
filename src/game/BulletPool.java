package game;

import java.util.ArrayList;
import java.util.List;

public class BulletPool {

    private final List<Bullet> pool;

    public BulletPool(int capacity) {
        pool = new ArrayList<>(capacity);
        for (int i = 0; i < capacity; i++)
            pool.add(new Bullet());
    }

    public synchronized Bullet obtainBullet() {
        for (Bullet b : pool)
            if (!b.isActive())
                return b;
        return null; // pool exhausted
    }

    public synchronized void resetAll() {
        for (Bullet b : pool)
            b.deactivate();
    }

    public synchronized List<Bullet> activeBullets() {
        List<Bullet> list = new ArrayList<>();
        for (Bullet b : pool)
            if (b.isActive())
                list.add(b);
        return list;
    }

    public void updateAll() {
        for (Bullet b : pool)
            b.update();
    }
}
