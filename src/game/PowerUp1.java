package game;

import utils.ResourceLoader;
import java.awt.*;
import java.awt.image.BufferedImage;

public class PowerUp1 extends PowerUp {

    private static BufferedImage sprite = ResourceLoader.loadImage("powerup1.png");

    public PowerUp1(int x, int y) {
        super(x, y);
        this.type = Type.BULLET_STRENGTH;
    }

    @Override
    public void draw(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // ✦ STARBURST GLOW (unique style #1)
        g2.setColor(new Color(0, 255, 120, 120));
        for (int a = 0; a < 360; a += 45) {
            double rad = Math.toRadians(a);
            int x2 = (int)(x + Math.cos(rad) * 24);
            int y2 = (int)(y + Math.sin(rad) * 24);
            g2.drawLine(x, y, x2, y2);
        }

        // Inner green ring
        g2.setColor(new Color(50, 255, 100, 150));
        g2.fillOval(x - 18, y - 18, 36, 36);

        // Sprite or fallback
        if (sprite != null) {
            g2.drawImage(sprite, x - width / 2, y - height / 2, width, height, null);
        } else {
            g2.setColor(Color.GREEN);
            g2.fillOval(x - width / 2, y - height / 2, width, height);
        }

        g2.dispose();
    }
}
