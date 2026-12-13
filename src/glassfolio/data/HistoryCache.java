package glassfolio.data;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Wraps another MarketDataSource and remembers every series it loads, so the
 * GUI can chart an index's past year without asking FRED a second time
 * (Decorator pattern: same interface as the source, one extra behavior).
 */
public class HistoryCache implements MarketDataSource {
    private static final double PERCENT = 100;

    private final MarketDataSource source;
    // Filled on the background loading thread, read on the JavaFX thread
    private final Map<String, List<Double>> history = new ConcurrentHashMap<>();
    private final Map<String, SortedMap<LocalDate, Double>> dated = new ConcurrentHashMap<>(); // key: "series@start"

    /**
     * @param source the real data source to load from
     * @throws IllegalArgumentException if source is null
     */
    public HistoryCache(MarketDataSource source) {
        if (source == null) {
            throw new IllegalArgumentException("HistoryCache needs a data source");
        }
        this.source = source;
    }

    /** {@inheritDoc} Returns a saved copy when this series was already loaded. */
    @Override
    public List<Double> getValues(String seriesId, LocalDate startDate, String units)
            throws IOException, InterruptedException {
        List<Double> values = source.getValues(seriesId, startDate, units);
        if (LEVELS.equals(units)) { // the charts only use plain values
            history.put(seriesId, List.copyOf(values));
        }
        return values;
    }

    /**
     * Loads a dated series once; asking again with the same start date gives the
     * saved copy, so flipping the chart back to a long period doesn't hit FRED again.
     */
    @Override
    public SortedMap<LocalDate, Double> getDatedValues(String seriesId, LocalDate startDate)
            throws IOException, InterruptedException {
        String key = seriesId + "@" + startDate;
        SortedMap<LocalDate, Double> saved = dated.get(key);
        if (saved == null) {
            saved = Collections.unmodifiableSortedMap(new TreeMap<>(source.getDatedValues(seriesId, startDate)));
            dated.put(key, saved);
        }
        return saved;
    }

    /**
     * Gives the last loaded values of a series as percent change from its first day.
     *
     * @param seriesId the series id, for example "SP500"
     * @return the changes, oldest first, 5.0 means +5%; empty if the series was never loaded
     */
    public List<Double> getPercentChange(String seriesId) {
        List<Double> values = history.getOrDefault(seriesId, List.of());
        List<Double> changes = new ArrayList<>(values.size());
        if (values.isEmpty()) {
            return changes;
        }
        double first = values.get(0);
        if (!(first > 0)) { // percent change from 0 is meaningless
            return changes;
        }
        for (double value : values) {
            changes.add((value / first - 1) * PERCENT);
        }
        return changes;
    }
}
