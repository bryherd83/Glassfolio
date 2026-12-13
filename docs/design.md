# Glassfolio design

## Class diagram

Classes live in four packages: `glassfolio` (`Main`), `glassfolio.gui`, `glassfolio.model` and `glassfolio.data`. The README lists which class is where.

`+` public, `-` private, `#` protected. Hollow triangle = inheritance, dashed = implements an interface, diamond = has-a (composition).

```mermaid
classDiagram
    direction LR

    class Main {
        +main(String[] args)$
    }
    class StockApp {
        -Preferences preferences
        -ObjectProperty~Theme~ theme
        -Stage stage
        -FormScreen form
        -KeyScreen keyScreen
        -ApiKeyStore keyStore
        -VisitStore visitStore
        -HistoryCache history
        -Market market
        -MarketConditions conditions
        +start(Stage stage)
        -connect(String key)
        -checkKey(String key, boolean remember)
        -suggest(User user)
        -showResults(User user, Loaded loaded, boolean fromForm)
        -loadPreview()
        -rememberVisit(User user, Stock top)
        -forgetVisit() boolean
        -loadEconomy() EconomySnapshot
    }
    class Theme {
        <<enumeration>>
        LIGHT
        DARK
        +stylesheet() String
        +artColor() Color
        +artGlowColor() Color
        +glow() boolean
        +other() Theme
    }
    class BootScreen {
        +BootScreen(Runnable onDone)
        +show(Stage window)
    }
    class IntroFilm {
        +IntroFilm(Region area, Duration cueBeforeEnd, Runnable onCue, Runnable onEnd, Runnable onFail)
        +node() Node
        +play()
        +stop()
    }
    class ResultsData {
        <<record>>
        +String strategyName
        +String rule
        +List~Suggestion~ picks
        +List~Suggestion~ missed
        +List~Stock~ indexes
        +HistoryCache history
        +EconomySnapshot economy
        +double budget
    }
    class FormScreen {
        -LightRibbons chart
        +FormScreen(Consumer~User~ onSubmit, ObjectProperty~Theme~ theme, Runnable onChangeKey)
        +show(Stage stage)
        +showBusy(boolean busy)
        +showError(String message)
        +showMarketPreview(List~Stock~ indexes, HistoryCache history, EconomySnapshot economy)
        +showWelcome(Visit visit, BooleanSupplier onForget)
        +remembersVisitor() boolean
        -showQuiz(boolean open)
        -pickProfile(int profile)
    }
    class KeyScreen {
        -PasswordField keyField
        -CheckBox rememberBox
        +KeyScreen(KeyListener onConnect, Consumer~String~ openLink, Runnable onBack)
        +show(Stage stage, boolean canGoBack)
        +showBusy(boolean busy)
        +showError(String message)
        +showConnected(Runnable then)
    }
    class ApiKeyStore {
        -Preferences preferences
        +isValidFormat(String key)$ boolean
        +clean(String typed)$ String
        +find(String environmentValue) String
        +save(String key)
        +forget()
    }
    class IndexChart {
        <<utility>>
        +build(List~Stock~ indexes, HistoryCache history, String topTicker)$ VBox
        -buildChart(List~Stock~ indexes, HistoryCache history, String topTicker, Period period)$ StackPane
        -showLongChart(StackPane holder, ToggleGroup group, List~Stock~ indexes, HistoryCache history, String topTicker)$
        -buildLongChart(List~Stock~ indexes, String topTicker, LongView view)$ Node
        +dateOf(double day, int lastDay)$ LocalDate
    }
    class ShadedLineChart {
        -List~Span~ spans
        -List~Rectangle~ bands
        #layoutPlotChildren()
    }
    class LongHistory {
        -List~LocalDate~ days
        -List~List~Double~~ changes
        +LongHistory(List~SortedMap~ series, int step)
        +days() List~LocalDate~
        +percentChange(int index) List~Double~
    }
    class MarketMood {
        <<enumeration>>
        CALM
        NORMAL
        JUMPY
        +String SERIES_ID$
        +double CALM_BELOW$
        +double JUMPY_FROM$
        +label() String
        +meaning() String
        +of(double vix)$ MarketMood
    }
    class MoodGauge {
        -Arc fill
        +node() Node
        +show(double vix)
    }
    class YearlyReturns {
        <<utility>>
        +of(SortedMap prices, int currentYear)$ SortedMap
    }
    class YearBarsCard {
        <<utility>>
        +build(List~Stock~ indexes, HistoryCache history)$ VBox
        -show(VBox card, Label note, List~Stock~ indexes, List~SortedMap~ returns)$
    }
    class CashCard {
        <<utility>>
        +build(EconomySnapshot economy, double budget)$ VBox
    }
    class PickSummary {
        <<utility>>
        +text(String strategyName, List~Suggestion~ picks, LocalDate date)$ String
    }
    class AboutDialog {
        <<utility>>
        +show(Scene scene)$
    }
    class PastInvestment {
        <<utility>>
        +int TRADING_DAYS_PER_MONTH$
        +worth(double amount, List~Double~ changeSinceYearAgo, int daysAgo)$ double
    }
    class WhatIfCard {
        <<utility>>
        +build(List~Stock~ indexes, HistoryCache history, double budget)$ VBox
        -newRow(Stock stock, String color, HistoryCache history)$ BarRow
        -layoutRow(BarRow row)$ HBox
        -showBars(List~BarRow~ rows, double budget, int months)$
    }
    class Recession {
        <<record>>
        +LocalDate start
        +LocalDate end
        +String SERIES_ID$
        +contains(LocalDate day) boolean
        +fromMonthlyFlags(SortedMap flags)$ List~Recession~
    }
    class Period {
        <<enumeration>>
        WEEK
        MONTH
        THREE_MONTHS
        YEAR
        TEN_YEARS
        +int LONG_YEARS$
        +label() String
        +window(List~Double~ changeSinceYearAgo) List~Double~
    }
    class ChartReadout {
        <<utility>>
        +attach(LineChart chart, NumberAxis days, NumberAxis change, List~String~ names, List~List~Double~~ values, IntFunction~String~ dateLabel)$ StackPane
        +attachBars(BarChart chart, CategoryAxis years, List~String~ names, List~Map~ returns)$ StackPane
    }
    class LightRibbons {
        +LightRibbons(Theme theme)
        +play()
        +monthlyValues(List~Double~ daily)$ double[]
        +showData(double[] values)
        +setTheme(Theme theme)
    }
    class RiskQuiz {
        <<utility>>
        +List~Question~ QUESTIONS$
        +int GROWTH_THRESHOLD$
        +profileFor(int[] answers)$ int
    }
    class Visit {
        <<record>>
        +String name
        +int profile
        +String ticker
        +String pickName
        +double price
        +LocalDate date
    }
    class VisitStore {
        -Preferences preferences
        +save(Visit visit)
        +load() Visit
        +forget()
    }
    class RiskQuizPanel {
        -int[] chosen
        +RiskQuizPanel(IntConsumer onProfile, Runnable onCancel)
        +node() Node
        +start()
    }
    class AppIcon {
        <<utility>>
        +images()$ List~Image~
        +mark()$ HBox
    }
    class ResultsScreen {
        +ResultsScreen(ResultsData data, ObjectProperty~Theme~ theme, String switchLabel, Runnable onSwitch, Runnable onBack)
        +show(Stage stage)
    }
    class GlassTheme {
        <<utility>>
        +buildScene(ObjectProperty~Theme~ theme)$ Scene
        +buildRoot(Region content)$ Region
        +buildRoot(Region content, boolean withArt)$ Region
        +showScreen(Stage stage, Region next)$
        ~dissolveNextScreen(Scene scene)$
        ~fadeThroughNextScreen(Scene scene)$
        ~finishWipe(Scene scene)$
        +applyTheme(Scene scene, ObservableValue~Theme~ theme)$
        +buildThemeSwitch(ObjectProperty~Theme~ theme)$ Button
        +buildExitButton()$ Button
    }
    class Styles {
        <<utility>>
        +String HEADING$
        +String DISPLAY$
        +String TITLE$
        +String SOLID_CARD$
        +String PRIMARY_BUTTON$
        +String SECONDARY_BUTTON$
        +String WELL$
        +String SEGMENT$
        +String SHEET_URL$
        +double FRAME_RADIUS$
        +String FRAME$
        +String FRAME_SHADOW$
        +String HERO$
        +String NUMBER$
        +String SECTION$
        +String LABEL$
        +String BODY$
        +String META$
        +String PRIMARY_BUTTON_HOVER$
        +String SECONDARY_BUTTON_HOVER$
        +String LINK$
        +String TINT_BOX$
        +String BOX_TITLE$
        +String CAPS$
        +String BOX_TEXT$
        +String UP$
        +String DOWN$
        +String WELL_FOCUSED$
        +String BARE_FIELD$
        +String SEGMENT_SELECTED$
        +String ERROR$
        +String STATUS$
        +String BACKGROUND$
        +String BRAND_TEXT$
        +String QUIET_LINK$
        +String ICON_SUN$
        +String ICON_MOON$
        +String ICON_CLOSE$
        +String ICON_COPY$
        +String ICON_CHECK$
        +String ICON_LOCK$
        +String ICON_INFO$
        +String ICON_KEY$
        +String ICON_TYPE$
        +String ICON_DOLLAR$
        +String ICON_WALLET$
        +String ICON_LINE$
        +String ICON_BARS$
        +String SMALL_BUTTON$
        +String SMALL_BUTTON_HOVER$
        +Duration TIP_DELAY$
        +keepWholeText(Node node)$
        +clickable(Button button, String normal, String hover)$
        +shadowed(Region panel, double radius, String shadow)$ StackPane
        +wordmark()$ HBox
        +icon(String path)$ SVGPath
        +sectionTitle(Label title, String path)$ HBox
        +lift(Region card)$ StackPane
        +iconButton(String path, String name)$ Button
        +setIcon(Button button, String path)$
        +setName(Button button, String name)$
        +loadFonts()$
    }
    class Motion {
        <<utility>>
        +String ON_REVEAL$
        +revealOnScroll(ScrollPane scroll, Node section)$
        +drawLines(Node area)$
        +addShine(Label label)$ StackPane
        +playShine(Node shined)$
        +playShineWhenShown(Node shined, Duration delay)$
        +addHoverEdge(Region card)$
        +playEntrance(Node node)$
        +addHoverPop(Button button)$
        +fadeInStaggered(Node node, int order)$
        +countUp(Label label, double value, DoubleFunction~String~ format, int order)$
    }
    class MarketStrip {
        +MarketStrip()
        +node() Node
        +show(List~Stock~ indexes, HistoryCache history)
    }
    class ProfileGuide {
        <<utility>>
        +describe(boolean stability)$ String
    }
    class Sparkline {
        <<utility>>
        +buildArea(List~Double~ values, String color, double height)$ Pane
        +build(List~Double~ values, boolean up, double width, double height)$ Pane
    }
    class Backdrop {
        <<utility>>
        +build(boolean withArt)$ Pane
    }

    class User {
        +int STABILITY_PROFILE$
        +int GROWTH_PROFILE$
        +int MAX_NAME_LENGTH$
        -String username
        -String password
        -double budget
        -int riskProfile
        +User(String username, String password, double budget, int riskProfile)
        +getUsername() String
        +getPassword() String
        +getBudget() double
        +getRiskProfile() int
        +setUsername(String username)
        +setPassword(String password)
        +setBudget(double budget)
        +setRiskProfile(int riskProfile)
    }
    class Strategy {
        <<abstract>>
        -String name
        +Strategy(String name)
        +getName() String
        +adjustThreshold(double base, User user)* double
        +score(Stock stock, User user)* double
        +explain(Stock stock, User user)* String
        +explainMiss(Stock stock, User user)* String
        +rule(User user)* String
        +scoreMath(Stock stock, User user)* String
        +scoreLabel()* String
    }
    class Stability {
        +double DEFAULT_MAX_VOLATILITY$
        +double STABILITY_PROFILE_FACTOR$
        -double baseMaxVolatility
        +Stability(double baseMaxVolatility)
        +getBaseMaxVolatility() double
        +setBaseMaxVolatility(double baseMaxVolatility)
    }
    class Growth {
        +double DEFAULT_MIN_GROWTH$
        -double baseMinGrowth
        +Growth(double baseMinGrowth)
        +getBaseMinGrowth() double
        +setBaseMinGrowth(double baseMinGrowth)
    }
    class Stock {
        -String ticker
        -String name
        -double price
        -double oneYearReturn
        -double volatility
        -double yearHigh
        -double yearLow
        -double biggestDrop
        +fromPrices(String ticker, String name, List~Double~ prices)$ Stock
        +getTicker() String
        +getName() String
        +getPrice() double
        +getOneYearReturn() double
        +getVolatility() double
        +getYearHigh() double
        +getYearLow() double
        +getBiggestDrop() double
        +worstCaseValue(double amount) double
    }
    class Suggestion {
        <<record>>
        +Stock stock
        +double score
        +String reason
        +String math
        +double worth
        +rank(Strategy strategy, User user, List~Stock~ indexes)$ List~Suggestion~
        +missed(Strategy strategy, User user, List~Stock~ indexes)$ List~Suggestion~
    }

    class MarketDataSource {
        <<interface>>
        +String LEVELS$
        +String PERCENT_CHANGE_FROM_YEAR_AGO$
        +getValues(String seriesId, LocalDate startDate, String units)* List~Double~
        +getValues(String seriesId, LocalDate startDate) List~Double~
        +getDatedValues(String seriesId, LocalDate startDate) SortedMap
    }
    class FredClient {
        -HttpClient http
        -String apiKey
        +getValues(String seriesId, LocalDate startDate, String units) List~Double~
        +getDatedValues(String seriesId, LocalDate startDate) SortedMap
        -fetch(String seriesId, LocalDate startDate, String units) SortedMap
        -buildUrl(String seriesId, LocalDate startDate, String units) URI
        -parseValues(byte[] xml) SortedMap
    }
    class HistoryCache {
        -MarketDataSource source
        -Map history
        -Map dated
        +getValues(String seriesId, LocalDate startDate, String units) List~Double~
        +getDatedValues(String seriesId, LocalDate startDate) SortedMap
        +getPercentChange(String seriesId) List~Double~
    }
    class Market {
        -MarketDataSource source
        +loadIndexes() List~Stock~
    }
    class MarketConditions {
        -MarketDataSource source
        +load() EconomySnapshot
        +loadVolatility() double
    }
    class EconomySnapshot {
        <<record>>
        +double fedFundsRate
        +double inflation
        +double unemployment
        +double savingsRate
        +savingsWorth(double budget) double
        +realReturn(double nominalPercent) double
        +realSavingsRate() double
    }

    Main ..> StockApp : launches
    StockApp *-- FormScreen
    StockApp *-- KeyScreen
    ResultsScreen ..> IndexChart
    IndexChart ..> ChartReadout
    IndexChart ..> Period
    IndexChart ..> ShadedLineChart
    IndexChart ..> LongHistory
    IndexChart ..> Recession
    ResultsScreen ..> WhatIfCard
    FormScreen *-- MoodGauge
    MoodGauge ..> MarketMood
    MarketConditions ..> MarketMood
    WhatIfCard ..> PastInvestment
    ResultsScreen ..> YearBarsCard
    YearBarsCard ..> YearlyReturns
    ResultsScreen ..> CashCard
    CashCard ..> EconomySnapshot
    ResultsScreen ..> PickSummary
    FormScreen ..> AboutDialog
    ShadedLineChart --|> LineChart
    StockApp *-- ApiKeyStore
    KeyScreen ..> ApiKeyStore : checks format
    FredClient ..> ApiKeyStore : checks format
    StockApp ..> ResultsScreen : creates
    StockApp ..> BootScreen : shows first
    BootScreen ..> IntroFilm : plays
    ResultsScreen ..> ResultsData
    StockApp *-- HistoryCache
    StockApp *-- Market
    StockApp *-- MarketConditions
    StockApp *-- Theme : current
    GlassTheme ..> Theme
    LightRibbons ..> Theme
    FormScreen *-- LightRibbons
    FormScreen *-- MarketStrip
    FormScreen *-- RiskQuizPanel
    RiskQuizPanel ..> RiskQuiz
    StockApp *-- VisitStore
    StockApp ..> AppIcon : window icon
    Styles ..> AppIcon : wordmark
    VisitStore ..> Visit : saves and loads
    FormScreen ..> ProfileGuide
    MarketStrip ..> Sparkline
    ResultsScreen ..> Sparkline
    ProfileGuide ..> Stability
    ProfileGuide ..> Growth
    FormScreen ..> GlassTheme
    ResultsScreen ..> GlassTheme
    GlassTheme ..> Backdrop
    GlassTheme ..> Styles
    FormScreen ..> Styles
    ResultsScreen ..> Styles
    FormScreen ..> Motion
    Styles ..> Motion : clickable() adds the hover pop
    ResultsScreen ..> Motion
    ResultsScreen ..> Suggestion
    Strategy <|-- Stability
    Strategy <|-- Growth
    MarketDataSource <|.. FredClient
    MarketDataSource <|.. HistoryCache
    HistoryCache o-- MarketDataSource : wraps
    Market o-- MarketDataSource
    MarketConditions o-- MarketDataSource
    Market ..> Stock : creates
    MarketConditions ..> EconomySnapshot : creates
    Suggestion --> Stock
    Suggestion ..> Strategy : uses
```

