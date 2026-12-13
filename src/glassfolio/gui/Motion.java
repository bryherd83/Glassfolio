package glassfolio.gui;

import java.util.List;
import java.util.Locale;
import java.util.function.DoubleFunction;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.beans.InvalidationListener;
import javafx.beans.binding.Bindings;
import javafx.beans.Observable;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.PathElement;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Shape;
import javafx.util.Duration;

/**
 * The small animations every screen shares. Each one runs once in response to
 * something (a screen opening, the mouse entering or pressing), never on a loop.
 */
public final class Motion {
    private static final Duration ENTRANCE = Duration.millis(450);
    private static final double ENTRANCE_OFFSET = 30;
    private static final Duration HOVER = Duration.millis(150);
    private static final double PRESS_SCALE = 0.95;
    private static final Duration PRESS = Duration.millis(80);
    private static final Duration ROW_FADE = Duration.millis(350);
    private static final Duration ROW_STAGGER = Duration.millis(120);
    private static final double ROW_OFFSET = 16;
    private static final Duration DRAW_TIME = Duration.millis(1600);
    private static final String SHINE_KEY = "glassfolio.shine";
    private static final double SHINE_WIDTH = 0.12; // half the light band, as a share of the text's width
    private static final Duration SHINE_TIME = Duration.millis(1300);
    private static final Duration SHINE_DELAY = Duration.millis(700); // after the headline has faded in
    private static final double PERCENT = 100;
    /** A section's node property holding a Runnable to run the moment it is revealed, for its own motion. */
    public static final String ON_REVEAL = "glassfolio.onReveal";
    private static final Duration REVEAL = Duration.millis(650);
    private static final double REVEAL_OFFSET = 28;
    /** How far into the view a section must come before it reveals, so it isn't wasted on the last pixels. */
    private static final double REVEAL_MARGIN = 60;
    /** The edge a hovered card gets: the theme glow on both of its border lines. */
    private static final String HOVER_EDGE = "-fx-border-color: -edge, -edge;";
    private static final Duration COUNT = Duration.millis(900);
    /** Fast start, soft landing, so motion settles instead of stopping hard; shared so everything eases alike. */
    static final Interpolator EASE_OUT = Interpolator.SPLINE(0.2, 0.8, 0.2, 1);

    /** Not used: this class only holds static helpers. */
    private Motion() {
    }

    /**
     * Fades a node in while sliding it up. Call when its screen is shown.
     *
     * @param node the node to animate
     */
    public static void playEntrance(Node node) {
        FadeTransition fade = new FadeTransition(ENTRANCE, node);
        fade.setFromValue(0);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(ENTRANCE, node);
        slide.setFromY(ENTRANCE_OFFSET);
        slide.setToY(0);
        slide.setInterpolator(EASE_OUT);
        new ParallelTransition(fade, slide).play();
    }

    /**
     * Makes a button squish a little while it is pressed, so a click feels
     * physical. Hover only changes its colors: a button that moved under the
     * mouse could slide out from under the pointer near its edge and flicker
     * between hovered and not.
     *
     * @param button the button
     */
    public static void addHoverPop(Button button) {
        ScaleTransition scale = new ScaleTransition(HOVER, button);
        button.setOnMousePressed(e -> scaleTo(scale, PRESS, PRESS_SCALE));
        button.setOnMouseReleased(e -> scaleTo(scale, HOVER, 1));
    }

    /**
     * Restarts a scale animation from wherever the node is now.
     *
     * @param scale    the node's scale animation
     * @param duration how long it takes
     * @param target   the size to end at, 1 for normal
     */
    private static void scaleTo(ScaleTransition scale, Duration duration, double target) {
        scale.stop();
        scale.setDuration(duration);
        scale.setToX(target);
        scale.setToY(target);
        scale.playFromStart();
    }

    /**
     * Gives a card a glowing edge while the mouse is over it. Nothing moves: a
     * card that rose under the mouse could slide away from the pointer at its
     * edge and flicker between hovered and not.
     *
     * @param card the card, with its normal style already set
     */
    public static void addHoverEdge(Region card) {
        card.hoverProperty().addListener((obs, wasHover, hover) -> {
            String normal = card.getStyle().replace(HOVER_EDGE, "");
            card.setStyle(hover ? normal + HOVER_EDGE : normal);
        });
    }

