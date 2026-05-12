package service;

import model.Habit;

import java.time.LocalDate;
import java.util.ArrayList;

public class HabitManager {
    private ArrayList<Habit> habits;

    public HabitManager() {
        this.habits = new ArrayList<>();
    }

    public void addHabit(Habit habit) { habits.add(habit); }

    public void removeHabit(int index) { habits.remove(index); }

    public Habit getHabit(int index) { return habits.get(index); }

    public ArrayList<Habit> getAllHabits() { return habits; }

    public ArrayList<Habit> getTodayHabits(LocalDate today) {
        ArrayList<Habit> result = new ArrayList<>();
        for (Habit habit : habits) {
            if (habit.isScheduledFor(today)) result.add(habit);
        }
        return result;
    }

    public int getHabitCount() { return habits.size(); }

    public boolean isEmpty() { return habits.isEmpty(); }

    public void setHabits(ArrayList<Habit> habits) { this.habits = habits; }
}
