package model;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.*;

public class HabitTest {

    @Test
    public void testDailyHabitIsScheduledForAnyDay() {
        LocalDate past = LocalDate.of(2020, 1, 1);
        DailyHabit habit = new DailyHabit("Futás", HabitType.POSITIVE, null, past);
        LocalDate today = LocalDate.now();

        assertTrue(habit.isScheduledFor(today));
        assertTrue(habit.isScheduledFor(today.minusDays(100)));
        assertTrue(habit.isScheduledFor(today.plusDays(100)));
    }

    @Test
    public void testWeeklyHabitIsScheduledForCorrectDays() {
        // Find most recent Monday (or today if today is Monday)
        LocalDate monday = LocalDate.now();
        while (monday.getDayOfWeek() != DayOfWeek.MONDAY) monday = monday.minusDays(1);

        EnumSet<DayOfWeek> days = EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);
        WeeklyHabit habit = new WeeklyHabit("Edzés", HabitType.POSITIVE, null, days, monday.minusDays(7));

        assertTrue(habit.isScheduledFor(monday));
        assertFalse(habit.isScheduledFor(monday.plusDays(1))); // Tuesday
        assertTrue(habit.isScheduledFor(monday.plusDays(2)));  // Wednesday
        assertFalse(habit.isScheduledFor(monday.plusDays(3))); // Thursday
    }

    @Test
    public void testCheckInAndIsCheckedIn() {
        DailyHabit habit = new DailyHabit("Olvasás", HabitType.POSITIVE, null);
        LocalDate today = LocalDate.now();

        assertFalse(habit.isCheckedIn(today));
        habit.checkIn(today);
        assertTrue(habit.isCheckedIn(today));
    }

    @Test
    public void testUncheckIn() {
        DailyHabit habit = new DailyHabit("Olvasás", HabitType.POSITIVE, null);
        LocalDate today = LocalDate.now();

        habit.checkIn(today);
        assertTrue(habit.isCheckedIn(today));
        habit.uncheckIn(today);
        assertFalse(habit.isCheckedIn(today));
    }
}
