package glassfolio.gui;

import glassfolio.data.ApiKeyStore;
import java.util.Objects;
import java.util.function.Consumer;
import javafx.animation.Interpolator;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Asks for the FRED API key, so nobody has to set an environment variable. The
 * field hides what is typed. This screen only checks the key's format and hands
 * it to its listener (Observer pattern); the controller tests it with FRED and
 * saves it.
 */
public final class KeyScreen {
    /** FRED's page for getting a free key. */
    public static final String KEY_PAGE = "https://fred.stlouisfed.org/docs/api/api_key.html";
    private static final double CARD_WIDTH = 500; // wide enough for the display title and the field hint next to Connect
    private static final double SPACING = 14;
    private static final double LABEL_GAP = 5;
    private static final double CARD_PADDING = 30;
    private static final double BUTTON_ROW_SPACING = 12;
    private static final double SPINNER_SIZE = 24;
    private static final String CONNECT_TEXT = "Connect";
    /** The large light display type the other screens use for their headlines. */
    private static final String TITLE_STYLE = Styles.DISPLAY_LIGHT + "-fx-font-size: 32px; -fx-text-fill: -text;";
    private static final String CONNECTED_TEXT = "Connected";
    /** The check drawn in the main button's own text color, so it reads on the gradient. */
    private static final String CHECK_ON_ACCENT = "-fx-stroke: -accent-text;";
    private static final double PULSE_SCALE = 1.08;
    private static final Duration PULSE_TIME = Duration.millis(140);
    private static final int PULSE_CYCLES = 2; // out and back, once
    /** How long the "Connected" state stays before the form opens: long enough to read, short enough not to wait. */
    private static final Duration CONNECTED_HOLD = Duration.millis(650);

    private final PasswordField keyField = new PasswordField();
    private final CheckBox rememberBox = new CheckBox("Remember on this computer");
    private final Button connectButton = new Button(CONNECT_TEXT);
    private final Button backButton = new Button("Back");
    private final ProgressIndicator spinner = new ProgressIndicator();
    private final Label statusLabel = new Label();
    private final VBox card;
    private final Region screenRoot;

    /**
     * What happens when the user submits a key in valid format.
     */
    @FunctionalInterface
    public interface KeyListener {
        /**
         * Called with a key in valid format.
         *
         * @param key      the cleaned key
         * @param remember true if the user wants it saved on this computer
         */
        void connect(String key, boolean remember);
    }

    /**
     * Builds the screen.
     *
     * @param onConnect called with a key in valid format
     * @param openLink  opens a web page in the user's browser
     * @param onBack    goes back to the form
     * @throws IllegalArgumentException if any argument is null
     */
    public KeyScreen(KeyListener onConnect, Consumer<String> openLink, Runnable onBack) {
        if (onConnect == null || openLink == null || onBack == null) {
            throw new IllegalArgumentException("KeyScreen needs a connect listener, a link opener and a back action");
        }
        Label title = new Label("Connect to live market data");
        title.setStyle(TITLE_STYLE);
        Label intro = new Label("Glassfolio reads real prices from the Federal Reserve. The key is free and takes a minute.");
        intro.setStyle(Styles.BODY);
        intro.setWrapText(true);

        Button getKey = new Button("Get a free key");
        Styles.clickable(getKey, Styles.SECONDARY_BUTTON, Styles.SECONDARY_BUTTON_HOVER);
        Tooltip opens = new Tooltip("Opens fred.stlouisfed.org in your browser");
        opens.setShowDelay(Styles.TIP_DELAY);
        getKey.setTooltip(opens);
        getKey.setOnAction(e -> openLink.accept(KEY_PAGE));

        Label fieldLabel = new Label("API key");
        fieldLabel.setStyle(Styles.LABEL);
        fieldLabel.setLabelFor(keyField);
        keyField.setPromptText("32-character key");
        rememberBox.setSelected(false); // the key is stored only if the user asks
        rememberBox.setStyle(Styles.BODY);
        Tooltip shared = new Tooltip("Leave this unticked on a shared computer.");
        shared.setShowDelay(Styles.TIP_DELAY);
        rememberBox.setTooltip(shared);

        Styles.clickable(connectButton, Styles.PRIMARY_BUTTON, Styles.PRIMARY_BUTTON_HOVER);
        connectButton.setDefaultButton(true); // Enter in the field connects
        connectButton.setOnAction(e -> {
            String key = ApiKeyStore.clean(keyField.getText());
            if (!ApiKeyStore.isValidFormat(key)) {
                showError("That key doesn't look right. FRED keys are 32 letters and numbers.");
                return;
            }
            onConnect.connect(key, rememberBox.isSelected());
        });
        Styles.clickable(backButton, Styles.SECONDARY_BUTTON, Styles.SECONDARY_BUTTON_HOVER);
        backButton.setOnAction(e -> onBack.run());
        spinner.setPrefSize(SPINNER_SIZE, SPINNER_SIZE);
        spinner.setVisible(false);
        spinner.managedProperty().bind(spinner.visibleProperty()); // hidden parts take no room
        statusLabel.setWrapText(true);
        statusLabel.managedProperty().bind(statusLabel.textProperty().isNotEmpty());

        Label note = new Label("Sent only to FRED, over a secure connection.");
        note.setStyle(Styles.META);
        HBox noteRow = new HBox(LABEL_GAP, Styles.icon(Styles.ICON_LOCK), note);
        noteRow.setAlignment(Pos.CENTER_LEFT);

        // the field and Connect share one well, so it reads as one step
        keyField.setStyle(Styles.BARE_FIELD);
        HBox.setHgrow(keyField, Priority.ALWAYS);
        HBox keyWell = new HBox(keyField, connectButton);
        keyWell.setAlignment(Pos.CENTER_LEFT);
        keyWell.setStyle(Styles.WELL);
        keyField.focusedProperty().addListener((obs, was, focused) ->
                keyWell.setStyle(focused ? Styles.WELL_FOCUSED : Styles.WELL));

        HBox buttons = new HBox(BUTTON_ROW_SPACING, backButton, spinner);
        buttons.setAlignment(Pos.CENTER_LEFT);
        VBox heading = new VBox(LABEL_GAP, title, intro);
        VBox keyGroup = new VBox(SPACING, new VBox(LABEL_GAP, fieldLabel, keyWell), rememberBox, noteRow, buttons,
                statusLabel);
        card = new VBox(SPACING, Styles.wordmark(), heading, getKey, keyGroup);
        card.setPadding(new Insets(CARD_PADDING));
        card.setStyle(Styles.FRAME); // the same frame as the other screens
        card.setPrefWidth(CARD_WIDTH);
        card.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        screenRoot = GlassTheme.buildRoot(new StackPane(Styles.shadowed(card, Styles.FRAME_RADIUS, Styles.FRAME_SHADOW)));
        Styles.keepWholeText(screenRoot);
    }

