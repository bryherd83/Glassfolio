package glassfolio.gui;

import glassfolio.data.HistoryCache;
import glassfolio.model.PastInvestment;
import glassfolio.model.Stock;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * The "What your money became" card on the results screen: a slider picks how
 * many months ago the budget was put in, and each index shows what it would be
 * worth today. Uses the past year only, so it shows what happened, not what will.
 */
final class WhatIfCard {
    private static final int MIN_MONTHS = 1;
    private static final int MAX_MONTHS = 12;
    private static final int START_MONTHS = 6;
    private static final double CARD_SPACING = 12;
    private static final double ROW_SPACING = 10;
    private static final double VALUE_SPACING = 2;
    private static final Insets CARD_PADDING = new Insets(16, 18, 16, 18);
    private static final Insets VALUE_PADDING = new Insets(10, 14, 10, 14);
    private static final double PERCENT = 100;
    private static final String HEADING_STYLE = Styles.SECTION;
    private static final String WHEN_STYLE = Styles.BODY;
    private static final String NAME_STYLE = Styles.CAPS;
    private static final String WORTH_STYLE = Styles.DISPLAY + "-fx-font-size: 24px; -fx-text-fill: ";
    private static final String CHANGE_STYLE = Styles.META + "-fx-text-fill: ";
    private static final String VALUE_BOX_STYLE = "-fx-background-color: linear-gradient(to bottom right, -rank-bg, -tint-2);"
            + " -fx-background-radius: 16;";
    private static final String NO_DATA = "No data";
    private static final String PAST_ONLY_NOTE = "Past year only. Not a forecast.";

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

        HBox values = new HBox(ROW_SPACING);
        List<Runnable> updates = new ArrayList<>();
        for (int i = 0; i < indexes.size(); i++) {
            Stock stock = indexes.get(i);
            List<Double> year = history.getPercentChange(stock.getTicker());
            Label name = new Label(stock.getName().toUpperCase(Locale.ROOT)); // JavaFX CSS has no text-transform
            name.setStyle(NAME_STYLE);
            Label worth = new Label();
            worth.setStyle(WORTH_STYLE + "-series-" + (i + 1) + ";"); // same color as the index's chart line
            Label change = new Label();
            VBox box = new VBox(VALUE_SPACING, name, worth, change);
            box.setPadding(VALUE_PADDING);
            box.setStyle(VALUE_BOX_STYLE);
            box.setPrefWidth(0); // every index gets the same share of the row
            HBox.setHgrow(box, Priority.ALWAYS);
            values.getChildren().add(box);
            updates.add(() -> showWorth(worth, change, year, budget, monthsOf(months)));
        }

        Runnable refresh = () -> {
            int picked = monthsOf(months);
            when.setText(picked == 1 ? "Put in 1 month ago, worth today:"
                    : "Put in " + picked + " months ago, worth today:");
            updates.forEach(Runnable::run);
        };
        months.valueProperty().addListener((obs, old, now) -> refresh.run());
        refresh.run();

        HBox whenRow = new HBox(when);
        whenRow.setAlignment(Pos.CENTER_LEFT);
        Label pastOnly = new Label(PAST_ONLY_NOTE); // said on screen, not just in the code
        pastOnly.setStyle(Styles.META);
        VBox card = new VBox(CARD_SPACING, heading, whenRow, months, values, pastOnly);
        card.setPadding(CARD_PADDING);
        card.setStyle(Styles.SOLID_CARD);
        return card;
    }

    /**
     * Shows one index's worth and change for the picked start.
     *
     * @param worth  where the dollar value goes
     * @param change where the percent change goes
     * @param year   the index's past year as percent change, oldest first
     * @param budget the money put in
     * @param months how many months ago it was put in
     */
    private static void showWorth(Label worth, Label change, List<Double> year, double budget, int months) {
        if (year.isEmpty()) {
            worth.setText(NO_DATA);
            change.setText("");
            return;
        }
        double value = PastInvestment.worth(budget, year, months * PastInvestment.TRADING_DAYS_PER_MONTH);
        double percent = budget == 0 ? 0 : (value / budget - 1) * PERCENT;
        worth.setText(String.format("$%,.0f", value));
        change.setText(ResultsScreen.signedPercent(percent));
        change.setStyle(CHANGE_STYLE + (percent >= 0 ? Styles.UP : Styles.DOWN) + ";");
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
