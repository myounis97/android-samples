# Map color scheme default on play-services-maps 19.2.0

Minimal repro for Google issue tracker
[596591165](https://issuetracker.google.com/issues/596591165) and
[596817937](https://issuetracker.google.com/issues/596817937).

The module is pinned to `play-services-maps:19.2.0`. The "Configure a map" docs say maps on
versions before 20.1.0 use the light scheme by default.

## Run

1. Add `MAPS_API_KEY=YOUR_API_KEY` to `secrets.properties` at the repo root.
2. `./gradlew :IssueRepros:map-color-scheme-19:installDebug`
3. Put the device in dark theme (`adb shell cmd uimode night yes`) and open the app.
4. Watch `adb logcat -s MapColorScheme19`, or read the status line.

## What we see

Pixel 8 Pro, Android 17, Google Play services 26.48.32, maps_core 264320701, dark theme "Standard":

| Button | `getMapColorScheme()` at `onMapReady` | Map |
|---|---|---|
| `newInstance()` (no options) | 2 (FOLLOW_SYSTEM) | dark |
| `newInstance(GoogleMapOptions())` | 0 (LIGHT) | light |
| `newInstance(GoogleMapOptions().mapColorScheme(LIGHT))` | 0 (LIGHT) | light |

Only maps created without an options object start with FOLLOW_SYSTEM. In our app, the same no-options
map reported 0 and was light on maps_core 263020511 (Android emulator, Play services 26.41.31).

## The live switch (596817937)

1. Check "Call setMapColorScheme(LIGHT) in onMapReady", leave "Call getMapAsync again" unchecked,
   and tap `newInstance()` (no options). The map turns light (scheme 0).
2. Switch the theme off and on (`adb shell cmd uimode night no`, then `night yes`).

The activity declares no `configChanges`, so it is recreated. The restored `SupportMapFragment`
creates a new `GoogleMap`, nothing calls `setMapColorScheme(LIGHT)` on it, and it starts with
FOLLOW_SYSTEM. "Read getMapColorScheme() of the current map" shows 2 for the new map. With
"Call getMapAsync again" checked, LIGHT is re-applied and the map stays light. So the dark map
after the switch is the 19.2.0 FOLLOW_SYSTEM default from 596591165, on a new map instance.
