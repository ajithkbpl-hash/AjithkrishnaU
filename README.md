# My Smart Dashboard — Android home-screen widget starter

This is an Android Gradle project for a native home-screen widget.

## Included
- Native Android home-screen widget with a live system clock
- Date display
- Gmail and Google Calendar launch shortcuts
- Basic task entry and task list in the companion app
- Weather lookup using Open-Meteo (default coordinates approximate Kotamangalam, Kerala)
- Companion activity that adapts its text/background colors to the current system theme

## Current limitations
- Gmail unread counts and message previews are not connected. These require Google OAuth consent and secure token handling.
- Calendar event summaries are not connected. These require Google Calendar API OAuth integration.
- Weather is fetched when the app is opened; periodic background refresh and device-location permission are not configured.
- Tasks can be added and deleted in the companion app; completion checkboxes and widget-side task editing are not implemented.
- This is source code. GitHub Actions builds a debug APK; it is not a signed production release.

## Build the APK using GitHub Actions (phone-friendly)
1. Open the repository's **Actions** tab.
2. Select **Build Android APK** and tap **Run workflow**, or push a commit to `main` to trigger a build.
3. Open the completed workflow run.
4. Download the `MySmartDashboard-debug-apk` artifact.
5. Extract the artifact ZIP and install `app-debug.apk`. Android may ask you to allow installs from the browser or file manager.
6. Long-press the home screen, open **Widgets**, find **My Smart Dashboard**, and add it.

For public distribution, configure a private signing key and build a signed release APK/AAB. Do not distribute a debug APK as a production release.
