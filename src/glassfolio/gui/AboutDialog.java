package glassfolio.gui;

import glassfolio.model.Period;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The About box: a solid card over the dimmed app, with a soft accent glow
 * around it. It names the app in large light type, shows three counts that
 * describe it, says where every number comes from, and that it is not
 * financial advice. It is a layer inside the app's own window, not a second
 * window, so it always stays with the app. Esc, Close or a click outside the
 * card shuts it. A static factory: callers only call {@link #show}, which
 * builds a fresh box each time.
 */
final class AboutDialog {
    private static final double CARD_WIDTH = 640;
    private static final double CARD_SPACING = 24;
    private static final double HEADER_SPACING = 22; // leaves room for the scaled-up mark
    private static final double TEXT_SPACING = 18; // room between the name and the lead line, so neither crowds the other
    private static final double STAT_SPACING = 2;
    private static final double TILE_SPACING = 14;
    private static final double FACT_SPACING = 6;
    private static final double RULE_THICKNESS = 1;
    private static final double LOGO_SCALE = 1.6; // the mark is sized for the 22px wordmark; this title is twice as tall
    private static final Insets CARD_PADDING = new Insets(36, 40, 32, 40);
    private static final Insets TILE_PADDING = new Insets(16, 18, 16, 18);
    /** The three indexes Glassfolio compares: the S&amp;P 500, the NASDAQ and the Dow. */
    private static final int INDEXES_COMPARED = 3;
    /** FRED series the app reads: 3 indexes, interest rate, inflation, jobs, Treasury bills, the VIX, recessions (see FredClient). */
    private static final int FRED_SERIES = 9;
    private static final String TAGLINE = "Ranks the S&P 500, NASDAQ and Dow for your risk level, "
            + "from real market prices.";
    private static final String NAME_STYLE = Styles.DISPLAY_LIGHT + "-fx-font-size: 44px;"
            + " -fx-text-fill: linear-gradient(to right, -text 0%, -accent 70%, -accent-2 100%);";
    private static final String TAGLINE_STYLE = "-fx-font-size: 16px; -fx-text-fill: -text-2; -fx-line-spacing: 4px;";
    private static final String STAT_STYLE = Styles.DISPLAY_LIGHT + "-fx-font-size: 40px; -fx-text-fill: -text;";
    // an opaque card, so the dimmed screen can't show through, with a thin accent line across its top
    private static final String CARD_STYLE = Styles.FRAME + "-fx-background-color: -bg, -surface;"
            + " -fx-border-color: linear-gradient(to right, -accent, -accent-2) transparent transparent transparent;"
            + " -fx-border-width: 3 0 0 0;";
    /** A halo in the accent around the card, drawn on a plate behind it so the text stays sharp. */
    private static final String HALO = "dropshadow(gaussian, -edge, 90, 0.15, 0, 0)";
    /** The not-advice note: a warm, calm tint, so it reads as a reminder rather than an error. */
    private static final String NOTE_STYLE = "-fx-background-color: rgba(245,158,11,0.12); -fx-background-radius: 12;";
    private static final String RULE_STYLE = "-fx-background-color: -surface-border;";
    private static final String DIM_STYLE = "-fx-background-color: rgba(5, 6, 11, 0.55);";

    /** Not used: this class only holds static helpers. */
    private AboutDialog() {
    }

    /**
     * Opens the About box over whatever screen is showing.
     *
     * @param scene the app's scene; its root is a screen built by {@link GlassTheme#buildRoot}
     * @throws IllegalStateException if the scene's root can't hold a layer on top
     */
    static void show(Scene scene) {
        GlassTheme.finishWipe(scene); // so the old screen's still is gone before the box opens
        if (!(scene.getRoot() instanceof StackPane screen)) {
            throw new IllegalStateException("The About box needs a screen built by GlassTheme.buildRoot");
        }
        Label name = new Label("Glassfolio");
        name.setStyle(NAME_STYLE);
        HBox logo = AppIcon.mark();
        logo.setScaleX(LOGO_SCALE);
        logo.setScaleY(LOGO_SCALE);
        // scaling grows the mark around its center, so move it back in line with the text below
        logo.translateXProperty().bind(logo.widthProperty().multiply((LOGO_SCALE - 1) / 2));
        logo.setMaxHeight(Region.USE_PREF_SIZE); // stretched to the title's line box, its bars would sit on the bottom
        HBox brand = new HBox(HEADER_SPACING, logo, name);
        brand.setAlignment(Pos.CENTER_LEFT);
        Label tagline = new Label(TAGLINE);
        tagline.setStyle(TAGLINE_STYLE);
        tagline.setWrapText(true);
        VBox header = new VBox(TEXT_SPACING, brand, tagline);

        Region rule = new Region(); // a hairline between the introduction and the facts
        rule.setStyle(RULE_STYLE);
        rule.setMinHeight(RULE_THICKNESS);
        rule.setPrefHeight(RULE_THICKNESS);
        HBox stats = new HBox(stat(INDEXES_COMPARED, "indexes compared", 0),
                stat(Period.LONG_YEARS, "years of prices", 1),
                stat(FRED_SERIES, "FRED data series", 2));

        HBox facts = new HBox(TILE_SPACING,
                tile(fact("Data", "FRED, the Federal Reserve Bank of St. Louis's free data service.", Styles.ICON_LINE)),
                tile(fact("Type", "Poppins, under the SIL Open Font License.", Styles.ICON_TYPE)));
        VBox note = fact("Please note", "Not financial advice. The past doesn't predict the future.", Styles.ICON_INFO);
        note.setPadding(TILE_PADDING);
        note.setStyle(NOTE_STYLE);

        Button close = new Button("Close");
        Styles.clickable(close, Styles.SECONDARY_BUTTON, Styles.SECONDARY_BUTTON_HOVER);
        HBox closeRow = new HBox(close);
        closeRow.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(CARD_SPACING, header, rule, stats, facts, note, closeRow);
        card.setPadding(CARD_PADDING);
        card.setPrefWidth(CARD_WIDTH);
        card.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        card.setStyle(CARD_STYLE);
        card.setOnMouseClicked(e -> e.consume()); // a click on the card itself doesn't count as "outside"

        Region dim = new Region();
        dim.setStyle(DIM_STYLE);
        StackPane layer = new StackPane(dim, Styles.shadowed(card, Styles.FRAME_RADIUS, HALO));
        Runnable closeLayer = () -> screen.getChildren().remove(layer);
        close.setOnAction(e -> closeLayer.run());
        dim.setOnMouseClicked(e -> closeLayer.run());
        layer.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE || e.getCode() == KeyCode.ENTER) {
                closeLayer.run();
                e.consume();
            }
        });
        Styles.keepWholeText(layer);
        screen.getChildren().add(layer);
        Motion.playEntrance(card);
        close.requestFocus(); // keys go to the box, not the screen under it
    }

    /**
     * Builds one count: a large light number that counts up, over what it counts.
     *
     * @param value the count
     * @param label what it counts
     * @param order its place in the row, so the three count up one after another
     * @return the count, sharing the row's width with its neighbors
     */
    private static VBox stat(int value, String label, int order) {
        Label number = new Label();
        number.setStyle(STAT_STYLE);
        Motion.countUp(number, value, v -> String.valueOf(Math.round(v)), order);
        Label caption = new Label(label);
        caption.setStyle(Styles.META);
        VBox stat = new VBox(STAT_SPACING, number, caption);
        stat.setPrefWidth(0); // every count gets the same share of the row
        HBox.setHgrow(stat, Priority.ALWAYS);
        return stat;
    }

    /**
     * Puts a fact on a glass tile that shares its row with the others.
     *
     * @param fact the fact
     * @return the tile
     */
    private static VBox tile(VBox fact) {
        fact.setPadding(TILE_PADDING);
        fact.setStyle(Styles.SOLID_CARD);
        // a real width, so its wrapped text is measured at the size it is shown at (0 made the tiles too tall)
        fact.setPrefWidth((CARD_WIDTH - CARD_PADDING.getLeft() - CARD_PADDING.getRight() - TILE_SPACING) / 2);
        HBox.setHgrow(fact, Priority.ALWAYS);
        return fact;
    }

    /**
     * Builds one fact: an icon tile and a title over a line of text.
     *
     * @param title what the fact is about
     * @param text  the fact
     * @param icon  the icon outline, one of the 16 px ICON_ constants
     * @return the fact
     */
    private static VBox fact(String title, String text, String icon) {
        Label heading = new Label(title);
        heading.setStyle(Styles.LABEL);
        Label body = new Label(text);
        body.setStyle(Styles.BODY);
        body.setWrapText(true);
        return new VBox(FACT_SPACING, Styles.sectionTitle(heading, icon), body);
    }
}
