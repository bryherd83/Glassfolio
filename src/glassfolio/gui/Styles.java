package glassfolio.gui;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Labeled;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.Shape;
import javafx.scene.text.Font;
import javafx.util.Duration;

/**
 * Every shared style in one place. Styles only use the named colors from
 * {@link Theme} (like -text or -accent), so they work in both themes.
 */
public final class Styles {
    /**
     * Poppins is the one typeface: Regular for body text, Medium for big numbers,
     * SemiBold for headings, labels and buttons. Each weight file registers as its
     * own font family, so styles name them directly.
     */
    public static final String HEADING = "-fx-font-family: 'Poppins SemiBold';";
    /** Medium for big numbers: they read first without shouting. */
    public static final String DISPLAY = "-fx-font-family: 'Poppins Medium';";
    // The type scale: most text uses one of these levels, so the hierarchy comes
    // from clear steps in size, weight and color.
    /** Level 1, the one headline per screen, in Poppins SemiBold. */
    public static final String HERO = HEADING + "-fx-font-size: 40px; -fx-text-fill: -text;";
    /** The brand's one gradient moment: ink to the accent to its partner color, on the start headline. */
    public static final String BRAND_TEXT = HEADING
            + "-fx-font-size: 42px; -fx-text-fill: linear-gradient(to right, -text 0%, -accent 55%, -accent-2 100%);";
    /** The display face: Poppins Light, for very large type where a heavy weight would shout. */
    public static final String DISPLAY_LIGHT = "-fx-font-family: 'Poppins Light';";
    /**
     * The start screen's hero headline: large and light, ink fading into the accent
     * and its partner color, set straight on the night sky.
     */
    public static final String HERO_DISPLAY = DISPLAY_LIGHT + "-fx-font-size: 58px;"
            + " -fx-text-fill: linear-gradient(to right, -text 0%, -text 38%, -accent 72%, -accent-2 100%);";
    /** Level 2, stat numbers: index values, economy numbers, scores. */
    public static final String NUMBER = DISPLAY + "-fx-font-size: 24px; -fx-text-fill: -text;";
    /** Level 3, section titles, card names and questions. */
    public static final String SECTION = HEADING + "-fx-font-size: 18px; -fx-text-fill: -text; -fx-line-spacing: 2px;";
    /** Level 4, labels: field names, row names, panel titles. */
    public static final String LABEL = HEADING + "-fx-font-size: 13px; -fx-text-fill: -text;";
    /** Level 5, reading text: blurbs, reasons, hints. */
    public static final String BODY = "-fx-font-size: 14px; -fx-text-fill: -text-2; -fx-line-spacing: 5px;";
    /** Level 6, small print: dates, steps, notes. */
    public static final String META = "-fx-font-size: 12.5px; -fx-text-fill: -text-3; -fx-line-spacing: 3px;";
    /** Style for screen and card titles. */
    public static final String TITLE = HEADING + "-fx-font-size: 24px; -fx-text-fill: -text;";
    private static final double WORDMARK_SPACING = 10;
    /** Corner radius of the big frame each screen sits in. */
    public static final double FRAME_RADIUS = 30;
    /**
     * The big rounded frame each screen sits in, so every screen reads as one object: a
     * see-through glass sheet with a light edge and a soft sheen along its top.
     */
    public static final String FRAME = "-fx-background-color: -frame, linear-gradient(to bottom, -sheen, transparent 16%);"
            + " -fx-background-radius: " + FRAME_RADIUS
            + "; -fx-border-color: -glass-border; -fx-border-radius: " + FRAME_RADIUS + "; -fx-border-width: 1;";
    /** The frame's soft shadow, drawn on a plate behind it (see {@link #shadowed}). */
    public static final String FRAME_SHADOW = "dropshadow(gaussian, rgba(15, 23, 42, 0.22), 60, 0, 0, 28)";
    private static final double CARD_RADIUS = 16;
    /** A card's shadow: wide and soft, in a color each theme sets (cool violet ink in light, black in dark). */
    private static final String CARD_SHADOW = "dropshadow(gaussian, -card-shadow, 28, 0, 0, 8)";
    /** How far past its panel a shadow can reach: FRAME_SHADOW's blur plus its drop. */
    private static final double SHADOW_REACH = 100;
    /** A softly tinted callout box with a thin edge, for text that should stand apart. */
    public static final String TINT_BOX = "-fx-background-color: -rank-bg;"
            + " -fx-background-radius: 16; -fx-border-color: -surface-border; -fx-border-radius: 16; -fx-padding: 10 14 10 14;";
    /** The wordmark in its own white tag, so the app name reads apart from the page title. */
    public static final String BRAND_PILL = "-fx-background-color: -surface; -fx-background-radius: 10;"
            + " -fx-border-color: -edge; -fx-border-radius: 10; -fx-padding: 6 16 6 12;";
    /** Small caption over a number: bold, small and grey; callers pass the text in capitals. */
    public static final String CAPS = HEADING + "-fx-font-size: 11px; -fx-text-fill: -text-3;";
    /** A small title for a callout box, in the box's own text color so the accent stays on the main action. */
    public static final String BOX_TITLE = HEADING + "-fx-font-size: 12px; -fx-text-fill: -rank-text;";
    /** Text inside a tinted box. */
    public static final String BOX_TEXT = "-fx-font-size: 13px; -fx-text-fill: -rank-text; -fx-line-spacing: 3px;";
    /** Named color for values that went up. */
    public static final String UP = "-up";
    /** Named color for values that went down. */
    public static final String DOWN = "-down";
    /**
     * A glass card for content (cards, text, charts): a see-through fill the backdrop
     * tints, a soft sheen along the top and a light glass edge, like the frame. No
     * shadow on the card itself, so its text stays sharp.
     */
    public static final String SOLID_CARD = """
            -fx-background-color: -card, linear-gradient(to bottom, -sheen, transparent 45%);
            -fx-background-radius: 16;
            -fx-border-color: -glass-border, -surface-border; -fx-border-insets: 0, 1;
            -fx-border-radius: 16, 15; -fx-border-width: 1;
            """;
    /**
     * Style for the main action button: a solid pill in the accent (premium finance
     * apps keep buttons one color), a soft light along its top so it looks glossy, and
     * a glow in the accent under it. Only one element per screen uses it.
     */
    public static final String PRIMARY_BUTTON = """
            -fx-background-color: -accent,
                linear-gradient(to bottom, rgba(255,255,255,0.28), rgba(255,255,255,0) 55%);
            -fx-background-insets: 0, 1; -fx-background-radius: 999; -fx-border-radius: 999;
            -fx-effect: dropshadow(gaussian, -edge, 18, 0.2, 0, 6);
            -fx-text-fill: -accent-text; -fx-font-family: 'Poppins SemiBold';
            -fx-padding: 13 32 13 32; -fx-font-size: 15px; -fx-cursor: hand;
            """;
    /** The main button under the mouse: a brighter fill and a wider glow. */
    public static final String PRIMARY_BUTTON_HOVER = """
            -fx-background-color: derive(-accent, 12%),
                linear-gradient(to bottom, rgba(255,255,255,0.34), rgba(255,255,255,0) 55%);
            -fx-background-insets: 0, 1; -fx-background-radius: 999; -fx-border-radius: 999;
            -fx-effect: dropshadow(gaussian, -edge, 26, 0.28, 0, 8);
            -fx-text-fill: -accent-text; -fx-font-family: 'Poppins SemiBold';
            -fx-padding: 13 32 13 32; -fx-font-size: 15px; -fx-cursor: hand;
            """;
    /** Style for less important buttons, like Back: a light outlined button. */
    public static final String SECONDARY_BUTTON = """
            -fx-background-color: -field-border, -surface; -fx-background-insets: 0, 1;
            -fx-background-radius: 10;
            -fx-text-fill: -text; -fx-padding: 10 22 10 22; -fx-cursor: hand;
            """;
    /** A rounded well that holds other controls, like a field and its button. */
    public static final String WELL = """
            -fx-background-color: -field-border, -field-bg; -fx-background-insets: 0, 1;
            -fx-background-radius: 14; -fx-padding: 4;
            """;
    /** The same well while the control inside has keyboard focus. */
    public static final String WELL_FOCUSED = """
            -fx-background-color: -accent, -field-bg; -fx-background-insets: 0, 1.5;
            -fx-background-radius: 14; -fx-padding: 4;
            """;
    /** A text field that sits inside a well, so it draws no box of its own. */
    public static final String BARE_FIELD = """
            -fx-background-color: transparent; -fx-border-color: transparent; -fx-padding: 6 6 6 14;
            """;
    /** A choice in a segmented well that isn't picked. */
    public static final String SEGMENT = """
            -fx-background-color: transparent; -fx-text-fill: -text-2;
            -fx-background-radius: 10; -fx-padding: 11 18; -fx-cursor: hand;
            """;
    /** The picked choice: a raised solid accent choice with a glow, like the main button. */
    public static final String SEGMENT_SELECTED = """
            -fx-background-color: derive(-accent, -30%), -accent;
            -fx-background-insets: 0, 0 0 2 0; -fx-effect: dropshadow(gaussian, -glow, 14, 0, 0, 4);
            -fx-background-radius: 10; -fx-text-fill: -accent-text; -fx-font-family: 'Poppins SemiBold';
            -fx-padding: 11 18; -fx-cursor: hand;
            """;
    /**
     * Puts a soft shadow behind a panel without touching the panel itself. JavaFX
     * draws text inside a node that has an effect into a separate image, which
     * blurs it, so the shadow goes on a plain plate behind the panel instead.
     *
     * @param panel  the panel to lift off the background
     * @param radius the panel's corner radius, so the plate matches its shape
     * @param shadow the CSS dropshadow(...) for the plate
     * @return the plate and panel stacked together, sized like the panel
     */
    public static StackPane shadowed(Region panel, double radius, String shadow) {
        Region plate = new Region();
        plate.setStyle("-fx-background-color: -bg; -fx-background-radius: " + radius + "; -fx-effect: " + shadow + ";");
        plate.setMouseTransparent(true);
        // only the shadow outside the panel stays, so the backdrop shows through the see-through panel
        plate.layoutBoundsProperty().addListener((obs, old, size) -> plate.setClip(outside(size, radius)));
        StackPane stack = new StackPane(plate, panel);
        stack.maxWidthProperty().bind(panel.maxWidthProperty());
        stack.maxHeightProperty().bind(panel.maxHeightProperty());
        return stack;
    }

