package glassfolio.gui;

import glassfolio.model.MarketMood;
import java.util.Locale;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;

/**
 * A small gauge for the start screen that shows the market mood from the VIX:
 * a thin half-circle track with a colored arc that grows to today's value, the
 * number in the middle and the mood under it. The color follows the mood.
 * Hidden until real data arrives.
 */
final class MoodGauge {
    private static final double RADIUS = 44;
    private static final double TRACK_WIDTH = 7;
    private static final double VIX_MAX = 50; // the arc's far end; higher values fill it
    private static final double HALF_TURN = 180;
    private static final double SPACING = 2;
    private static final double VALUE_DROP = 14; // lowers the number into the open half-circle
    private static final Insets PADDING = new Insets(12, 18, 12, 18);
    private static final Duration GROW = Duration.millis(1200);
    private static final String CARD_STYLE = """
            -fx-background-color: -surface; -fx-background-radius: 18;
            -fx-border-color: -edge; -fx-border-radius: 18;
            """;
    private static final String TRACK_STYLE = "-fx-fill: transparent; -fx-stroke: -field-border; -fx-stroke-width: "
            + TRACK_WIDTH + ";";
    private static final String FILL_STYLE = "-fx-fill: transparent; -fx-stroke-width: " + TRACK_WIDTH + "; -fx-stroke: ";
    private static final String VALUE_STYLE = Styles.DISPLAY + "-fx-font-size: 22px; -fx-text-fill: -text;";
    private static final String MOOD_STYLE = Styles.HEADING + "-fx-font-size: 15px; -fx-text-fill: ";

    private final VBox card;
    private final Arc fill = new Arc();
    private final Label value = new Label();
    private final Label mood = new Label();
    private final Tooltip meaning = new Tooltip();
    private final Timeline grow = new Timeline();

    /** Builds the hidden gauge. */
    MoodGauge() {
        double center = RADIUS + TRACK_WIDTH;
        Arc track = arc(center); // the track also gives the dial its size, so the fill can start at zero
        fill.setCenterX(center);
        fill.setCenterY(center);
        fill.setRadiusX(RADIUS);
        fill.setRadiusY(RADIUS);
        fill.setStartAngle(HALF_TURN);
        fill.setType(ArcType.OPEN);
        fill.setStrokeLineCap(StrokeLineCap.ROUND);
        value.setStyle(VALUE_STYLE);
        value.setTranslateY(VALUE_DROP);
        StackPane dial = new StackPane(new Group(track, fill), value);
        dial.setPrefHeight(center + TRACK_WIDTH);

        Label title = new Label("Market mood".toUpperCase(Locale.ROOT)); // JavaFX CSS has no text-transform
        title.setStyle(Styles.CAPS);
        card = new VBox(SPACING, title, dial, mood);
        card.setAlignment(Pos.CENTER);
        card.setPadding(PADDING);
        card.setStyle(CARD_STYLE);
        card.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        card.setVisible(false); // shown once the VIX loads
        Tooltip.install(card, meaning);
    }

    /** @return the gauge, to place in a layout */
    Node node() {
        return card;
    }

    /**
     * Shows a VIX value and grows the arc to it.
     *
     * @param vix today's VIX close
     * @throws IllegalArgumentException if vix is negative or not a real number
     */
    void show(double vix) {
        MarketMood today = MarketMood.of(vix);
        String color = switch (today) {
            case CALM -> "-series-3";
            case NORMAL -> "-accent";
            case JUMPY -> "-down";
        };
        fill.setStyle(FILL_STYLE + color + ";");
        mood.setText(today.label());
        mood.setStyle(MOOD_STYLE + color + ";");
        value.setText(String.format("%.1f", vix));
        meaning.setText(today.meaning() + " The VIX is the expected swing of the S&P 500 over the next month.");
        card.setAccessibleText("Market mood " + today.label() + ", VIX " + value.getText());
        card.setVisible(true);
        fill.setLength(0);
        grow.stop(); // a second call starts over instead of fighting the first
        grow.getKeyFrames().setAll(new KeyFrame(GROW,
                new KeyValue(fill.lengthProperty(), -Math.min(vix, VIX_MAX) / VIX_MAX * HALF_TURN, Motion.EASE_OUT)));
        grow.playFromStart();
    }

    /**
     * Makes the grey half-circle track. A negative length draws clockwise, so it
     * runs from the left end over the top to the right end.
     *
     * @param center the dial's center, both x and y
     * @return the track
     */
    private static Arc arc(double center) {
        Arc arc = new Arc(center, center, RADIUS, RADIUS, HALF_TURN, -HALF_TURN);
        arc.setType(ArcType.OPEN);
        arc.setStrokeLineCap(StrokeLineCap.ROUND);
        arc.setStyle(TRACK_STYLE);
        return arc;
    }
}
