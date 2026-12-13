package glassfolio.gui;

import java.util.List;
import java.util.Objects;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.util.Duration;

/**
 * The startup screen. It plays the Blender film of the logo's gold bars rising
 * ({@link IntroFilm}) and fades the wordmark in under it; if the film's frames are
 * missing or one can't be read, the same three bars rise here as shapes instead.
 * Either way the start screen then opens over it. A click or any key skips it.
 */
public final class BootScreen {
    private static final double BAR_WIDTH = 14;
    private static final double[] BAR_HEIGHTS = {38, 62, 92};
    private static final String BAR_COLOR = "-accent"; // the logo's one color, so the bars it builds match it
    private static final double BAR_SPACING = 8;
    private static final double BAR_ARC = 4;
    private static final double LOGO_SPACING = 20;
    private static final Duration BAR_RISE = Duration.millis(420);
    private static final Duration BAR_STAGGER = Duration.millis(160);
    private static final Duration WORDMARK_DELAY = Duration.millis(620);
    private static final Duration WORDMARK_FADE = Duration.millis(600);
    private static final double WORDMARK_RISE = 12;
    private static final Duration HOLD = Duration.millis(300);
    // after the window appears: lets the switch to full screen finish, so the film starts on a still screen
    private static final Duration START_SETTLE = Duration.millis(400);
    // a click or key while the window is still opening is not someone asking to skip
    private static final Duration SKIP_GRACE = Duration.millis(600);
    private static final String FILM_BACKGROUND = "-fx-background-color: black;"; // the film's own black, so it has no visible edge
    private static final double FILM_WORDMARK_SHARE = 0.06; // the wordmark sits this share of the height above the bottom
    // darkens the floor's reflections under the bars, so the wordmark sits on plain black
    private static final String FLOOR_FADE_STYLE = "-fx-background-color: linear-gradient(to bottom, transparent 80%, black 92%);";
    private static final Duration FILM_WORDMARK_LEAD = Duration.millis(1200); // fades in while the film's last frames settle
    // solid ink and smaller, so the start headline right after is the only gradient moment
    private static final String WORDMARK_STYLE = Styles.DISPLAY + "-fx-font-size: 34px; -fx-text-fill: -text;";
    private static final System.Logger LOG = System.getLogger(BootScreen.class.getName());

    private final Region screenRoot;
    private final StackPane content = new StackPane();
    private final VBox logo;
    private final Region floorFade = new Region();
    private final HBox bars = new HBox(BAR_SPACING);
    private final Label wordmark = new Label("Glassfolio");
    private final Runnable onDone;
    private SequentialTransition sequence;
    private boolean skippable; // false until the intro has played for a moment
    private IntroFilm film; // only set while the film is playing
    private boolean finished;

