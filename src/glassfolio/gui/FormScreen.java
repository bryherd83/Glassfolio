package glassfolio.gui;

import glassfolio.data.HistoryCache;
import glassfolio.data.VisitStore;
import glassfolio.model.EconomySnapshot;
import glassfolio.model.Stock;
import glassfolio.model.User;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javafx.beans.property.ObjectProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Control;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;

/**
 * First screen: a dark stage with no frame. A ribbon of flowing light lines, shaped
 * by the market's past year, fills the screen's right side, with the live market
 * numbers and mood at its edges. The wordmark, a large light headline, the
 * form in one glass card and its footer float over the left side. It only checks the input and hands a valid User to its listener
 * (Observer pattern: the controller listens through onSubmit). No investing
 * logic lives here.
 */
public final class FormScreen {
    private static final String STABILITY = "Stability";
    private static final String GROWTH = "Growth";
    private static final double FORM_COLUMN_WIDTH = 560;
    private static final Insets OVERLAY_PADDING = new Insets(40, 0, 40, 88);
    private static final Insets CARD_PADDING = new Insets(24, 26, 24, 26);
    private static final double FORM_SIDE = 0.38; // the share of the screen's width the form column keeps clear
    private static final double STRIP_WIDTH = 640;
    private static final Insets STRIP_MARGIN = new Insets(0, 56, 44, 0);
    /** The narrowest window where the form column and the market strip sit side by side without touching. */
    private static final double WIDE_ENOUGH = FORM_COLUMN_WIDTH + STRIP_WIDTH + 2 * STRIP_MARGIN.getRight();
    private static final double CAPTION_GAP = 8; // between the caption and the market strip under it
    private static final double LABEL_GAP = 5;
    private static final double FORM_SPACING = 10;
    private static final double SECTION_GAP = 28;
    private static final double BUTTON_ROW_SPACING = 12;
    private static final double SPINNER_SIZE = 16; // sits inside the button, beside its text
    private static final String SUGGEST_TEXT = "Get suggestions";
    private static final String LOADING_TEXT = "Loading market data";
    private static final double STATUS_LINE_HEIGHT = 18; // one line of the error text under the button
    private static final String SPINNER_ON_ACCENT = "-fx-progress-color: -accent-text;";
    private static final Insets CAPTION_PADDING = new Insets(0, 22, 0, 22); // lines the text up with the strip's own
    private static final Insets GAUGE_MARGIN = new Insets(18, 18, 0, 0);
    private static final String BUDGET_PATTERN = "\\d{0,12}(\\.\\d{0,2})?";
    private static final String NO_PASSWORD = ""; // the app has no sign-in yet, so it never asks for one
    private static final double BRAND_SPACING = 10;
    private static final String HEADLINE_STYLE = Styles.HERO_DISPLAY;
    private static final double BLURB_LINE_SPACING = 3;
    private static final int HERO_STAGGER_START = 1; // order 0 is the frame's own entrance
    private static final String BLURB_STYLE = "-fx-font-family: 'Poppins'; -fx-font-size: 16px; -fx-fill: -text-2;";
    private static final String BLURB_POP_STYLE = Styles.HEADING + "-fx-font-size: 16px; -fx-fill: -text;";
    private static final double HEADLINE_GAP = 8;
    private static final String FIELD_LABEL_STYLE = Styles.LABEL;
    private static final String HINT_STYLE = Styles.BODY;
    /** One quiet line under the risk picker; a boxed callout made the form feel crowded. */
    private static final String PROFILE_HINT_STYLE = Styles.META;
    private static final double FIELD_GAP = 24; // room between the form's groups, so each reads as one step
    private static final String WELCOME_STYLE = Styles.LABEL;
    private static final DateTimeFormatter VISIT_DATE = DateTimeFormatter.ofPattern("MMM d", Locale.US);
    private static final double PERCENT = 100;
    private static final String PICK_PROMPT = "Stability picks steadier indexes. Growth picks the one that rose most.";
    private static final String CAPTION_STYLE = Styles.HEADING + "-fx-font-size: 14px; -fx-text-fill: -scene-text;";
    private static final String LINK_STYLE = Styles.LINK;

