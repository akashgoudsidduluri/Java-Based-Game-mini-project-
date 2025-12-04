package utils;

import java.io.*;

public class SaveManager {
    private final String saveFile = "save.dat";

    public void save(Object obj) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(saveFile))) {
            oos.writeObject(obj);
        } catch (IOException ignored) {}
    }

    public Object load() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(saveFile))) {
            return ois.readObject();
        } catch (Exception e) {
            return null;
        }
    }
}