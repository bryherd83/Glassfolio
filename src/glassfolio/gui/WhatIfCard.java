package glassfolio.gui;

import glassfolio.data.HistoryCache;
import glassfolio.model.PastInvestment;
import glassfolio.model.Stock;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * The "What your money became" card on the results screen: a slider picks how
 * many months ago the budget was put in, and each index gets a bar measured from
 * the money put in: right for a gain, left for a loss, so the best and worst read
 * at a glance. Uses the past year only, so it shows what happened, not what will.
 */
final class WhatIfCard {
    private static final int MIN_MONTHS = 1;
    private static final int MAX_MONTHS = 12;
    private static final int START_MONTHS = 6;
    private static final double CARD_SPACING = 12;
    private static final double ROWS_SPACING = 10;
    private static final double ROW_SPACING = 16;
    private static final double VALUE_SPACING = 0;
    private static final double NAME_WIDTH = 220;
    private static final double VALUE_WIDTH = 120;
    private static final double BAR_HEIGHT = 12;
    private static final double TRACK_HEIGHT = 24;
    private static final double BASELINE_WIDTH = 2;
    /** The smallest change the bars are scaled to, so a quiet month doesn't look dramatic. */
    private static final double MIN_SCALE_PERCENT = 5;
    private static final Insets CARD_PADDING = new Insets(16, 18, 16, 18);
    private static final double PERCENT = 100;
    private static final Duration GROW_TIME = Duration.millis(900);
    private static final String HEADING_STYLE = Styles.SECTION;
    private static final String WHEN_STYLE = Styles.BODY;
    private static final String NAME_STYLE = Styles.LABEL;
    // values in ink, not the series color: the bar beside them carries which index it is
    private static final String WORTH_STYLE = Styles.DISPLAY + "-fx-font-size: 18px; -fx-text-fill: -text;";
    private static final String CHANGE_STYLE = Styles.META + "-fx-text-fill: ";
    private static final String BASELINE_STYLE = "-fx-background-color: -text-3;";
    // rounded only at the bar's data end; the end on the baseline stays square
    private static final String GAIN_BAR_STYLE = "-fx-background-radius: 0 4 4 0; -fx-background-color: ";
    private static final String LOSS_BAR_STYLE = "-fx-background-radius: 4 0 0 4; -fx-background-color: ";
    private static final String MONEY_FORMAT = "$%,.0f"; // whole dollars with thousands commas
    private static final String NO_DATA = "No data";
    private static final String PAST_ONLY_NOTE = "Past year only. Not a forecast.";

    /**
     * One index's row: its bar on the track and the labels beside it.
     *
     * @param stock  the index
     * @param color  its chart color, for example "-series-1"
     * @param year   its past year as percent change, oldest first
     * @param track  the area the bar is drawn in
     * @param bar    the bar
     * @param worth  the dollar value today
     * @param change the percent change
     * @param tip    the plain sentence shown when the mouse rests on the bar
     */
    private record BarRow(Stock stock, String color, List<Double> year, Pane track, Region bar,
                          Label worth, Label change, Tooltip tip) {
    }

    /** Not used: this class only holds static helpers. */
    private WhatIfCard() {
    }

    /**
     * Builds the card.
     *
     * @param indexes the indexes, in the chart's order so the colors match its lines
     * @param history where each index's past year comes from
     * @param budget  the user's budget in dollars
     * @return the card
     */
    static VBox build(List<Stock> indexes, HistoryCache history, double budget) {
        Label heading = new Label(String.format("What your $%,.0f became", budget));
        heading.setStyle(HEADING_STYLE);
        Label when = new Label();
        when.setStyle(WHEN_STYLE);

        Slider months = new Slider(MIN_MONTHS, MAX_MONTHS, START_MONTHS);
        months.setMajorTickUnit(1);
        months.setMinorTickCount(0);
        months.setSnapToTicks(true);
        months.setShowTickLabels(true);
        months.setAccessibleText("How many months ago the money was put in");

        List<BarRow> rows = new ArrayList<>();
        VBox chart = new VBox(ROWS_SPACING);
        for (int i = 0; i < indexes.size(); i++) {
            BarRow row = newRow(indexes.get(i), "-series-" + (i + 1), history);
            rows.add(row);
            chart.getChildren().add(layoutRow(row));
        }

        DoubleProperty grow = new SimpleDoubleProperty(1); // how much of each bar is drawn, 0 to 1
        Runnable refresh = () -> {
            int picked = monthsOf(months);
            when.setText(picked == 1 ? "Put in 1 month ago, worth today:"
                    : "Put in " + picked + " months ago, worth today:");
            showBars(rows, budget, picked, grow.get());
        };
        grow.addListener((obs, old, now) -> refresh.run());
        months.valueProperty().addListener((obs, old, now) -> refresh.run());
        for (BarRow row : rows) {
            row.track().widthProperty().addListener((obs, old, now) -> refresh.run()); // bars follow the card's width
        }
        refresh.run();

        HBox whenRow = new HBox(when);
        whenRow.setAlignment(Pos.CENTER_LEFT);
        Label pastOnly = new Label(PAST_ONLY_NOTE); // said on screen, not just in the code
        pastOnly.setStyle(Styles.META);
        VBox card = new VBox(CARD_SPACING, Styles.sectionTitle(heading, Styles.ICON_DOLLAR), whenRow, months, chart, pastOnly);
        card.setPadding(CARD_PADDING);
        card.setStyle(Styles.SOLID_CARD);
        // when the card scrolls into view, the bars grow out of the budget line
        card.getProperties().put(Motion.ON_REVEAL, (Runnable) () -> {
            grow.set(0);
            new Timeline(new KeyFrame(GROW_TIME, new KeyValue(grow, 1, Motion.EASE_OUT))).play();
        });
        return card;
    }