    private final TextField usernameField = new TextField();
    private final TextField budgetField = new TextField();
    private final ToggleButton stabilityButton = new ToggleButton(STABILITY);
    private final ToggleButton growthButton = new ToggleButton(GROWTH);
    private final ToggleGroup riskGroup = new ToggleGroup();
    private final Label profileHint = new Label(PICK_PROMPT);
    private final Button suggestButton = new Button(SUGGEST_TEXT);
    private final ProgressIndicator spinner = new ProgressIndicator();
    private final Label statusLabel = new Label();
    private final Button changeKeyButton = new Button("Change API key");
    private final Consumer<User> onSubmit;
    private final LightRibbons chart;
    private final VBox frame; // the floating form column, which plays the screen's entrance
    private final MarketStrip marketStrip = new MarketStrip();
    private final Label chartCaption = new Label();
    private final RiskQuizPanel quiz = new RiskQuizPanel(this::pickProfile, () -> showQuiz(false));
    private final Label welcomeLine = new Label();
    private final MoodGauge moodGauge = new MoodGauge();
    private final List<Node> heroLines = new ArrayList<>(); // the title lines, played in one after another
    private final Label sinceLine = new Label();
    private final Hyperlink notYouLink = new Hyperlink("Not you?");
    private final CheckBox rememberBox = new CheckBox("Remember me");
    private final VBox welcomeBox = new VBox(LABEL_GAP);
    private VBox fieldsBox;
    private VisitStore.Visit lastVisit; // null for a first visit
    private boolean clearing; // true while "Not you?" empties the profile choice
    private final Region screenRoot;

