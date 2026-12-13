package glassfolio.gui;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javafx.scene.paint.Color;

/**
 * The app's two color themes. Each defines the same named colors (like -text or
 * -accent) that every style in the app refers to, so switching the theme only
 * swaps one small stylesheet. That stylesheet also names the theme's rendered
 * backdrop picture (from art/intro.py), dark or light. The light ribbon's colors
 * live here too because canvas drawing can't be styled with CSS.
 */
public enum Theme {
    // AppIcon mirrors the -accent colors below for the window icon; change both together
    /** Warm ivory paper with ink text; one bronze accent, and a soft gold light across the top. */
    LIGHT("""
            -bg: #f6f4ef;
            -surface: rgba(255,255,255,0.72); -surface-border: #e7e2d8;
            -glass: rgba(255,255,255,0.74); -glass-border: rgba(255,255,255,0.95);
            -text: #18181b; -text-2: #3f3f46; -text-3: #57534e;
            -accent: #8a6420; -accent-2: #6b4e1a; -accent-text: white;
            -up: #15803d; -down: #b91c1c; -error: #b91c1c;
            -field-bg: white; -field-border: #ddd6c8;
            -rank-bg: #efe9dd; -rank-text: #4a3510; -grid: #e8e4dc;
            -vignette: rgba(41,37,36,0.06);
            -scene-top: #57534e; -scene-bottom: #18181b; -scene-text: #44403c;
            -series-1: #3a5a99; -series-2: #9a6f22; -series-3: #2f7a5c;
            -tint-1: rgba(138,100,32,0.10); -tint-2: rgba(24,24,27,0.04);
            -glow: rgba(138,100,32,0.14); -edge: rgba(138,100,32,0.30);
            -sheen: rgba(255,255,255,0.6); -frame: rgba(255,255,255,0.5); -card: rgba(255,255,255,0.66);
            -card-shadow: rgba(41,37,36,0.08);
            -aurora-1: rgba(214,180,122,0.12); -aurora-2: rgba(246,244,239,0);
            -shine: rgba(201,150,58,0.85);
            """, Color.web("#1c1917"), Color.web("#8a6420"), false, // ink to bronze; added light would vanish on a light sky
            "light", 0.45),

    /** Near-black with warm white ink; one champagne-gold accent, and a faint warm light across the top. */
    DARK("""
            -bg: #09090b;
            -surface: rgba(255,255,255,0.035); -surface-border: rgba(255,255,255,0.08);
            -glass: rgba(20,20,23,0.72); -glass-border: rgba(255,255,255,0.09);
            -text: #f4f4f5; -text-2: #b4b4bb; -text-3: #8e8e96;
            -accent: #d6b47a; -accent-2: #e8d3a8; -accent-text: #0b0a08;
            -up: #4ade80; -down: #f87171; -error: #fca5a5;
            -field-bg: #111113; -field-border: rgba(255,255,255,0.12);
            -rank-bg: rgba(255,255,255,0.06); -rank-text: #f4f4f5; -grid: rgba(255,255,255,0.06);
            -vignette: rgba(0,0,0,0.55);
            -scene-top: #141416; -scene-bottom: #09090b; -scene-text: #d4d4d8;
            -series-1: #8fa8d8; -series-2: #d6b47a; -series-3: #7fc4a6;
            -tint-1: rgba(214,180,122,0.08); -tint-2: rgba(255,255,255,0.04);
            -glow: rgba(214,180,122,0.22); -edge: rgba(214,180,122,0.40);
            -sheen: rgba(255,255,255,0.05); -frame: rgba(14,14,16,0.7); -card: rgba(255,255,255,0.04);
            -card-shadow: rgba(0,0,0,0.5);
            -aurora-1: rgba(214,180,122,0.09); -aurora-2: rgba(255,255,255,0.025);
            -shine: rgba(255,232,190,0.9);
            """, Color.web("#f1ece2"), Color.web("#d6b47a"), true,
            "dark", 0.45);

    private static final String ART_FOLDER = "/backdrop/";

    private final String stylesheet;
    private final Color artColor;
    private final Color artGlowColor;
    private final boolean glow;

    /**
     * Builds a theme.
     *
     * @param colors       the CSS color variables for the theme
     * @param artColor     the light ribbon's main color
     * @param artGlowColor the light ribbon's glow color
     * @param glow         whether the ribbon's light adds up into a glow
     * @param artName      the name of this theme's rendered pictures in /backdrop (from art/intro.py and art/floor.py)
     * @param artOpacity   how strongly the backdrop picture shows, from 0 to 1
     */
    Theme(String colors, Color artColor, Color artGlowColor, boolean glow, String artName, double artOpacity) {
        StringBuilder css = new StringBuilder(".root {").append(colors).append('}');
        URL backdrop = Theme.class.getResource(ART_FOLDER + artName + ".jpg");
        if (backdrop != null) { // without the picture the backdrop is still the plain sky
            css.append(".backdrop-art { -fx-background-image: url(\"").append(backdrop.toExternalForm())
                    .append("\"); -fx-opacity: ").append(artOpacity).append("; }");
        }
        URL floor = Theme.class.getResource(ART_FOLDER + "floor-" + artName + ".png");
        if (floor != null) { // without it the top pick simply has no floor under it
            css.append(".floor-light { -fx-background-image: url(\"").append(floor.toExternalForm()).append("\"); }");
        }
        this.stylesheet = "data:text/css;base64,"
                + Base64.getEncoder().encodeToString(css.toString().getBytes(StandardCharsets.UTF_8));
        this.artColor = artColor;
        this.artGlowColor = artGlowColor;
        this.glow = glow;
    }

    /** @return a stylesheet URL that defines this theme's named colors */
    public String stylesheet() {
        return stylesheet;
    }

    /** @return the start picture's main line color */
    public Color artColor() {
        return artColor;
    }

    /** @return the color the start picture's lines fade into */
    public Color artGlowColor() {
        return artGlowColor;
    }

    /** @return whether the start picture adds its light together (only reads well on a dark background) */
    public boolean glow() {
        return glow;
    }

    /** @return the other theme */
    public Theme other() {
        return this == LIGHT ? DARK : LIGHT;
    }
}