    /**
     * Makes the parts of one index's row.
     *
     * @param stock   the index
     * @param color   its chart color
     * @param history where its past year comes from
     * @return the row's parts
     */
    private static BarRow newRow(Stock stock, String color, HistoryCache history) {
        Region baseline = new Region();
        baseline.setStyle(BASELINE_STYLE);
        baseline.setManaged(false);
        Region bar = new Region();
        bar.setManaged(false); // placed by showBars, measured from the baseline
        Pane track = new Pane(bar, baseline);
        track.setPrefHeight(TRACK_HEIGHT);
        track.setMaxHeight(TRACK_HEIGHT); // stays centered on its row instead of stretching to the value's two lines
        track.setMinWidth(0);
        HBox.setHgrow(track, Priority.ALWAYS);
        // the baseline is the money put in, so it sits in the middle of the track
        track.widthProperty().addListener((obs, old, width) ->
                baseline.resizeRelocate((width.doubleValue() - BASELINE_WIDTH) / 2, 0, BASELINE_WIDTH, TRACK_HEIGHT));
        Label worth = new Label();
        worth.setStyle(WORTH_STYLE);
        Label change = new Label();
        Tooltip tip = new Tooltip();
        tip.setShowDelay(Styles.TIP_DELAY);
        Tooltip.install(track, tip);
        return new BarRow(stock, color, history.getPercentChange(stock.getTicker()), track, bar, worth, change, tip);
    }

    /**
     * Lays out one row: the index's name, its bar, then its value and change.
     *
     * @param row the row's parts
     * @return the row
     */
    private static HBox layoutRow(BarRow row) {
        Label name = new Label(row.stock().getName());
        name.setStyle(NAME_STYLE);
        name.setMinWidth(NAME_WIDTH);
        name.setPrefWidth(NAME_WIDTH);
        VBox value = new VBox(VALUE_SPACING, row.worth(), row.change());
        value.setAlignment(Pos.CENTER_RIGHT);
        value.setMinWidth(VALUE_WIDTH);
        value.setPrefWidth(VALUE_WIDTH);
        HBox line = new HBox(ROW_SPACING, name, row.track(), value);
        line.setAlignment(Pos.CENTER_LEFT);
        return line;
    }

    /**
     * Updates every row for the picked start. All bars share one scale, set by the
     * biggest change, so their lengths compare fairly.
     *
     * @param rows   the rows
     * @param budget the money put in
     * @param months how many months ago it was put in
     * @param grow   how much of each bar to draw, 0 to 1, for the grow-in animation
     */
    private static void showBars(List<BarRow> rows, double budget, int months, double grow) {
        double[] percents = new double[rows.size()];
        double scale = MIN_SCALE_PERCENT;
        for (int i = 0; i < rows.size(); i++) {
            BarRow row = rows.get(i);
            if (row.year().isEmpty()) {
                continue;
            }
            double value = PastInvestment.worth(budget, row.year(), months * PastInvestment.TRADING_DAYS_PER_MONTH);
            percents[i] = budget == 0 ? 0 : (value / budget - 1) * PERCENT;
            scale = Math.max(scale, Math.abs(percents[i]));
            row.worth().setText(String.format(MONEY_FORMAT, value));
            row.change().setText(ResultsScreen.signedPercent(percents[i]));
            row.change().setStyle(CHANGE_STYLE + (percents[i] >= 0 ? Styles.UP : Styles.DOWN) + ";");
            String tip = String.format("%s: $%,.0f put in %d month%s ago is worth %s today (%s).", row.stock().getName(),
                    budget, months, months == 1 ? "" : "s", row.worth().getText(), row.change().getText());
            row.tip().setText(tip);
            row.track().setAccessibleText(tip);
        }
        for (int i = 0; i < rows.size(); i++) {
            BarRow row = rows.get(i);
            if (row.year().isEmpty()) {
                row.worth().setText(NO_DATA);
                row.change().setText("");
                row.bar().setVisible(false);
                continue;
            }
            double half = row.track().getWidth() / 2;
            double length = Math.abs(percents[i]) / scale * half * grow;
            boolean gain = percents[i] >= 0;
            row.bar().setVisible(true);
            row.bar().setStyle((gain ? GAIN_BAR_STYLE : LOSS_BAR_STYLE) + row.color() + ";");
            row.bar().resizeRelocate(gain ? half : half - length, (TRACK_HEIGHT - BAR_HEIGHT) / 2, length, BAR_HEIGHT);
        }
    }

    /**
     * Reads the slider as whole months.
     *
     * @param slider the months slider
     * @return the picked number of months
     */
    private static int monthsOf(Slider slider) {
        return (int) Math.round(slider.getValue());
    }
}
