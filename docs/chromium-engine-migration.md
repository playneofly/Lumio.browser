# Vortex Chromium Engine Migration

## Current state

Vortex's Android UI is a Kotlin/Jetpack Compose application. Its current page renderer is Android's
`android.webkit.WebView`, hosted by `BrowserWebView.kt`. Android WebView is Chromium-derived,
but it is still the separately updated system WebView component; it is not a Chromium engine
built and shipped by Vortex.

The current browser UI, tabs, navigation state, downloads, file chooser, history and ad blocking
must be preserved during the engine migration.

## Engine direction

Use the upstream Chromium source and its Android Content layer as the basis for a Vortex-owned
native browser host. Do not copy the entire Chromium source tree into this application repository:
Chromium's checkout is managed with `depot_tools` and `gclient`, and its DEPS graph brings in
many pinned dependencies. Keep the app repository focused on Vortex integration code and scripts.

## Milestones

1. **Source/build bootstrap** — use `scripts/bootstrap-chromium-android.sh` on a capable Linux
   build machine. It checks out Chromium, syncs pinned dependencies, configures Android ARM64,
   and builds `content_shell_apk`.
2. **Engine feasibility** — inspect the generated Content Shell APK and native libraries, then
   establish the supported JNI/native boundary needed by a custom Android host.
3. **Vortex host** — implement a Vortex-owned Android embedding layer around Chromium Content.
   Expose navigation, loading progress, title, back/forward, downloads, file selection, cookies,
   and lifecycle events to the existing Compose UI.
4. **Parity and validation** — verify multi-tab isolation, JavaScript, DOM storage, media,
   permissions, downloads, file upload, history, ad/tracker interception, and lifecycle behavior.
5. **Cutover** — switch the UI to the native Chromium engine only after the above checks pass.
   Remove the WebView adapter and WebView-specific code only in this final cutover.

## Important distinction

`chrome_public_apk` builds a complete Chromium browser application. It is useful as a standalone
reference build, but it is not an embeddable engine library for the existing Vortex Compose app.
`content_shell_apk` is a smaller Content-layer proof of build and runtime viability; it is also
a standalone test shell, not the final Vortex host. The final app needs its own Android embedder
and JNI integration.

## Build requirements

A full Chromium Android checkout/build is substantially larger than a normal Gradle Android build.
Use a Linux build host with ample free disk space, RAM, and build time. A standard GitHub-hosted
runner should not be assumed to have enough resources for a complete Chromium checkout and build.
The bootstrap script keeps Chromium's large source/dependency checkout outside the tracked Vortex
source tree by default.

## Safety of the migration

The existing WebView implementation remains in place as the working fallback until a real
Chromium Content host is integrated and validated. No placeholder native library or fake Chromium
dependency should be added to the app.
