<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/eskiu-lang/eskiu/main/assets/logo-dark.svg">
    <img src="https://raw.githubusercontent.com/eskiu-lang/eskiu/main/assets/logo-light.svg" alt="Eskiu logo" width="72">
  </picture>
</p>

<h2 align="center">ui-starter</h2>
<p align="center">An app to start from, on eskiu-packages/ui: tabs, screens, the network and a saved theme.</p>
<p align="center"><sub>Part of the <a href="https://github.com/eskiu-lang">Eskiu</a> project</sub></p>

<p align="center">
  <a href="https://github.com/eskiu-packages/ui-starter/actions/workflows/ci.yml"><img src="https://github.com/eskiu-packages/ui-starter/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="License: MIT"></a>
</p>

---

`ui new` makes an app with one screen. This one has what most apps grow into: tabs along the
bottom, a stack of screens with links into them, a list loaded from the network with pull to
refresh, a setting saved on the device, light and dark themes, and tests that run without a
phone. It is one codebase for iOS, Android, the web, macOS, Linux and Windows. In a wide window (a tablet, or a
browser on a computer) the tabs become a sidebar, the content is centered and the kit's text
and controls are denser, so the web build looks like a web app.

![The starter on iOS (Home), Android (the packages from GitHub as a grid, in the dark theme) and the web (Settings)](assets/starter.png)

## Start

1. **Use this template** on GitHub (or clone it).
2. Name the app in `ui.toml`: `name` (on the home screen), `id` (the bundle id and the Android
   package) and `scheme` (links like `starter://packages` open it). Replace `icon.png` with
   yours (a square PNG, 1024 × 1024 or larger, drawn to the edges). Rename the package in
   `eskiu.toml` if you like.
3. Run it, and keep it running while you work:

   ```bash
   ui serve              # the browser; each save shows in a moment
   ui serve ios          # the simulator, restarted in place on each save
   ui serve android      # a device or emulator
   ui serve macos        # a desktop window (linux and windows too, each on its system)
   ```