    /**
     * Lifts a card off the page with a soft, wide shadow behind it, the way premium
     * finance apps give their surfaces depth. Anything the card keeps for its own
     * reveal motion moves to the lifted wrapper, which is what gets revealed.
     *
     * @param card the card, with its style already set
     * @return the card with its shadow, to put in the layout instead of the card
     */
    public static StackPane lift(Region card) {
        StackPane lifted = shadowed(card, CARD_RADIUS, CARD_SHADOW);
        lifted.getProperties().putAll(card.getProperties());
        return lifted;
    }

    /**
     * Builds a shape that covers everything around a rounded rectangle but not the rectangle itself.
     *
     * @param size   the rounded rectangle's size
     * @param radius its corner radius
     * @return the area around it, reaching far enough to keep the whole shadow
     */
    private static Shape outside(Bounds size, double radius) {
        Rectangle around = new Rectangle(-SHADOW_REACH, -SHADOW_REACH,
                size.getWidth() + 2 * SHADOW_REACH, size.getHeight() + 2 * SHADOW_REACH);
        Rectangle inside = new Rectangle(size.getWidth(), size.getHeight());
        inside.setArcWidth(2 * radius); // arcs are diameters
        inside.setArcHeight(2 * radius);
        return Shape.subtract(around, inside);
    }

