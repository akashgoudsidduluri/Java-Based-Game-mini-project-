package utils;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.InputStream;

public class SoundManager {

    public void playSound(String filename) {
        try {
            InputStream raw = ResourceLoader.loadSound(filename);
            if (raw == null) return;

            AudioInputStream ais = AudioSystem.getAudioInputStream(new BufferedInputStream(raw));

            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            clip.start();

        } catch (Exception e) {
            System.out.println("ERROR PLAYING SOUND: " + filename);
            e.printStackTrace();
        }
    }

    public void loopSound(String filename) {
        try {
            InputStream raw = ResourceLoader.loadSound(filename);
            if (raw == null) return;

            AudioInputStream ais = AudioSystem.getAudioInputStream(new BufferedInputStream(raw));

            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            clip.loop(Clip.LOOP_CONTINUOUSLY);

        } catch (Exception e) {
            System.out.println("ERROR LOOPING SOUND: " + filename);
            e.printStackTrace();
        }
    }
}
