package glassfolio.gui;

import java.util.List;
import java.util.Objects;
import javafx.animation.AnimationTimer;
import javafx.beans.value.ObservableValue;
import javafx.geometry.VPos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.BlendMode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Window;

/**
 * The start screen's centerpiece: a ribbon of fine light lines that drift, twist
 * and flow like silk. The whole ribbon follows the shape of the market's past
 * year (see {@link #showData}), and the lines lean a little toward the mouse.
 * Drawn on one canvas each frame, so it stays smooth without thousands of nodes.
 */
public final class LightRibbons extends Pane {
    private static final int MONTHS_PER_YEAR = 12;
    /** A gentle rise until real data arrives, as shares of the ribbon's full height. */
    private static final double[] PLACEHOLDER_HEIGHTS = {0.35, 0.42, 0.38, 0.5, 0.47, 0.6, 0.56, 0.7};
    private static final int LINES = 44;
    private static final double STEP_PIXELS = 6;      // the distance between the points of one line
    private static final double LINE_WIDTH = 1.2;
    private static final double MIN_ALPHA = 0.10;     // the faint outer lines
    private static final double ALPHA_RANGE = 0.42;   // added toward the middle of the ribbon
    private static final double DATA_SPAN = 0.42;     // how much of the height the market's shape takes
    private static final double BASE = 0.70;         // where the ribbon's lowest point sits, as a share of the height
    private static final double SPREAD = 0.20;        // how far the ribbon fans out, as a share of the height
    private static final double TWIST = 2.4;          // how often the ribbon twists across the width
    private static final double WAVE = 0.035;         // the small ripple on each line, as a share of the height
    private static final double WAVE_TURNS = 5;       // ripples across the width
    private static final double TWIST_SPEED = 0.35;   // radians a second
    private static final double WAVE_SPEED = 0.8;     // radians a second
    private static final double PHASE_STEP = 0.11;    // how far each line's ripple runs behind the one before
    private static final double FLOW_IN_SECONDS = 2.2; // the ribbon opens out from a single line
    private static final double DATA_FOLLOW = 0.04;   // how fast the ribbon reshapes to new data
    private static final double PULL_REACH = 0.12;    // how far the mouse reaches, as a share of the width
    private static final double PULL_STRENGTH = 0.18; // how far a line bends toward the mouse
    private static final double MOUSE_FOLLOW = 0.08;
    private static final double NANOS_PER_SECOND = 1e9;
    private static final double CENTER = 0.5;
    private static final double EDGE_FADE = 0.16; // the share of the width over which each end fades out
    private static final double EASE_POWER = 3;   // how sharply the opening slows toward its end
    private static final double FULL_TURN = Math.PI * 2;
    private static final double MARK_RADIUS = 4.5;   // the dot on the year's high and low
    private static final double MARK_RING = 3;       // the halo around each dot, so it reads over the lines
    private static final double LABEL_GAP = 10;      // between the ribbon's outer line and a label
    private static final double TAG_PAD_X = 10;
    private static final double TAG_HEIGHT = 28;     // fits one line of the label font with room above and below
    private static final double HALO_ALPHA = 0.25;
    private static final double STEM_ALPHA = 0.6;    // the thin line from a dot to its label
    private static final Color DARK_TAG = Color.web("#09090b", 0.8);  // the dark theme's -bg, so a label sits on the page color
    private static final Color LIGHT_TAG = Color.rgb(255, 255, 255, 0.85); // white glass on the light page
    private static final Font LABEL_FONT = Font.font("Poppins SemiBold", 13);

    private final Canvas canvas = new Canvas();
    private final AnimationTimer timer;
    private double[] target = PLACEHOLDER_HEIGHTS;
    private double[] shown = PLACEHOLDER_HEIGHTS.clone();
    private Color startColor;
    private Color endColor;
    private BlendMode blend;
    private Color tagColor; // behind the high and low labels: the sky's own shade, nearly solid
    private long lastFrame = -1;
    private double time;
    private double flowIn = 1; // 0 to 1; the opening animation's progress
    private double mouseX = Double.NaN; // share of the width, or NaN when the mouse is away
    private double mouseY;
    private double pull; // eases toward 1 while the mouse is over the ribbon
    private boolean playing; // set by play(), so the ribbon resumes when its screen comes back
    private double[] values; // the real values behind the shape, or null while the placeholder shows
    private int highIndex;
    private int lowIndex;
    private String highLabel;
    private String lowLabel;
    private double highTagWidth; // measured once per data set, not every frame
    private double lowTagWidth;

