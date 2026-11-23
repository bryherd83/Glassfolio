package glassfolio.gui;

import glassfolio.data.HistoryCache;
import glassfolio.model.Period;
import glassfolio.model.Stock;
import glassfolio.model.YearlyReturns;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeSet;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.util.StringConverter;

/**
 * The "How did each year go?" card on the results screen: one bar per index for each
 * finished year of the past ten, and a line naming the best and worst year.
 * The prices load in the background and are shared with the ten-year chart.
 */
final class YearBarsCard {
    private static final double CARD_SPACING = 8;
    private static final Insets CARD_PADDING = new Insets(16, 18, 12, 18);
    private static final double CHART_HEIGHT = 240;
    private static final double BAR_GAP = 2;
    private static final double CATEGORY_GAP = 10;
    private static final double TIP_DOT_RADIUS = 4;
    private static final double TIP_DOT_GAP = 6;
    private static final double TIP_LINE_GAP = 2;
    private static final String TIP_VALUE_STYLE = Styles.DISPLAY + "-fx-font-size: 20px; -fx-text-fill: ";
    private static final String HEADING_STYLE = Styles.SECTION;
    private static final String NOTE_STYLE = Styles.BODY;
    private static final String LOADING_TEXT = "Loading ten years... Each bar will be one calendar year's change.";
    private static final String FAILED_TEXT = "Couldn't load the yearly returns. Check your connection and reopen.";
    private static final String NO_YEARS_TEXT = "Not enough data for a year-by-year view.";
    private static final System.Logger LOG = System.getLogger(YearBarsCard.class.getName());

    private YearBarsCard() {
    }

    /**
     * One index's return in one year.
     *
     * @param index   the index's name
     * @param year    the calendar year
     * @param percent the return, 5.0 means +5%
     */
    private record YearReturn(String index, int year, double percent) { }

    /**
     * Builds the card and starts loading its data.
     *
     * @param indexes the indexes, in the chart's order so the bar colors match its lines
     * @param history where the dated prices come from
     * @return the card
     */
    static VBox build(List<Stock> indexes, HistoryCache history) {
        Label heading = new Label("How did each year go?");
        heading.setStyle(HEADING_STYLE);
        Label note = new Label(LOADING_TEXT);
        note.setStyle(NOTE_STYLE);
        note.setWrapText(true);
        VBox card = new VBox(CARD_SPACING, heading, note);
        card.setPadding(CARD_PADDING);
        card.setStyle(Styles.SOLID_CARD);

        LocalDate today = LocalDate.now(); // read once, so start and year can't straddle midnight on Dec 31
        LocalDate start = today.minusYears(Period.LONG_YEARS); // the same start as the chart, so the cache is shared
        int thisYear = today.getYear();
        Task<List<SortedMap<Integer, Double>>> load = new Task<>() {
            @Override
            protected List<SortedMap<Integer, Double>> call() throws IOException, InterruptedException {
                List<SortedMap<Integer, Double>> perIndex = new ArrayList<>();
                for (Stock stock : indexes) {
                    perIndex.add(YearlyReturns.of(history.getDatedValues(stock.getTicker(), start), thisYear));
                }
                return perIndex;
            }
        };
        load.setOnSucceeded(e -> show(card, note, indexes, load.getValue()));
        load.setOnFailed(e -> {
            Throwable error = load.getException();
            LOG.log(System.Logger.Level.WARNING, "Yearly returns unavailable: "
                    + (error == null ? "unknown" : error.getClass().getSimpleName()));
            note.setText(FAILED_TEXT);
        });
        StockApp.startInBackground(load);
        return card;
    }

