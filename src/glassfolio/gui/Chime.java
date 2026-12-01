package glassfolio.gui;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;

/**
 * The startup chime: one soft tap on a glass, made in code so the app ships no
 * sound file. A struck glass rings at uneven overtones (not a chord), so it reads
 * as an object instead of a jingle. If the computer has no sound device the app
 * stays silent and only logs it.
 */
public final class Chime {
    private static final float SAMPLE_RATE = 44_100;
    private static final int BITS = 16;
    private static final int CHANNELS = 1;
    private static final int BYTES_PER_SAMPLE = BITS / Byte.SIZE;
    private static final double SECONDS = 0.9;
    /** The glass's ring in hertz: a 740 Hz fundamental with a wine glass's overtone ratios (1, 2.32, 4.25). */
    private static final double[] PARTIALS = {740, 740 * 2.32, 740 * 4.25};
    /** How loud each overtone starts, relative to the fundamental. */
    private static final double[] LEVELS = {1.0, 0.35, 0.12};
    /** How fast each overtone fades: the high ones die first, like real glass. */
    private static final double[] DECAYS = {5.0, 9.0, 16.0};
    private static final double ATTACK = 0.002;     // a hard tap starts almost at once, with no click
    private static final double VOLUME = 0.2;       // kept low; it plays without warning
    private static final double FADE_OUT = 0.15;
    private static final String THREAD_NAME = "startup-chime";
    private static final System.Logger LOG = System.getLogger(Chime.class.getName());

    private Chime() {
    }

    /** Plays the chime on its own thread, so the window never waits for audio. */
    public static void play() {
        Thread player = new Thread(Chime::playNow, THREAD_NAME);
        player.setDaemon(true);
        player.start();
    }

    private static void playNow() {
        byte[] pcm = synthesize();
        AudioFormat format = new AudioFormat(SAMPLE_RATE, BITS, CHANNELS, true, false);
        try (AudioInputStream stream = new AudioInputStream(new ByteArrayInputStream(pcm), format,
                pcm.length / format.getFrameSize())) {
            Clip clip = AudioSystem.getClip();
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            try {
                clip.open(stream);
            } catch (LineUnavailableException | IOException | IllegalArgumentException e) {
                clip.close(); // the STOP listener never fires if open fails
                throw e;
            }
            clip.start();
        } catch (LineUnavailableException | IOException | IllegalArgumentException e) {
            LOG.log(System.Logger.Level.INFO, "No startup chime: sound is unavailable", e);
        }
    }

    /**
     * Builds the chime as 16-bit little-endian mono samples.
     *
     * @return the raw audio bytes
     */
    public static byte[] synthesize() {
        int samples = (int) (SAMPLE_RATE * SECONDS);
        byte[] pcm = new byte[samples * BYTES_PER_SAMPLE];
        for (int n = 0; n < samples; n++) {
            double t = n / SAMPLE_RATE;
            double value = 0;
            double attack = Math.min(1, t / ATTACK);
            for (int i = 0; i < PARTIALS.length; i++) {
                value += attack * LEVELS[i] * Math.exp(-DECAYS[i] * t) * Math.sin(2 * Math.PI * PARTIALS[i] * t);
            }
            double tail = Math.min(1, (SECONDS - t) / FADE_OUT); // ends at silence, no pop
            short sample = (short) Math.round(Math.max(-1, Math.min(1, value * VOLUME * tail)) * Short.MAX_VALUE);
            pcm[BYTES_PER_SAMPLE * n] = (byte) sample;                       // low byte first
            pcm[BYTES_PER_SAMPLE * n + 1] = (byte) (sample >> Byte.SIZE);
        }
        return pcm;
    }
}
