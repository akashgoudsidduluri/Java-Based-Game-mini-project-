package game;

import utils.ResourceLoader;
import java.awt.*;
import java.awt.image.BufferedImage;

public class PowerUp3 extends PowerUp {

    private static BufferedImage sprite = ResourceLoader.loadImage("powerup3.png");

    public PowerUp3(int x, int y) {
        super(x, y);
        this.type = Type.SPECIAL_SHOTS;
    }

    @Override
    public void draw(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // ⚡ ELECTRIC FIELD (unique style #3)
        g2.setColor(new Color(150, 255, 255, 80));
        g2.fillOval(x - 20, y - 20, 40, 40);

        // Lightning cracks (random jagged lines)
        g2.setColor(new Color(200, 255, 255, 140));
        for (int i = 0; i < 6; i++) {
            int x1 = x + (int)(Math.random() * 16 - 8);
            int y1 = y + (int)(Math.random() * 16 - 8);
            int x2 = x + (int)(Math.random() * 26 - 13);
            int y2 = y + (int)(Math.random() * 26 - 13);
            g2.drawLine(x1, y1, x2, y2);
        }

        // Sprite or fallback
        if (sprite != null) {
            g2.drawImage(sprite, x - width / 2, y - height / 2, width, height, null);
        } else {
            g2.setColor(Color.CYAN);
            g2.fillOval(x - width / 2, y - height / 2, width, height);
        }

        g2.dispose();
    }
}