    /**
     * Builds the Glassfolio wordmark: the three-bar symbol and the name, used on every
     * screen so they read as one app.
     *
     * @return the wordmark
     */
    public static HBox wordmark() {
        HBox mark = AppIcon.mark(); // the same three bars as the window icon
        Label name = new Label("Glassfolio");
        name.setStyle(HEADING + "-fx-font-size: 20px; -fx-text-fill: -text;");
        HBox wordmark = new HBox(WORDMARK_SPACING, mark, name);
        wordmark.setAlignment(Pos.CENTER_LEFT);
        wordmark.setStyle(BRAND_PILL);
        wordmark.setMaxWidth(Region.USE_PREF_SIZE); // the tag hugs the name instead of filling the row
        return wordmark;
    }

    /** A secondary button under the mouse: its outline turns the accent color. */
    public static final String SECONDARY_BUTTON_HOVER = """
            -fx-background-color: -accent, -surface; -fx-background-insets: 0, 1;
            -fx-background-radius: 10;
            -fx-text-fill: -text; -fx-padding: 10 22 10 22; -fx-cursor: hand;
            """;
    /** A small outlined button with an icon, for settings like About: clearly clickable, but quieter than the main action. */
    public static final String SMALL_BUTTON = """
            -fx-background-color: -field-border, -surface; -fx-background-insets: 0, 1;
            -fx-background-radius: 10; -fx-text-fill: -text; -fx-font-size: 12px;
            -fx-padding: 7 12 7 10; -fx-graphic-text-gap: 7; -fx-cursor: hand;
            """;
    /** A small button under the mouse: its outline turns the accent color. */
    public static final String SMALL_BUTTON_HOVER = """
            -fx-background-color: -accent, -surface; -fx-background-insets: 0, 1;
            -fx-background-radius: 10; -fx-text-fill: -text; -fx-font-size: 12px;
            -fx-padding: 7 12 7 10; -fx-graphic-text-gap: 7; -fx-cursor: hand;
            """;
    /** A text link: the accent color, a hand cursor, underlined only under the mouse (see the sheet). */
    public static final String LINK = "-fx-font-size: 13px; -fx-text-fill: -accent; -fx-padding: 0; -fx-cursor: hand;";
    /** A utility link (settings, about) in plain text color, so the accent stays on the main action. */
    public static final String QUIET_LINK = "-fx-font-size: 13px; -fx-text-fill: -text-2; -fx-padding: 0; -fx-cursor: hand;";