    /**
     * Hides a section until it is scrolled into view, then lets it rise and fade
     * in once, so a long page builds itself as the user reads down it. If the
     * section holds a Runnable under {@link #ON_REVEAL}, it runs at that moment.
     *
     * @param scroll  the scroll pane the section sits in
     * @param section the section
     */
    public static void revealOnScroll(ScrollPane scroll, Node section) {
        section.setOpacity(0);
        section.setTranslateY(REVEAL_OFFSET);
        InvalidationListener check = new InvalidationListener() {
            @Override
            public void invalidated(Observable obs) {
                // measured in the scroll pane's own terms: screen positions are wrong until it has its real size
                double viewHeight = scroll.getViewportBounds().getHeight();
                double contentHeight = scroll.getContent() == null ? 0 : scroll.getContent().getLayoutBounds().getHeight();
                Scene scene = scroll.getScene();
                // before its first real layout the scroll pane reports a viewport as tall as its whole content
                if (scene == null || viewHeight <= 0 || contentHeight <= 0 || viewHeight > scene.getHeight()) {
                    return; // not laid out yet
                }
                boolean placed = section.getLayoutY() > 0
                        || section.getParent() == null || section.getParent().getChildrenUnmodifiable().indexOf(section) == 0;
                if (!placed) {
                    return; // the column hasn't laid its children out yet, so every section still says y = 0
                }
                double viewTop = scroll.getVvalue() * Math.max(0, contentHeight - viewHeight);
                if (section.getLayoutY() > viewTop + viewHeight - REVEAL_MARGIN) {
                    return; // still below the visible part
                }
                scroll.vvalueProperty().removeListener(this);
                scroll.viewportBoundsProperty().removeListener(this);
                section.layoutYProperty().removeListener(this);
                if (scroll.getContent() != null) {
                    scroll.getContent().layoutBoundsProperty().removeListener(this);
                }
                FadeTransition fade = new FadeTransition(REVEAL, section);
                fade.setToValue(1);
                TranslateTransition rise = new TranslateTransition(REVEAL, section);
                rise.setToY(0);
                rise.setInterpolator(EASE_OUT);
                new ParallelTransition(fade, rise).play();
                if (section.getProperties().get(ON_REVEAL) instanceof Runnable onReveal) {
                    onReveal.run();
                }
            }
        };
        scroll.vvalueProperty().addListener(check);
        scroll.viewportBoundsProperty().addListener(check);
        section.layoutYProperty().addListener(check); // the first layout places sections already in view
        if (scroll.getContent() != null) {
            scroll.getContent().layoutBoundsProperty().addListener(check);
        }
    }

    /**
     * Draws every chart line inside a node from left to right, as if a pen
     * traced it: each line starts fully dashed away and the dash slides in.
     *
     * @param area the node holding the line chart
     */
    public static void drawLines(Node area) {
        for (Node node : area.lookupAll(".chart-series-line")) {
            double length;
            if (node instanceof Path path) {
                length = lengthOf(path);
            } else if (node instanceof Polyline polyline) {
                length = lengthOf(polyline);
            } else {
                continue;
            }
            Shape line = (Shape) node;
            if (length <= 0) {
                continue;
            }
            line.getStrokeDashArray().setAll(length, length);
            line.setStrokeDashOffset(length);
            Timeline trace = new Timeline(new KeyFrame(DRAW_TIME,
                    new KeyValue(line.strokeDashOffsetProperty(), 0, EASE_OUT)));
            trace.setOnFinished(e -> line.getStrokeDashArray().clear()); // a plain line again, for hover and resize
            trace.play();
        }
    }

    /**
     * Measures a chart line made of straight segments.
     *
     * @param line the line
     * @return its length in pixels
     */
    private static double lengthOf(Path line) {
        double length = 0;
        double x = 0;
        double y = 0;
        for (PathElement step : line.getElements()) {
            if (step instanceof MoveTo move) {
                x = move.getX();
                y = move.getY();
            } else if (step instanceof LineTo to) {
                length += Math.hypot(to.getX() - x, to.getY() - y);
                x = to.getX();
                y = to.getY();
            }
        }
        return length;
    }

    /**
     * Measures a line given as a list of points.
     *
     * @param line the line
     * @return its length in pixels
     */
    private static double lengthOf(Polyline line) {
        List<Double> points = line.getPoints();
        double length = 0;
        for (int i = 2; i + 1 < points.size(); i += 2) {
            length += Math.hypot(points.get(i) - points.get(i - 2), points.get(i + 1) - points.get(i - 1));
        }
        return length;
    }