    /**
     * Shows this screen with an empty field.
     *
     * @param stage     the app's window
     * @param canGoBack true if a working key is already set, so Back is offered
     */
    public void show(Stage stage, boolean canGoBack) {
        keyField.clear(); // don't leave a key sitting in the field
        connectButton.setText(CONNECT_TEXT); // undo the last "Connected", when the key is changed later
        connectButton.setGraphic(null);
        connectButton.setMouseTransparent(false);
        connectButton.setDefaultButton(true);
        backButton.setDisable(false);
        statusLabel.setText("");
        showBusy(false);
        backButton.setVisible(canGoBack);
        backButton.setManaged(canGoBack);
        GlassTheme.showScreen(stage, screenRoot);
        Motion.playEntrance(card);
        keyField.requestFocus();
    }

    /**
     * Shows that the key is being checked.
     *
     * @param busy true while FRED is being asked
     */
    public void showBusy(boolean busy) {
        connectButton.setDisable(busy);
        spinner.setVisible(busy);
        if (busy) {
            statusLabel.setStyle(Styles.STATUS);
            statusLabel.setText("Checking your key...");
        }
    }

    /**
     * Confirms a working key: Connect turns into a check with "Connected", gives one
     * short pulse and the chime, then the next screen opens.
     *
     * @param then what to show once the confirmation has been seen
     * @throws NullPointerException if then is null
     */
    public void showConnected(Runnable then) {
        Objects.requireNonNull(then, "then");
        spinner.setVisible(false);
        // enabled so it keeps full color, but ignores clicks; Back waits too, so nothing interrupts the hand-off
        connectButton.setDisable(false);
        connectButton.setMouseTransparent(true);
        connectButton.setDefaultButton(false); // Enter would connect a second time
        backButton.setDisable(true);
        statusLabel.setText("");
        SVGPath check = Styles.icon(Styles.ICON_CHECK);
        check.setStyle(check.getStyle() + CHECK_ON_ACCENT);
        connectButton.setGraphic(check);
        connectButton.setText(CONNECTED_TEXT);
        ScaleTransition pulse = new ScaleTransition(PULSE_TIME, connectButton);
        pulse.setToX(PULSE_SCALE);
        pulse.setToY(PULSE_SCALE);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(PULSE_CYCLES);
        pulse.setInterpolator(Interpolator.EASE_OUT);
        PauseTransition hold = new PauseTransition(CONNECTED_HOLD);
        hold.setOnFinished(e -> then.run());
        pulse.play();
        hold.play();
        Chime.play();
    }

    /**
     * Shows an error message under the buttons.
     *
     * @param message what went wrong, in plain words
     */
    public void showError(String message) {
        statusLabel.setStyle(Styles.ERROR);
        statusLabel.setText(message);
    }
}