### Design patterns used

| Pattern | Where | Why |
|---|---|---|
| Strategy | `Strategy`, `Stability`, `Growth` | Each risk profile scores indexes its own way; callers only use `score()` and `explain()`. |
| Decorator | `HistoryCache` | Same `MarketDataSource` interface as `FredClient`, adds remembering each series for the charts. |
| Builder | `FredClient.buildUrl` (`StringBuilder`) | Builds the request URL step by step. |
| Facade | `IntroFilm` | `BootScreen` only calls play and stop; the frames, the clock and the background image loading stay hidden behind them. |
| Factory method | `Stock.fromPrices` | Builds a `Stock` from raw prices so callers don't do the math. |
| Parameter object | `ResultsData` | Groups what the results screen shows, so its constructor stays short. |
| One Scene, swapped roots (deliberate exception to "each screen is its own scene") | `StockApp`, `GlassTheme.buildScene` | Each screen still builds its own root, but they share one Scene so full screen and the theme stay on when switching. |
| Template method / polymorphism | `Strategy.explain` and `explainMiss` | Each strategy explains its own picks and misses; the screen just calls the method. |
| MVC | Model: logic classes. View: `FormScreen`, `ResultsScreen`. Controller: `StockApp` | Screens only display; rules live in the model. |
| Observer | Button and `Task` event listeners; screens listen to the shared `theme` property | Event-driven GUI; switching the theme restyles every open screen at once. |
| Dependency injection | `StockApp` builds everything and passes it down | `Market` and `MarketConditions` work with any data source, including test fakes. |