    /**
     * Builds the ribbon. It fills whatever space its parent gives it.
     *
     * @param theme the starting theme, which sets the ribbon's colors
     */
    public LightRibbons(Theme theme) {
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());
        canvas.setManaged(false);
        getChildren().add(canvas);
        setMinSize(0, 0);
        setTheme(theme);
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double seconds = lastFrame < 0 ? 0 : (now - lastFrame) / NANOS_PER_SECOND;
                lastFrame = now;
                time += seconds;
                flowIn = Math.min(1, flowIn + seconds / FLOW_IN_SECONDS);
                draw();
            }
        };
        setOnMouseMoved(e -> {
            if (getWidth() <= 0 || getHeight() <= 0) {
                return;
            }
            mouseX = e.getX() / getWidth();
            mouseY = e.getY() / getHeight();
        });
        setOnMouseExited(e -> mouseX = Double.NaN);
        // only animate while on screen, so other screens don't pay for it
        ObservableValue<Window> window = sceneProperty().flatMap(Scene::windowProperty);
        window.addListener((obs, oldWindow, newWindow) -> {
            if (newWindow == null) {
                timer.stop();
                lastFrame = -1;
            } else if (playing) {
                timer.start();
            }
        });
    }

    /** Opens the ribbon out from a single line and starts it flowing. */
    public void play() {
        flowIn = 0;
        playing = true;
        timer.start();
    }

    /**
     * Picks one value per month from a year of daily values: the last trading
     * day of each twelfth of the year. Gives {@link #showData} its shape.
     *
     * @param daily the year's daily values, oldest first
     * @return up to 12 values, oldest first (fewer if there are fewer daily values)
     * @throws IllegalArgumentException if the list is null
     */
    public static double[] monthlyValues(List<Double> daily) {
        if (daily == null) {
            throw new IllegalArgumentException("Daily values are missing");
        }
        int months = Math.min(MONTHS_PER_YEAR, daily.size());
        double[] values = new double[months];
        for (int i = 0; i < months; i++) {
            int last = (int) Math.round((i + 1) * (double) daily.size() / months) - 1;
            values[i] = daily.get(last);
        }
        return values;
    }

    /**
     * Bends the ribbon into the shape of real values; it eases there from the shape it has now.
     *
     * @param values the values to follow, oldest first, at least 2
     * @throws IllegalArgumentException if there are fewer than 2 values
     */
    public void showData(double[] values) {
        if (values == null || values.length < 2) {
            throw new IllegalArgumentException("The ribbon needs at least 2 values");
        }
        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;
        for (int i = 0; i < values.length; i++) {
            if (values[i] > max) {
                max = values[i];
                highIndex = i;
            }
            if (values[i] < min) {
                min = values[i];
                lowIndex = i;
            }
        }
        this.values = values.clone();
        highLabel = String.format("High %+.1f%%", max);
        lowLabel = String.format("Low %+.1f%%", min);
        highTagWidth = tagWidth(highLabel);
        lowTagWidth = tagWidth(lowLabel);
        double range = (max == min) ? 1 : max - min; // flat data: avoid dividing by zero
        double[] heights = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            heights[i] = (values[i] - min) / range;
        }
        double[] from = new double[heights.length];
        for (int i = 0; i < from.length; i++) {
            from[i] = heightAt(shown, (double) i / (from.length - 1));
        }
        shown = from;
        target = heights;
    }

    /**
     * Recolors the ribbon for a theme: additive light on the dark sky, plain ink on the light one.
     *
     * @param theme the theme to use
     * @throws NullPointerException if theme is null
     */
    public void setTheme(Theme theme) {
        Objects.requireNonNull(theme, "theme");
        startColor = theme.artColor();
        endColor = theme.artGlowColor();
        blend = theme.glow() ? BlendMode.ADD : BlendMode.SRC_OVER;
        tagColor = theme.glow() ? DARK_TAG : LIGHT_TAG;
    }

    /** Draws one frame: every line of the ribbon, from the back to the front. */
    private void draw() {
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        GraphicsContext pen = canvas.getGraphicsContext2D();
        pen.clearRect(0, 0, width, height);
        if (width <= 0 || height <= 0) {
            return;
        }
        for (int i = 0; i < shown.length; i++) {
            shown[i] += (target[i] - shown[i]) * DATA_FOLLOW;
        }
        pull += ((Double.isNaN(mouseX) ? 0 : 1) - pull) * MOUSE_FOLLOW;
        double open = 1 - Math.pow(1 - flowIn, EASE_POWER); // ease out
        pen.setGlobalBlendMode(blend);
        pen.setLineWidth(LINE_WIDTH);
        int points = (int) (width / STEP_PIXELS) + 1;
        double[] xs = new double[points];
        double[] ys = new double[points];
        for (int line = 0; line < LINES; line++) {
            double place = (double) line / (LINES - 1) - CENTER; // -0.5 at one edge of the ribbon, 0.5 at the other
            double strength = 1 - Math.abs(place) * 2;           // 1 in the middle of the ribbon
            for (int p = 0; p < points; p++) {
                double across = (double) p / (points - 1);
                double middle = BASE - heightAt(shown, across) * DATA_SPAN;
                double twist = Math.cos(across * TWIST * FULL_TURN + time * TWIST_SPEED);
                double ripple = Math.sin(across * WAVE_TURNS * FULL_TURN - time * WAVE_SPEED + line * PHASE_STEP);
                double y = middle + place * SPREAD * twist * open + ripple * WAVE * strength * open;
                if (!Double.isNaN(mouseX)) { // lines near the mouse lean toward it
                    double near = Math.exp(-Math.pow((across - mouseX) / PULL_REACH, 2));
                    y += (mouseY - y) * near * PULL_STRENGTH * pull;
                }
                xs[p] = across * width;
                ys[p] = y * height;
            }
            double alpha = MIN_ALPHA + ALPHA_RANGE * strength;
            // each line fades in from nothing and back out, so the ribbon's ends melt into the sky
            pen.setStroke(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                    new Stop(0, fade(startColor, 0)), new Stop(EDGE_FADE, fade(startColor, alpha)),
                    new Stop(1 - EDGE_FADE, fade(endColor, alpha)), new Stop(1, fade(endColor, 0))));
            pen.strokePolyline(xs, ys, points);
        }
        pen.setGlobalBlendMode(BlendMode.SRC_OVER);
        if (values != null && highIndex != lowIndex) {
            pen.setGlobalAlpha(open); // the marks arrive with the ribbon
            mark(pen, highIndex, highLabel, highTagWidth, true);
            mark(pen, lowIndex, lowLabel, lowTagWidth, false);
            pen.setGlobalAlpha(1);
        }
    }

    /**
     * Pins one month of the real data to the ribbon: a dot on its center line
     * and a label with the change since the start of the year, so the shape can
     * be read, not just looked at.
     *
     * @param pen      the canvas to draw on
     * @param index    the month to mark
     * @param label    the label's text
     * @param tagWidth the label tag's width, measured once in showData
     * @param above    true to put the label over the dot, false under it
     */
    private void mark(GraphicsContext pen, int index, String label, double tagWidth, boolean above) {
        double width = canvas.getWidth();
        double height = canvas.getHeight();
        double across = (double) index / (values.length - 1);
        // the ends of the ribbon fade out, so a mark there moves in to where the lines are seen
        double shownAcross = Math.max(EDGE_FADE, Math.min(1 - EDGE_FADE, across));
        double x = shownAcross * width;
        double y = (BASE - heightAt(shown, shownAcross) * DATA_SPAN) * height;
        pen.setFill(fade(endColor, HALO_ALPHA));
        pen.fillOval(x - MARK_RADIUS - MARK_RING, y - MARK_RADIUS - MARK_RING,
                2 * (MARK_RADIUS + MARK_RING), 2 * (MARK_RADIUS + MARK_RING));
        pen.setFill(startColor);
        pen.fillOval(x - MARK_RADIUS, y - MARK_RADIUS, 2 * MARK_RADIUS, 2 * MARK_RADIUS);
        // the label sits past the ribbon's outer lines, so no line runs through the text
        double reach = SPREAD / 2 * height + LABEL_GAP;
        double tagY = above ? y - reach - TAG_HEIGHT : y + reach;
        pen.setStroke(fade(startColor, STEM_ALPHA));
        pen.setLineWidth(1);
        pen.strokeLine(x, y, x, above ? tagY + TAG_HEIGHT : tagY);
        drawTag(pen, label, tagWidth, x, tagY);
    }

    /**
     * Draws a label on a small solid tag, centered on x.
     *
     * @param pen   the canvas to draw on
     * @param text  the label
     * @param width the tag's width
     * @param x     the tag's center
     * @param top   the tag's top edge
     */
    private void drawTag(GraphicsContext pen, String text, double width, double x, double top) {
        pen.setFill(tagColor);
        pen.fillRoundRect(x - width / 2, top, width, TAG_HEIGHT, TAG_HEIGHT, TAG_HEIGHT);
        pen.setFill(startColor);
        pen.setFont(LABEL_FONT);
        pen.setTextAlign(TextAlignment.CENTER);
        pen.setTextBaseline(VPos.CENTER);
        pen.fillText(text, x, top + TAG_HEIGHT / 2);
    }

    /**
     * Measures how wide a label's tag must be.
     *
     * @param text the label
     * @return the tag's width, padding included
     */
    private static double tagWidth(String text) {
        Text probe = new Text(text);
        probe.setFont(LABEL_FONT);
        return probe.getLayoutBounds().getWidth() + 2 * TAG_PAD_X;
    }

    /**
     * Reads a height partway across, joining the values with straight lines.
     *
     * @param heights the heights, 0 to 1
     * @param across  0 at the left edge, 1 at the right
     * @return the height there
     */
    private static double heightAt(double[] heights, double across) {
        double at = across * (heights.length - 1);
        int left = (int) Math.floor(at);
        int right = Math.min(left + 1, heights.length - 1);
        return heights[left] + (heights[right] - heights[left]) * (at - left);
    }

    /**
     * Gives a color a new opacity.
     *
     * @param color the color
     * @param alpha the opacity, 0 to 1
     * @return the same color at that opacity
     */
    private static Color fade(Color color, double alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}
