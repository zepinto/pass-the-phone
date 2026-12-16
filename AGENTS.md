# AGENTS.md

Notes for coding agents working in this repository. The README is the user-facing overview; this file is what you need
to change things without breaking them.

## What this is

One Android app ("Pass the Phone", `com.zepinto.passthephone`) that bundles twelve pass-the-phone party games. The games
are **not** copied in: each one is a git submodule in `repos/<key>/` and is the same code as its own standalone app.
This repository only holds the hub (the list of games), the winter theme, the importer that glues the games in, and the
GitHub Pages site.

```
app/                      the hub app module (Kotlin, Jetpack Compose)
  src/main/java/com/zepinto/passthephone/
    HubActivity.kt        the list of games (Game entries, taglines in en/pt/es), the winter-night background
    Winter.kt             PartyApp: lays the Snowfall overlay on every activity, the hub's and the games'
repos/<key>/              one submodule per game (zepinto/<key> on GitHub); key = last part of com.zepinto.<key>
repos/tvscreen/           submodule (zepinto/tvscreen): the TV page library that Kraken and Quizada use; not a game
games/<key>/              GENERATED from repos/<key> by tools/import_games.py, git-ignored: never edit it
tools/import_games.py     turns each submodule into an Android library module in games/<key>/
tools/site_icons.py       makes docs/icons/*.svg from the games' adaptive launcher icons
docs/                     GitHub Pages site: index.html (EN/PT/ES in one page), shots/*.webp, icons/*.svg
licenses/                 third-party licences (Fredoka font, OFL)
```

## Build

- Needs the Android SDK (compileSdk/targetSdk 36, minSdk 26), JDK 17 and `python3` on the PATH.
- Submodules must be checked out first: `git submodule update --init`. With an empty `repos/<key>` the importer
  exits with "repos/<key> is empty", and Gradle configuration fails.
- `./gradlew assembleDebug` / `./gradlew assembleRelease` (release APK: `app/build/outputs/apk/release/app-release.apk`).
  The release is signed with the **debug key** on purpose (shared among friends, not a store build).
- `./gradlew assembleDebug -PallowScreenshots` lifts the screenshot block (`FLAG_SECURE` via the generated
  `BuildConfig.SECURE_WINDOW`) that hidden-role games set; use it to take screenshots for `docs/shots/`.
- There are no unit tests in this repository; check changes by building and running the app on a device or emulator.
- Gradle 8.13 (wrapper), AGP 8.13.1, Kotlin 2.0.21, Compose BOM 2024.12.01.

## How the import works (read before touching a game)

`settings.gradle.kts` runs `python3 tools/import_games.py --if-changed` at configuration time, before every build.
For each game the importer:

- copies its Kotlin code, rewriting `R.raw|font|drawable|string.<name>` to `R.<type>.<key>_<name>` and
  `assets.open(` to `assets.open("<key>/" + `;
- copies `res/raw`, `res/font`, `res/drawable` and `res/values*` with the `<key>_` prefix on file names and on
  `<string>`/`<color>` names, and rewrites `@type/name` references the same way;
- moves `assets/` into `assets/<key>/`;
- writes a manifest with the game's permissions and its `com.zepinto.<key>.MainActivity`, no longer a launcher
  (`exported="false"`); the hub opens it by class name;
- writes `games/<key>/build.gradle.kts` with the game's own `implementation(...)` lines;
- records what it imported in `games/<key>/SOURCE.txt` (version, commit, importer mtime); `--if-changed` skips a
  game whose stamp is unchanged, and always re-imports a game with uncommitted changes in its `app/`.

Consequences:

- **Fix a game in its own repository** (`repos/<key>` or its upstream), never in `games/`; generated files are
  overwritten on the next build.
- The rewriting is regex-based. Game code that builds resource or asset names dynamically (`getIdentifier`, asset
  paths opened some other way than `assets.open(`, resource types other than raw/font/drawable/string/color) will
  not be rewritten. If a game crashes only inside the hub, look there first.
- Editing `tools/import_games.py` changes its mtime, which forces every game to re-import on the next build.
- Run the importer by hand if needed: `python3 tools/import_games.py [key]`.

## Common tasks

**Take a new version of a game**

    git submodule update --remote repos/<key>
    ./gradlew assembleDebug        # re-imports the game, then builds
    git add repos/<key> && git commit

**Add a game** (see commit `4dee72e` for a complete example). Key = last part of `com.zepinto.<key>`:

1. `git submodule add git@github.com:zepinto/<key>.git repos/<key>`
2. add the key to `GAMES` in `tools/import_games.py` and in `tools/site_icons.py` (the latter is the site's order);
3. `include(":games:<key>")` in `settings.gradle.kts`;
4. `implementation(project(":games:<key>"))` in `app/build.gradle.kts`;
5. a `Game(...)` entry in `HubActivity.kt` (name and icon resources are `com.zepinto.<key>.R.*.<key>_...`, players,
   one-line description in en/pt/es);
6. README table and game count; `docs/index.html` (game card, screenshot, the game count in the EN/PT/ES strings);
   `docs/icons/<key>.svg` via `python3 tools/site_icons.py`; `docs/shots/<key>.webp`;
7. bump `versionCode` and `versionName` in `app/build.gradle.kts`.

**The TV page (`tvscreen`)**: Kraken and Quizada can show the game on a TV: the host phone serves a web page
(`TvServer`, Server-Sent Events) that any browser on the same Wi-Fi opens. The library lives in its own repository,
included as a submodule twice: `tvscreen/` inside each of those games (for their standalone builds) and
`repos/tvscreen/` here. `settings.gradle.kts` includes it as `:tvscreen`, so the games' copied
`implementation(project(":tvscreen"))` lines resolve to the hub's copy; keep `repos/tvscreen` at the commit the
games expect (`git -C repos/<key> submodule status`). Each game's page is `assets/tv/index.html` in its own repo
(served through `assets.open("tv/" + name)`, which the importer rewrites like any other asset); `tv.js`, `tv.css`
and the font come from the library's Java resources under `/tv/`. Fix the pages in the games, the server in the
library.

**Change the season / theme**: only `app/` (`HubActivity.kt` and `Winter.kt`). The snow overlay is a
`ComposeView` added to every activity's content; it must stay non-interactive (no touch handling, hidden from
accessibility) so the games underneath work unchanged.

## Conventions

- Kotlin, official code style, Jetpack Compose; no XML layouts. Fonts: Fredoka (`res/font/fredoka.ttf`).
- User-facing text in the hub and the site exists in **English, Portuguese (European) and Spanish**; keep all three
  in step. The hub picks the language from `Locale.getDefault()`, falling back to English.
- Each game keeps its own saved players and settings (stored under the game's name); don't share state between games
  through the hub.
- Permissions come from the games' manifests (internet for song previews in Trauteia/Quizada, nearby devices for
  Kraken/Quizada); the hub's own manifest declares none.
- Commit messages: a short plain-English summary of what changed for the app (e.g. "Aponta! and Peta join: ten games;
  version 1.1").
