package glassfolio.gui;

import glassfolio.data.HistoryCache;
import glassfolio.model.LongHistory;
import glassfolio.model.Period;
import glassfolio.model.Recession;
import glassfolio.model.Stock;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.SortedMap;
import java.util.function.DoubleFunction;
import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * The chart card on the results screen: one line per index, with a picker for
 * the past week, month, three months, year or ten years. Every line is drawn as
 * percent change, so indexes with very different prices fit on one scale.
 * Pointing at the chart shows each index's change on that day (see
 * {@link ChartReadout}). The ten-year view loads in the background and shades
 * US recessions.
 */
final class IndexChart {
    private static final double CHART_HEIGHT = 260; // the chart's smallest height; it grows into spare room
    private static final double CARD_SPACING = 4;
    private static final Insets CARD_PADDING = new Insets(16, 18, 10, 18);
    private static final double HEADER_SPACING = 12;
    private static final int MONTHS_PER_YEAR = 12;
    private static final int DATE_TICKS = 6;
    private static final double DAYS_PER_YEAR = 365;
    private static final int DAYS_PER_POINT = 5; // one point a week keeps ten years quick to draw and read
    private static final String TOP_LINE_STYLE = "-fx-stroke-width: 4px;"; // tells the top pick apart without color
    private static final String HEADING_STYLE = Styles.SECTION;
    private static final String LOADING_TEXT = "Loading ten years from FRED...";
    private static final String LOAD_FAILED_TEXT = "Couldn't load ten years.";
    private static final String TOO_FEW_DAYS_TEXT = "Not enough data to draw ten years.";
    private static final String RECESSION_NOTE = "Grey bands are US recessions.";
    private static final String NO_RECESSION_NOTE = "No US recessions in these ten years.";
    private static final System.Logger LOG = System.getLogger(IndexChart.class.getName());
    private static final String RECESSION_TAG = "  ·  recession";
    private static final DateTimeFormatter MONTH_TICK = DateTimeFormatter.ofPattern("MMM", Locale.US);
    private static final DateTimeFormatter TICK_DATE = DateTimeFormatter.ofPattern("MMM d", Locale.US);
    private static final DateTimeFormatter YEAR_TICK = DateTimeFormatter.ofPattern("yyyy", Locale.US);
    private static final DateTimeFormatter HOVER_DATE = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);

    /** Not used: this class only holds static helpers. */
    private IndexChart() {
    }

    /**
     * What the ten-year view needs, loaded together in the background.
     *
     * @param history    the indexes lined up on their shared days
     * @param recessions the US recessions in those years
     */
    private record LongView(LongHistory history, List<Recession> recessions) { }

    /**
     * Builds the chart card, showing the past year first.
     *
     * @param indexes   the indexes to draw
     * @param history   where each index's past comes from
     * @param topTicker the top pick's series id, drawn thicker; null if there is none
     * @return the card
     */
    static VBox build(List<Stock> indexes, HistoryCache history, String topTicker) {
        Label heading = new Label();
        heading.setStyle(HEADING_STYLE);
        StackPane holder = new StackPane();
        VBox.setVgrow(holder, Priority.ALWAYS);

        ToggleGroup group = new ToggleGroup();
        HBox picker = new HBox();
        picker.setStyle(Styles.WELL);
        for (Period period : Period.values()) {
            ToggleButton choice = new ToggleButton(period.label());
            choice.setUserData(period);
            choice.setToggleGroup(group);
            choice.setStyle(Styles.SEGMENT);
            choice.selectedProperty().addListener((obs, was, selected) ->
                    choice.setStyle(selected ? Styles.SEGMENT_SELECTED : Styles.SEGMENT));
            picker.getChildren().add(choice);
        }
        group.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null) { // clicking the picked period again keeps it picked
                old.setSelected(true);
                return;
            }
            Period period = (Period) now.getUserData();
            heading.setText("How each index moved over the past " + period.label().replace("1 ", ""));
            if (period == Period.TEN_YEARS) {
                showLongChart(holder, group, indexes, history, topTicker);
            } else {
                holder.getChildren().setAll(buildChart(indexes, history, topTicker, period));
            }
        });
        group.selectToggle(group.getToggles().get(Period.YEAR.ordinal()));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(HEADER_SPACING, Styles.sectionTitle(heading, Styles.ICON_LINE), spacer, picker);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox card = new VBox(CARD_SPACING, header, holder);
        card.setPadding(CARD_PADDING);
        card.setStyle(Styles.SOLID_CARD);
        card.getProperties().put(Motion.ON_REVEAL, (Runnable) () -> Motion.drawLines(holder)); // lines trace in
        return card;
    }

    /**
     * Builds the chart for one period of the past year, with its hover readout.
     *
     * @param indexes   the indexes to draw
     * @param history   where each index's past year comes from
     * @param topTicker the top pick's series id, drawn thicker; null if there is none
     * @param period    how much of the year to show
     * @return the chart inside its readout layer
     */
    private static StackPane buildChart(List<Stock> indexes, HistoryCache history, String topTicker, Period period) {
        int yearLastDay = 0;
        List<List<Double>> windows = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (Stock stock : indexes) {
            List<Double> year = history.getPercentChange(stock.getTicker());
            yearLastDay = Math.max(yearLastDay, year.size() - 1);
            windows.add(period.window(year));
            names.add(stock.getName());
        }
        int lastDay = windows.stream().mapToInt(List::size).max().orElse(1) - 1;
        // shortcut: assumes every index has the same days (true for FRED's three indexes); store dates to drop this
        int firstYearDay = yearLastDay - lastDay; // where this window starts within the year
        int yearEnd = yearLastDay;

        double axisEnd = Math.max(lastDay, 1);
        boolean isYear = period == Period.YEAR;
        NumberAxis days = new NumberAxis(0, axisEnd, isYear ? axisEnd / MONTHS_PER_YEAR : Math.max(1, Math.round(axisEnd / DATE_TICKS)));
        days.setMinorTickVisible(false);
        days.setTickLabelFormatter(labels(day -> dateOf(firstYearDay + day, yearEnd), isYear ? MONTH_TICK : TICK_DATE));
        NumberAxis change = percentAxis();

        LineChart<Number, Number> chart = new LineChart<>(days, change);
        addLines(chart, indexes, names, windows, topTicker);
        return ChartReadout.attach(chart, days, change, names, windows,
                day -> dateOf(firstYearDay + day, yearEnd).format(HOVER_DATE));
    }

    /**
     * Shows a loading line, then loads ten years of every index and the
     * recession months in the background and swaps in the chart. If the user
     * picks another period first, the result is dropped.
     *
     * @param holder    where the chart goes
     * @param group     the period picker, to check it still shows ten years
     * @param indexes   the indexes to draw
     * @param history   where the dated values come from; it keeps them, so a second visit is instant
     * @param topTicker the top pick's series id, drawn thicker; null if there is none
     */
    private static void showLongChart(StackPane holder, ToggleGroup group, List<Stock> indexes,
                                      HistoryCache history, String topTicker) {
        Label status = new Label(LOADING_TEXT);
        status.setStyle(Styles.META);
        holder.getChildren().setAll(status);
        LocalDate start = LocalDate.now().minusYears(Period.LONG_YEARS);
        Task<LongView> load = new Task<>() {
            @Override
            protected LongView call() throws IOException, InterruptedException {
                List<SortedMap<LocalDate, Double>> prices = new ArrayList<>();
                for (Stock stock : indexes) {
                    prices.add(history.getDatedValues(stock.getTicker(), start));
                }
                return new LongView(new LongHistory(prices, DAYS_PER_POINT),
                        Recession.fromMonthlyFlags(history.getDatedValues(Recession.SERIES_ID, start)));
            }
        };
        load.setOnSucceeded(e -> {
            if (group.getSelectedToggle().getUserData() == Period.TEN_YEARS) {
                holder.getChildren().setAll(buildLongChart(indexes, topTicker, load.getValue()));
            }
        });
        load.setOnFailed(e -> {
            Throwable error = load.getException();
            LOG.log(System.Logger.Level.WARNING, "Ten-year load failed: "
                    + (error == null ? "unknown" : error.getClass().getSimpleName()));
            // FredClient's IOException messages are written for users; anything else stays generic
            status.setText(error instanceof IOException ? LOAD_FAILED_TEXT + " " + error.getMessage() : LOAD_FAILED_TEXT);
            status.setStyle(Styles.META + Styles.ERROR);
        });
        StockApp.startInBackground(load);
    }

    /**
     * Builds the ten-year chart with recession bands and a note naming the source.
     *
     * @param indexes   the indexes, in the order their prices were loaded
     * @param topTicker the top pick's series id, drawn thicker; null if there is none
     * @param view      the loaded prices and recessions
     * @return the chart and its note
     */
    private static Node buildLongChart(List<Stock> indexes, String topTicker, LongView view) {
        List<LocalDate> dates = view.history().days();
        int lastDay = dates.size() - 1;
        List<String> names = new ArrayList<>();
        List<List<Double>> lines = new ArrayList<>();
        for (int i = 0; i < indexes.size(); i++) {
            names.add(indexes.get(i).getName());
            lines.add(view.history().percentChange(i));
        }
        if (dates.size() < 2 || lines.stream().allMatch(List::isEmpty)) { // nothing the readout could point at
            Label empty = new Label(TOO_FEW_DAYS_TEXT);
            empty.setStyle(Styles.META);
            return empty;
        }
        List<ShadedLineChart.Span> spans = new ArrayList<>();
        for (Recession recession : view.recessions()) {
            int first = -1;
            int last = -1;
            for (int day = 0; day <= lastDay; day++) {
                if (recession.contains(dates.get(day))) {
                    first = first < 0 ? day : first;
                    last = day;
                }
            }
            if (first >= 0) {
                spans.add(new ShadedLineChart.Span(first, Math.min(last + 1, lastDay)));
            }
        }

        NumberAxis days = new NumberAxis(0, lastDay, lastDay / (double) Period.LONG_YEARS);
        days.setMinorTickVisible(false);
        days.setTickLabelFormatter(labels(day -> dates.get(Math.clamp(Math.round(day), 0, lastDay)), YEAR_TICK));
        NumberAxis change = percentAxis();
        LineChart<Number, Number> chart = new ShadedLineChart(days, change, spans);
        addLines(chart, indexes, names, lines, topTicker);
        StackPane withReadout = ChartReadout.attach(chart, days, change, names, lines, day -> {
            LocalDate date = dates.get(day);
            boolean inRecession = view.recessions().stream().anyMatch(r -> r.contains(date));
            return date.format(HOVER_DATE) + (inRecession ? RECESSION_TAG : "");
        });
        VBox.setVgrow(withReadout, Priority.ALWAYS);
        Label note = new Label(spans.isEmpty() ? NO_RECESSION_NOTE : RECESSION_NOTE);
        note.setStyle(Styles.META);
        return new VBox(CARD_SPACING, withReadout, note);
    }

    /** @return a y-axis labelled in whole percents, which read faster than "-2.5" */
    private static NumberAxis percentAxis() {
        NumberAxis change = new NumberAxis();
        change.setTickLabelFormatter(new StringConverter<>() {
            @Override
            public String toString(Number value) {
                return Math.round(value.doubleValue()) + "%";
            }

            @Override
            public Number fromString(String text) {
                throw new UnsupportedOperationException("the axis only shows labels");
            }
        });
        return change;
    }

    /**
     * Sets the chart up and draws one line per index.
     *
     * @param chart     the empty chart
     * @param indexes   the indexes, in line order
     * @param names     each line's name
     * @param lines     each line's values by day
     * @param topTicker the top pick's series id, drawn thicker; null if there is none
     */
    private static void addLines(LineChart<Number, Number> chart, List<Stock> indexes, List<String> names,
                                 List<List<Double>> lines, String topTicker) {
        chart.setCreateSymbols(false);
        chart.setAnimated(false);
        chart.setMinHeight(CHART_HEIGHT);
        chart.setPrefHeight(CHART_HEIGHT); // grows into spare room; a large default forces scrolling
        for (int i = 0; i < indexes.size(); i++) {
            XYChart.Series<Number, Number> line = new XYChart.Series<>();
            line.setName(names.get(i));
            List<Double> values = lines.get(i);
            for (int day = 0; day < values.size(); day++) {
                line.getData().add(new XYChart.Data<>(day, values.get(day)));
            }
            chart.getData().add(line);
            if (indexes.get(i).getTicker().equals(topTicker)) {
                line.getNode().setStyle(line.getNode().getStyle() + TOP_LINE_STYLE);
            }
        }
    }

    /**
     * Estimates the calendar date of a trading-day number.
     *
     * @param day     the day number, 0 for a year ago
     * @param lastDay the number of the newest day, which is today
     * @return the estimated date
     */
    static LocalDate dateOf(double day, int lastDay) {
        // shortcut: spreads trading days evenly over 365 days; exact only if the cache kept dates
        long daysAgo = lastDay == 0 ? 0 : Math.round((lastDay - day) * DAYS_PER_YEAR / lastDay);
        return LocalDate.now().minusDays(daysAgo);
    }

    /**
     * Labels the x-axis with each point's date.
     *
     * @param date   turns a point's number into its date
     * @param format how to write the date, like "Nov", "Nov 12" or "2020"
     * @return the formatter for the x-axis
     */
    private static StringConverter<Number> labels(DoubleFunction<LocalDate> date, DateTimeFormatter format) {
        return new StringConverter<>() {
            @Override
            public String toString(Number day) {
                return date.apply(day.doubleValue()).format(format);
            }

            @Override
            public Number fromString(String text) {
                throw new UnsupportedOperationException("the axis only shows labels");
            }
        };
    }
}
