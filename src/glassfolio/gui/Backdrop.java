package glassfolio.gui;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.beans.value.ObservableValue;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.stage.Window;
import javafx.util.Duration;

/**
 * The quiet background behind each screen: a plain sky that darkens a little
 * toward the bottom, the startup film's last frame softly out of focus (the
 * picture comes from the theme's stylesheet), one soft warm light across the top
 * that slowly breathes, and dimmed corners. The content and the chart carry the
 * screen. The light only breathes while the screen is in a window.
 */
public final class Backdrop {
    private static final String WINDOW_WATCH_KEY = "windowWatch";
    private static final String SKY_STYLE =
            "-fx-background-color: linear-gradient(to bottom, derive(-bg, 3%) 0%, -bg 55%, derive(-bg, -5%) 100%);";
    private static final String VIGNETTE_STYLE =
            "-fx-background-color: radial-gradient(center 50% 42%, radius 80%, transparent 60%, -vignette 100%);";
    private static final String TOP_LIGHT_STYLE = "-fx-background-color: radial-gradient(center 50% -12%, radius 70%,"
            + " -aurora-1 0%, -aurora-2 40%, transparent 70%);";
    private static final String ART_CLASS = "backdrop-art"; // Theme puts the picture and its strength on this class
    private static final String ART_STYLE =
            "-fx-background-size: cover; -fx-background-position: center; -fx-background-repeat: no-repeat;";
    private static final double BREATH_SECONDS = 9;
    private static final double BREATH_DIM = 0.75; // the light breathes between this and full strength

    /** Not used: this class only holds static helpers. */
    private Backdrop() {
    }

    /**
     * Builds the backdrop pane.
     *
     * @param withArt whether the rendered picture shows; the startup screen leaves it out, since its film is the picture
     * @return the pane, ready to sit behind a screen's content
     */
    public static Pane build(boolean withArt) {
        Pane backdrop = new Pane();
        Region sky = fill(backdrop, SKY_STYLE);
        Region topLight = fill(backdrop, TOP_LIGHT_STYLE);
        Region vignette = fill(backdrop, VIGNETTE_STYLE);
        backdrop.getChildren().add(sky);
        if (withArt) {
            Region art = fill(backdrop, ART_STYLE);
            art.getStyleClass().add(ART_CLASS);
            backdrop.getChildren().add(art);
        }
        backdrop.getChildren().addAll(topLight, vignette);

        FadeTransition breathe = new FadeTransition(Duration.seconds(BREATH_SECONDS), topLight);
        breathe.setFromValue(BREATH_DIM);
        breathe.setToValue(1);
        breathe.setAutoReverse(true);
        breathe.setCycleCount(Animation.INDEFINITE);
        breathe.setInterpolator(Interpolator.EASE_BOTH);

        backdrop.setMinSize(0, 0);
        backdrop.setMouseTransparent(true);
        ObservableValue<Window> window = backdrop.sceneProperty().flatMap(Scene::windowProperty);
        backdrop.getProperties().put(WINDOW_WATCH_KEY, window); // keeps the watcher alive as long as the backdrop
        window.addListener((obs, oldWindow, newWindow) -> {
            if (newWindow == null) {
                breathe.pause();
            } else {
                breathe.play();
            }
        });
        return backdrop;
    }

    /**
     * Makes one full-size layer of the backdrop.
     *
     * @param backdrop the pane whose size the layer follows
     * @param style    the layer's fill
     * @return the layer
     */
    private static Region fill(Pane backdrop, String style) {
        Region layer = new Region();
        layer.setStyle(style);
        layer.prefWidthProperty().bind(backdrop.widthProperty());
        layer.prefHeightProperty().bind(backdrop.heightProperty());
        return layer;
    }
}
