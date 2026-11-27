# LED Quote

A home screen widget that shows any quote or slogan in big LED lights.

## Install on your phone

1. Open the **Releases** section of this page and tap the newest one.
2. Tap **LED-Quote.apk** to download it.
3. Open the downloaded file and tap **Install**. If the phone asks, allow installing from this source.

## Use it

1. Long-press an empty spot on the home screen and tap **Widgets**.
2. Find **LED Quote** and drag it onto the screen.
3. Tap the widget to change the quote, color, glow, background and text size.
4. Long-press the widget and drag its edges to resize it. The text refits itself.

## What is in this folder

| Name | What it is |
| --- | --- |
| `.github/workflows/build.yml` | Tells GitHub to build the APK after every change |
| `AndroidManifest.xml` | The app's ID card: name, icon, screens |
| `assets/led.ttf` | The LED dot font (based on Doto, SIL Open Font License) |
| `build.sh` | The build recipe that turns the code into an APK |
| `res/` | Screen layouts, texts, colors and the icon |
| `signing/` | The key that signs each build |
| `src/` | The app code |
