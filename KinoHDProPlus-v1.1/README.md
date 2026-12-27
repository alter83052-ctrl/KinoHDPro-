# Kino HD Pro+ — Android project

Native Android Java application, Android 6.0+; configured for API 35.

## Included
- Dark native shell: Home / Favorites / History / Settings.
- WebView catalogue client with JavaScript and DOM storage.
- Local favorites and recently opened pages.
- User-configurable HTTPS home address and mirror list.
- Main-frame network/HTTP 5xx retry against the next configured mirror, preserving path and query.
- External-player handoff when an HTML5 video element exposes a direct URL; browser fallback otherwise.

## Build
Requirements: JDK 17+, Android SDK Platform 35, Build Tools 35, Gradle 8.9+.
Run: gradle assembleDebug
APK: app/build/outputs/apk/debug/app-debug.apk

## Integration boundary
This is a configurable WebView catalogue client. Site-specific playback adapters, source parsing, authentication and provider APIs are not implemented. Direct external playback depends on the page exposing an HTML5 video URL.