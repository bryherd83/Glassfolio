package glassfolio.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;

/**
 * One US recession, as dated by the NBER. FRED's USREC series gives one value
 * per month: 1 for a recession month, 0 otherwise.
 *
 * @param start the first day of the first recession month
 * @param end   the first day after the recession, not included
 */
public record Recession(LocalDate start, LocalDate end) {
    /** The FRED series that marks recession months. */
    public static final String SERIES_ID = "USREC";
    private static final double FLAG_CUTOFF = 0.5; // USREC is only ever 0 or 1

    /**
     * Checks the dates.
     *
     * @throws IllegalArgumentException if a date is missing or the end isn't after the start
     */
    public Recession {
        if (start == null || end == null || !end.isAfter(start)) {
            throw new IllegalArgumentException("A recession needs a start before its end");
        }
    }

    /**
     * Tells whether a day is inside this recession.
     *
     * @param day the day to check
     * @return true if the day is on or after the start and before the end
     * @throws IllegalArgumentException if day is null
     */
    public boolean contains(LocalDate day) {
        if (day == null) {
            throw new IllegalArgumentException("contains needs a day");
        }
        return !day.isBefore(start) && day.isBefore(end);
    }

    /**
     * Joins runs of recession months into recessions.
     *
     * @param monthlyFlags USREC values by month, oldest first
     * @return the recessions, oldest first; one still going at the end runs to the end of its last month
     * @throws IllegalArgumentException if the map is null
     */
    public static List<Recession> fromMonthlyFlags(SortedMap<LocalDate, Double> monthlyFlags) {
        if (monthlyFlags == null) {
            throw new IllegalArgumentException("Recession needs the monthly flags");
        }
        List<Recession> recessions = new ArrayList<>();
        LocalDate start = null;
        for (Map.Entry<LocalDate, Double> month : monthlyFlags.entrySet()) {
            boolean inRecession = month.getValue() > FLAG_CUTOFF;
            if (inRecession && start == null) {
                start = month.getKey();
            } else if (!inRecession && start != null) {
                recessions.add(new Recession(start, month.getKey()));
                start = null;
            }
        }
        if (start != null) {
            recessions.add(new Recession(start, monthlyFlags.lastKey().plusMonths(1)));
        }
        return recessions;
    }
}
