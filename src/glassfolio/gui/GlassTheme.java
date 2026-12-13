package glassfolio.gui;

import java.util.ArrayList;
import java.util.List;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.beans.value.WeakChangeListener;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.transform.Transform;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Builds the app's one themed Scene and each screen's root: puts the backdrop
 * behind a screen's content, applies the shared styles and the current theme's
 * colors, and keeps them in sync when the user switches theme. Screens swap
 * their root into the same Scene, because replacing the Scene ends full screen.
 */
public final class GlassTheme {
    /** Starting width of the window; screens stretch to fill any size. */
    public static final double SCENE_WIDTH = 980;
    /** Starting height of the window; screens stretch to fill any size. */
    public static final double SCENE_HEIGHT = 880; // tall enough for the form, the profile guide and the market strip

    private static final String THEME_LISTENER_KEY = "themeListener";
    private static final Duration WIPE_TIME = Duration.millis(750);
    /** Scene property holding the running wipe's finish step, so a new swap or a layer can settle it first. */
    private static final String WIPE_KEY = "screenWipe";
    /** Scene property naming how the next swap plays, when it isn't the lens opening. */
    private static final String SWAP_KEY = "nextSwap";
    // long and soft, like a camera pulling focus from the film's sharp bars to the blurred backdrop
    private static final Duration DISSOLVE_TIME = Duration.millis(1100);
    private static final Duration FADE_OUT_TIME = Duration.millis(320); // the old screen sinks into the page color
    private static final Duration FADE_IN_TIME = Duration.millis(520);  // then the new one rises out of it
    private static final String PAGE_COLOR_STYLE = "-fx-background-color: -bg;"; // black in the dark theme, ivory in the light
    private static final String LIGHT_TO_DARK = "Switch to dark theme";
    private static final String DARK_TO_LIGHT = "Switch to light theme";

    /** The ways a screen swap can play besides the lens opening. */
    private enum Swap {
        /** The old screen melts away over the new one. */
        DISSOLVE,
        /** The old screen fades to the page color, then the new one fades in, like a cut in a film. */
        THROUGH_PAGE
    }

    /** Not used: this class only holds static helpers. */
    private GlassTheme() {
    }

    /**
     * Builds the app's single Scene, styled and kept in sync with the theme.
     *
     * @param theme the app's current theme; the Scene restyles when it changes
     * @return the Scene, with an empty root until a screen is shown
     */
    public static Scene buildScene(ObjectProperty<Theme> theme) {
        Scene scene = new Scene(new StackPane(), SCENE_WIDTH, SCENE_HEIGHT);
        applyTheme(scene, theme);
        return scene;
    }

    /**
     * Builds a screen's root: the blurred backdrop behind the given content.
     * The content fills the window up to its own maximum size and stays centered.
     *
     * @param content the screen's layout
     * @return the root to swap into the Scene
     */
    public static Region buildRoot(Region content) {
        return buildRoot(content, true);
    }

    /**
     * Puts a screen's content over the backdrop, with or without the rendered picture.
     *
     * @param content the screen's layout
     * @param withArt whether the backdrop shows the rendered picture
     * @return the root to swap into the Scene
     */
    static Region buildRoot(Region content, boolean withArt) {
        StackPane root = new StackPane(Backdrop.build(withArt), content);
        root.setStyle(Styles.BACKGROUND);
        return root;
    }

    /**
     * Gives a Scene the shared styles and the current theme's colors, and keeps
     * them in sync when the theme changes. The listener is weak, so screens that
     * were left can still be garbage collected.
     *
     * @param scene the Scene to style
     * @param theme the app's current theme
     */
    public static void applyTheme(Scene scene, ObservableValue<Theme> theme) {
        scene.getStylesheets().setAll(Styles.SHEET_URL, theme.getValue().stylesheet());
        ChangeListener<Theme> listener = (obs, oldTheme, newTheme) ->
                scene.getStylesheets().setAll(Styles.SHEET_URL, newTheme.stylesheet());
        scene.getProperties().put(THEME_LISTENER_KEY, listener); // the Scene keeps the listener alive
        theme.addListener(new WeakChangeListener<>(listener));
    }

