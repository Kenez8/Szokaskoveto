package view;

import model.DailyHabit;
import model.Habit;
import model.HabitType;
import model.UserProfile;
import model.WeeklyHabit;
import service.DataManager;
import service.HabitManager;
import service.StatisticsService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Scanner;

public class ConsoleUI {
    private final Scanner scanner;
    private final HabitManager habitManager;
    private UserProfile profile;

    private static final String[] DAY_NAMES = {"", "Hé", "Ke", "Sze", "Csü", "Pé", "Szo", "Vas"};

    public ConsoleUI() {
        scanner = new Scanner(System.in);
        habitManager = new HabitManager();
    }

    public void start() {
        DataManager.ensureDataDirectory();
        habitManager.setHabits(DataManager.loadHabits());
        profile = DataManager.loadProfile();

        if (profile == null || !profile.isInitialized()) {
            firstRunSetup();
        }

        System.out.println("\nÜdv, " + profile.getUserName() + "! Célod: " + profile.getGoal());
        mainMenu();
    }

    public void firstRunSetup() {
        System.out.println("=== Első indítás – Profil beállítása ===");
        System.out.print("Neved: ");
        String name = scanner.nextLine().trim();
        System.out.print("Általános célod: ");
        String goal = scanner.nextLine().trim();
        profile = new UserProfile(name, goal);
        DataManager.saveProfile(profile);
        System.out.println("Profil mentve!");
    }

    public void mainMenu() {
        while (true) {
            System.out.println("\n=== FŐMENÜ ===");
            System.out.println("1. Mai nap");
            System.out.println("2. Statisztikák");
            System.out.println("3. Szokások kezelése");
            System.out.println("4. Mentés");
            System.out.println("0. Kilépés");
            System.out.print("Választás: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> todayView();
                case "2" -> statisticsView();
                case "3" -> habitManagement();
                case "4" -> saveData();
                case "0" -> { exitApp(); return; }
                default -> System.out.println("Érvénytelen választás!");
            }
        }
    }

    public void todayView() {
        LocalDate today = LocalDate.now();
        ArrayList<Habit> todayHabits = habitManager.getTodayHabits(today);

        System.out.println("\n=== MAI NAP – " + today + " ===");
        if (todayHabits.isEmpty()) { System.out.println("Ma nincs ütemezett szokás."); return; }

        while (true) {
            printHabitList(todayHabits, today);
            System.out.print("Szokás sorszáma (toggle) vagy 0 = vissza: ");
            String input = scanner.nextLine().trim();
            if (input.equals("0")) return;

            try {
                int idx = Integer.parseInt(input) - 1;
                if (idx < 0 || idx >= todayHabits.size()) { System.out.println("Érvénytelen sorszám!"); continue; }
                Habit habit = todayHabits.get(idx);
                if (habit.isCheckedIn(today)) {
                    habit.uncheckIn(today);
                    System.out.println("Visszavonva: " + habit.getName());
                } else {
                    habit.checkIn(today);
                    System.out.println("Teljesítve: " + habit.getName() + " ✓");
                }
            } catch (NumberFormatException e) {
                System.out.println("Érvénytelen bevitel!");
            }
        }
    }

    private void printHabitList(ArrayList<Habit> habits, LocalDate today) {
        for (int i = 0; i < habits.size(); i++) {
            Habit h = habits.get(i);
            String check = (today != null && h.isCheckedIn(today)) ? "✓" : " ";
            String typeStr = h.getType() == HabitType.POSITIVE ? "pozitív" : "negatív";
            String freqStr = h instanceof DailyHabit ? "napi" : buildWeeklyLabel((WeeklyHabit) h);
            System.out.printf("%d. [%s] %s (%s, %s)%n", i + 1, check, h.getName(), freqStr, typeStr);
        }
    }

    private String buildWeeklyLabel(WeeklyHabit wh) {
        StringBuilder sb = new StringBuilder("heti: ");
        boolean first = true;
        for (DayOfWeek d : wh.getScheduledDays()) {
            if (!first) sb.append(",");
            sb.append(DAY_NAMES[d.getValue()]);
            first = false;
        }
        return sb.toString();
    }

    public void habitManagement() {
        while (true) {
            System.out.println("\n=== SZOKÁSOK KEZELÉSE ===");
            System.out.println("1. Új szokás felvétele");
            System.out.println("2. Szokás szerkesztése");
            System.out.println("3. Szokás törlése");
            System.out.println("4. Összes szokás listázása");
            System.out.println("0. Vissza");
            System.out.print("Választás: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> addHabit();
                case "2" -> editHabit();
                case "3" -> deleteHabit();
                case "4" -> listAllHabits();
                case "0" -> { return; }
                default -> System.out.println("Érvénytelen választás!");
            }
        }
    }

