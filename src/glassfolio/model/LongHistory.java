package glassfolio.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeSet;

/**
 * Several dated price series lined up on the days they all share, each turned
 * into percent change from that first shared day. Used for the ten-year chart,
 * where the indexes don't all start on the same day.
 */
public final class LongHistory {
    private static final double PERCENT = 100;

    private final List<LocalDate> days;
    private final List<List<Double>> changes;

    /**
     * Lines the series up and works out each one's percent change.
     *
     * @param series each index's prices by date
     * @param step   keep every step-th shared day (5 keeps about one day a week); the newest day is always kept
     * @throws IllegalArgumentException if series is null or step is under 1
     */
    public LongHistory(List<SortedMap<LocalDate, Double>> series, int step) {
        if (series == null || step < 1) {
            throw new IllegalArgumentException("LongHistory needs the series and a step of at least 1");
        }
        TreeSet<LocalDate> shared = new TreeSet<>();
        if (!series.isEmpty()) {
            shared.addAll(series.get(0).keySet());
            series.forEach(prices -> shared.retainAll(prices.keySet()));
        }
        List<LocalDate> all = new ArrayList<>(shared);
        List<LocalDate> kept = new ArrayList<>();
        for (int i = 0; i < all.size(); i += step) {
            kept.add(all.get(i));
        }
        if (!all.isEmpty() && !kept.getLast().equals(all.getLast())) {
            kept.add(all.getLast());
        }
        days = Collections.unmodifiableList(kept);

        List<List<Double>> lines = new ArrayList<>();
        for (SortedMap<LocalDate, Double> prices : series) {
            List<Double> line = new ArrayList<>();
            double first = days.isEmpty() ? 0 : prices.get(days.get(0));
            if (first > 0) { // percent change from 0 is meaningless
                for (LocalDate day : days) {
                    line.add((prices.get(day) / first - 1) * PERCENT);
                }
            }
            lines.add(Collections.unmodifiableList(line));
        }
        changes = Collections.unmodifiableList(lines);
    }

    /** @return the shared days that were kept, oldest first */
    public List<LocalDate> days() {
        return days;
    }

    /**
     * @param index which series, in the order they were given
     * @return that series' change since the first shared day, by day, 5.0 means +5%; empty if it can't be measured
     */
    public List<Double> percentChange(int index) {
        return changes.get(index);
    }
}