    /**
     * Builds the form.
     *
     * @param onSubmit    called with the new User when the input is valid
     * @param theme       the app's current theme; the switch on this screen changes it
     * @param onChangeKey opens the API key screen
     * @throws IllegalArgumentException if onSubmit or onChangeKey is null
     */
    public FormScreen(Consumer<User> onSubmit, ObjectProperty<Theme> theme, Runnable onChangeKey) {
        if (onSubmit == null || onChangeKey == null) {
            throw new IllegalArgumentException("FormScreen needs a submit listener and a change-key action");
        }
        this.onSubmit = onSubmit;
        changeKeyButton.setGraphic(Styles.icon(Styles.ICON_KEY));
        Styles.clickable(changeKeyButton, Styles.SMALL_BUTTON, Styles.SMALL_BUTTON_HOVER);
        changeKeyButton.setOnAction(e -> onChangeKey.run());

        usernameField.setPromptText("Your first name");
        // emoji, digits and symbols can't be typed or pasted; User checks the same rule again
        usernameField.setTextFormatter(new TextFormatter<String>(change -> {
            String text = change.getControlNewText();
            return text.length() <= User.MAX_NAME_LENGTH && text.matches(User.NAME_CHARACTERS) ? change : null;
        }));
        rememberBox.setSelected(false); // nothing is saved unless the user asks
        rememberBox.setStyle("-fx-font-size: 14px; -fx-text-fill: -text;"); // in ink, not grey, so it is seen beside the button
        budgetField.setPromptText("Amount to invest, like 1000");
        // only digits and one decimal point can be typed, so most mistakes never happen
        budgetField.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches(BUDGET_PATTERN) ? change : null));
        for (ToggleButton choice : List.of(stabilityButton, growthButton)) {
            choice.setToggleGroup(riskGroup);
            choice.setStyle(Styles.SEGMENT);
            choice.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(choice, Priority.ALWAYS);
            choice.selectedProperty().addListener((obs, was, selected) ->
                    choice.setStyle(selected ? Styles.SEGMENT_SELECTED : Styles.SEGMENT));
        }
        riskGroup.selectedToggleProperty().addListener((obs, old, now) -> {
            if (now == null) { // only "Not you?" clears the choice; a second click keeps it picked
                if (clearing) {
                    profileHint.setText(PICK_PROMPT);
                } else if (old != null) {
                    old.setSelected(true);
                }
                return;
            }
            profileHint.setText(ProfileGuide.describe(now == stabilityButton));
        });
        profileHint.setStyle(PROFILE_HINT_STYLE);
        profileHint.setWrapText(true);
        profileHint.setMinHeight(Region.USE_PREF_SIZE);

        Styles.clickable(suggestButton, Styles.PRIMARY_BUTTON, Styles.PRIMARY_BUTTON_HOVER);
        suggestButton.setDefaultButton(true); // Enter in any field submits
        suggestButton.setOnAction(e -> submit());
        spinner.setPrefSize(SPINNER_SIZE, SPINNER_SIZE);
        spinner.setMaxSize(SPINNER_SIZE, SPINNER_SIZE);
        spinner.setStyle(SPINNER_ON_ACCENT);
        statusLabel.setWrapText(true);
        // one line is always kept for it, so an error never pushes the form up
        statusLabel.setMinHeight(STATUS_LINE_HEIGHT); // a longer error still wraps to its full height

        chart = new LightRibbons(theme.get());
        theme.addListener((obs, oldTheme, newTheme) -> chart.setTheme(newTheme)); // this screen lives as long as the app

        // no frame: the light ribbon fills the whole screen, and the form floats over its left side
        StackPane sky = buildScenePanel();
        frame = buildFormPanel(theme);
        frame.setMaxWidth(FORM_COLUMN_WIDTH);
        HBox overlay = new HBox(frame);
        overlay.setAlignment(Pos.CENTER_LEFT);
        overlay.setPadding(OVERLAY_PADDING);
        overlay.setPickOnBounds(false); // the empty right side lets the mouse through to the ribbon
        screenRoot = GlassTheme.buildRoot(new StackPane(sky, overlay));
        Styles.keepWholeText(screenRoot);
    }

    /**
     * Shows this screen in the window and plays the entrance animations.
     *
     * @param stage the app's window
     */
    public void show(Stage stage) {
        GlassTheme.showScreen(stage, screenRoot);
        Motion.playEntrance(frame);
        for (int i = 0; i < heroLines.size(); i++) {
            Motion.fadeInStaggered(heroLines.get(i), HERO_STAGGER_START + i); // the headline, then the line under it
        }
        Motion.playShine(heroLines.get(0)); // one light sweep across the headline, the screen's single flourish
        chart.play();
    }

    /**
     * Shows the live market overview along the foot of the picture panel.
     *
     * @param indexes the loaded indexes
     * @param history where each index's past year comes from
     * @param economy the economy numbers, or null to leave those tiles out
     * @param vix     today's VIX close for the mood gauge, or null to keep it hidden
     */
    public void showMarketPreview(List<Stock> indexes, HistoryCache history, EconomySnapshot economy, Double vix) {
        if (vix != null) {
            moodGauge.show(vix);
        }
        if (indexes.isEmpty()) {
            return;
        }
        marketStrip.show(indexes, history);
        showSinceLastVisit(indexes);
        Stock lead = indexes.get(0);
        double[] months = LightRibbons.monthlyValues(history.getPercentChange(lead.getTicker()));
        if (months.length >= 2) {
            chart.showData(months);
            chartCaption.setText(lead.getName() + ", the past 12 months");
            chartCaption.setVisible(true);
        }
    }

    /**
     * Greets someone who has been here before: fills in their name and profile
     * and says "Welcome back". "Not you?" clears it all.
     *
     * @param visit    the last saved visit
     * @param onForget deletes the saved visit; returns false if that failed
     * @throws IllegalArgumentException if either argument is null
     */
    public void showWelcome(VisitStore.Visit visit, BooleanSupplier onForget) {
        if (visit == null || onForget == null) {
            throw new IllegalArgumentException("showWelcome needs a visit and a forget action");
        }
        lastVisit = visit;
        welcomeLine.setText("Welcome back, " + visit.name() + ".");
        usernameField.setText(visit.name());
        riskGroup.selectToggle(visit.profile() == User.STABILITY_PROFILE ? stabilityButton : growthButton);
        notYouLink.setOnAction(e -> {
            if (!onForget.getAsBoolean()) {
                showError("Couldn't forget your details. Try again.");
                return;
            }
            lastVisit = null;
            usernameField.clear();
            clearing = true;
            riskGroup.selectToggle(null);
            clearing = false;
            welcomeBox.setVisible(false);
        });
        welcomeBox.setVisible(true);
    }

    /**
     * Says whether "Remember me" is ticked.
     *
     * @return true if the user wants their name and last pick remembered on this computer
     */
    public boolean remembersVisitor() {
        return rememberBox.isSelected();
    }

    /**
     * Tells a returning user how their last top pick moved since their visit.
     *
     * @param indexes the indexes just loaded
     */
    private void showSinceLastVisit(List<Stock> indexes) {
        if (lastVisit == null || !lastVisit.date().isBefore(LocalDate.now())) {
            return; // nothing to compare on the same day
        }
        for (Stock stock : indexes) {
            if (stock.getTicker().equals(lastVisit.ticker())) {
                double change = (stock.getPrice() / lastVisit.price() - 1) * PERCENT;
                sinceLine.setText(String.format("Since %s, your last top pick, the %s, is %s %.1f%%.",
                        lastVisit.date().format(VISIT_DATE), lastVisit.pickName(),
                        change >= 0 ? "up" : "down", Math.abs(change)));
                return;
            }
        }
    }

    /**
     * Swaps the form for the quiz, or back.
     *
     * @param open true to show the quiz
     */
    private void showQuiz(boolean open) {
        if (open) {
            quiz.start();
        }
        quiz.node().setVisible(open);
        fieldsBox.setVisible(!open);
    }

    /**
     * Selects the profile the quiz picked and returns to the form.
     *
     * @param profile User.STABILITY_PROFILE or User.GROWTH_PROFILE
     */
    private void pickProfile(int profile) {
        boolean stability = profile == User.STABILITY_PROFILE;
        riskGroup.selectToggle(stability ? stabilityButton : growthButton);
        profileHint.setText("Picked from your answers. " + ProfileGuide.describe(stability));
        showQuiz(false);
    }

    /**
     * Turns the loading state on or off. While busy the button shows a spinner
     * and "Loading market data" and ignores clicks and Enter, so the user can't
     * start a second download. It stays enabled so it keeps its full color.
     *
     * @param busy true while market data is loading
     */
    public void showBusy(boolean busy) {
        suggestButton.setMouseTransparent(busy);
        suggestButton.setDefaultButton(!busy);
        suggestButton.setGraphic(busy ? spinner : null);
        suggestButton.setText(busy ? LOADING_TEXT : SUGGEST_TEXT);
        statusLabel.setText("");
    }

    /**
     * Shows an error message under the form.
     *
     * @param message what went wrong, in plain words
     */
    public void showError(String message) {
        statusLabel.setStyle(Styles.ERROR);
        statusLabel.setText(message);
    }

    /** Checks every field and, if all are valid, passes a new User to the listener. */
    private void submit() {
        String username = usernameField.getText().trim();
        if (username.isEmpty()) {
            showError("Enter your name.");
            return;
        }
        if (riskGroup.getSelectedToggle() == null) {
            showError("Choose a risk profile.");
            return;
        }
        double budget;
        try {
            budget = Double.parseDouble(budgetField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Budget must be a number, like 1000.");
            return;
        }
        if (!Double.isFinite(budget)) { // parseDouble also accepts "NaN" and "Infinity"
            showError("Budget must be a number, like 1000.");
            return;
        }
        int riskProfile = stabilityButton.isSelected() ? User.STABILITY_PROFILE : User.GROWTH_PROFILE;

        User user;
        try {
            user = new User(username, NO_PASSWORD, budget, riskProfile);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
            return;
        }
        statusLabel.setText("");
        onSubmit.accept(user);
    }

    /**
     * Builds the left panel: wordmark, headline, the form and a footer with
     * About, Change API key, the theme switch and Exit.
     *
     * @param theme the app's current theme
     * @return the panel
     */
    private VBox buildFormPanel(ObjectProperty<Theme> theme) {
        HBox brandRow = Styles.wordmark();

        Label headline = new Label("Which index fits you?");
        headline.setStyle(HEADLINE_STYLE);
        headline.setMinHeight(Region.USE_PREF_SIZE);
        TextFlow blurb = new TextFlow(plain("We'll rank the "),
                pop("S&P 500"), plain(", "), pop("NASDAQ"), plain(" and "), pop("Dow"), plain(" for you."));
        blurb.setLineSpacing(BLURB_LINE_SPACING);
        blurb.setMinHeight(Region.USE_PREF_SIZE);
        welcomeLine.setStyle(WELCOME_STYLE);
        sinceLine.setStyle(HINT_STYLE);
        sinceLine.setWrapText(true);
        sinceLine.setMinHeight(Region.USE_PREF_SIZE);
        notYouLink.setStyle(LINK_STYLE);
        HBox welcomeRow = new HBox(BRAND_SPACING, welcomeLine, notYouLink);
        welcomeRow.setAlignment(Pos.BASELINE_LEFT);
        welcomeBox.getChildren().setAll(welcomeRow, sinceLine);
        welcomeBox.managedProperty().bind(welcomeBox.visibleProperty());
        welcomeBox.setVisible(false); // only for someone who has been here before
        StackPane shinedHeadline = Motion.addShine(headline);
        heroLines.addAll(List.of(shinedHeadline, blurb));
        VBox intro = new VBox(FORM_SPACING / 2, welcomeBox, new VBox(HEADLINE_GAP, shinedHeadline, blurb));

        Hyperlink quizLink = new Hyperlink("Not sure? Take the quiz");
        quizLink.setStyle(LINK_STYLE);
        quizLink.setOnAction(e -> showQuiz(true));
        Label riskLabel = new Label("Risk profile");
        riskLabel.setLabelFor(stabilityButton);
        riskLabel.setStyle(FIELD_LABEL_STYLE);
        Region riskGap = new Region();
        HBox.setHgrow(riskGap, Priority.ALWAYS);
        HBox riskHead = new HBox(riskLabel, riskGap, quizLink); // the quiz sits with the choice it helps make
        riskHead.setAlignment(Pos.CENTER_LEFT);
        HBox submitRow = new HBox(BUTTON_ROW_SPACING, suggestButton, rememberBox);
        submitRow.setAlignment(Pos.CENTER_LEFT); // the box sits beside the button, one line instead of two
        // no card around the fields: one less box inside the frame keeps the panel calm
        VBox fields = new VBox(FIELD_GAP,
                labeled("Name", usernameField),
                labeled("Budget ($)", budgetField),
                new VBox(LABEL_GAP, riskHead, buildRiskPicker(), profileHint),
                submitRow,
                statusLabel);
        fieldsBox = fields;
        fields.managedProperty().bind(fields.visibleProperty());
        quiz.node().managedProperty().bind(quiz.node().visibleProperty());
        quiz.node().setVisible(false);
        StackPane formOrQuiz = new StackPane(fields, quiz.node());
        formOrQuiz.setAlignment(Pos.TOP_LEFT);

        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Button aboutButton = new Button("About");
        aboutButton.setGraphic(Styles.icon(Styles.ICON_INFO));
        Styles.clickable(aboutButton, Styles.SMALL_BUTTON, Styles.SMALL_BUTTON_HOVER);
        aboutButton.setOnAction(e -> AboutDialog.show(aboutButton.getScene()));
        // a sign-in style footer: small links on the left, the window's controls on the right
        HBox footer = new HBox(BRAND_SPACING, aboutButton, changeKeyButton, gap,
                GlassTheme.buildThemeSwitch(theme), GlassTheme.buildExitButton());
        footer.setAlignment(Pos.CENTER_LEFT);


        // the form sits in one glass card; the headline and the footer sit straight on the sky
        VBox card = new VBox(formOrQuiz);
        card.setPadding(CARD_PADDING);
        card.setStyle(Styles.SOLID_CARD);
        VBox panel = new VBox(SECTION_GAP, brandRow, intro, Styles.lift(card), footer);
        panel.setAlignment(Pos.CENTER_LEFT);
        return panel;
    }

    /**
     * Builds the right panel: the light ribbon on a sky-colored scene, with
     * its caption just under it and the market strip along the foot.
     *
     * @return the panel
     */
    private StackPane buildScenePanel() {
        chartCaption.setStyle(CAPTION_STYLE);
        chartCaption.setPadding(CAPTION_PADDING);
        chartCaption.setVisible(false); // shown once real data shapes the chart
        chartCaption.setMouseTransparent(true);
        Region strip = (Region) marketStrip.node();
        // the caption rides on top of the strip, so it always sits between the ribbon and the prices
        VBox foot = new VBox(CAPTION_GAP, chartCaption, strip);
        foot.setMaxSize(STRIP_WIDTH, Region.USE_PREF_SIZE);
        foot.setPickOnBounds(false);
        // the ribbon, its caption and the strip only fit beside the form on a wide window; on a narrow one they
        // would land on top of the form and its buttons, so the form stands alone with the mood gauge
        StackPane decor = new StackPane(chart, foot);
        decor.setPickOnBounds(false);
        StackPane scene = new StackPane(decor, moodGauge.node());
        scene.widthProperty().addListener((obs, was, width) -> decor.setVisible(width.doubleValue() >= WIDE_ENOUGH));
        // the ribbon takes the sky right of the form column, so it never runs behind the form
        chart.maxWidthProperty().bind(scene.widthProperty().multiply(1 - FORM_SIDE));
        StackPane.setAlignment(chart, Pos.CENTER_RIGHT);
        StackPane.setAlignment(moodGauge.node(), Pos.TOP_RIGHT);
        StackPane.setMargin(moodGauge.node(), GAUGE_MARGIN);
        StackPane.setAlignment(foot, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(foot, STRIP_MARGIN);
        strip.setMaxWidth(STRIP_WIDTH);
        scene.setMinSize(0, 0);
        return scene;
    }

    /**
     * Builds the Stability / Growth picker: two choices in one rounded groove.
     *
     * @return the picker
     */
    private HBox buildRiskPicker() {
        HBox groove = new HBox(stabilityButton, growthButton);
        groove.setStyle(Styles.WELL);
        return groove;
    }

    /**
     * Makes a run of blurb text in the regular weight.
     *
     * @param text the words
     * @return the run
     */
    private static Text plain(String text) {
        Text run = new Text(text);
        run.setStyle(BLURB_STYLE);
        return run;
    }

    /**
     * Makes a run of blurb text in ink and a heavier weight, so the index names stand out.
     *
     * @param text the words
     * @return the run
     */
    private static Text pop(String text) {
        Text run = new Text(text);
        run.setStyle(BLURB_POP_STYLE);
        return run;
    }

    /**
     * Puts a label above a group of controls and links it to the first one for screen readers.
     *
     * @param text  the label text
     * @param first the control the label names
     * @param group the controls as laid out
     * @return the label and group stacked together
     */
    private static Node labeled(String text, Control first, Node group) {
        Label label = new Label(text);
        label.setLabelFor(first);
        label.setStyle(FIELD_LABEL_STYLE);
        return new VBox(LABEL_GAP, label, group);
    }

    /**
     * Puts a label above a control and links them for screen readers.
     *
     * @param text    the label text
     * @param control the input control
     * @return the label and control stacked together
     */
    private static Node labeled(String text, Control control) {
        return labeled(text, control, control);
    }
}
