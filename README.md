# Pass the Phone

**[zepinto.github.io/pass-the-phone](https://zepinto.github.io/pass-the-phone/)**: the page of the app, with the download.

All the pass-the-phone party games in one Android app, with a winter look: Mr White, Mímica, Trauteia, Quizada, Aponta!,
Peta, Testa, Sussurra, Between, Mutiny, Mafia and Kraken. The first screen is the list of games on a snowy night; tap one to play it, and the Back
button brings you to the list again. Snow falls over every screen of every game.

The games are not copied here. Each one is a git submodule in `repos/`, and is the same code as its own app:

| Game | Players | Repository |
|---|---|---|
| Mr White | 3–20 | [zepinto/mrwhite](https://github.com/zepinto/mrwhite) |
| Mímica | 4 or more, in teams | [zepinto/mimica](https://github.com/zepinto/mimica) |
| Trauteia | 4 or more, in teams, with headphones | [zepinto/trauteia](https://github.com/zepinto/trauteia) |
| Quizada | 2 or more teams, a phone each | [zepinto/quizada](https://github.com/zepinto/quizada) |
| Aponta! | 3–16 | [zepinto/aponta](https://github.com/zepinto/aponta) |
| Peta | 3–12 | [zepinto/peta](https://github.com/zepinto/peta) |
| Testa | 3–12, with post-its | [zepinto/testa](https://github.com/zepinto/testa) |
| Sussurra | 3–20, in a circle | [zepinto/sussurra](https://github.com/zepinto/sussurra) |
| Between | 2–16 | [zepinto/between](https://github.com/zepinto/between) |
| Mutiny | 5–10 | [zepinto/mutiny](https://github.com/zepinto/mutiny) |
| Mafia | 5–16 | [zepinto/mafia](https://github.com/zepinto/mafia) |
| Kraken | 4 or more with two phones (2 in Castaways) | [zepinto/kraken](https://github.com/zepinto/kraken) |

## Build

    git clone --recurse-submodules <this repository>      # or: git submodule update --init
    ./gradlew assembleRelease                              # app/build/outputs/apk/release/app-release.apk

It needs the Android SDK (API 36), JDK 17 and Python 3. The release APK is signed with the debug key: it is meant to
be shared among friends, not published in a store. `./gradlew assembleDebug -PallowScreenshots` makes a test build
in which screenshots are allowed (the hidden-role games block them otherwise).

## How the games get in

Before every build, `settings.gradle.kts` runs `tools/import_games.py`, which turns each submodule into an Android
library module in `games/<key>/` (generated, not in git). A game keeps its package and its code, with three changes
so that several apps can live in one:

- its resources get a prefix (`mimica_sfx_tap.ogg`, `R.raw.mimica_sfx_tap`), so two games may use the same name;
- its assets move to a folder of their own (`assets/mimica/`);
- its activity is no longer a launcher: the hub opens it by class name (`com.zepinto.mimica.MainActivity`).

Each game keeps its own saved players and settings (they are stored under the game's name), separate from the ones of
its own app if that is installed too. The app asks for the permissions of the games that need them: internet for
the song previews of Trauteia and Quizada, and nearby devices (Bluetooth, Wi-Fi) for the phones of Kraken and Quizada.

Kraken and Quizada can also show the game on a TV: the host phone serves a page that any browser on the same Wi-Fi
opens (the TV's own, or a computer connected to it), with the board or the questions and scores, big and animated,
with sound. That page comes from [zepinto/tvscreen](https://github.com/zepinto/tvscreen), one more submodule in
`repos/tvscreen`, which the two games share.

To take a new version of a game:

    git submodule update --remote repos/<key>
    ./gradlew assembleDebug        # imports the game again, then builds
    git add repos/<key> && git commit

To add a game: add its repository as a submodule in `repos/<key>` (the key is the last part of its package,
`com.zepinto.<key>`), add the key to `GAMES` in `tools/import_games.py` and to `settings.gradle.kts`, add the
dependency in `app/build.gradle.kts`, and add its entry to the list in `HubActivity.kt`.

## The season

Winter lives in the app module alone, so it can be changed or removed without touching a game:

- `HubActivity.kt`: the list of games (night sky, moon, snowy hills and pines, cards with snow on them).
- `Winter.kt`: `PartyApp` lays `Snowfall` over every activity when it starts. The layer only draws; it takes no
  touches, so everything under it works as before.

## Licences

The Fredoka typeface is under the SIL Open Font License (`licenses/OFL-Fredoka.txt`). Each game has its own notes
about its sounds and assets in its repository.

## The web page

`docs/` is the page served by GitHub Pages: one `index.html` (English, Portuguese and Spanish), the screenshots and the
icons of the games. `python3 tools/site_icons.py` makes the icons again from the launcher icons of the games.
