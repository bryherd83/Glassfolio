package glassfolio.gui;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.beans.value.WeakChangeListener;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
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
    private static final String LIGHT_TO_DARK = "Switch to dark theme";
    private static final String DARK_TO_LIGHT = "Switch to light theme";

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
        StackPane root = new StackPane(Backdrop.build(), content);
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
     * the middle over a still of the old one, like a lens opening. The very first
     * screen, or a window not laid out yet, swaps in at once. Everything uses the
     * same Scene, because replacing the Scene ends full screen.
     *
     * @param stage the app's window
     * @param next  the new screen's root, from {@link #buildRoot}
     */
    public static void showScreen(Stage stage, Region next) {
        Scene scene = stage.getScene();
        finishWipe(scene);
        Parent old = scene.getRoot();
        double width = scene.getWidth();
        double height = scene.getHeight();
        if (old == next || old.getChildrenUnmodifiable().isEmpty() || width <= 0 || height <= 0) {
            scene.setRoot(next);
            return;
        }
        // the still is taken at the screen's real pixel density, so it doesn't look soft while the lens opens
        SnapshotParameters sharp = new SnapshotParameters();
        sharp.setTransform(Transform.scale(stage.getOutputScaleX(), stage.getOutputScaleY()));
        ImageView still = new ImageView(old.snapshot(sharp, null));
        still.setFitWidth(width);
        still.setFitHeight(height);
        still.setManaged(false);
        Circle lens = new Circle(width / 2, height / 2, 0);
        next.setClip(lens);
        StackPane during = new StackPane(still, next);
        scene.setRoot(during);
        Timeline open = new Timeline(new KeyFrame(WIPE_TIME,
                new KeyValue(lens.radiusProperty(), Math.hypot(width, height) / 2, Motion.EASE_OUT)));
        Runnable finish = () -> {
            scene.getProperties().remove(WIPE_KEY);
            next.setClip(null);
            during.getChildren().clear(); // frees the new screen to become the root
            scene.setRoot(next);
        };
        scene.getProperties().put(WIPE_KEY, (Runnable) () -> {
            open.stop();
            finish.run();
        });
        open.setOnFinished(e -> finish.run());
        open.play();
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
