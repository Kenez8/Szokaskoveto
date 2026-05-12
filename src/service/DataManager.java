package service;

import model.Habit;
import model.UserProfile;

import java.io.*;
import java.util.ArrayList;

public class DataManager {
    static final String DATA_DIR = "data/";
    static final String HABITS_FILE = "data/habits.dat";
    static final String PROFILE_FILE = "data/profile.dat";

    public static void ensureDataDirectory() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) dir.mkdirs();
    }

    @SuppressWarnings("unchecked")
    public static ArrayList<Habit> loadHabits() {
        File file = new File(HABITS_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (ArrayList<Habit>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Hiba a szokások betöltésekor: " + e.getMessage() + " – üres listával indulok.");
            return new ArrayList<>();
        }
    }

    public static void saveHabits(ArrayList<Habit> habits) {
        ensureDataDirectory();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(HABITS_FILE))) {
            oos.writeObject(habits);
        } catch (IOException e) {
            System.out.println("Hiba a szokások mentésekor: " + e.getMessage());
        }
    }

    public static UserProfile loadProfile() {
        File file = new File(PROFILE_FILE);
        if (!file.exists()) return null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (UserProfile) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Hiba a profil betöltésekor: " + e.getMessage());
            return null;
        }
    }

    public static void saveProfile(UserProfile profile) {
        ensureDataDirectory();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(PROFILE_FILE))) {
            oos.writeObject(profile);
        } catch (IOException e) {
            System.out.println("Hiba a profil mentésekor: " + e.getMessage());
        }
    }
}
