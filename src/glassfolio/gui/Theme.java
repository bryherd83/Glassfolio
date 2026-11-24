package glassfolio.gui;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javafx.scene.paint.Color;

/**
 * The app's two color themes. Each defines the same named colors (like -text or
 * -accent) that every style in the app refers to, so switching the theme only
 * swaps one small stylesheet. The particle chart's colors live here too because
 * 3D materials can't be styled with CSS.
 */
public enum Theme {
    // AppIcon mirrors the -series-1/2/3 colors below for the window icon; change both together
    /** Light glass over cool violet, indigo and sky blobs; one violet accent with an indigo partner. */
    LIGHT("""
            -bg: #f5f3fb;
            -surface: rgba(255,255,255,0.66); -surface-border: #e3defa;
            -glass: rgba(255,255,255,0.68); -glass-border: rgba(255,255,255,0.92);
            -text: #0f172a; -text-2: #334155; -text-3: #475569;
            -accent: #7c3aed; -accent-2: #4f46e5; -accent-text: white;
            -up: #15803d; -down: #b91c1c; -error: #b91c1c;
            -field-bg: white; -field-border: #d8d1f3;
            -rank-bg: #f1ecff; -rank-text: #4c1d95; -grid: #e6e8f2;
            -blob-1: rgba(167,139,250,0.55); -blob-2: rgba(129,140,248,0.45); -blob-3: rgba(125,211,252,0.40);
            -star: transparent; -vignette: rgba(15,23,42,0.10);
            -scene-top: #6d28d9; -scene-bottom: #1e1b4b; -scene-text: #4c1d95;
            -series-1: #2563eb; -series-2: #d97706; -series-3: #0d9488;
            -tint-1: rgba(139,92,246,0.16); -tint-2: rgba(79,70,229,0.12);
            -glow: rgba(124,58,237,0.16); -edge: rgba(124,58,237,0.28);
            -sheen: rgba(255,255,255,0.5); -frame: rgba(255,255,255,0.44); -card: rgba(255,255,255,0.62);
            -card-shadow: rgba(30,27,75,0.10);
            -aurora-1: rgba(139,92,246,0.32); -aurora-2: rgba(56,189,248,0.22);
            """, Color.web("#6d28d9"), Color.web("#0891b2"), false), // ink-violet shards with a cyan core; bloom would wash them out on a light sky

    /** Deep space: near-black with violet and cyan aurora; the same violet accent as light, lifted for the dark. */
    DARK("""
            -bg: #05060b;
            -surface: rgba(17,19,32,0.86); -surface-border: rgba(255,255,255,0.08);
            -glass: rgba(18,20,34,0.78); -glass-border: rgba(255,255,255,0.11);
            -text: #f5f5fa; -text-2: #c4c6d6; -text-3: #9496ad;
            -accent: #a78bfa; -accent-2: #22d3ee; -accent-text: #0b0820;
            -up: #4ade80; -down: #f87171; -error: #fca5a5;
            -field-bg: #0e1020; -field-border: rgba(255,255,255,0.14);
            -rank-bg: rgba(255,255,255,0.07); -rank-text: #e9e7ff; -grid: rgba(255,255,255,0.07);
            -blob-1: rgba(124,58,237,0.22); -blob-2: rgba(34,211,238,0.10); -blob-3: rgba(79,70,229,0.16);
            -star: #dbe4f5; -vignette: rgba(0,0,0,0.6);
            -scene-top: #120a2a; -scene-bottom: #05060b; -scene-text: #d8d6ea;
            -series-1: #3b82f6; -series-2: #d97706; -series-3: #059669;
            -tint-1: rgba(167,139,250,0.10); -tint-2: rgba(34,211,238,0.07);
            -glow: rgba(167,139,250,0.28); -edge: rgba(167,139,250,0.45);
            -sheen: rgba(255,255,255,0.06); -frame: rgba(12,13,24,0.62); -card: rgba(255,255,255,0.05);
            -card-shadow: rgba(0,0,0,0.5);
            -aurora-1: rgba(139,92,246,0.55); -aurora-2: rgba(34,211,238,0.28);
            """, Color.web("#ffffff"), Color.web("#67e8f9"), true);

    private final String stylesheet;
    private final Color shardColor;
    private final Color topShardColor;
    private final boolean glow;

    Theme(String colors, Color shardColor, Color topShardColor, boolean glow) {
        String css = ".root {" + colors + "}";
        this.stylesheet = "data:text/css;base64,"
                + Base64.getEncoder().encodeToString(css.getBytes(StandardCharsets.UTF_8));
        this.shardColor = shardColor;
        this.topShardColor = topShardColor;
        this.glow = glow;
    }

    /** @return a stylesheet URL that defines this theme's named colors */
    public String stylesheet() {
        return stylesheet;
    }

    /** @return the particle chart's main shard color */
    public Color shardColor() {
        return shardColor;
    }

    /** @return the color of the tallest bar's shards */
    public Color topShardColor() {
        return topShardColor;
    }

    /** @return whether the particle chart should glow (only reads well on a dark background) */
    public boolean glow() {
        return glow;
    }

    /** @return the other theme */
    public Theme other() {
        return this == LIGHT ? DARK : LIGHT;
    }
}
