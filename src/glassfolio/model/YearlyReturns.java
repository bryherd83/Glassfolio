package glassfolio.model;

import java.time.LocalDate;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Turns daily prices into one return per calendar year: from the last close of
 * one year to the last close of the next. Only finished years count, so a
 * half-over year never looks like a full one.
 */
public final class YearlyReturns {
    private static final double PERCENT = 100;

    /** Not used: this class only holds static helpers. */
    private YearlyReturns() {
    }

    /**
     * Works out each finished year's return.
     *
     * @param prices      daily prices by date, oldest first
     * @param currentYear the year still in progress; it and later years are left out
     * @return each year's return in percent, 5.0 means +5%, oldest first; the first year in the data is
     *         left out because it has no earlier close to start from
     * @throws IllegalArgumentException if prices is null or holds a price of 0 or less
     */
    public static SortedMap<Integer, Double> of(SortedMap<LocalDate, Double> prices, int currentYear) {
        if (prices == null) {
            throw new IllegalArgumentException("YearlyReturns needs the prices");
        }
        SortedMap<Integer, Double> yearEnd = new TreeMap<>();
        for (Map.Entry<LocalDate, Double> day : prices.entrySet()) {
            if (!(day.getValue() > 0)) {
                throw new IllegalArgumentException("Prices must be above 0");
            }
            yearEnd.put(day.getKey().getYear(), day.getValue()); // later days overwrite, so the last close stays
        }
        SortedMap<Integer, Double> returns = new TreeMap<>();
        for (int year : yearEnd.keySet()) {
            Double before = yearEnd.get(year - 1);
            if (before != null && year < currentYear) {
                returns.put(year, (yearEnd.get(year) / before - 1) * PERCENT);
            }
        }
        return returns;
    }
}
