package service;

import model.DailyHabit;
import model.HabitType;
import model.WeeklyHabit;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.*;

public class StatisticsServiceTest {

    @Test
    public void testCurrentStreakPositiveHabit() {
        LocalDate today = LocalDate.now();
        DailyHabit habit = new DailyHabit("Futás", HabitType.POSITIVE, null, today.minusDays(5));

        habit.checkIn(today.minusDays(2));
        habit.checkIn(today.minusDays(1));
        // today not checked in → streak counts back from yesterday

        int streak = StatisticsService.getCurrentStreak(habit, today);
        assertEquals(2, streak);
    }

    @Test
    public void testCurrentStreakNegativeHabit() {
        LocalDate today = LocalDate.now();
        DailyHabit habit = new DailyHabit("Dohányzás", HabitType.NEGATIVE, null, today.minusDays(5));

        // Lapse 3 days ago, clean since then
        habit.checkIn(today.minusDays(3));

        int streak = StatisticsService.getCurrentStreak(habit, today);
        // today, yesterday, 2 days ago = 3 consecutive days without check-in
        assertEquals(3, streak);
    }

    @Test
    public void testCompletionRateFullyCompleted() {
        LocalDate today = LocalDate.now();
        DailyHabit habit = new DailyHabit("Meditáció", HabitType.POSITIVE, null, today.minusDays(6));

        for (int i = 0; i < 7; i++) habit.checkIn(today.minusDays(i));

        double rate = StatisticsService.getCompletionRate(habit, 7, today);
        assertEquals(1.0, rate, 0.001);
    }

    @Test
    public void testCompletionRatePartial() {
        LocalDate today = LocalDate.now();
        DailyHabit habit = new DailyHabit("Meditáció", HabitType.POSITIVE, null, today.minusDays(5));

        // 3 out of 6 days checked in
        habit.checkIn(today.minusDays(1));
        habit.checkIn(today.minusDays(3));
        habit.checkIn(today.minusDays(5));

        double rate = StatisticsService.getCompletionRate(habit, 6, today);
        assertEquals(0.5, rate, 0.001);
    }

    @Test
    public void testCompletionRateNoScheduledDays() {
        LocalDate today = LocalDate.now();
        // Weekly habit scheduled only on tomorrow's day of week → not scheduled today
        // createdDate = today → days before today not scheduled either
        DayOfWeek tomorrow = today.plusDays(1).getDayOfWeek();
        WeeklyHabit habit = new WeeklyHabit("Edzés", HabitType.POSITIVE, null, EnumSet.of(tomorrow));

        double rate = StatisticsService.getCompletionRate(habit, 7, today);
        assertEquals(0.0, rate, 0.001);
    }
}
