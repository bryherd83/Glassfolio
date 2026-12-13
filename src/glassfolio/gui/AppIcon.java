package glassfolio.gui;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

/**
 * Glassfolio's symbol: three rising bars in the one accent color, the same
 * shape the startup animation builds. It is drawn in code, so there is no image
 * file to ship. The window and taskbar icon puts the bars on a near-black
 * rounded tile, like a phone app icon; beside the wordmark they stand alone.
 */
final class AppIcon {
    // share of the mark's height, shortest first: the startup animation's 38, 62 and 92 pixel bars
    private static final List<Double> HEIGHTS = List.of(38.0 / 92, 62.0 / 92, 1.0);
    // the dark theme's -bg and -accent; a window icon is drawn before any stylesheet applies
    private static final Color TILE = Color.web("#09090b");
    private static final Color BAR = Color.web("#d6b47a");
    private static final List<Integer> ICON_SIZES = List.of(16, 32, 48, 64, 128, 256);
    private static final double TILE_RADIUS_SHARE = 0.44; // corner arc as a share of the tile, like a phone icon
    private static final double INSET_SHARE = 0.22; // empty margin inside the tile around the bars
    private static final double BAR_SHARE = 0.16; // each bar's width as a share of the tile; crisp even at 16px
    private static final double GAP_SHARE = 0.07;
    private static final double BAR_ARC_SHARE = 0.4; // bar corner arc as a share of the bar width
    private static final double MARK_HEIGHT = 22; // the mark beside the wordmark, in pixels
    private static final double MARK_BAR_WIDTH = 5;
    private static final double MARK_GAP = 2.5;
    private static final double MARK_BAR_RADIUS = 1.5; // nearly square tops read sharper than pills at this size

    /** Not used: this class only holds static helpers. */
    private AppIcon() {
    }

    /**
     * Draws the icon at the sizes Windows asks for (title bar, taskbar, Alt+Tab).
     *
     * @return the icon images, smallest first
     */
    static List<Image> images() {
        List<Image> images = new ArrayList<>();
        for (int size : ICON_SIZES) {
            images.add(draw(size));
        }
        return images;
    }

    /**
     * Draws the three bars on a rounded dark tile.
     *
     * @param size the tile's side in pixels
     * @return the picture
     */
    private static Image draw(int size) {
        Canvas canvas = new Canvas(size, size);
        GraphicsContext pen = canvas.getGraphicsContext2D();
        double arc = size * TILE_RADIUS_SHARE;
        pen.setFill(TILE);
        pen.fillRoundRect(0, 0, size, size, arc, arc);
        double inset = size * INSET_SHARE;
        double barWidth = size * BAR_SHARE;
        double gap = size * GAP_SHARE;
        double tallest = size - 2 * inset;
        double left = (size - (HEIGHTS.size() * barWidth + (HEIGHTS.size() - 1) * gap)) / 2;
        pen.setFill(BAR);
        for (int i = 0; i < HEIGHTS.size(); i++) {
            double height = tallest * HEIGHTS.get(i);
            double barArc = barWidth * BAR_ARC_SHARE;
            pen.fillRoundRect(left + i * (barWidth + gap), size - inset - height, barWidth, height, barArc, barArc);
        }
        SnapshotParameters transparent = new SnapshotParameters();
        transparent.setFill(Color.TRANSPARENT);
        return canvas.snapshot(transparent, null);
    }

    /**
     * Builds the small version that sits beside the "Glassfolio" wordmark, in
     * the theme's accent, so it follows the theme like everything else.
     *
     * @return the mark
     */
    static HBox mark() {
        HBox bars = new HBox(MARK_GAP);
        bars.setAlignment(Pos.BOTTOM_LEFT);
        for (double share : HEIGHTS) {
            Region bar = new Region();
            bar.setStyle("-fx-background-color: -accent; -fx-background-radius: " + MARK_BAR_RADIUS + ";");
            double height = MARK_HEIGHT * share;
            bar.setMinSize(MARK_BAR_WIDTH, height);
            bar.setMaxSize(MARK_BAR_WIDTH, height);
            bars.getChildren().add(bar);
        }
        bars.setMinHeight(MARK_HEIGHT);
        bars.setMaxHeight(MARK_HEIGHT);
        return bars;
    }
}
