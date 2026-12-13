package glassfolio.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Writes the results as a few lines of plain text, so the user can paste them
 * into a message or a note.
 */
public final class PickSummary {
    private static final double PERCENT = 100;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US);

    /** Not used: this class only holds static helpers. */
    private PickSummary() {
    }

    /**
     * Builds the summary text.
     *
     * @param strategyName the profile's name, like "Stability"
     * @param picks        the suggestions, best first
     * @param date         the day the picks were made
     * @return the summary, one line per pick
     * @throws IllegalArgumentException if any argument is null
     */
    public static String text(String strategyName, List<Suggestion> picks, LocalDate date) {
        if (strategyName == null || picks == null || date == null) {
            throw new IllegalArgumentException("PickSummary needs a profile, the picks and a date");
        }
        StringBuilder text = new StringBuilder(String.format("Glassfolio picks, %s profile (%s)%n",
                strategyName, date.format(DATE)));
        if (picks.isEmpty()) {
            text.append(String.format("No index fit this profile.%n"));
        }
        for (int i = 0; i < picks.size(); i++) {
            Suggestion pick = picks.get(i);
            text.append(String.format(Locale.US, "%d. %s, match score %.0f, past year %+.1f%%%n", i + 1,
                    pick.stock().getName(), pick.score(), pick.stock().getOneYearReturn() * PERCENT));
        }
        return text.append("Past data from FRED. The past doesn't predict the future. Not financial advice.").toString();
    }
}
