package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashMap;

public abstract class Habit implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private HabitType type;
    private String note;
    private HashMap<LocalDate, Boolean> checkInHistory;
    protected LocalDate createdDate;

    public Habit(String name, HabitType type, String note) {
        this.name = name;
        this.type = type;
        this.note = note;
        this.checkInHistory = new HashMap<>();
        this.createdDate = LocalDate.now();
    }

    public Habit(String name, HabitType type, String note, LocalDate createdDate) {
        this(name, type, note);
        this.createdDate = createdDate;
    }

    public void checkIn(LocalDate date) {
        checkInHistory.put(date, true);
    }

    public void uncheckIn(LocalDate date) {
        checkInHistory.remove(date);
    }

    public boolean isCheckedIn(LocalDate date) {
        return checkInHistory.getOrDefault(date, false);
    }

    public abstract boolean isScheduledFor(LocalDate date);

    public int getCurrentStreak(LocalDate today) {
        int streak = 0;
        LocalDate date = today;

        if (type == HabitType.POSITIVE) {
            if (isScheduledFor(today) && !isCheckedIn(today)) {
                date = today.minusDays(1);
            }
            while (!date.isBefore(createdDate)) {
                if (isScheduledFor(date)) {
                    if (isCheckedIn(date)) streak++;
                    else break;
                }
                date = date.minusDays(1);
            }
        } else {
            while (!date.isBefore(createdDate)) {
                if (isScheduledFor(date)) {
                    if (!isCheckedIn(date)) streak++;
                    else break;
                }
                date = date.minusDays(1);
            }
        }

        return streak;
    }

    public double getCompletionRate(LocalDate from, LocalDate to) {
        int scheduled = 0;
        int completed = 0;
        LocalDate today = LocalDate.now();
        LocalDate date = from;

        while (!date.isAfter(to) && !date.isAfter(today)) {
            if (isScheduledFor(date)) {
                scheduled++;
                if (isCheckedIn(date)) completed++;
            }
            date = date.plusDays(1);
        }

        if (scheduled == 0) return 0.0;
        return (double) completed / scheduled;
    }

    public String getName() { return name; }
    public HabitType getType() { return type; }
    public String getNote() { return note; }
    public LocalDate getCreatedDate() { return createdDate; }

    public void setName(String name) { this.name = name; }
    public void setType(HabitType type) { this.type = type; }
    public void setNote(String note) { this.note = note; }
}
