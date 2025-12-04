package utils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;

public class ResourceLoader {

    public static BufferedImage loadImage(String filename) {
        try (InputStream is = ResourceLoader.class.getResourceAsStream("/" + filename)) {
            if (is == null) {
                System.out.println("IMAGE NOT FOUND: " + filename);
                return null;
            }
            return ImageIO.read(is);
        } catch (Exception e) {
            System.out.println("IMAGE LOAD ERROR: " + filename);
            return null;
        }
    }

    public static InputStream loadSound(String filename) {
        InputStream is = ResourceLoader.class.getResourceAsStream("/" + filename);
        if (is == null) {
            System.out.println("SOUND NOT FOUND: " + filename);
        }
        return is;
    }
}
