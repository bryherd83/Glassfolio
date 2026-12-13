package glassfolio.gui;

import glassfolio.model.EconomySnapshot;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * The "Is your cash losing value?" card on the results screen. It sets what
 * safe savings paid over the past year against how much prices rose, so the
 * user sees whether money kept in savings held its buying power.
 */
final class CashCard {
    private static final double CARD_SPACING = 6;
    private static final Insets CARD_PADDING = new Insets(14, 18, 14, 18);
    private static final double PERCENT = 100;
    private static final String HEADING_STYLE = Styles.SECTION;
    private static final String ANSWER_STYLE = Styles.HEADING + "-fx-font-size: 16px; -fx-text-fill: ";
    private static final String BODY_STYLE = Styles.BODY;

    /** Not used: this class only holds static helpers. */
    private CashCard() {
    }

    /**
     * Builds the card.
     *
     * @param economy the economy numbers
     * @param budget  the user's budget in dollars, for the worked example
     * @return the card
     */
    static VBox build(EconomySnapshot economy, double budget) {
        double real = economy.realSavingsRate();
        boolean losing = real < 0;
        Label heading = new Label("Is your cash losing value?");
        heading.setStyle(HEADING_STYLE);
        Label answer = new Label(losing ? "Yes: prices rose faster than savings paid."
                : "No: savings paid more than prices rose.");
        answer.setStyle(ANSWER_STYLE + (losing ? Styles.DOWN : Styles.UP) + ";");
        answer.setWrapText(true);
        Label body = new Label(String.format(
                "Over the past year, 3-month Treasury bills paid %.2f%% and prices rose %.2f%%. "
                        + "So $%,.0f in savings a year ago buys about $%,.0f worth of things today (%s).",
                economy.savingsRate(), economy.inflation(), budget, budget * (1 + real / PERCENT),
                ResultsScreen.signedPercent(real)));
        body.setStyle(BODY_STYLE);
        body.setWrapText(true);
        VBox card = new VBox(CARD_SPACING, Styles.sectionTitle(heading, Styles.ICON_WALLET), answer, body);
        card.setPadding(CARD_PADDING);
        card.setStyle(Styles.SOLID_CARD);
        return card;
    }
}
