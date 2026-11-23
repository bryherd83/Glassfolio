package glassfolio.gui;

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
import javafx.beans.Observable;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Region;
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
                Bounds view = scroll.localToScene(scroll.getLayoutBounds());
                Bounds own = section.localToScene(section.getLayoutBounds());
                if (view.getHeight() <= 0 || own.getMinY() > view.getMaxY() - REVEAL_MARGIN) {
                    return; // not on screen yet
                }
                scroll.vvalueProperty().removeListener(this);
                scroll.viewportBoundsProperty().removeListener(this);
                section.layoutYProperty().removeListener(this);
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