## Sequence diagram: getting suggestions

```mermaid
sequenceDiagram
    actor U as User
    participant F as FormScreen
    participant A as StockApp
    participant T as Task (background thread)
    participant M as Market
    participant C as MarketConditions
    participant H as HistoryCache
    participant R as FredClient
    participant API as FRED API
    participant S as Suggestion
    participant RS as ResultsScreen

    opt Returning user
        A->>A: visitStore.load()
        A->>F: showWelcome(visit, forgetVisit)
        F-->>U: "Welcome back", name and profile filled in
    end
    opt Not sure which profile
        U->>F: Answer 3 quiz questions
        F->>F: RiskQuiz.profileFor(answers) picks the profile
    end
    U->>F: Enter name, budget, risk profile, click Get suggestions
    F->>F: Validate input
    F->>A: onSubmit(user)
    A->>A: Pick Stability or Growth
    A->>F: showBusy(true)
    A->>T: start
    T->>M: loadIndexes()
    loop SP500, NASDAQCOM, DJIA
        M->>H: getValues(seriesId, oneYearAgo, LEVELS)
        H->>R: getValues(seriesId, oneYearAgo, LEVELS)
        R->>API: GET /fred/series/observations
        API-->>R: XML observations
        R-->>H: prices
        H-->>M: prices (kept for charts)
        M->>M: Stock.fromPrices()
    end
    M-->>T: List<Stock>
    T->>C: load()
    C->>H: FEDFUNDS, UNRATE, CPIAUCSL (year-over-year %), DGS3MO (past year, averaged)
    H-->>C: values
    C-->>T: EconomySnapshot
    T-->>A: succeeded
    A->>F: showBusy(false)
    A->>S: rank(strategy, user, indexes)
    S-->>A: suggestions, best first
    A->>RS: new ResultsScreen(...).show(stage)
    RS-->>U: Economy tiles, ranked cards, past-year chart
    opt Remember me ticked
        A->>A: rememberVisit(user, top pick) saves the Visit
    end
```