    public void addHabit() {
        System.out.println("\n--- Új szokás felvétele ---");
        System.out.print("Szokás neve: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) { System.out.println("A név nem lehet üres!"); return; }

        System.out.println("Típus: 1=Pozitív, 2=Negatív");
        System.out.print("Választás: ");
        HabitType type = scanner.nextLine().trim().equals("2") ? HabitType.NEGATIVE : HabitType.POSITIVE;

        System.out.println("Frekvencia: 1=Napi, 2=Heti");
        System.out.print("Választás: ");
        String freqChoice = scanner.nextLine().trim();

        System.out.print("Megjegyzés (opcionális, Enter = kihagyás): ");
        String note = scanner.nextLine().trim();
        if (note.isEmpty()) note = null;

        Habit habit;
        if (freqChoice.equals("2")) {
            EnumSet<DayOfWeek> days = selectDays();
            if (days.isEmpty()) { System.out.println("Legalább egy napot ki kell választani!"); return; }
            habit = new WeeklyHabit(name, type, note, days);
        } else {
            habit = new DailyHabit(name, type, note);
        }

        habitManager.addHabit(habit);
        System.out.println("Szokás hozzáadva: " + name);
    }

    private EnumSet<DayOfWeek> selectDays() {
        System.out.println("Napok (pl: 1,3,5): 1=Hé 2=Ke 3=Sze 4=Csü 5=Pé 6=Szo 7=Vas");
        System.out.print("Napok: ");
        String input = scanner.nextLine().trim();
        EnumSet<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
        for (String part : input.split(",")) {
            try {
                int num = Integer.parseInt(part.trim());
                if (num >= 1 && num <= 7) days.add(DayOfWeek.of(num));
            } catch (NumberFormatException ignored) {}
        }
        return days;
    }

    public void editHabit() {
        if (habitManager.isEmpty()) { System.out.println("Nincs szokás felvéve!"); return; }
        listAllHabits();
        System.out.print("Szokás sorszáma: ");
        try {
            int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (idx < 0 || idx >= habitManager.getHabitCount()) { System.out.println("Érvénytelen!"); return; }

            Habit habit = habitManager.getHabit(idx);
            String extra = (habit instanceof WeeklyHabit) ? ", 4=Napok" : "";
            System.out.println("Mit módosítasz: 1=Név, 2=Típus, 3=Megjegyzés" + extra);
            System.out.print("Választás: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> { System.out.print("Új név: "); habit.setName(scanner.nextLine().trim()); }
                case "2" -> {
                    System.out.println("Típus: 1=Pozitív, 2=Negatív");
                    System.out.print("Választás: ");
                    habit.setType(scanner.nextLine().trim().equals("2") ? HabitType.NEGATIVE : HabitType.POSITIVE);
                }
                case "3" -> { System.out.print("Új megjegyzés: "); habit.setNote(scanner.nextLine().trim()); }
                case "4" -> {
                    if (habit instanceof WeeklyHabit wh) {
                        EnumSet<DayOfWeek> days = selectDays();
                        if (!days.isEmpty()) wh.setScheduledDays(days);
                    }
                }
                default -> System.out.println("Érvénytelen!");
            }
            System.out.println("Szokás módosítva.");
        } catch (NumberFormatException e) {
            System.out.println("Érvénytelen bevitel!");
        }
    }

    public void deleteHabit() {
        if (habitManager.isEmpty()) { System.out.println("Nincs szokás felvéve!"); return; }
        listAllHabits();
        System.out.print("Szokás sorszáma: ");
        try {
            int idx = Integer.parseInt(scanner.nextLine().trim()) - 1;
            if (idx < 0 || idx >= habitManager.getHabitCount()) { System.out.println("Érvénytelen!"); return; }
            System.out.print("Biztosan törlöd a(z) \"" + habitManager.getHabit(idx).getName() + "\" szokást? (i/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("i")) {
                habitManager.removeHabit(idx);
                System.out.println("Szokás törölve.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Érvénytelen bevitel!");
        }
    }

    private void listAllHabits() {
        System.out.println("\n--- Szokások listája ---");
        if (habitManager.isEmpty()) { System.out.println("Nincs szokás felvéve."); return; }
        printHabitList(habitManager.getAllHabits(), null);
    }

    public void statisticsView() {
        if (habitManager.isEmpty()) { System.out.println("Nincs szokás felvéve!"); return; }

        while (true) {
            System.out.println("\n=== STATISZTIKÁK ===");
            listAllHabits();
            System.out.println("0. Vissza");
            System.out.print("Szokás sorszáma: ");
            String input = scanner.nextLine().trim();
            if (input.equals("0")) return;

            try {
                int idx = Integer.parseInt(input) - 1;
                if (idx < 0 || idx >= habitManager.getHabitCount()) { System.out.println("Érvénytelen!"); continue; }

                Habit habit = habitManager.getHabit(idx);
                LocalDate today = LocalDate.now();
                int streak = StatisticsService.getCurrentStreak(habit, today);

                System.out.println("\n--- " + habit.getName() + " ---");
                System.out.println("Aktuális streak: " + streak + " nap " + StatisticsService.getStreakEmoji(streak));
                System.out.println("Teljesítési arány ( 7 nap): " + StatisticsService.formatPercentage(StatisticsService.getCompletionRate(habit, 7, today)));
                System.out.println("Teljesítési arány (30 nap): " + StatisticsService.formatPercentage(StatisticsService.getCompletionRate(habit, 30, today)));
                System.out.println("Teljesítési arány (összesített): " + StatisticsService.formatPercentage(StatisticsService.getOverallCompletionRate(habit, today)));

                calendarView(habit);
            } catch (NumberFormatException e) {
                System.out.println("Érvénytelen bevitel!");
            }
        }
    }

    public void calendarView(Habit habit) {
        LocalDate today = LocalDate.now();
        int year = today.getYear();
        int month = today.getMonthValue();

        while (true) {
            System.out.println("\n" + CalendarView.renderMonth(habit, year, month));
            System.out.print("e=előző hónap  k=következő hónap  0=vissza: ");
            switch (scanner.nextLine().trim().toLowerCase()) {
                case "e" -> { month--; if (month == 0) { month = 12; year--; } }
                case "k" -> { month++; if (month == 13) { month = 1; year++; } }
                case "0" -> { return; }
                default -> System.out.println("Érvénytelen!");
            }
        }
    }

    public void saveData() {
        DataManager.saveHabits(habitManager.getAllHabits());
        DataManager.saveProfile(profile);
        System.out.println("Adatok mentve!");
    }

    public void exitApp() {
        saveData();
        System.out.println("Viszlát, " + profile.getUserName() + "!");
    }
}
