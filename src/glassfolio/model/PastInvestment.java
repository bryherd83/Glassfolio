package glassfolio.model;

import java.util.List;

/**
 * Answers "what would my money be worth today if I had put it in some time
 * ago?" from an index's past year. Looks back only; it never guesses the future.
 */
public final class PastInvestment {
    /** About how many trading days a month has (markets trade about 5 days a week). */
    public static final int TRADING_DAYS_PER_MONTH = 21;
    private static final double PERCENT = 100;

    /** Not used: this class only holds static helpers. */
    private PastInvestment() {
    }

    /**
     * Works out what an amount put in some trading days ago is worth on the newest day.
     *
     * @param amount             the money put in, in dollars
     * @param changeSinceYearAgo each day's change since a year ago in percent, oldest first
     * @param daysAgo            how many trading days ago it was put in; more than the year has starts at its first day
     * @return what the amount is worth on the newest day
     * @throws IllegalArgumentException if amount is negative or not finite, the list is null or empty,
     *                                  daysAgo is negative, or the start day is at -100%
     */
    public static double worth(double amount, List<Double> changeSinceYearAgo, int daysAgo) {
        if (!Double.isFinite(amount) || amount < 0) {
            throw new IllegalArgumentException("The amount must be a number of dollars, 0 or more");
        }
        if (changeSinceYearAgo == null || changeSinceYearAgo.isEmpty() || daysAgo < 0) {
            throw new IllegalArgumentException("PastInvestment needs a year of changes and a day count of 0 or more");
        }
        int lastDay = changeSinceYearAgo.size() - 1;
        double start = 1 + changeSinceYearAgo.get(Math.max(0, lastDay - daysAgo)) / PERCENT;
        if (start <= 0) {
            throw new IllegalArgumentException("A start at -100% leaves nothing to measure from");
        }
        return amount * (1 + changeSinceYearAgo.get(lastDay) / PERCENT) / start;
    }
}
