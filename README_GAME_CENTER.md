# Nexora Game Booster — Notes

The Booster page is a practical game launcher and device-readiness assistant, not a privileged game tuner.

## Included features
- Discovers launchable apps using Android package visibility, excluding Nexora itself.
- Stores the selected app and its per-game profile, then launches it with its normal launcher intent.
- Samples public Android telemetry while the Booster tab is visible: total/available RAM, low-memory state, thermal status, battery level/temperature/health, power-save mode, and display refresh modes/resolution, active network type, validated connectivity, and OS-reported estimated bandwidth.
- Computes a conservative 0–100 device-readiness indicator. It is not an FPS counter, benchmark, or guarantee of improved game performance.
- Adds automatic, performance, eSports, online-stability, balanced, cooling, and battery-saving advisory profiles.
- Provides eight shortcuts to system display, battery-saver, Do Not Disturb, developer-options animation scale, Wi-Fi, app management, selected-game notification, and selected-game details settings.
- Uses a lightweight animated score orb, score transitions, and button press feedback. Animators are cancelled when the view detaches from the window.
- Warns before launching a selected app if Android reports severe thermal status.

## What it cannot do on a normal Android install
- Read reliable in-game FPS for another process.
- Change a third-party game's render resolution, quality presets, CPU/GPU clocks, or OEM Game Mode.
- Kill other applications, clear their private caches, force-close their processes, or guarantee extra free RAM.
- Force a system-wide refresh rate. Android treats display mode preferences and OEM policies as system-controlled; the Booster reports available modes and opens system settings.
- Apply Do Not Disturb or notification changes silently. The user must make those choices in Android settings.

The five-second telemetry refresh runs only while the Activity is resumed and the Booster tab is selected. Unsupported vendor telemetry is reported as unavailable rather than guessed. The app's `applicationId` is `com.nexora.gameboost` (debug adds `.debug`) so it can be installed separately from the previous `com.abolix.gamebooster` build.