If loading fails (bad key, no internet), the task's `onFailed` shows the error on the form instead.

## Security and QA

| Concern | What Glassfolio does | Where |
|---|---|---|
| Secrets | The FRED API key is never written in the code or repo. Users paste it into a masked field on the key screen; the app tests it with one FRED request before saving it. The Remember box starts unticked; with it ticked, it is saved in the current user's Java preferences (on Windows the registry under that user, which other accounts can't read, like an environment variable; on macOS and Linux a plain-text file in the user's home folder). Unticked, the saved key is deleted and the key lives only in memory. The `FRED_API_KEY` environment variable still works for developers. The key is never logged or shown, and the field is cleared each time the screen opens. | `KeyScreen`, `ApiKeyStore`, `StockApp.checkKey`, `FredClient` constructor |
| Network | Only HTTPS to `api.stlouisfed.org`. Connect (10 s) and request (30 s) timeouts, so a slow server can't freeze the app. Any status other than 200 becomes an error. | `FredClient` |
| Sanitization | Every URL value is encoded with `URLEncoder` before it goes into the request. The API key must also be exactly 32 lowercase letters and digits (FRED's format), so nothing else can reach the URL. | `FredClient.buildUrl`, `ApiKeyStore.isValidFormat` |
| Untrusted data | The XML parser refuses DOCTYPEs, which blocks XXE attacks (a response trying to read local files). A value that isn't a number, or a date that isn't a real date, stops the load instead of being guessed. | `FredClient.parseValues` |
| Input validation | The budget field only lets digits and one decimal point be typed (up to 2 decimals). The form also rejects empty, `NaN` and `Infinity` values, and every constructor rejects out-of-range values with `IllegalArgumentException`. | `FormScreen`, `User`, `Stock`, `FredClient` |
| Exception handling | Only specific exceptions are caught, and each one is either shown to the user in plain words or rethrown with its cause. Nothing is silently swallowed. | `FredClient`, `FormScreen`, `StockApp`, `IntroFilm` |
| Stored data | Only the API key (if the user asks) and the last visit are saved on the computer: the name, profile and top pick with its price, so the start screen can say "Welcome back", and only while "Remember me on this computer" is ticked (it starts unticked) (unticking it deletes the visit). "Not you?" deletes the visit but not the API key; if deleting fails, the form says so. Loaded values are checked (series id format, name lengths, no future dates). Only error types are logged, never the name. Both live in the current user's Java preferences and never leave the computer. A tampered key or visit is ignored, so the key screen opens again. No budget or name is stored or sent anywhere except the FRED request, which contains only series ids and dates. | `StockApp` |
| No back doors | No hidden accounts, debug switches, shell commands or extra endpoints. The `password` field in `User` is a placeholder for a future sign-in; the form passes an empty one and it is never stored or sent. | `User` |
| Threading | FRED data loads on a background `Task`; the screens only update on the JavaFX thread. The cache shared between the two uses a `ConcurrentHashMap`. | `StockApp`, `HistoryCache` |
| Memory vs. speed | `HistoryCache` keeps each series after the first load, so charts never call FRED twice. The light ribbon's timer stops when nothing moves or the ribbon is off-screen, and the startup film keeps only the next few frames in memory and drops each one once shown. | `HistoryCache`, `LightRibbons`, `IntroFilm` |

**QA:** `test/ModelTest.java` runs 136 checks with a fake data source (no internet): the math, both strategies, ranking, left-out reasons, the "Why this pick?" rule and score math, the savings comparison, chart periods, what a past investment became, the market mood bands, yearly returns, savings after inflation, the copied summary, recession dates, lining up ten years of indexes, the dated-series cache, the risk quiz, the saved visit, worst case and inflation math, the API key store, the chime's audio and input rejection (including NaN and infinite values, and names with emoji or symbols). Each change is compiled with `-Xlint:all` (no warnings) and the tests are run before committing.

## Window sizes

Both screens stretch to fill the window, from the 860×640 minimum up to full screen (F11). The light ribbon scales with its area's height, the background's top light and dimmed corners scale with the window, and the results page caps its width at 1280 px so lines stay easy to read, with the chart growing into any spare height.

Glassfolio is a desktop JavaFX app. It runs on Windows, macOS and Linux, not on phones.

## Themes

The light theme is warm ivory with a bronze accent; the dark theme is near-black with a champagne-gold accent. Each has one accent color only, and the start chart is drawn in one warm tone. Type is Poppins throughout: Regular for body text, Medium for big numbers, SemiBold for headings, labels and buttons. The tinted boxes use four theme colors, `-tint-1`, `-tint-2`, `-glow` and `-edge`, so each theme has its own tint.

Every style refers to named colors (`-text`, `-accent`, `-surface` and so on). `Theme` defines them once for light and once for dark, so switching only swaps one small stylesheet. The start screen's light ribbon is drawn on a canvas, which can't use CSS, so `Theme` also holds its two colors and whether its light adds up into a glow. The app starts in the dark theme; the switch changes it for that session.

| Light | Dark |
|---|---|
| ![Light home](storyboard/light-form.png) | ![Dark home](storyboard/1-form.png) |
| ![Light results](storyboard/light-results.png) | ![Dark results](storyboard/2-results.png) |

## Storyboard

Screenshots use live FRED data from December 2026. The storyboard is in the dark theme; the theme table above shows both.

| Step | Screen |
|---|---|
| 0. A short startup animation; a click or key skips it. | (animation, no screenshot) |
| 1. After the startup film, a ribbon of flowing light lines opens out across the dark stage while the user fills in the form. Once data loads, the ribbon bends into the shape of the S&P 500's last 12 months. A market strip with the latest FRED values and a profile guide fill the rest of the screen. | ![Form](storyboard/1-form.png) |
| 2. Glassfolio loads FRED data and ranks the indexes. The best pick is highlighted, left-out indexes say why, and one click shows the other profile. | ![Results](storyboard/2-results.png) |
| 3. If no index fits the profile, the app says so and still shows the chart. | ![No match](storyboard/3-no-match.png) |
| 4. If the data can't load (for example no internet), the form says what went wrong and what to try. | ![Error](storyboard/4-error.png) |
