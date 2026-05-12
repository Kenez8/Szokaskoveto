package service;

import model.Habit;

import java.time.LocalDate;

public class StatisticsService {

    public static int getCurrentStreak(Habit habit, LocalDate today) {
        return habit.getCurrentStreak(today);
    }

    public static double getCompletionRate(Habit habit, int days, LocalDate today) {
        LocalDate from = today.minusDays(days - 1);
        return habit.getCompletionRate(from, today);
    }

    public static double getOverallCompletionRate(Habit habit, LocalDate today) {
        return habit.getCompletionRate(habit.getCreatedDate(), today);
    }

    public static String formatPercentage(double rate) {
        return String.format("%.0f%%", rate * 100);
    }

    public static String getStreakEmoji(int streak) {
        if (streak > 30) return "🏆";
        if (streak > 14) return "⭐";
        if (streak > 7)  return "🔥";
        if (streak > 3)  return "💪";
        if (streak > 0)  return "✨";
        return "💤";
    }
}
