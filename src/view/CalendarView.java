package view;

import model.Habit;

import java.time.LocalDate;
import java.time.YearMonth;

public class CalendarView {

    private static final String[] MONTH_NAMES = {
        "", "Január", "Február", "Március", "Április", "Május", "Június",
        "Július", "Augusztus", "Szeptember", "Október", "November", "December"
    };

    public static String renderMonth(Habit habit, int year, int month) {
        StringBuilder sb = new StringBuilder();
        YearMonth ym = YearMonth.of(year, month);
        LocalDate today = LocalDate.now();

        sb.append(String.format("=== %d %s ===%n", year, MONTH_NAMES[month]));
        sb.append("Hé   Ke   Sze  Csü  Pé   Szo  Vas\n");

        LocalDate firstDay = ym.atDay(1);
        int startDow = firstDay.getDayOfWeek().getValue(); // 1=Mon, 7=Sun

        StringBuilder daysRow = new StringBuilder();
        StringBuilder statusRow = new StringBuilder();

        for (int i = 1; i < startDow; i++) {
            daysRow.append("     ");
            statusRow.append("     ");
        }

        int col = startDow;
        for (int day = 1; day <= ym.lengthOfMonth(); day++) {
            LocalDate date = ym.atDay(day);
            daysRow.append(String.format("%-5d", day));

            if (date.isAfter(today)) {
                statusRow.append("     ");
            } else if (!habit.isScheduledFor(date)) {
                statusRow.append("[-]  ");
            } else if (habit.isCheckedIn(date)) {
                statusRow.append("[✓]  ");
            } else {
                statusRow.append("[ ]  ");
            }

            if (col == 7) {
                sb.append(daysRow.toString().stripTrailing()).append("\n");
                sb.append(statusRow.toString().stripTrailing()).append("\n");
                daysRow = new StringBuilder();
                statusRow = new StringBuilder();
                col = 1;
            } else {
                col++;
            }
        }

        if (!daysRow.isEmpty()) {
            sb.append(daysRow.toString().stripTrailing()).append("\n");
            sb.append(statusRow.toString().stripTrailing()).append("\n");
        }

        return sb.toString();
    }

    public static String renderCurrentMonth(Habit habit) {
        LocalDate today = LocalDate.now();
        return renderMonth(habit, today.getYear(), today.getMonthValue());
    }
}