    /**
     * Builds the startup screen.
     *
     * @param onDone called once, when the animation ends or is skipped
     * @throws NullPointerException if onDone is null
     */
    public BootScreen(Runnable onDone) {
        this.onDone = Objects.requireNonNull(onDone, "onDone");
        bars.setAlignment(Pos.BOTTOM_CENTER);
        for (int i = 0; i < BAR_HEIGHTS.length; i++) {
            Rectangle bar = new Rectangle(BAR_WIDTH, BAR_HEIGHTS[i]);
            bar.setArcWidth(BAR_ARC);
            bar.setArcHeight(BAR_ARC);
            bar.setStyle("-fx-fill: " + BAR_COLOR + ";");
            bar.setScaleY(0);
            bar.setTranslateY(BAR_HEIGHTS[i] / 2); // grow up from the bottom edge, not the middle
            bars.getChildren().add(bar);
        }
        bars.setMinHeight(BAR_HEIGHTS[BAR_HEIGHTS.length - 1]);
        wordmark.setStyle(WORDMARK_STYLE);
        wordmark.setOpacity(0);
        logo = new VBox(LOGO_SPACING, bars, wordmark);
        logo.setAlignment(Pos.CENTER);

        content.getChildren().add(logo);
        Region root = GlassTheme.buildRoot(content, false); // the plain sky: the film itself is the picture
        root.addEventFilter(MouseEvent.MOUSE_CLICKED, e -> skip());
        root.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (!e.getCode().isModifierKey() && e.getCode() != KeyCode.F11) { // F11 only changes full screen
                skip();
            }
        });
        screenRoot = root;
    }

    /**
     * Shows the screen and plays the animation once the window is on screen, so the
     * film is never half over before anyone can see it.
     *
     * @param window the app's window
     */
    public void show(Stage window) {
        window.getScene().setRoot(screenRoot); // same Scene, so full screen stays on
        screenRoot.requestFocus(); // so a key press can skip
        PauseTransition settle = new PauseTransition(START_SETTLE);
        settle.setOnFinished(e -> {
            if (!finished) {
                startAnimation();
                PauseTransition grace = new PauseTransition(SKIP_GRACE);
                grace.setOnFinished(g -> skippable = true);
                grace.play();
            }
        });
        if (window.isShowing()) {
            settle.play();
        } else {
            window.addEventHandler(WindowEvent.WINDOW_SHOWN, new EventHandler<>() {
                @Override
                public void handle(WindowEvent event) {
                    window.removeEventHandler(WindowEvent.WINDOW_SHOWN, this);
                    settle.play();
                }
            });
        }
    }

    /** Ends the intro early when someone clicks or presses a key, once it is really playing. */
    private void skip() {
        if (skippable) {
            finish();
        }
    }

    /** Plays the film, or the drawn bars when the film can't play. */
    private void startAnimation() {
        try {
            playFilm();
        } catch (IllegalStateException e) { // the frames aren't in the app: the drawn bars still work
            LOG.log(System.Logger.Level.WARNING, "Startup film unavailable, drawing the bars instead: " + e.getMessage());
            dropFilm();
            playBars();
        }
    }

    /**
     * Plays the film and fades the wordmark in under its bars near the end.
     *
     * @throws IllegalStateException if the film's frames are missing
     */
    private void playFilm() {
        film = new IntroFilm(content, FILM_WORDMARK_LEAD, this::playFilmWordmark, this::filmEnded, this::filmFailed);
        bars.setVisible(false);
        bars.setManaged(false);
        logo.setAlignment(Pos.BOTTOM_CENTER);
        logo.paddingProperty().bind(content.heightProperty().map(h -> new Insets(0, 0, h.doubleValue() * FILM_WORDMARK_SHARE, 0)));
        content.setStyle(FILM_BACKGROUND);
        floorFade.setStyle(FLOOR_FADE_STYLE);
        floorFade.setOpacity(0);
        floorFade.setMouseTransparent(true);
        content.getChildren().addAll(0, List.of(film.node(), floorFade));
        film.play();
    }

    /** Takes a film whose frame couldn't be read off screen and plays the drawn bars instead. */
    private void filmFailed() {
        LOG.log(System.Logger.Level.WARNING, "A startup film frame couldn't be decoded, drawing the bars instead");
        if (sequence != null) { // failed after the wordmark started: start over
            sequence.stop();
            sequence = null;
            wordmark.setOpacity(0);
        }
        dropFilm();
        if (!finished) {
            playBars();
        }
    }

    /** Fades the wordmark in over the film's last frames. Runs once. */
    private void playFilmWordmark() {
        if (film == null || sequence != null || finished) {
            return;
        }
        FadeTransition darkenFloor = new FadeTransition(WORDMARK_FADE, floorFade);
        darkenFloor.setToValue(1);
        sequence = new SequentialTransition(new ParallelTransition(wordmarkIn(), darkenFloor));
        sequence.play();
    }

    /** Holds the film's last frame under the wordmark for a moment, then ends. */
    private void filmEnded() {
        PauseTransition hold = new PauseTransition(HOLD);
        hold.setOnFinished(e -> finish()); // a skip in the meantime already finished; finish runs once
        hold.play();
    }

    /** Takes the film off screen and frees its frames. */
    private void dropFilm() {
        if (film != null) {
            content.getChildren().removeAll(film.node(), floorFade);
            film.stop();
            film = null;
        }
        content.setStyle("");
        logo.paddingProperty().unbind();
        logo.setPadding(Insets.EMPTY);
        logo.setAlignment(Pos.CENTER);
        bars.setVisible(true);
        bars.setManaged(true);
    }

    /** The drawn version: the three bars rise as shapes and the wordmark appears under them. */
    private void playBars() {
        ParallelTransition rise = new ParallelTransition();
        for (int i = 0; i < bars.getChildren().size(); i++) {
            var bar = bars.getChildren().get(i);
            ScaleTransition grow = new ScaleTransition(BAR_RISE, bar);
            grow.setToY(1);
            TranslateTransition anchor = new TranslateTransition(BAR_RISE, bar);
            anchor.setToY(0);
            ParallelTransition one = new ParallelTransition(grow, anchor);
            one.setDelay(BAR_STAGGER.multiply(i));
            rise.getChildren().add(one);
        }

        ParallelTransition word = wordmarkIn();
        word.setDelay(WORDMARK_DELAY);

        // no fade-out: the logo stays up, and the start screen opens over it like a lens
        sequence = new SequentialTransition(new ParallelTransition(rise, word), new PauseTransition(HOLD));
        sequence.setOnFinished(e -> finish());
        sequence.play();
    }

    /**
     * Builds the wordmark fading in as it lifts into place.
     *
     * @return the animation, not started yet
     */
    private ParallelTransition wordmarkIn() {
        FadeTransition showWord = new FadeTransition(WORDMARK_FADE, wordmark);
        showWord.setToValue(1);
        TranslateTransition liftWord = new TranslateTransition(WORDMARK_FADE, wordmark);
        liftWord.setFromY(WORDMARK_RISE);
        liftWord.setToY(0);
        return new ParallelTransition(showWord, liftWord);
    }

    /** Ends the screen once, whether the animation finished or the user skipped it. */
    private void finish() {
        if (finished) {
            return;
        }
        finished = true;
        if (sequence != null) {
            sequence.stop();
        }
        if (screenRoot.getScene() != null) {
            GlassTheme.dissolveNextScreen(screenRoot.getScene()); // the film's last frame melts into the first screen
        }
        onDone.run(); // takes its still of this screen, so the film is freed only after
        if (film != null) {
            film.stop();
            film = null;
        }
    }
}
