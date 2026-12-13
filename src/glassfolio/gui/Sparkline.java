package glassfolio.gui;

import java.util.List;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.StrokeLineJoin;

/**
 * A tiny trend line with no axes, green if the series ended higher than it
 * started and red if lower. Used on the start screen and the results screen.
 */
public final class Sparkline {
    private static final double STROKE = 2;
    private static final double AREA_STROKE = 2.5;
    private static final double AREA_TOP_ROOM = 6; // keeps the line's peak from touching the top edge

    /** Not used: this class only holds static helpers. */
    private Sparkline() {
    }

    /**
     * Draws the trend line.
     *
     * @param values the series, oldest first
     * @param up     whether the series ended higher than it started
     * @param width  the line's width in pixels
     * @param height the line's height in pixels
     * @return a pane of exactly that size holding the line
     */
    public static Pane build(List<Double> values, boolean up, double width, double height) {
        Pane pane = new Pane();
        pane.setMinSize(width, height);
        pane.setMaxSize(width, height);
        if (values.size() < 2) {
            return pane;
        }
        double min = values.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        double max = values.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        double range = (max == min) ? 1 : max - min; // flat line: avoid dividing by zero

        Polyline line = new Polyline();
        for (int i = 0; i < values.size(); i++) {
            double x = i * width / (values.size() - 1);
            double y = height - (values.get(i) - min) / range * height;
            line.getPoints().addAll(x, y);
        }
        line.setStyle("-fx-stroke: " + (up ? Styles.UP : Styles.DOWN) + ";");
        line.setAccessibleText("Past year trend, " + (up ? "up" : "down"));
        line.setStrokeWidth(STROKE);
        line.setStrokeLineJoin(StrokeLineJoin.ROUND);
        pane.getChildren().add(line);
        return pane;
    }

    /**
     * Draws a wide trend with the area under it filled in a fading glow of the
     * line's color, for a hero chart. It stretches to the width it is given, and
     * traces itself from left to right the first time it is shown.
     *
     * @param values the series, oldest first
     * @param color  the line's named color, for example "-accent"
     * @param height the chart's height in pixels
     * @return the chart
     */
    public static Pane buildArea(List<Double> values, String color, double height) {
        Pane pane = new Pane();
        pane.setMinHeight(height);
        pane.setPrefHeight(height);
        pane.setMaxHeight(height);
        pane.setMinWidth(0);
        if (values.size() < 2) {
            return pane;
        }
        Polygon glow = new Polygon();
        glow.setStyle("-fx-fill: linear-gradient(to bottom, " + color + ", transparent); -fx-opacity: 0.28;");
        Polyline line = new Polyline();
        line.getStyleClass().add("chart-series-line"); // so Motion.drawLines can trace it like the other charts
        line.setStyle("-fx-stroke: " + color + "; -fx-stroke-width: " + AREA_STROKE + ";");
        line.setStrokeLineJoin(StrokeLineJoin.ROUND);
        pane.getChildren().addAll(glow, line);
        double min = values.stream().mapToDouble(Double::doubleValue).min().orElse(0);
        double max = values.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        double range = (max == min) ? 1 : max - min;
        boolean[] traced = {false};
        pane.widthProperty().addListener((obs, old, size) -> {
            double width = size.doubleValue();
            line.getPoints().clear();
            glow.getPoints().setAll(0.0, height);
            for (int i = 0; i < values.size(); i++) {
                double x = i * width / (values.size() - 1);
                double y = AREA_TOP_ROOM + (height - AREA_TOP_ROOM) * (1 - (values.get(i) - min) / range);
                line.getPoints().addAll(x, y);
                glow.getPoints().addAll(x, y);
            }
            glow.getPoints().addAll(width, height);
            if (width > 0 && !traced[0]) {
                traced[0] = true;
                Motion.drawLines(pane);
            }
        });
        return pane;
    }
}
