package glassfolio.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

/**
 * Adds a crosshair to a line chart: while the mouse is over the plot, a guide
 * line marks the nearest day, a dot sits on each line, and a small box lists
 * the date and every line's value. Reading by column means the user doesn't
 * have to hit a 2px line exactly.
 */
final class ChartReadout {
    private static final double DOT_RADIUS = 4;
    private static final double BOX_GAP = 12;
    private static final double BOX_SPACING = 3;
    private static final Insets BOX_PADDING = new Insets(8, 12, 8, 12);
    private static final String GUIDE_STYLE = "-fx-stroke: -text-3; -fx-stroke-width: 1;";
    private static final String BOX_STYLE = """
            -fx-background-color: -bg, -surface; -fx-background-radius: 12;
            -fx-border-color: -field-border; -fx-border-radius: 12;
            """;
    private static final String DATE_STYLE = Styles.META;
    private static final String VALUE_STYLE = Styles.DISPLAY + "-fx-font-size: 13px; -fx-text-fill: ";
    private static final String DOT_STYLE = "-fx-stroke: -surface; -fx-stroke-width: 2; -fx-fill: ";
    /** A faint band behind the hovered year, so the bars being read stand out. */
    private static final String BAND_STYLE = "-fx-fill: -text; -fx-opacity: 0.06;";

    /** Not used: this class only holds static helpers. */
    private ChartReadout() {
    }

    /**
     * Wraps a chart in a layer that shows the readout on hover.
     *
     * @param chart     the chart, already filled
     * @param days      its x-axis, one step per trading day
     * @param change    its y-axis
     * @param names     each line's name, in the chart's series order
     * @param values    each line's values by day, in the same order
     * @param dateLabel turns a day number into the date text
     * @return the chart with its readout layer, to put in the layout instead of the chart
     */
    static StackPane attach(LineChart<Number, Number> chart, NumberAxis days, NumberAxis change,
                            List<String> names, List<List<Double>> values, IntFunction<String> dateLabel) {
        Pane layer = new Pane();
        layer.setMouseTransparent(true); // the chart keeps every mouse event

        Line guide = new Line();
        guide.setStyle(GUIDE_STYLE);
        Label date = new Label();
        date.setStyle(DATE_STYLE);
        VBox box = new VBox(BOX_SPACING, date);
        box.setPadding(BOX_PADDING);
        box.setStyle(BOX_STYLE);
        List<Circle> dots = new ArrayList<>();
        List<Label> rows = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            String color = "-series-" + (i + 1) + ";"; // matches the line colors in the stylesheet
            Circle dot = new Circle(DOT_RADIUS);
            dot.setStyle(DOT_STYLE + color);
            dots.add(dot);
            Label row = new Label();
            row.setStyle(VALUE_STYLE + color);
            rows.add(row);
        }
        box.getChildren().addAll(rows);
        layer.getChildren().add(guide);
        layer.getChildren().addAll(dots);
        layer.getChildren().add(box);
        layer.getChildren().forEach(node -> node.setManaged(false));
        setShown(layer, false);

