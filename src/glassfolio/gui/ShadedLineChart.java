package glassfolio.gui;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.shape.Rectangle;

/**
 * A line chart that shades stretches of its x-axis behind the lines, used to
 * mark recessions. The bands follow the chart when the window is resized.
 */
final class ShadedLineChart extends LineChart<Number, Number> {
    private static final String BAND_STYLE = "-fx-fill: -text-3; -fx-opacity: 0.16;";
    private static final double MIN_BAND_WIDTH = 2;

    private final NumberAxis xAxis;
    private final List<Span> spans;
    private final List<Rectangle> bands = new ArrayList<>();

    /**
     * One shaded stretch, in x-axis units.
     *
     * @param from where the band starts
     * @param to   where the band ends
     */
    record Span(double from, double to) { }

    /**
     * Builds the chart with one band per span, behind where the lines will go.
     *
     * @param xAxis the x-axis
     * @param yAxis the y-axis
     * @param spans the stretches to shade
     */
    ShadedLineChart(NumberAxis xAxis, NumberAxis yAxis, List<Span> spans) {
        super(xAxis, yAxis);
        this.xAxis = xAxis;
        this.spans = List.copyOf(spans);
        for (int i = 0; i < this.spans.size(); i++) {
            Rectangle band = new Rectangle();
            band.setStyle(BAND_STYLE);
            band.setMouseTransparent(true);
            bands.add(band);
            getPlotChildren().add(0, band); // first, so the lines draw on top
        }
    }

    /** Lays out the line as usual, then places the shaded bands behind it. */
    @Override
    protected void layoutPlotChildren() {
        super.layoutPlotChildren();
        double height = getYAxis().getHeight();
        for (int i = 0; i < spans.size(); i++) {
            double from = xAxis.getDisplayPosition(spans.get(i).from());
            double to = xAxis.getDisplayPosition(spans.get(i).to());
            Rectangle band = bands.get(i);
            band.setX(from);
            band.setY(0);
            band.setWidth(Math.max(MIN_BAND_WIDTH, to - from));
            band.setHeight(height);
        }
    }
}
