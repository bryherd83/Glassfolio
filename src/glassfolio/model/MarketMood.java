package glassfolio.model;

/**
 * How nervous the stock market is, read from the VIX: the market's own
 * estimate of how much the S&amp;P 500 will swing over the next month, as a
 * yearly percent. The bands are chosen here around the VIX's long-run average
 * of about 19-20: under 20 calm, 30 and up jumpy. It describes today; it is
 * not a forecast of prices.
 */
public enum MarketMood {
    CALM("Calm", "Prices are moving less than usual."),
    NORMAL("Normal", "Prices are moving about as much as usual."),
    JUMPY("Jumpy", "Prices are swinging more than usual.");

    /** The FRED series for the VIX's daily close. */
    public static final String SERIES_ID = "VIXCLS";
    /** Below this the market counts as calm. */
    public static final double CALM_BELOW = 20;
    /** From this up the market counts as jumpy. */
    public static final double JUMPY_FROM = 30;

    private final String label;
    private final String meaning;

    /**
     * Sets the mood's name and what it means.
     *
     * @param label   the short name, like "Calm"
     * @param meaning one plain sentence about it
     */
    MarketMood(String label, String meaning) {
        this.label = label;
        this.meaning = meaning;
    }

    /** @return the short name, like "Calm" */
    public String label() {
        return label;
    }

    /** @return one plain sentence about what the mood means */
    public String meaning() {
        return meaning;
    }

    /**
     * Picks the mood for a VIX value.
     *
     * @param vix the VIX value
     * @return the mood
     * @throws IllegalArgumentException if vix is negative or not a real number
     */
    public static MarketMood of(double vix) {
        if (!Double.isFinite(vix) || vix < 0) {
            throw new IllegalArgumentException("The VIX is a number of 0 or more");
        }
        if (vix < CALM_BELOW) {
            return CALM;
        }
        return vix < JUMPY_FROM ? NORMAL : JUMPY;
    }
}
