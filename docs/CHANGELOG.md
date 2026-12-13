# Changelog

What changed for people using Glassfolio. Developer details are in the commit history.

## 1.0.0 – 2026-11-23 to 2026-12-12

### Added
- A startup film: the logo's three gold bars rise from a glossy black floor, then the name fades in. Click or press any key to skip it.
- The film's last frame melts into the start screen, and a soft-focus still of it sits behind the start, quiz and key screens (an ivory version in the light theme).
- The results arrive with a fade through the page color, a gold light crosses the top pick's dollar figure once it has counted up, and the top pick stands on a thin rendered strip of the film's glossy floor.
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
- Glassfolio opens full screen (F11 or Esc for a window) in the dark theme. Switch to light any time with the theme button.
- More motion: numbers count up, cards slide in, and buttons press in when clicked.

### Changed
- The start screen picture is labeled plainly, for example "S&P 500, the past 12 months".
- Tips no longer flash when the mouse rests on a button. Tips are flat cards now, without the drop shadow.
- Small windows: the start screen shows just the form and the market mood gauge, and the results header drops the profile chip, so nothing overlaps or runs off the edge.
- The results header no longer repeats the Glassfolio wordmark, so the title and buttons have more room.
- The start screen's chart marks the year's high and low with their change, and its caption sits right under the chart.
- Stability and Growth show as two soft buttons before you pick one, and the Stability score reads "points of room under your limit".
- New look: near-black (dark) or warm ivory (light) with one champagne-gold accent. The purple blobs, star dots and button glow are gone, the start chart is drawn in one warm tone, and the logo and window icon are crisp gold bars.
- Names take letters only (any language, with accents), plus spaces, hyphens, apostrophes and periods, so emoji and symbols can't be typed or pasted.
- The score on each suggestion now says what it counts: points under your swing limit (Stability) or percent risen in a year (Growth), instead of a bare "Match score".
- Form hints read as hints ("Your first name", "Amount to invest, like 1000"), so an empty field no longer looks filled in.
- The key screen is wider, so the field hint shows in full, and drops the extra box around the field.
- "Change API key", "About" and the line above the headline use plain text color, so the bright color marks the main button.
- A calmer start form: no box around the fields, more room between them, taller inputs, the quiz link beside Risk profile and the profile note as one quiet line. The About box and the market mood gauge are cleaner too.
- A bolder start screen: a bigger headline with a small "real market data" line above it and one plain line under it, played in one after another.
- Cleaner screens: the startup screen has the same glass background as the rest, the key screen has one callout instead of two, the profile tag on the results is softer, and the gradient title is kept for the start headline and the quiz result only.
- The API key screen sits in the same frame as the rest of the app.
- A slim modern scrollbar, and a clearer results header (a divider after the name, the profile as a small tag).
- Clicking no longer nudges the layout: buttons keep the same size when they get focus.
- Glassfolio has its own icon: three rising bars, in the title bar, the taskbar and next to the name.
- Clearer text: one type scale for the whole app, bigger numbers and headlines, softer small print.
- Buttons change color under the mouse, and links look like links (accent color, underline on hover, arrows).
- A new typeface, Poppins, for all text.
- Start screen: the headline always shows in full, the small line in capitals above it is gone, and field labels read "Name", "Budget ($)" and "Risk profile".
- Only the main buttons keep the pill shape; other buttons, fields and tags have softly rounded corners.
- The results screen starts with keyboard focus on the top pick, so Tab moves on from your best match.
- Results lead with your picks; the economy numbers moved down next to "Is your cash losing value?", which uses them.
- Start screen fits its content: the logo, the form with taller fields, then About and Change API key as small buttons with icons beside the theme and exit buttons. No empty space.
- About opens inside the app as a solid card over the dimmed screen, so it is easy to read and never shows up on its own. Esc, Close or a click outside shuts it.
- "How did each year go?": moving over the chart highlights the year and shows every index's return in one box, like the line chart above it. No more flicker.
- Cards lift off the page with a soft shadow, and small print is a little larger and darker.
- About: a large "Glassfolio" with the logo and a one-line description set apart from it, three counts that roll up (3 indexes compared, 10 years of prices, 9 FRED data series), the data source and typeface on glass tiles, a calm amber "Please note", and a soft accent glow around the card.
- The top pick has a hero: what your money became in large type that rolls up, over a wide glowing chart of its year that draws itself.
- Screens change with a circular reveal: the next screen opens out of the middle like a lens, from the startup logo onward.
- The start headline gets one sweep of light across it when the screen opens.
- "How each index moved" draws its lines from left to right when you scroll to it.
- The start screen has no frame: the picture fills the screen, and a large, light headline, the form in one glass card and its buttons sit on the left, with the index strip and market mood at the edges.
- The quiz no longer sits in a box inside the form's card, and the key screen's title uses the large light type.
- Results float on the same background with no frame; the title and the hero number use large, light type, and the hero's chart runs beside the number.
- The start picture is a ribbon of fine light lines that flows and twists like silk along the shape of the S&P 500's past year. The lines lean toward the mouse, and both ends fade into the background.
- The results end with where the data comes from, the date it is from, and a not-advice note. Every result card now explains its score.
- The Growth results no longer show the past year twice: the score already is that number, so its "Past year" box is left out.
- While market data loads, Get suggestions shows a spinner and "Loading market data" inside the button, at full color.
- Results build themselves as you scroll: each section rises in the first time it comes into view, the "$1,000" bars grow out of their center line, and the yearly bars grow from zero.
- Glass cards: every section card is see-through with a soft sheen and a light edge, and each section title has a small icon.
- Results: Back moved to the far left with an arrow; Exit sits apart on the far right, so it isn't hit by mistake.
- Cards glow at the edge under the mouse instead of rising, so they no longer flicker.
- Start screen: each index in the strip stacks its trend line under its numbers.
- Buttons no longer jump when the mouse is over them; they change color and press in when clicked.
- A working key gets a short confirmation: Connect turns into a check with "Connected", with a soft pulse, then the form opens.
- The key screen is shorter: "Connect to live market data", a "Get a free key" button, and a small lock note. The shared-computer advice moved to the Remember box's tip.
- "What your money became" draws a bar for each index from the money you put in: right for a gain, left for a loss. Point at a bar for the sentence.
- "How did each year go?" (was "Year by year"): point at any bar for a small card with the index's color, its return in large type and the year.
- Every tip in the app is a small card in the theme's colors instead of the plain grey box.
- Dark theme chart colors are a little deeper, so all three indexes stay easy to tell apart.
- Results: each pick's numbers sit in one plain row instead of four small boxes. Theme, Copy summary and Exit are round icon buttons (point at one to see its name).

### Fixed
- The start form no longer jumps up when an error appears under the button.
- The startup film can no longer freeze on a missing or broken frame: it checks every frame first and falls back to the drawn bars.
- The scroll build-in for the results finished before the page was even shown, so it was never seen.
- Changing screens twice quickly, or opening About while a screen was still opening, could leave the old screen behind. The start picture also resumes after you come back to it.
- The startup film now plays the same every time: it starts once the window is on screen, a click or key while the window opens no longer skips it, and it is drawn from its own frames instead of a video player that sometimes froze on a dark frame.
- Changing screens no longer fills the console with style warnings: the new screen now goes straight in and the old one is laid over it as a picture.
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
