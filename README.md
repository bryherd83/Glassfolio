# Glassfolio

A Java desktop app that suggests a U.S. market index (S&P 500, NASDAQ Composite or Dow Jones) based on your risk profile, using live data from FRED (Federal Reserve Economic Data).

![Results screen](docs/storyboard/2-results.png)

*Results screen with real FRED data.*

## Website

The project page shows the screens in both themes and how to run the app: https://bryherd83.github.io/Glassfolio/

## What it does

- **Stability** profile: picks the index whose price moved the least over the last year (lowest volatility).
- **Growth** profile: picks the index that rose the most over the last year.
- Shows each suggestion with its reason, price, 1-year change, volatility, biggest drop, year range and what your budget would be worth if you had invested it a year ago, plus a worst case and the value after inflation.
- A "Why this pick?" panel on each result spells out the rule and the numbers behind it.
- Lists the indexes it left out and why, and switches to the other profile's picks with one click.
- Charts all three indexes over 1 week, 1 month, 3 months or 1 year, and a 10-year view with recessions shaded.
- Shows the current Fed interest rate, inflation and unemployment.
- Compares each pick with keeping the same budget in safe savings (the past year's average 3-month Treasury bill rate).
- The start screen shows the S&P 500's past 12 months as a flowing ribbon of light, a live strip with all three indexes, and a market mood gauge (calm, normal or jumpy, from today's VIX).
- "What your money became": slide back 1 to 12 months to see what your budget would be worth today in each index.
- "How did each year go?": each index's return in each of the last ten finished years.
- "Is your cash losing value?": what safe savings paid next to how much prices rose.
- Copy summary puts the results on your clipboard as plain text.
- Not sure which profile fits? A 3-question risk quiz suggests one.
- "Remember me" (off by default) welcomes you back with your last name, budget and profile.
- A short gold-bar film at start, rendered in Blender, then a near-black theme with one champagne-gold accent, or a warm light theme, switchable from either screen.
- Opens full screen; press F11 or Esc to switch to a window. Small windows get a simpler layout so nothing overlaps.

## Requirements

- Windows, macOS or Linux (it's a desktop app, so it doesn't run on phones)
- JDK 25
- JavaFX SDK 25 ([download from Gluon](https://gluonhq.com/products/javafx/))
- A free FRED API key ([request one here](https://fred.stlouisfed.org/docs/api/api_key.html))

## Run it

Get the code:
```powershell
git clone https://github.com/bryherd83/Glassfolio.git
cd Glassfolio
```

The first time Glassfolio opens, it asks for your FRED API key. Paste it in and click Connect. The app checks the key with FRED and, if "Remember on this computer" is ticked, saves it for next time. To change it later, click "Change API key" under the form.

Developers can set the `FRED_API_KEY` environment variable instead (a key saved in the app wins). Never put the key in the code.

**IntelliJ**
1. File → Project Structure → Libraries → + → Java, pick the JavaFX SDK's `lib` folder.
2. Run → Edit Configurations → `glassfolio.Main`:
   - VM options: `--module-path "<path to javafx-sdk>\lib" --add-modules javafx.controls --enable-native-access=javafx.graphics`
   - Environment variables (optional): `FRED_API_KEY=<your key>`
3. Run `glassfolio.Main`.

**PowerShell**
```powershell
$env:FRED_API_KEY = "<your key>"   # optional; the app can ask for it instead
javac -d out\classes --module-path "<path to javafx-sdk>\lib" --add-modules javafx.controls (Get-ChildItem -Recurse src -Filter *.java).FullName
java --module-path "<path to javafx-sdk>\lib" --add-modules javafx.controls --enable-native-access=javafx.graphics -cp "out\classes;src" glassfolio.Main
```

**Runnable JAR**

Build it once (after the `javac` line above):
```powershell
Copy-Item -Recurse src\fonts out\classes\fonts -Force
Copy-Item -Recurse src\intro out\classes\intro -Force
Copy-Item -Recurse src\backdrop out\classes\backdrop -Force
jar --create --file out\glassfolio.jar --main-class glassfolio.Main -C out\classes .
```
Run it (JavaFX isn't inside the JAR, so point to the SDK):
```powershell
java --module-path "<path to javafx-sdk>\lib" --add-modules javafx.controls --enable-native-access=javafx.graphics -jar out\glassfolio.jar
```

## Tests

`test/ModelTest.java` checks the math, strategies, ranking and input validation with fake data (no internet needed). It needs the JavaFX SDK on the module path, because a few checks use GUI helpers:
```powershell
javac -d out\test --module-path "<path to javafx-sdk>\lib" --add-modules javafx.controls -sourcepath src test\ModelTest.java
java --module-path "<path to javafx-sdk>\lib" --add-modules javafx.controls --enable-native-access=javafx.graphics -cp out\test ModelTest
```

## Project layout

| Package | What it holds | Classes |
|---|---|---|
| `glassfolio` | Starts the app | `Main` |
| `glassfolio.gui` | Screens and look | `StockApp`, `BootScreen`, `IntroFilm`, `FormScreen`, `AppIcon`, `RiskQuizPanel`, `KeyScreen`, `LightRibbons`, `MarketStrip`, `ProfileGuide`, `ResultsScreen`, `ResultsData`, `IndexChart`, `ShadedLineChart`, `WhatIfCard`, `MoodGauge`, `YearBarsCard`, `CashCard`, `AboutDialog`, `ChartReadout`, `GlassTheme`, `Theme`, `Styles`, `Motion`, `Backdrop`, `Sparkline` |
| `glassfolio.model` | Rules and market objects | `Strategy`, `Stability`, `Growth`, `Suggestion`, `User`, `Market`, `MarketConditions`, `Stock`, `EconomySnapshot`, `Period`, `LongHistory`, `Recession`, `PastInvestment`, `MarketMood`, `YearlyReturns`, `PickSummary`, `RiskQuiz` |
| `glassfolio.data` | Loading data from FRED | `MarketDataSource`, `FredClient`, `HistoryCache`, `ApiKeyStore`, `VisitStore` |

The model never imports the GUI, so the rules don't depend on the screens.

The startup film is 96 frames in `src/intro`, rendered in Blender from `art/intro.py` and shown by the app at 24 a second. If the frames are missing, the boot screen draws the same three bars in JavaFX. The backgrounds in `src/backdrop` come from the same renders: `dark.jpg` and `light.jpg` are the film's last frame (dark and light theme) blurred with ffmpeg `gblur=sigma=18`, and `floor-dark.png` / `floor-light.png` are rendered by `art/floor.py` (see its header) and turned transparent with ffmpeg. The app runs without any of them; it then shows the plain background.

Class diagram, sequence diagram, storyboard and [security and QA](docs/design.md#security-and-qa): [docs/design.md](docs/design.md). User-facing changes: [docs/CHANGELOG.md](docs/CHANGELOG.md).

## Team

Blayne Ryherd and Luke Kawa.

Market data from [FRED](https://fred.stlouisfed.org/), Federal Reserve Bank of St. Louis. Typeface: [Poppins](https://github.com/itfoundry/Poppins), SIL Open Font License (`src/fonts/OFL-Poppins.txt`).