The [ui tool](https://github.com/eskiu-packages/ui/blob/main/docs/getting-started.md) needs
emscripten for the web, Xcode for iOS and the Android SDK for Android.

## What is in it

The app is split the way the ui package's
[app structure guide](https://github.com/eskiu-packages/ui/blob/main/docs/app-structure.md)
describes, so it shows how a larger app stays easy to change: each file has one job, stays
well under 600 lines, and the layers depend on each other in one direction.

```
src/
  main.esk                  the start: the words, the model, then the root
  app.esk                   the root: theme, routes and their screens, tabs or sidebar, ToastHost
  theme.esk                 which theme applies, and the app's own tokens (the package tiles' colors)
  words.esk                 every text the app shows, in English and Spanish
  model/
    model.esk               the Model struct of signals, model_start/model_stop, its operations
    repos.esk               Repo, GitHub's JSON parsed, the list's order, lookups, freeing
    settings.esk            the theme choice, saved on the device
  services/
    github.esk              the network: ui_fetch, the answer handed to the model
    connectivity.esk        online or offline from native code; loads the list again when back
  components/
    tabs.esk                the tab bar and the sidebar of a wide window
    page.esk                a screen's scrolling page, padded body and large title
    offline_banner.esk      the offline notice
    load_failed.esk         why the list did not load, and a retry
  screens/                  Home, Packages, a package (/packages/:name), Settings
native/                     the connectivity module per platform (web, ios, android)
tests/
  model.esk                 the model's logic, with no screen and no network
  app.esk                   the whole app on a recording host, network and native events simulated
  ui/                       flows on the running app (tabs, theme)
```

**The model** (`src/model/`) holds the state and the rules. `model.esk` defines the `Model`
struct (the router and a signal for each piece of state the screens read), starts and stops
it, and has the operations that change it (`model_set_theme`, `model_load_done`,
`model_set_online`...). It imports its parts in order: `repos.esk` (the `Repo` type and
everything done to a list of them) and `settings.esk` (the saved theme). It imports `<ui>`
for signals and storage only and never calls a view, which is what lets `tests/model.esk`
test it with no screen.

**The services** (`src/services/`) talk to the outside and hand the results to the model in
its own types. `github.esk` makes the request with `ui_fetch` and gives the model the parsed
list or the reason it failed (the status, or the platform's error), so a failure is a state
the Packages screen shows with a retry, never a crash. `connectivity.esk` is the native
module's Eskiu side (below).

**The components** (`src/components/`) are views that take what they show as parameters and
report what the user does through callbacks: the tab bar gets the current route and calls
back with the chosen one, so it never touches the router or the model. They read only the
theme and the words.

**The screens** (`src/screens/`) put components together for one route: they read the model's
signals, call its operations and the services, and navigate. A screen is the only place that
knows the router.

**The root** (`app.esk`) applies the theme (`theme.esk`, which takes the choice as arguments
and knows nothing of the model), wires the routes to the screens, mounts what every screen
shares (the tabs or sidebar, `ToastHost`) and starts watching the connection.
**The words** (`words.esk`) are a struct of strings with one constructor per language;
`ui_app_start` picks English or Spanish from `ui_locale()` (and sets the kit's words with
them), and sentences with a value are patterns filled with `textf`.

The routes are `/`, `/packages`, `/packages/:name` and `/settings`. On the web they are the
page's URL, with the browser's back and forward; on the phone, screens that slide in, with the
back gesture. A tab resets the stack to its route.

## Tests

```bash
eskiuc test       # tests/model.esk and tests/app.esk, in parallel; no device, no network
ui test web       # the flows in tests/ui/ on the web build, in headless Chrome
```

- `tests/model.esk` tests the model alone: GitHub's JSON parsed (the real shape, a `null`
  description, items with missing or mistyped fields, an object, text and a cut answer that
  are not a list), the most starred first, lookups and freeing, the load states as
  `github_take` hands them over, the theme saved and read back, and the rule that loads the
  list again when the connection comes back after a failed load.
- `tests/app.esk` renders the whole app into a recording host: each screen, a load that works
  and one that fails, the offline banner and the reload when the connection comes back (the
  native events sent with `ui_event_native`, as the platform would), the dark theme, a wide
  window and the Spanish words.
- `tests/ui/*.uitest` drive the running app by test id: the tabs and shortcuts, and the theme
  saved and changed back. `ui test ios android` runs the same files on a simulator and a
  device.

## Native code: connectivity

The Packages screen shows a banner when the device is offline, and when the connection comes
back after a failed load, the list loads again by itself. It is a small native module, the
pattern to copy for your own ([native code](https://github.com/eskiu-packages/ui/blob/main/docs/native.md)):

| File | What it does |
|---|---|
| `src/services/connectivity.esk` | The Eskiu side: `extern void connectivity_start()` and `connectivity_stop()`, and `use_connectivity()`, which runs the monitor while the root is mounted and handles the `"connectivity"` channel with `use_native_event`. |
| `native/web/connectivity.js` | The browser's `online` and `offline` events, as an emscripten library (`Module.uiEmit`). |
| `native/ios/connectivity.m` | Network.framework's `nw_path_monitor` (`ui_native_emit`). |
| `native/android/connectivity.c`, `Connectivity.java` | The externs in C, calling Java through JNI; `ConnectivityManager`'s default network callback (`UiActivity.emit`). |
| `ui.toml` | `[ios] frameworks = ["Network"]` and the Android permission `ACCESS_NETWORK_STATE`. |

Each platform posts `"online"` or `"offline"` when the monitor starts and on each change. The
externs are declared only for the web, iOS and Android; on the desktop hosts and in the tests
the app stays online unless an event says otherwise, and the tests send those events
themselves.

What was checked, and how: the web build (`ui build web`) and its flows (`ui test web`), the
Eskiu side in `tests/app.esk` and `tests/model.esk`, the iOS file with
`xcrun --sdk iphonesimulator clang -fsyntax-only -fobjc-arc`, the Android C file with the
NDK's clang (`-fsyntax-only`, API 24) and the Java class with `javac` against `android.jar`
(API 35) and the ui host's classes. It has not been run on an iOS simulator or an Android
device yet.

## Config

| Path | What it is |
|---|---|
| `ui.toml` | The app's name, id, link scheme and icon, and what the native module needs. |
| `icon.png` | The app's icon; the build makes each platform's sizes from it. |

## Next

- Add screens to `src/screens/`, a route for each in `src/app.esk` and their text in
  `src/words.esk`; a new kind of data gets a part in `src/model/` and its tests in
  `tests/model.esk`.
- Add a device package: [location](https://github.com/eskiu-packages/ui-location),
  [notifications](https://github.com/eskiu-packages/ui-notifications),
  [camera](https://github.com/eskiu-packages/ui-camera),
  [barcode](https://github.com/eskiu-packages/ui-barcode),
  [pedometer](https://github.com/eskiu-packages/ui-pedometer),
  [securestore](https://github.com/eskiu-packages/ui-securestore), or
  [your own](https://github.com/eskiu-packages/ui-package-template).
- Draw: [svg](https://github.com/eskiu-packages/ui-svg) for icons and vector art,
  [canvas](https://github.com/eskiu-packages/ui-canvas) for sprites drawn every frame.
- The [ui docs](https://github.com/eskiu-packages/ui/tree/main/docs) cover state, components,
  style and layout, the platform, navigation and native code.

## Documentation

Every public function and type, with its documentation, is in the [API reference](docs/api.md).

## License

MIT
