package model;

import java.time.LocalDate;

public class DailyHabit extends Habit {
    private static final long serialVersionUID = 1L;

    public DailyHabit(String name, HabitType type, String note) {
        super(name, type, note);
    }

    public DailyHabit(String name, HabitType type, String note, LocalDate createdDate) {
        super(name, type, note, createdDate);
    }

    @Override
    public boolean isScheduledFor(LocalDate date) {
        return !date.isBefore(createdDate);
    }
}
