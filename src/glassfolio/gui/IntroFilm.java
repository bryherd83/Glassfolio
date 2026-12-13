package glassfolio.gui;

import java.net.URL;
import java.util.Objects;
import javafx.animation.AnimationTimer;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;
import javafx.util.Duration;

/**
 * The startup film: the frames rendered by art/intro.py, shown one after another
 * at 24 a second and scaled to fill the screen. Each frame is a JPEG decoded in the
 * background a few frames ahead and dropped once shown, so only a handful are in
 * memory. A frame that isn't decoded in time is waited for instead of skipped, so
 * the film never freezes or shows a blank screen. Only {@link BootScreen} uses it.
 * It is a Facade: BootScreen sees play and stop, not the frames, the clock or the
 * image loading behind them.
 */
final class IntroFilm {
    private static final String FRAME_PATH = "/intro/frame%02d.jpg"; // frame01.jpg to frame96.jpg
    private static final int FRAME_COUNT = 96;
    private static final double FRAMES_PER_SECOND = 24;
    private static final double NANOS_PER_SECOND = 1e9;
    private static final int LOOK_AHEAD = 8; // frames decoding ahead; a decoded 1080p frame takes about 8 MB

    private final URL[] frameUrls = new URL[FRAME_COUNT];
    private final Image[] frames = new Image[FRAME_COUNT];
    private final ImageView view = new ImageView();
    private final AnimationTimer clock;
    private final int cueFrame;
    private final Runnable onCue;
    private final Runnable onEnd;
    private final Runnable onFail;
    private double position; // the frame the film has reached, with the part toward the next one
    private long lastPulse;
    private boolean cued;

    /**
     * Gets the film ready to play.
     *
     * @param area          the region whose size the film fills
     * @param cueBeforeEnd  how long before the last frame onCue runs
     * @param onCue         called once, cueBeforeEnd before the film ends
     * @param onEnd         called once, when the last frame is on screen
     * @param onFail        called if a frame can't be decoded; the film stops
     * @throws IllegalStateException if any frame is missing from the app
     * @throws NullPointerException  if an argument is null
     */
    IntroFilm(Region area, Duration cueBeforeEnd, Runnable onCue, Runnable onEnd, Runnable onFail) {
        Objects.requireNonNull(area, "area");
        this.onCue = Objects.requireNonNull(onCue, "onCue");
        this.onEnd = Objects.requireNonNull(onEnd, "onEnd");
        this.onFail = Objects.requireNonNull(onFail, "onFail");
        for (int i = 0; i < FRAME_COUNT; i++) { // all checked now, so a gap can't freeze the film halfway
            String path = String.format(FRAME_PATH, i + 1);
            frameUrls[i] = IntroFilm.class.getResource(path);
            if (frameUrls[i] == null) {
                throw new IllegalStateException("An intro frame is missing: " + path);
            }
        }
        cueFrame = Math.max(0, FRAME_COUNT - (int) Math.round(cueBeforeEnd.toSeconds() * FRAMES_PER_SECOND));
        view.setPreserveRatio(true);
        view.fitWidthProperty().bind(area.widthProperty());
        view.fitHeightProperty().bind(area.heightProperty());
        view.setMouseTransparent(true);
        clock = new AnimationTimer() {
            @Override
            public void handle(long now) {
                advance(now);
            }
        };
    }

    /**
     * Gives the node that shows the film.
     *
     * @return the film's view
     */
    Node node() {
        return view;
    }

    /** Starts the film from its first frame. */
    void play() {
        position = 0;
        lastPulse = 0;
        cued = false;
        load(0);
        clock.start();
    }

    /** Stops the film and frees every frame, the one on screen included. */
    void stop() {
        clock.stop();
        view.setImage(null);
        for (int i = 0; i < FRAME_COUNT; i++) {
            release(i);
        }
    }

    /**
     * Moves the film on by the time since the last screen pulse, showing the
     * frame it reaches if that frame is decoded and waiting on it if not.
     *
     * @param now the pulse time in nanoseconds
     */
    private void advance(long now) {
        double step = lastPulse == 0 ? 0 : (now - lastPulse) / NANOS_PER_SECOND * FRAMES_PER_SECOND;
        lastPulse = now;
        int next = Math.min((int) (position + step), FRAME_COUNT - 1);
        load(next);
        Image frame = frames[next];
        if (frame.isError()) {
            stop();
            onFail.run();
            return;
        }
        if (frame.getProgress() < 1) {
            return; // the clock holds until this frame is ready, so no frame is ever blank
        }
        view.setImage(frame);
        position += step;
        for (int i = 0; i < next; i++) {
            release(i); // shown or skipped
        }
        if (!cued && next >= cueFrame) {
            cued = true;
            onCue.run();
        }
        if (next == FRAME_COUNT - 1) {
            clock.stop(); // the last frame stays up under the wordmark
            onEnd.run();
        }
    }

    /**
     * Starts decoding a frame and the few after it, if they aren't already.
     *
     * @param from the first frame to have ready
     */
    private void load(int from) {
        for (int i = from; i < Math.min(from + LOOK_AHEAD, FRAME_COUNT); i++) {
            if (frames[i] == null) {
                frames[i] = new Image(frameUrls[i].toExternalForm(), true); // true: decoded on a background thread
            }
        }
    }

    /**
     * Frees one frame, and stops decoding it if it isn't finished.
     *
     * @param index the frame, from 0
     */
    private void release(int index) {
        if (frames[index] != null && frames[index].getProgress() < 1) {
            frames[index].cancel(); // no point decoding a frame that will never be shown
        }
        frames[index] = null;
    }
}
