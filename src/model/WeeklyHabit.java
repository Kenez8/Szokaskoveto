package model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;

public class WeeklyHabit extends Habit {
    private static final long serialVersionUID = 1L;

    private EnumSet<DayOfWeek> scheduledDays;

    public WeeklyHabit(String name, HabitType type, String note, EnumSet<DayOfWeek> scheduledDays) {
        super(name, type, note);
        this.scheduledDays = scheduledDays;
    }

    public WeeklyHabit(String name, HabitType type, String note, EnumSet<DayOfWeek> scheduledDays, LocalDate createdDate) {
        super(name, type, note, createdDate);
        this.scheduledDays = scheduledDays;
    }

    @Override
    public boolean isScheduledFor(LocalDate date) {
        return !date.isBefore(createdDate) && scheduledDays.contains(date.getDayOfWeek());
    }

    public EnumSet<DayOfWeek> getScheduledDays() { return scheduledDays; }
    public void setScheduledDays(EnumSet<DayOfWeek> scheduledDays) { this.scheduledDays = scheduledDays; }
}
