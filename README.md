# NoShorts - Block YouTube Shorts & Save Time

NoShorts is an Android application designed to help users regain control over their time by blocking YouTube Shorts and short videos.

## Features

- **NoShorts Blocker:** Automatically detects and closes the YouTube Shorts player.
- **Block Short Videos:** (Beta) Helps filter videos under a specific duration.
- **Disable Shorts Tab:** Focuses the YouTube experience on long-form content.
- **Today's Stats:** Track how many Shorts were blocked and how much time you saved.
- **Modern UI:** Clean, dark-themed interface built with Jetpack Compose.
- **Splash Screen:** Elegant entry with developer credits.

## How it Works

The app uses the **Android Accessibility Service** to monitor the YouTube app. When it detects that a "Shorts" video is being played or the user is in the Shorts tab, it can perform a "Back" action or redirect the user, effectively preventing the endless scroll of short-form content.

## Setup

1. Install the app.
2. Open NoShorts.
3. Toggle the **NoShorts Blocker** switch.
4. You will be prompted to enable the **Accessibility Service** for NoShorts in your device settings.
5. Once enabled, NoShorts will run in the background and monitor YouTube.

## Privacy

NoShorts respects your privacy. The Accessibility Service is used **exclusively** to detect YouTube Shorts elements. No data is collected, stored, or transmitted off the device.

## Credits

Developed by **A. R. Silva**.