    /**
     * Swaps a new screen in with a circular reveal: the new screen opens out of
     * the middle over a still of the old one, like a lens opening. After
     * {@link #dissolveNextScreen} the still fades out over the new screen instead;
     * after {@link #fadeThroughNextScreen} the old screen fades to the page color and the new
     * one fades in out of it. The very first screen, or a window not laid out yet, swaps in at
     * once. Everything uses the same Scene, because replacing the Scene ends full screen.
     *
     * @param stage the app's window
     * @param next  the new screen's root, from {@link #buildRoot}
     */
    public static void showScreen(Stage stage, Region next) {
        Scene scene = stage.getScene();
        finishWipe(scene);
        Object swap = scene.getProperties().remove(SWAP_KEY); // cleared even when the swap is instant
        Parent old = scene.getRoot();
        double width = scene.getWidth();
        double height = scene.getHeight();
        if (old == next || old.getChildrenUnmodifiable().isEmpty() || width <= 0 || height <= 0
                || !(next instanceof StackPane screen)) { // a StackPane sizes the page cover to the window
            scene.setRoot(next);
            return;
        }
        // the still is taken at the screen's real pixel density, so it doesn't look soft while it goes
        SnapshotParameters sharp = new SnapshotParameters();
        sharp.setTransform(Transform.scale(stage.getOutputScaleX(), stage.getOutputScaleY()));
        ImageView still = new ImageView(old.snapshot(sharp, null));
        still.fitWidthProperty().bind(scene.widthProperty()); // follows the window if it is resized mid-swap
        still.fitHeightProperty().bind(scene.heightProperty());
        still.setManaged(false);
        // The new screen is the root from the start and the still lies on top of it, so no screen is ever
        // moved between parents: a node taken out of the scene and put back is restyled without the theme's
        // colors for a moment, and JavaFX logs a warning for each one.
        List<Node> covers = new ArrayList<>(List.of(still));
        Timeline open;
        if (swap == Swap.DISSOLVE) {
            open = new Timeline(new KeyFrame(DISSOLVE_TIME, new KeyValue(still.opacityProperty(), 0, Interpolator.EASE_BOTH)));
        } else if (swap == Swap.THROUGH_PAGE) {
            Region page = new Region();
            page.setStyle(PAGE_COLOR_STYLE);
            page.setOpacity(0);
            covers.add(page);
            open = new Timeline(
                    new KeyFrame(FADE_OUT_TIME, new KeyValue(page.opacityProperty(), 1, Interpolator.EASE_IN)),
                    new KeyFrame(FADE_OUT_TIME, e -> still.setVisible(false)), // the page color now hides the swap
                    new KeyFrame(FADE_OUT_TIME.add(FADE_IN_TIME), new KeyValue(page.opacityProperty(), 0, Interpolator.EASE_OUT)));
        } else { // the lens: a hole in the still grows from the middle until the new screen shows everywhere
            DoubleProperty radius = new SimpleDoubleProperty();
            radius.addListener((obs, oldRadius, now) -> still.setClip(Shape.subtract(new Rectangle(width, height),
                    new Circle(width / 2, height / 2, now.doubleValue()))));
            open = new Timeline(new KeyFrame(WIPE_TIME,
                    new KeyValue(radius, Math.hypot(width, height) / 2, Motion.EASE_OUT)));
        }
        covers.forEach(cover -> cover.setMouseTransparent(true)); // the new screen takes clicks at once
        screen.getChildren().addAll(covers);
        scene.setRoot(next);
        Runnable finish = () -> {
            scene.getProperties().remove(WIPE_KEY);
            screen.getChildren().removeAll(covers);
        };
        scene.getProperties().put(WIPE_KEY, (Runnable) () -> {
            open.stop();
            finish.run();
        });
        open.setOnFinished(e -> finish.run());
        open.play();
    }

    /**
     * Makes the next screen swap in this Scene a slow dissolve instead of the lens
     * opening. The startup screen asks for it, so its film's last frame melts into
     * the same picture, out of focus, behind the first screen.
     *
     * @param scene the app's scene
     */
    static void dissolveNextScreen(Scene scene) {
        scene.getProperties().put(SWAP_KEY, Swap.DISSOLVE);
    }

    /**
     * Makes the next screen swap in this Scene a cut through the page color: the
     * old screen fades out, then the new one fades in. The results use it, so they
     * arrive like the next shot of a film.
     *
     * @param scene the app's scene
     */
    static void fadeThroughNextScreen(Scene scene) {
        scene.getProperties().put(SWAP_KEY, Swap.THROUGH_PAGE);
    }

    /**
     * Ends a screen wipe that is still running, so the new screen is the root
     * right away. Does nothing when no wipe is running.
     *
     * @param scene the app's scene
     */
    static void finishWipe(Scene scene) {
        if (scene.getProperties().get(WIPE_KEY) instanceof Runnable finish) {
            finish.run();
        }
    }

    /**
     * Builds the icon button that switches between the light and dark theme. It
     * shows the theme it switches to: a moon in the light theme, a sun in the dark.
     * The listener is weak, so screens that were left can still be garbage collected.
     *
     * @param theme the app's current theme
     * @return the button
     */
    public static Button buildThemeSwitch(ObjectProperty<Theme> theme) {
        Button button = Styles.iconButton(Styles.ICON_MOON, LIGHT_TO_DARK);
        ChangeListener<Theme> showNext = (obs, oldTheme, newTheme) -> showNextTheme(button, newTheme);
        showNextTheme(button, theme.get());
        button.getProperties().put(THEME_LISTENER_KEY, showNext); // the button keeps the listener alive
        theme.addListener(new WeakChangeListener<>(showNext));
        button.setOnAction(e -> theme.set(theme.get().other()));
        return button;
    }

    /**
     * Sets the theme button's icon and name to the theme a click switches to.
     *
     * @param button the theme button
     * @param now    the theme in use
     */
    private static void showNextTheme(Button button, Theme now) {
        boolean light = now == Theme.LIGHT;
        Styles.setIcon(button, light ? Styles.ICON_MOON : Styles.ICON_SUN);
        Styles.setName(button, light ? LIGHT_TO_DARK : DARK_TO_LIGHT);
    }

    /**
     * Builds the icon button that closes the app. The app opens full screen with no
     * window bar, so this is the one exit that needs no keyboard shortcut.
     *
     * @return the button
     */
    public static Button buildExitButton() {
        Button button = Styles.iconButton(Styles.ICON_CLOSE, "Exit");
        button.setOnAction(e -> Platform.exit());
        return button;
    }
}
