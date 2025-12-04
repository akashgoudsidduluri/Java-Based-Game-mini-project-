package utils;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ScoreManager {
    private final String file = "highscore.txt";
    private int highScore = 0;

    public ScoreManager() {
        load();
    }

    private void load() {
        try {
            if (!Files.exists(Paths.get(file))) {
                saveHighScore(0);
                highScore = 0;
                return;
            }
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line = br.readLine();
                if (line != null) highScore = Integer.parseInt(line.trim());
            }
        } catch (Exception e) {
            highScore = 0;
        }
    }

    public int getHighScore() { return highScore; }

    public void saveHighScore(int score) {
        if (score <= highScore) return;
        highScore = score;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write(String.valueOf(highScore));
        } catch (IOException ignored) {}
    }
}