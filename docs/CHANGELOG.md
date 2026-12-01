# Changelog

What changed for people using Glassfolio. Developer details are in the commit history.

## Unreleased

### Added
- About box (data sources, font, not-advice note), a "Copy summary" button on the results, and plain-word tips when you rest the mouse on each result tile.
- "Is your cash losing value?": compares what safe savings paid with how much prices rose, using your budget as the example.
- "Year by year": bars for each index's return in each of the last ten finished years, with the best and worst year named.
- A market mood gauge on the start screen: calm, normal or jumpy, read from today's VIX (FRED series VIXCLS). Point at it for what it means.
- "What your money became": slide back 1 to 12 months and see what your budget would be worth today in each index. Past data only.
- An Exit button on the start and results screens, since full screen has no window bar to close.
- The results chart has a 10-year view with US recessions shaded (NBER dates from FRED's USREC series). Pointing at a shaded day says "recession".
- Each suggestion and each left-out index has a "Why this pick?" link that opens a panel with the rule and how its score was worked out.
- The quiz ends with a result screen: which profile fits you and why, with "Use" and "Retake the quiz".
- Each suggestion says in plain words how far your budget fell in the year's worst slide, and what the year was worth after inflation.
- Not sure which profile fits? Answer 3 quick questions and Glassfolio picks one for you.
- Welcome back: tick "Remember me" and Glassfolio remembers your name and last top pick on this computer and shows how it moved since. "Not you?" forgets it.
- Glassfolio asks for your FRED API key on first launch, checks it, and can remember it. No environment variable needed. Change it any time with "Change API key" under the form.
- Each suggestion shows how it did against keeping the same money in safe savings (3-month Treasury bills).
- The results chart can show the past week, month, 3 months or year; shorter periods show the change since that period began.
- Point at the results chart to see the date and each index's change on that day.
- Glassfolio opens full screen (F11 or Esc for a window) and always in the light theme. Switch to dark any time with Switch theme.
- More motion: numbers count up, cards slide in and lift when you point at them, and buttons press in when clicked.

### Changed
- The app starts silently: no more startup chime.
- The start screen picture is labeled plainly, for example "S&P 500, the past 12 months".
- Tips no longer flash when the mouse rests on a button. Tips are flat cards now, without the drop shadow.
- Small windows: the start screen shows just the form and the market mood gauge, and the results header drops the wordmark and profile chip, so nothing overlaps or runs off the edge.
- The score on each suggestion now says what it counts: points under your swing limit (Stability) or percent risen in a year (Growth), instead of a bare "Match score".
- Form hints read as hints ("Your first name", "Amount to invest, like 1000"), so an empty field no longer looks filled in.
- The key screen is wider, so the field hint shows in full, and drops the extra box around the field.
- "Change API key", "About" and the line above the headline use plain text color, so the bright color marks the main button.
- A calmer start form: no box around the fields, more room between them, taller inputs, the quiz link beside Risk profile and the profile note as one quiet line. The About box and the market mood gauge are cleaner too.
- Richer buttons: the main button uses the brand gradient with a soft glow; other buttons are light outlined pills. The results screen says "Past year" everywhere and its profile tag is plain text.
- A bolder start screen: a bigger headline with a small "real market data" line above it and one plain line under it, played in one after another.
- Cleaner screens: the startup screen has the same glass background as the rest, the key screen has one callout instead of two, the profile tag on the results is softer, and the gradient title is kept for the start headline and the quiz result only.
- A pink-violet glass redesign: tinted callout boxes for the start blurb, form, quiz, disclaimer and API key screen; a violet-pink header band and tinted cards on the results page; gradient headlines; key words in the start blurb in bold violet. The dark theme is now teal and navy with a lime accent.
- The 3D chart can be split with the mouse from the moment it appears; the split only pauses while the chart is turned away.
- `User.setPassword` rejects null; removed the unused `SUBTITLE` style and `-sweep` color.
- `Growth` validates its goal and `Stock.fromPrices` rejects zero or negative prices; quiz result style no longer sticks; plainer key-screen and quiz-result copy.
- `Suggestion`, `Stock` and the chart math reject bad numbers instead of passing NaN or dividing by zero; docs say where the saved key is protected.
- Calmer, clearer results: the score says what it is ("Match score"), tiles name your own budget and show the worst drop, trend lines are neutral, and errors are in plain words.
- The API key screen sits in the same frame as the rest of the app.
- The background dots part around the mouse and drift back, and the 3D chart breaks apart like a hologram where the mouse passes through it, then reassembles.
- A slim modern scrollbar, and a clearer results header (a divider after the name, the profile as a small tag).
- Clicking no longer nudges the layout: buttons keep the same size when they get focus.
- Each suggestion card is a head row and up to four clear boxes: the last 12 months, after prices rose, your budget at its low point, and how it compares with safe savings.
- Glassfolio has its own icon: three rising bars, in the title bar, the taskbar and next to the name.
- Both screens sit in one rounded frame. The background moves: drifting color and a dot grid that parts around the mouse.
- Clearer text: one type scale for the whole app, bigger numbers and headlines, softer small print.
- Buttons change color under the mouse, and links look like links (accent color, underline on hover, arrows).
- A new start screen: one rounded frame with the form on the left and the live market picture on the right. Picking a profile explains it right under the choice.
- The background drifts slowly the whole time; the API key link moved to the top bar; clearer wording on the form.
- A calmer look: pill-shaped buttons and a new typeface, Poppins, and a pink-violet glass look.
- One typeface, Poppins, for all text; see-through cards over brighter background blobs; the top pick card is lifted and tinted, with bigger scores.
- A cleaner glass look: the screen frame is see-through, cards are flat, and labels are in normal case instead of capitals.
- Start screen: the headline always shows in full, the small line in capitals above it is gone, and field labels read "Name", "Budget ($)" and "Risk profile".
- No dot grid behind the screens. Only the main buttons keep the pill shape; other buttons, fields and tags have softly rounded corners.
- The results screen starts with keyboard focus on the top pick, so Tab moves on from your best match.
- Results lead with your picks; the economy numbers moved down next to "Is your cash losing value?", which uses them.
- Start screen fits its content: the logo, the form with taller fields, then About and Change API key as small buttons with icons beside the theme and exit buttons. No empty space.
- About opens inside the app as a solid card over the dimmed screen, so it is easy to read and never shows up on its own. Esc, Close or a click outside shuts it.
- "How did each year go?": moving over the chart highlights the year and shows every index's return in one box, like the line chart above it. No more flicker.
- New colors: one violet accent with a cyan partner in both themes, over a pale violet sky in light and a near-black night sky in dark. Main buttons are solid with a glow. The three indexes keep the same chart colors (blue, amber, teal) in both themes.
- Cards lift off the page with a soft shadow, and small print is a little larger and darker.
- About: a large "Glassfolio" with the logo and a one-line description set apart from it, three counts that roll up (3 indexes compared, 10 years of prices, 9 FRED data series), the data source and typeface on glass tiles, a calm amber "Please note", and a soft accent glow around the card.
- The top pick has a hero: what your money became in large type that rolls up, over a wide glowing chart of its year that draws itself.
- Screens change with a circular reveal: the next screen opens out of the middle like a lens, from the startup logo onward.
- The start headline gets one sweep of light across it when the screen opens.
- "How each index moved" draws its lines from left to right when you scroll to it.
- New look, "night sky": the start screen has no frame. The picture fills the screen under a breathing aurora of violet and cyan light, with stars in the dark theme. A large, light headline, the form in one glass card and its buttons float on the left; the index strip and market mood sit at the edges. Dark is the starting theme, and both themes share the violet and cyan brand.
- The quiz no longer sits in a box inside the form's card, and the key screen's title uses the large light type.
- Results float on the same night sky with no frame; the title and the hero number use large, light type, and the hero's chart runs beside the number.
- The start picture is now a ribbon of fine light lines, violet into cyan, that flows and twists like silk along the shape of the S&P 500's past year. The lines lean toward the mouse, and both ends fade into the sky.
- Fixed: the scroll build-in for the results finished before the page was even shown, so it was never seen.
- The results end with where the data comes from, the date it is from, and a not-advice note. Every result card now explains its score.
- Fixed: changing screens twice quickly, or opening About while a screen was still opening, could leave the old screen behind. The start picture also resumes after you come back to it.
- The Growth results no longer show the past year twice: the score already is that number, so its "Past year" box is left out.
- While market data loads, Get suggestions shows a spinner and "Loading market data" inside the button, at full color.
- Results build themselves as you scroll: each section rises in the first time it comes into view, the "$1,000" bars grow out of their center line, and the yearly bars grow from zero.
- Glass cards: every section card is see-through with a soft sheen and a light edge, and each section title has a small icon.
- Results: Back moved to the far left with an arrow; Exit sits apart on the far right, so it isn't hit by mistake.
- Cards glow at the edge under the mouse instead of rising, so they no longer flicker.
- Start screen: the picture panel is smaller, and each index in the strip stacks its trend line under its numbers.
- Buttons no longer jump when the mouse is over them; they change color and press in when clicked.
- A working key gets a short confirmation: Connect turns into a check with "Connected", with a soft pulse and chime, then the form opens.
- The key screen is shorter: "Connect to live market data", a "Get a free key" button, and a small lock note. The shared-computer advice moved to the Remember box's tip.
- "What your money became" draws a bar for each index from the money you put in: right for a gain, left for a loss. Point at a bar for the sentence.
- "How did each year go?" (was "Year by year"): point at any bar for a small card with the index's color, its return in large type and the year.
- Every tip in the app is a small card in the theme's colors instead of the plain grey box.
- Dark theme chart colors are a little deeper, so all three indexes stay easy to tell apart.
- Results: each pick's numbers sit in one plain row instead of four small boxes. Theme, Copy summary and Exit are round icon buttons (point at one to see its name).

### Fixed
- The "What your money became" slider stays inside its card.
- Dark theme: the yearly bars' legend shows each index's color clearly.
- The results screen opens again. It stopped with an error before showing any suggestions.

## 0.3.1 – 2026-11-18

### Added
- Glassfolio can be run from a single JAR file. See "Runnable JAR" in the README.
- The start screen shows unemployment next to the Fed rate and inflation.

### Changed
- The results chart labels the past year by month and draws the top pick's line thicker.
- Numbers use real minus signs, and an index that never fell shows a biggest drop of 0.0%.
- Small captions are easier to read.

## 0.3.0 – 2026-11-17

### Added
- A short startup animation with an original chime. Click or press any key to skip it.
- The start screen's 3D chart takes the shape of the S&P 500's last 12 months once data loads.
- The results show the other profile's picks with one click, no need to go back.
- Indexes that weren't suggested are listed with the reason why.
- Each suggestion now shows its biggest drop over the year and its year range.
- A desktop window replaces the text prompts. Fill in one form and click Get suggestions.
- The start screen shows a 3D bar chart built from shards that fly into place, turn once, then follow your mouse.
- Light and dark themes. Click Switch theme on either screen.
- Works at any window size. Press F11 for full screen; both screens fill it.
- The start screen shows the S&P 500, NASDAQ and Dow (latest value, 1-year change, trend) plus the Fed rate and inflation.
- A short guide under the form explains which risk profile fits you.
- Each suggestion is a card with its full reason, price, 1-year change, volatility, and what your budget would be worth if invested a year ago.
- The best pick is highlighted at the top of the list.
- A small trend line on each card, green if the index rose over the year and red if it fell.
- A chart comparing all three indexes over the past year.
- Current economy numbers at the top: the Fed interest rate, inflation over the last 12 months, and unemployment.
- A Back button to change your answers and try again.

### Changed
- New name: Glassfolio.
- New typeface, IBM Plex Sans, chosen for clear numbers and a trustworthy look.
- The form no longer asks for a password. There is no sign-in yet, so it never used one.
- Data loads in the background, so the window never freezes.

### Fixed
- Full screen now stays on when moving between screens.
- The full reason for each suggestion is always visible instead of being cut off.
- Inflation is measured against the same month a year earlier, even when a month of data is missing.
- When you're offline, the error message now says to check your internet connection.

## 0.2.0 – 2026-11-17

### Added
- Suggestions now use real market data from FRED (Federal Reserve Economic Data).
- The app suggests one of three market indexes: the S&P 500, NASDAQ Composite, or Dow Jones Industrial Average.
- Stability picks the index with the steadiest prices. Growth picks the one that rose the most over the last year.

### Fixed
- Typing letters or a negative number for the budget now asks again instead of crashing.

## 0.1.0 – 2026-11-03

### Added
- First version: enter a username, budget, and risk profile (Stability or Growth) in the console.