    /**
     * Fills the card once the returns are in.
     *
     * @param card    the card
     * @param note    the line under the chart
     * @param indexes the indexes, in the same order as the returns
     * @param returns each index's yearly returns
     */
    private static void show(VBox card, Label note, List<Stock> indexes, List<SortedMap<Integer, Double>> returns) {
        TreeSet<Integer> allYears = new TreeSet<>();
        returns.forEach(r -> allYears.addAll(r.keySet()));
        if (allYears.isEmpty()) {
            note.setText(NO_YEARS_TEXT);
            return;
        }
        CategoryAxis yearAxis = new CategoryAxis();
        NumberAxis change = new NumberAxis();
        change.setTickLabelFormatter(new StringConverter<>() { // whole percents read faster than "-2.5"
            @Override
            public String toString(Number value) {
                return Math.round(value.doubleValue()) + "%";
            }

            @Override
            public Number fromString(String text) {
                throw new UnsupportedOperationException("the axis only shows labels");
            }
        });
        BarChart<String, Number> chart = new BarChart<>(yearAxis, change);
        chart.setAnimated(false);
        chart.setBarGap(BAR_GAP);
        chart.setCategoryGap(CATEGORY_GAP);
        chart.setMinHeight(CHART_HEIGHT);
        chart.setPrefHeight(CHART_HEIGHT);

        YearReturn best = null;
        YearReturn worst = null;
        for (int i = 0; i < indexes.size(); i++) {
            XYChart.Series<String, Number> bars = new XYChart.Series<>();
            bars.setName(indexes.get(i).getName());
            for (int year : allYears) {
                Double percent = returns.get(i).get(year);
                if (percent == null) {
                    continue; // an index that started later has no bar for that year
                }
                bars.getData().add(new XYChart.Data<>(String.valueOf(year), percent));
                YearReturn one = new YearReturn(indexes.get(i).getName(), year, percent);
                best = best == null || percent > best.percent() ? one : best;
                worst = worst == null || percent < worst.percent() ? one : worst;
            }
            chart.getData().add(bars);
            addTips(bars, "-series-" + (i + 1)); // the bar nodes exist once their series is in the chart
        }
        note.setText(String.format("Best year: %d, %s %s. Worst year: %d, %s %s.",
                best.year(), best.index(), ResultsScreen.signedPercent(best.percent()),
                worst.year(), worst.index(), ResultsScreen.signedPercent(worst.percent())));
        card.getChildren().add(1, chart);
    }

    /**
     * Gives every bar in a series a tip, shown when the mouse rests on it: the
     * index with its color dot, the year's return in big type, and the year.
     * Screen readers already get the chart's own text for each bar, which the
     * chart keeps bound.
     *
     * @param bars  a series that is already in its chart
     * @param color the series' chart color, for example "-series-1"
     */
    private static void addTips(XYChart.Series<String, Number> bars, String color) {
        for (XYChart.Data<String, Number> bar : bars.getData()) {
            if (bar.getNode() == null) {
                continue; // no bar drawn for this value, so nothing to point at
            }
            double percent = bar.getYValue().doubleValue();
            Circle dot = new Circle(TIP_DOT_RADIUS);
            dot.setStyle("-fx-fill: " + color + ";");
            Label name = new Label(bars.getName());
            name.setStyle(Styles.META);
            HBox index = new HBox(TIP_DOT_GAP, dot, name);
            index.setAlignment(Pos.CENTER_LEFT);
            Label change = new Label(ResultsScreen.signedPercent(percent));
            change.setStyle(TIP_VALUE_STYLE + (percent >= 0 ? Styles.UP : Styles.DOWN) + ";");
            Label year = new Label("in " + bar.getXValue());
            year.setStyle(Styles.META);
            Tooltip tip = new Tooltip(String.format("%s, %s: %s", bars.getName(), bar.getXValue(), change.getText()));
            tip.setGraphic(new VBox(TIP_LINE_GAP, index, change, year));
            tip.setContentDisplay(ContentDisplay.GRAPHIC_ONLY); // the text stays as the plain version
            tip.setShowDelay(Styles.TIP_DELAY);
            Tooltip.install(bar.getNode(), tip);
        }
    }
}
