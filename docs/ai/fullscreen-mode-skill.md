# Skill: Fullscreen Mode

Use this note when changing fullscreen, immersive mode, system bars, cutouts, or top padding in this app.

## Source of Truth

- `app/src/main/java/org/examples/books_files/MainActivity.kt` owns the fullscreen window setup.
- `app/src/main/java/org/examples/books_files/ui/theme/Theme.kt` reads display cutout and status bar inset data.
- `app/src/main/java/org/examples/books_files/App.kt` stores `statusBarHeight` and `hasCutOut` for Compose screens.
- Screens that place content near the top edge must decide whether to apply `App.statusBarHeight`.

## Current Contract

The app intentionally draws edge-to-edge and hides both status and navigation bars.

In `MainActivity.onCreate`:

- `WindowCompat.setDecorFitsSystemWindows(window, false)` lets app content draw behind system bars.
- On Android 11/API 30 and above:
  - `layoutInDisplayCutoutMode` is set to `LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES`.
  - `WindowCompat.getInsetsController(window, window.decorView)` is used.
  - `hide(WindowInsetsCompat.Type.systemBars())` hides status and navigation bars.
  - `BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE` lets users temporarily reveal system bars with a swipe.
- Below Android 11:
  - legacy `systemUiVisibility` flags are used for fullscreen, hidden navigation, layout behind bars, and sticky immersive behavior.

In `VGRBibleTheme`:

- The theme checks `rootWindowInsets` on API 28 and above.
- If a display cutout exists, it stores the status bar inset top as `App.statusBarHeight`.
- `App.hasCutOut` records whether a cutout is present.

## Usage Notes

- Keep fullscreen setup centralized in `MainActivity`; do not hide/show system bars from individual screens unless the product behavior is explicitly changing.
- Keep Compose layout compensation at the screen/component level. Top bars and full-screen dialogs that can overlap a notch should add `Modifier.padding(top = App.statusBarHeight)`.
- Do not apply `App.statusBarHeight` blindly to every screen. Centered content and layouts already padded by `Scaffold` may not need it.
- `App.statusBarHeight` is currently populated only when a display cutout exists. Devices without a cutout usually keep it at `0.dp`.
- `Scaffold` content padding and `App.statusBarHeight` solve different problems:
  - `Scaffold` padding offsets content below Compose-managed bars.
  - `App.statusBarHeight` offsets custom top surfaces away from the physical cutout/status bar area while the app is edge-to-edge.
- If top content is clipped on a device with a notch, first check whether the top surface uses `App.statusBarHeight`.
- If content has too much top gap, check for double padding from both `Scaffold` padding and `App.statusBarHeight`.

## Known Call Sites

- `features/tapes_list/Screen.kt`
  - The top title bar applies `App.statusBarHeight`.
  - The body uses `Scaffold` top padding.
- `features/home/components/InputTextDialog.kt`
  - The dialog header applies `App.statusBarHeight`.
  - The editor body uses `imePadding()` for keyboard avoidance.
- `features/home/Screen.kt`
  - The main home layout uses `Scaffold` inner padding and does not apply `App.statusBarHeight` directly.

## Change Checklist

Before changing fullscreen behavior:

1. Check `MainActivity.kt` for the API-specific system bar path.
2. Check `Theme.kt` for inset/cutout assumptions.
3. Check top-edge UI in `TapesListScreen` and `InputTextDialog`.
4. Test on at least one API 30+ emulator/device.
5. Test a device profile with a display cutout if the change affects top padding.
6. Test text input with the keyboard open because fullscreen plus `adjustResize` and `imePadding()` can interact.

## Pitfalls

- Android XML theme fullscreen flags are mostly commented out. The active behavior is runtime code in `MainActivity.kt`.
- Manifest metadata includes cutout-related values, but the reliable runtime cutout mode is set through `window.attributes.layoutInDisplayCutoutMode`.
- `WindowCompat.setDecorFitsSystemWindows(window, false)` means future screens must be intentional about system-bar overlap.
- Transient system bars can appear during swipe gestures. UI at the top or bottom should not rely on bars always being hidden.