    /**
     * Gives a button its look, a different look under the mouse, and the shared
     * hover rise and press squish, so everything clickable feels clickable.
     *
     * @param button the button
     * @param normal its usual style
     * @param hover  its style under the mouse
     */
    public static void clickable(Button button, String normal, String hover) {
        button.setStyle(normal);
        // a disabled button keeps its normal look, so it never looks clickable while busy
        Runnable restyle = () -> button.setStyle(button.isHover() && !button.isDisabled() ? hover : normal);
        button.hoverProperty().addListener((obs, was, over) -> restyle.run());
        button.disabledProperty().addListener((obs, was, disabled) -> restyle.run());
        Motion.addHoverPop(button);
    }

    // Icon outlines on a 24 px grid, drawn as strokes so they follow the text color
    /** A sun, for switching to the light theme. */
    public static final String ICON_SUN = "M12 8a4 4 0 1 0 0 8a4 4 0 1 0 0-8 M12 2v2 M12 20v2 M4.9 4.9l1.4 1.4"
            + " M17.7 17.7l1.4 1.4 M2 12h2 M20 12h2 M4.9 19.1l1.4-1.4 M17.7 6.3l1.4-1.4";
    /** A crescent moon, for switching to the dark theme. */
    public static final String ICON_MOON = "M20 14.5A8 8 0 1 1 9.5 4a6.5 6.5 0 0 0 10.5 10.5z";
    /** A cross, for closing the app. */
    public static final String ICON_CLOSE = "M6 6l12 12 M18 6L6 18";
    /** Two overlapping sheets, for copying. */
    public static final String ICON_COPY = "M10 9h9a1 1 0 0 1 1 1v9a1 1 0 0 1-1 1h-9a1 1 0 0 1-1-1v-9a1 1 0 0 1 1-1z"
            + " M5 15H4.5a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1h9a1 1 0 0 1 1 1v.5";
    /** A small padlock on a 16 px grid, for notes about privacy next to small text. */
    public static final String ICON_LOCK = "M5 7V5a3 3 0 0 1 6 0v2 M4 7h8a1 1 0 0 1 1 1v5a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1V8a1 1 0 0 1 1-1z";
    /** An "i" in a circle on a 16 px grid, for the About button. */
    public static final String ICON_INFO = "M8 1.5a6.5 6.5 0 1 0 0 13a6.5 6.5 0 1 0 0-13 M8 7.2v4.3 M8 4.6v.2";
    /** A key on a 16 px grid, for the Change API key button. */
    public static final String ICON_KEY = "M10.5 2a3.5 3.5 0 1 0 0 7a3.5 3.5 0 1 0 0-7 M8 7.5L2.5 13 M4 11.5l1.5 1.5"
            + " M5.5 10l1.5 1.5";
    /** A left arrow on a 16 px grid, for Back. */
    public static final String ICON_BACK = "M10 3.5L5.5 8l4.5 4.5";
    /** A capital T on a 16 px grid, for type and fonts. */
    public static final String ICON_TYPE = "M3 3.5h10 M8 3.5v9 M6 12.5h4";
    /** A dollar sign on a 16 px grid, for money sections. */
    public static final String ICON_DOLLAR = "M8 1.5v13 M11 4.5H6.8a2 2 0 0 0 0 4h2.4a2 2 0 0 1 0 4H5";
    /** A wallet on a 16 px grid, for the savings section. */
    public static final String ICON_WALLET = "M2.5 4.5h10a1 1 0 0 1 1 1v6a1 1 0 0 1-1 1h-10a1 1 0 0 1-1-1v-7a1 1 0 0 1 1-1h8"
            + " M11 8.5h.5";
    /** A rising line on a 16 px grid, for line charts. */
    public static final String ICON_LINE = "M1.5 12l4-4 3 2.5 6-7 M1.5 14.5h13";
    /** Bars on a 16 px grid, for bar charts. */
    public static final String ICON_BARS = "M3 14V9 M6.5 14V5 M10 14V8 M13.5 14V3";
    /** A check mark, shown briefly after a copy worked. */
    public static final String ICON_CHECK = "M5 12.5l4.5 4.5L19 7.5";
    /** How long the mouse rests on a control before its tip shows; the default 1 s makes help easy to miss. */
    public static final Duration TIP_DELAY = Duration.millis(250);
    private static final String ICON_STROKE = "-fx-fill: transparent; -fx-stroke: -text; -fx-stroke-width: 1.7;"
            + " -fx-stroke-line-cap: round; -fx-stroke-line-join: round;";
    private static final double ICON_BUTTON_SIZE = 40;
    private static final double ICON_TILE_SIZE = 32;
    private static final double ICON_TILE_GAP = 12;
    private static final String ICON_TILE = "-fx-background-color: -rank-bg; -fx-background-radius: 9;";
    /** A square icon-only button: the same light outline as the secondary buttons. */
    private static final String ICON_BUTTON = """
            -fx-background-color: -field-border, -surface; -fx-background-insets: 0, 1;
            -fx-background-radius: 10; -fx-padding: 0; -fx-cursor: hand;
            """;
    /** A square icon button under the mouse: its outline turns the accent color. */
    private static final String ICON_BUTTON_HOVER = """
            -fx-background-color: -accent, -surface; -fx-background-insets: 0, 1;
            -fx-background-radius: 10; -fx-padding: 0; -fx-cursor: hand;
            """;