    /**
     * Lays a light band over a label, ready to sweep across it once, like light
     * catching glass. The label keeps its own look; the band is a copy of the
     * text painted only where the light is. Play it with {@link #playShine}.
     *
     * @param label the label, with its style already set
     * @return the label with the band on top, to put in the layout instead of the label
     */
    public static StackPane addShine(Label label) {
        Label band = new Label();
        band.textProperty().bind(label.textProperty());
        band.setMouseTransparent(true);
        DoubleProperty at = new SimpleDoubleProperty(-SHINE_WIDTH); // where the light is, 0 to 1 across the text
        String look = label.getStyle();
        band.styleProperty().bind(Bindings.createStringBinding(() -> look + shineFill(at.get()), at));
        StackPane both = new StackPane(label, band);
        both.setAlignment(Pos.CENTER_LEFT);
        both.getProperties().put(SHINE_KEY, new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(at, -SHINE_WIDTH)),
                new KeyFrame(SHINE_TIME, new KeyValue(at, 1 + SHINE_WIDTH, Interpolator.EASE_BOTH))));
        return both;
    }

    /**
     * Sweeps the light across a label once when it first appears in a window, after
     * a delay. For labels built before their screen is shown.
     *
     * @param shined a node from {@link #addShine}
     * @param delay  how long after it appears the light starts
     */
    public static void playShineWhenShown(Node shined, Duration delay) {
        if (!(shined.getProperties().get(SHINE_KEY) instanceof Timeline sweep)) {
            return; // not from addShine: nothing to play
        }
        sweep.setDelay(delay);
        if (shined.getScene() != null) {
            sweep.playFromStart();
            return;
        }
        shined.sceneProperty().addListener(new ChangeListener<>() {
            @Override
            public void changed(ObservableValue<? extends Scene> obs, Scene oldScene, Scene newScene) {
                if (newScene != null) {
                    shined.sceneProperty().removeListener(this);
                    sweep.playFromStart();
                }
            }
        });
    }

    /**
     * Sweeps the light across a label once, after the screen's entrance.
     *
     * @param shined a node from {@link #addShine}; anything else is left alone
     */
    public static void playShine(Node shined) {
        if (shined.getProperties().get(SHINE_KEY) instanceof Timeline sweep) {
            sweep.setDelay(SHINE_DELAY);
            sweep.playFromStart();
        }
    }

    /**
     * Builds the band's text paint: clear, then a soft gold peak at the light's
     * place, then clear again.
     *
     * @param at where the light is, 0 to 1 across the text
     * @return the CSS text fill
     */
    private static String shineFill(double at) {
        double from = Math.clamp(at - SHINE_WIDTH, 0, 1) * PERCENT;
        double peak = Math.clamp(at, 0, 1) * PERCENT;
        double to = Math.clamp(at + SHINE_WIDTH, 0, 1) * PERCENT;
        return String.format(Locale.ROOT, "-fx-text-fill: linear-gradient(to right, transparent %.2f%%,"
                + " -shine %.2f%%, transparent %.2f%%);", from, peak, to); // -shine: each theme's gold light
    }

    /**
     * Fades a node in and slides it up after a delay that grows with its
     * position, so a list of nodes appears one after another.
     *
     * @param node  the node to animate
     * @param order its position, 0 for the first
     */
    public static void fadeInStaggered(Node node, int order) {
        node.setOpacity(0);
        FadeTransition fade = new FadeTransition(ROW_FADE, node);
        fade.setFromValue(0);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(ROW_FADE, node);
        slide.setFromY(ROW_OFFSET);
        slide.setToY(0);
        slide.setInterpolator(EASE_OUT);
        ParallelTransition both = new ParallelTransition(fade, slide);
        both.setDelay(ROW_STAGGER.multiply(order));
        both.play();
    }

    /**
     * Shows a number counting up from zero to its value. The label ends
     * on exactly format(value).
     *
     * @param label  where the number is shown
     * @param value  the final number
     * @param format turns a number into the label's text
     * @param order  the label's card position, so it starts with its card; 0 for the first
     */
    public static void countUp(Label label, double value, DoubleFunction<String> format, int order) {
        DoubleProperty shown = new SimpleDoubleProperty(0);
        shown.addListener((obs, oldValue, newValue) -> label.setText(format.apply(newValue.doubleValue())));
        label.setText(format.apply(0));
        Timeline count = new Timeline(new KeyFrame(COUNT, new KeyValue(shown, value, EASE_OUT)));
        count.setDelay(ROW_STAGGER.multiply(order));
        count.setOnFinished(e -> label.setText(format.apply(value)));
        count.play();
    }
}
