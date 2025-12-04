package game;

import utils.ResourceLoader;
import java.awt.*;
import java.awt.image.BufferedImage;

public class PowerUp2 extends PowerUp {

    private static BufferedImage sprite = ResourceLoader.loadImage("powerup2.png");

    public PowerUp2(int x, int y) {
        super(x, y);
        this.type = Type.SHIELD;
    }

    @Override
    public void draw(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 🔥 ORANGE SWIRL GLOW (unique style #2)
        for (int i = 0; i < 3; i++) {
            g2.setColor(new Color(255, 150 - i * 40, 60, 90 - i * 20));
            g2.fillOval(x - 20 + i * 3, y - 20 + i * 3, 40 - i * 6, 40 - i * 6);
        }

        // Sprite or fallback
        if (sprite != null) {
            g2.drawImage(sprite, x - width / 2, y - height / 2, width, height, null);
        } else {
            g2.setColor(Color.ORANGE);
            g2.fillOval(x - width / 2, y - height / 2, width, height);
        }

        g2.dispose();
    }
}