    /**
     * Builds a square button that shows only an icon. Its name is the tooltip and
     * what screen readers say, since there is no visible text.
     *
     * @param path the icon outline, one of the ICON_ constants
     * @param name what the button does, for example "Exit"
     * @return the button
     */
    public static Button iconButton(String path, String name) {
        Button button = new Button();
        setIcon(button, path);
        clickable(button, ICON_BUTTON, ICON_BUTTON_HOVER);
        button.setMinSize(ICON_BUTTON_SIZE, ICON_BUTTON_SIZE);
        button.setPrefSize(ICON_BUTTON_SIZE, ICON_BUTTON_SIZE);
        button.setMaxSize(ICON_BUTTON_SIZE, ICON_BUTTON_SIZE);
        Tooltip tip = new Tooltip();
        tip.setShowDelay(TIP_DELAY);
        button.setTooltip(tip);
        setName(button, name);
        return button;
    }

    /**
     * Swaps the icon on an icon button.
     *
     * @param button the button
     * @param path   the new icon outline, one of the ICON_ constants
     */
    public static void setIcon(Button button, String path) {
        button.setGraphic(icon(path));
    }

    /**
     * Puts a section title beside a small icon in a tinted tile, so each card
     * announces what it shows at a glance.
     *
     * @param title the section's title label, which the caller may still update
     * @param path  the icon outline, one of the 16 px ICON_ constants
     * @return the title row
     */
    public static HBox sectionTitle(Label title, String path) {
        SVGPath icon = icon(path);
        icon.setStyle(icon.getStyle() + "-fx-stroke: -accent;");
        StackPane tile = new StackPane(icon);
        tile.setStyle(ICON_TILE);
        tile.setMinSize(ICON_TILE_SIZE, ICON_TILE_SIZE);
        tile.setMaxSize(ICON_TILE_SIZE, ICON_TILE_SIZE);
        HBox row = new HBox(ICON_TILE_GAP, tile, title);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /**
     * Draws an icon outline in the text color.
     *
     * @param path the icon outline, one of the ICON_ constants
     * @return the icon
     */
    public static SVGPath icon(String path) {
        SVGPath icon = new SVGPath();
        icon.setContent(path);
        icon.setStyle(ICON_STROKE);
        return icon;
    }

    /**
     * Renames an icon button: its tooltip and what screen readers say.
     *
     * @param button a button made by {@link #iconButton}
     * @param name   what the button does now
     */
    public static void setName(Button button, String name) {
        button.getTooltip().setText(name);
        button.setAccessibleText(name);
    }

    /**
     * Makes every label under a node show its whole text: wrapping labels keep
     * their full height, and single-line labels their full width. JavaFX would
     * otherwise shorten them with "..." when space is tight. A label whose
     * min size is bound already manages it, so it is left alone.
     *
     * @param node the screen or part to fix, with everything inside it
     */
    public static void keepWholeText(Node node) {
        if (node instanceof Labeled label) {
            if (label.isWrapText()) {
                if (!label.minHeightProperty().isBound()) {
                    label.setMinHeight(Region.USE_PREF_SIZE);
                }
            } else if (!label.minWidthProperty().isBound()) {
                label.setMinWidth(Region.USE_PREF_SIZE);
            }
        }
        if (node instanceof Parent parent) {
            parent.getChildrenUnmodifiable().forEach(Styles::keepWholeText);
        }
    }

    /** Style for error messages. */
    public static final String ERROR = "-fx-text-fill: -error;";
    /** Style for normal status messages. */
    public static final String STATUS = "-fx-text-fill: -text-2;";
    /** Style for a screen's background. */
    public static final String BACKGROUND = "-fx-background-color: -bg;";

    /** Rules inline styles can't reach (inputs, chart parts, scroll pane), as a stylesheet URL. */
    public static final String SHEET_URL;

    private static final String SHEET = """
            .root { -fx-font-family: 'Poppins'; }
            .text-field, .combo-box {
                -fx-background-color: -field-bg; -fx-background-radius: 10;
                -fx-border-color: -field-border; -fx-border-radius: 10;
                -fx-text-fill: -text; -fx-prompt-text-fill: -text-3;
                -fx-highlight-fill: -accent; -fx-highlight-text-fill: -accent-text; -fx-padding: 14 16;
                -fx-font-size: 14px;
            }
            .text-field:focused, .combo-box:focused { -fx-border-color: -accent; }
            .combo-box .list-cell { -fx-text-fill: -text; -fx-background-color: transparent; }
            .combo-box .arrow { -fx-background-color: -text-2; }
            .combo-box .arrow-button { -fx-background-color: transparent; }
            .combo-box-popup .list-view { -fx-background-color: -bg; -fx-border-color: -field-border; }
            .combo-box-popup .list-view .list-cell { -fx-background-color: -bg; -fx-text-fill: -text; }
            .combo-box-popup .list-view .list-cell:hover { -fx-background-color: -rank-bg; }
            .progress-indicator { -fx-progress-color: -accent; }
            /* the slider skin widens its track by the corner radius, so the radius stays at half the height */
            .slider .track { -fx-background-color: -field-border; -fx-background-radius: 3; -fx-pref-height: 6; }
            .slider .thumb {
                -fx-background-color: -accent;
                -fx-background-radius: 999; -fx-padding: 9; -fx-effect: dropshadow(gaussian, -edge, 10, 0.2, 0, 3);
            }
            .slider .axis { -fx-tick-label-fill: -text-3; -fx-tick-length: 0; -fx-minor-tick-length: 0; }
            .chart-plot-background { -fx-background-color: transparent; }
            .chart-vertical-grid-lines { -fx-stroke: transparent; }
            .chart-horizontal-grid-lines { -fx-stroke: -grid; }
            .chart-alternative-row-fill { -fx-fill: transparent; }
            .chart-vertical-zero-line { -fx-stroke: transparent; }
            .chart-horizontal-zero-line { -fx-stroke: -text-3; }
            .chart-series-line { -fx-stroke-width: 2px; }
            .default-color0.chart-series-line { -fx-stroke: -series-1; }
            .default-color1.chart-series-line { -fx-stroke: -series-2; }
            .default-color2.chart-series-line { -fx-stroke: -series-3; }
            .default-color0.chart-legend-item-symbol { -fx-background-color: -series-1, -surface; }
            .default-color1.chart-legend-item-symbol { -fx-background-color: -series-2, -surface; }
            .default-color2.chart-legend-item-symbol { -fx-background-color: -series-3, -surface; }
            .bar-legend-symbol.default-color0 { -fx-background-color: -series-1; }
            .bar-legend-symbol.default-color1 { -fx-background-color: -series-2; }
            .bar-legend-symbol.default-color2 { -fx-background-color: -series-3; }
            .default-color0.chart-bar { -fx-bar-fill: -series-1; -fx-background-radius: 4 4 0 0; }
            .default-color1.chart-bar { -fx-bar-fill: -series-2; -fx-background-radius: 4 4 0 0; }
            .default-color2.chart-bar { -fx-bar-fill: -series-3; -fx-background-radius: 4 4 0 0; }
            .chart-bar.negative { -fx-background-radius: 0 0 4 4; } /* a loss bar's data end is its bottom */
            /* one designed tip for the whole app: a small card in the theme's colors, lifted off the page */
            .tooltip {
                -fx-background-color: -bg, -surface; -fx-background-radius: 10;
                -fx-border-color: -surface-border; -fx-border-radius: 10; -fx-padding: 8 12;
                -fx-text-fill: -text; -fx-font-family: 'Poppins'; -fx-font-size: 12px;
                -fx-effect: dropshadow(gaussian, rgba(15, 23, 42, 0.18), 14, 0, 0, 4);
            }
            .chart-legend { -fx-background-color: transparent; }
            .chart-legend-item { -fx-text-fill: -text-2; }
            .axis { -fx-tick-label-fill: -text-3; -fx-tick-label-font-size: 11px; }
            .axis-label { -fx-text-fill: -text-3; }
            .scroll-pane, .scroll-pane > .viewport { -fx-background-color: transparent; }
            .scroll-pane > .corner { -fx-background-color: transparent; }
            .scroll-bar { -fx-background-color: transparent; -fx-padding: 2; }
            .scroll-bar:vertical { -fx-pref-width: 10; }
            .scroll-bar:horizontal { -fx-pref-height: 10; }
            .scroll-bar .track, .scroll-bar .track-background {
                -fx-background-color: transparent; -fx-border-color: transparent;
            }
            .scroll-bar .thumb { -fx-background-color: -field-border; -fx-background-radius: 999; }
            .scroll-bar .thumb:hover, .scroll-bar .thumb:pressed { -fx-background-color: -text-3; }
            .scroll-bar .increment-button, .scroll-bar .decrement-button {
                -fx-background-color: transparent; -fx-padding: 0; -fx-pref-height: 0; -fx-pref-width: 0;
            }
            .scroll-bar .increment-arrow, .scroll-bar .decrement-arrow { -fx-shape: " "; -fx-padding: 0; }
            .button, .toggle-button {
                -fx-border-color: transparent; -fx-border-width: 2; -fx-border-radius: 10;
            }
            .button:focused, .toggle-button:focused { -fx-border-color: -accent; }
            .button, .toggle-button, .check-box { -fx-font-family: 'Poppins SemiBold'; }
            .check-box { -fx-label-padding: 0 0 0 10; }
            .check-box .box {
                -fx-background-color: -field-bg; -fx-background-radius: 7;
                -fx-border-color: -edge; -fx-border-width: 1.5; -fx-border-radius: 7; -fx-padding: 6;
            }
            .check-box:hover .box { -fx-border-color: -accent; }
            .check-box:selected .box { -fx-background-color: -accent; -fx-border-color: -accent; }
            .check-box:selected .mark { -fx-background-color: -accent-text; }
            .text { -fx-font-smoothing-type: lcd; }
            .hyperlink { -fx-underline: false; -fx-border-width: 0; }
            .hyperlink:hover, .hyperlink:focused { -fx-underline: true; }
            .separator .line { -fx-border-color: -surface-border; -fx-border-width: 0 0 0 1; }
            .separator:horizontal .line { -fx-border-width: 1 0 0 0; }
            """;

    static {
        SHEET_URL = "data:text/css;base64," + Base64.getEncoder().encodeToString(SHEET.getBytes(StandardCharsets.UTF_8));
    }

    private static final String[] FONT_FILES = {
        "Poppins-Light.ttf", "Poppins-Regular.ttf", "Poppins-Medium.ttf",
        "Poppins-SemiBold.ttf"
    };
    private static final double FONT_LOAD_SIZE = 12; // any size works; JavaFX registers the whole family
    private static final System.Logger LOG = System.getLogger(Styles.class.getName());

    private Styles() {
    }

    /**
     * Registers the bundled Poppins fonts. Call once before building any screen. If a
     * file is missing the app still works and falls back to the system font.
     */
    public static void loadFonts() {
        for (String file : FONT_FILES) {
            try (InputStream in = Styles.class.getResourceAsStream("/fonts/" + file)) {
                if (in == null || Font.loadFont(in, FONT_LOAD_SIZE) == null) {
                    LOG.log(System.Logger.Level.WARNING, "Font not loaded: " + file);
                }
            } catch (IOException e) {
                LOG.log(System.Logger.Level.WARNING, "Font not loaded: " + file + " (" + e.getClass().getSimpleName() + ")");
            }
        }
    }
}
