package service;

import model.DailyHabit;
import model.Habit;
import model.HabitType;
import model.WeeklyHabit;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.*;

public class HabitManagerTest {

    @Test
    public void testAddAndGetHabit() {
        HabitManager manager = new HabitManager();
        Habit habit = new DailyHabit("Futás", HabitType.POSITIVE, null);
        manager.addHabit(habit);

        assertEquals(1, manager.getHabitCount());
        assertEquals(habit, manager.getHabit(0));
    }

    @Test
    public void testRemoveHabit() {
        HabitManager manager = new HabitManager();
        manager.addHabit(new DailyHabit("Futás", HabitType.POSITIVE, null));
        manager.addHabit(new DailyHabit("Olvasás", HabitType.POSITIVE, null));

        manager.removeHabit(0);

        assertEquals(1, manager.getHabitCount());
        assertEquals("Olvasás", manager.getHabit(0).getName());
    }

    @Test
    public void testGetTodayHabits() {
        HabitManager manager = new HabitManager();
        LocalDate today = LocalDate.now();

        manager.addHabit(new DailyHabit("Napi szokás", HabitType.POSITIVE, null));

        // Weekly habit scheduled only on tomorrow's day of week (never today)
        DayOfWeek notToday = today.plusDays(1).getDayOfWeek();
        manager.addHabit(new WeeklyHabit("Heti szokás", HabitType.POSITIVE, null, EnumSet.of(notToday)));

        ArrayList<Habit> todayHabits = manager.getTodayHabits(today);

        assertEquals(1, todayHabits.size());
        assertEquals("Napi szokás", todayHabits.get(0).getName());
    }
}
