package game;

import utils.ResourceLoader;
import java.awt.*;
import java.awt.image.BufferedImage;

public class PowerUp {
    public enum Type { BULLET_STRENGTH, SHIELD, SPECIAL_SHOTS }
    protected int x;
    protected int y;
    protected final int width = 16, height = 16;
    protected Type type;
    protected int age = 0;
    protected BulletPool bulletPool;

    public PowerUp(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void update() {
        age++;
        y += 1; // Move down 3 pixels per frame
    }

    public void draw(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.fillOval(x - width/2, y - height/2, width, height);
    }

    public Rectangle getBounds() {
        return new Rectangle(x - width/2, y - height/2, width, height);
    }

    public int getY() {
        return y;
    }

    public Type getType() {
        return type;
    }
}