        int lastDay = values.stream().mapToInt(List::size).max().orElse(1) - 1;
        chart.addEventHandler(MouseEvent.MOUSE_MOVED, e -> {
            Node plot = chart.lookup(".chart-plot-background");
            Point2D inPlot = plot == null ? null : plot.sceneToLocal(e.getSceneX(), e.getSceneY());
            if (inPlot == null || !plot.getLayoutBounds().contains(inPlot)) {
                setShown(layer, false);
                return;
            }
            int day = (int) Math.round(days.getValueForDisplay(inPlot.getX()).doubleValue());
            day = Math.clamp(day, 0, lastDay);
            double x = days.getDisplayPosition(day);
            Point2D top = layer.sceneToLocal(plot.localToScene(x, 0));
            Point2D bottom = layer.sceneToLocal(plot.localToScene(x, plot.getLayoutBounds().getHeight()));
            guide.setStartX(top.getX());
            guide.setStartY(top.getY());
            guide.setEndX(bottom.getX());
            guide.setEndY(bottom.getY());

            date.setText(dateLabel.apply(day));
            for (int i = 0; i < names.size(); i++) {
                List<Double> line = values.get(i);
                boolean has = day < line.size();
                dots.get(i).setVisible(has);
                rows.get(i).setText(names.get(i) + "   "
                        + (has ? ResultsScreen.signedPercent(line.get(day)) : "no data"));
                if (has) {
                    Point2D point = layer.sceneToLocal(plot.localToScene(x, change.getDisplayPosition(line.get(day))));
                    dots.get(i).setCenterX(point.getX());
                    dots.get(i).setCenterY(point.getY());
                }
            }
            box.autosize();
            double boxX = top.getX() + BOX_GAP;
            if (boxX + box.getWidth() > layer.getWidth()) { // flip to the left near the right edge
                boxX = top.getX() - BOX_GAP - box.getWidth();
            }
            box.relocate(boxX, top.getY() + BOX_GAP);
            guide.setVisible(true);
            box.setVisible(true);
        });
        chart.addEventHandler(MouseEvent.MOUSE_EXITED, e -> setShown(layer, false));
        return new StackPane(chart, layer);
    }

    /**
     * Adds the same readout to a bar chart of yearly returns: while the mouse is
     * over a year, a faint band marks it and the box lists every index's return
     * that year. The layer takes no mouse events, so it can never flicker by
     * covering the bars it describes.
     *
     * @param chart   the bar chart, already filled
     * @param years   its category axis, one category per year
     * @param names   each index's name, in the chart's series order
     * @param returns each index's return by year, in the same order; 5.0 means +5%
     * @return the chart with its readout layer, to put in the layout instead of the chart
     */
    static StackPane attachBars(BarChart<String, Number> chart, CategoryAxis years, List<String> names,
                                List<? extends Map<Integer, Double>> returns) {
        Pane layer = new Pane();
        layer.setMouseTransparent(true);
        Rectangle band = new Rectangle();
        band.setStyle(BAND_STYLE);
        Label yearLabel = new Label();
        yearLabel.setStyle(DATE_STYLE);
        VBox box = new VBox(BOX_SPACING, yearLabel);
        box.setPadding(BOX_PADDING);
        box.setStyle(BOX_STYLE);
        List<Label> rows = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            Label row = new Label();
            row.setStyle(VALUE_STYLE + "-series-" + (i + 1) + ";"); // matches the bar colors in the stylesheet
            rows.add(row);
        }
        box.getChildren().addAll(rows);
        layer.getChildren().addAll(band, box);
        layer.getChildren().forEach(node -> node.setManaged(false));
        setShown(layer, false);

        chart.addEventHandler(MouseEvent.MOUSE_MOVED, e -> {
            Node plot = chart.lookup(".chart-plot-background");
            Point2D inPlot = plot == null ? null : plot.sceneToLocal(e.getSceneX(), e.getSceneY());
            String year = inPlot == null || !plot.getLayoutBounds().contains(inPlot)
                    ? null : years.getValueForDisplay(inPlot.getX());
            if (year == null) {
                setShown(layer, false);
                return;
            }
            double center = years.getDisplayPosition(year);
            double half = years.getCategorySpacing() / 2;
            Point2D top = layer.sceneToLocal(plot.localToScene(center - half, 0));
            Point2D bottom = layer.sceneToLocal(plot.localToScene(center + half, plot.getLayoutBounds().getHeight()));
            band.setX(top.getX());
            band.setY(top.getY());
            band.setWidth(bottom.getX() - top.getX());
            band.setHeight(bottom.getY() - top.getY());

            yearLabel.setText(year);
            int asNumber = Integer.parseInt(year);
            for (int i = 0; i < names.size(); i++) {
                Double percent = returns.get(i).get(asNumber);
                rows.get(i).setText(names.get(i) + "   "
                        + (percent == null ? "no data" : ResultsScreen.signedPercent(percent)));
            }
            box.autosize();
            double boxX = bottom.getX() + BOX_GAP;
            if (boxX + box.getWidth() > layer.getWidth()) { // flip to the left near the right edge
                boxX = top.getX() - BOX_GAP - box.getWidth();
            }
            box.relocate(boxX, top.getY() + BOX_GAP);
            setShown(layer, true);
        });
        chart.addEventHandler(MouseEvent.MOUSE_EXITED, e -> setShown(layer, false));
        return new StackPane(chart, layer);
    }

    /**
     * Shows or hides everything in the readout layer.
     *
     * @param layer the readout layer
     * @param shown true to show
     */
    private static void setShown(Pane layer, boolean shown) {
        layer.getChildren().forEach(node -> node.setVisible(shown));
    }
}
