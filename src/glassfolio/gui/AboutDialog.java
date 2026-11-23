package glassfolio.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * The About box: a solid card over the dimmed app with what Glassfolio does,
 * where every number comes from, and that it is not financial advice. It is a
 * layer inside the app's own window, not a second window, so it always stays
 * with the app (even when the app is minimized). Esc, Close or a click outside
 * the card shuts it.
 */
final class AboutDialog {
    private static final double CARD_WIDTH = 440;
    private static final double CARD_SPACING = 18;
    private static final double FACT_SPACING = 4;
    private static final double FACTS_SPACING = 14;
    private static final Insets CARD_PADDING = new Insets(26, 28, 24, 28);
    private static final String TAGLINE = "Ranks the S&P 500, NASDAQ and Dow for your risk level, "
            + "from the past year of real prices.";
    private static final String TAGLINE_STYLE = Styles.BODY + "-fx-font-size: 15px;";
    // an opaque card: the dimmed screen behind must not show through the text
    private static final String CARD_STYLE = Styles.FRAME + "-fx-background-color: -bg, -surface;";
    private static final String DIM_STYLE = "-fx-background-color: rgba(15, 23, 42, 0.45);";
    private static final String FACT_TITLE_STYLE = Styles.LABEL + "-fx-text-fill: -accent;";
    private static final String FACT_TEXT_STYLE = Styles.BODY;
    /** The last fact in the down color, so it can't be missed. */
    private static final String WARNING_TITLE_STYLE = Styles.LABEL + "-fx-text-fill: -down;";

    private AboutDialog() {
    }

    /**
     * Opens the About box over whatever screen is showing.
     *
     * @param scene the app's scene; its root is a screen built by {@link GlassTheme#buildRoot}
     * @throws IllegalStateException if the scene's root can't hold a layer on top
     */
    static void show(Scene scene) {
        if (!(scene.getRoot() instanceof StackPane screen)) {
            throw new IllegalStateException("The About box needs a screen built by GlassTheme.buildRoot");
        }
        Label tagline = new Label(TAGLINE);
        tagline.setStyle(TAGLINE_STYLE);
        tagline.setWrapText(true);
        VBox facts = new VBox(FACTS_SPACING,
                fact("Data", "FRED, the Federal Reserve Bank of St. Louis's free data service: index prices, "
                        + "interest rates, inflation, jobs, Treasury bills, the VIX and recession dates.", FACT_TITLE_STYLE),
                fact("Type", "Poppins, under the SIL Open Font License.", FACT_TITLE_STYLE),
                fact("Please note", "Not financial advice. The past doesn't predict the future.", WARNING_TITLE_STYLE));
        facts.setStyle(Styles.TINT_BOX);

        Button close = new Button("Close");
        Styles.clickable(close, Styles.PRIMARY_BUTTON, Styles.PRIMARY_BUTTON_HOVER);
        HBox closeRow = new HBox(close);
        closeRow.setAlignment(Pos.CENTER_RIGHT);

        VBox card = new VBox(CARD_SPACING, Styles.wordmark(), tagline, facts, closeRow);
        card.setPadding(CARD_PADDING);
        card.setPrefWidth(CARD_WIDTH);
        card.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        card.setStyle(CARD_STYLE);
        card.setOnMouseClicked(e -> e.consume()); // a click on the card itself doesn't count as "outside"

        Region dim = new Region();
        dim.setStyle(DIM_STYLE);
        StackPane layer = new StackPane(dim, Styles.shadowed(card, Styles.FRAME_RADIUS, Styles.FRAME_SHADOW));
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
     * Builds one fact: a small colored title over a line of text.
     *
     * @param title      what the fact is about
     * @param text       the fact
     * @param titleStyle the title's style
     * @return the fact
     */
    private static VBox fact(String title, String text, String titleStyle) {
        Label heading = new Label(title);
        heading.setStyle(titleStyle);
        Label body = new Label(text);
        body.setStyle(FACT_TEXT_STYLE);
        body.setWrapText(true);
        return new VBox(FACT_SPACING, heading, body);
    }
}
