#!/usr/bin/env python3
"""Turn the games in repos/ (git submodules, one per game) into Android library modules in games/<key>/.

Each game stays what it is in its own app (same package, same code), with three changes so that several apps can live
in one: its resources get a prefix (mimica_sfx_tap.ogg), its assets move into a folder of their own (assets/mimica/),
and its activity is no longer a launcher. games/ is generated and not in git; Gradle runs this script before every
build (see settings.gradle.kts), so there is normally no need to run it by hand:

    python3 tools/import_games.py                 # all games
    python3 tools/import_games.py mimica          # one game
    python3 tools/import_games.py --if-changed    # only the games whose submodule changed since the last import

To take a new version of a game: git submodule update --remote repos/<key>, build, test, commit.
"""
import re, shutil, subprocess, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
GAMES = ["mrwhite", "mimica", "between", "mutiny", "kraken", "trauteia", "mafia", "quizada", "aponta", "peta", "testa", "sussurra"]  # = last part of com.zepinto.<key>
RES_DIRS = ("raw", "font", "drawable")
SKIP = {"ic_launcher_monochrome.xml"}
RES_REF = re.compile(r"@(drawable|string|font|raw|color)/([A-Za-z0-9_]+)")
R_REF = re.compile(r"\bR\.(raw|font|drawable|string)\.([A-Za-z0-9_]+)")


def git(repo, *args):
    return subprocess.run(["git", "-C", str(repo), *args], capture_output=True, text=True).stdout.strip()


def stamp(repo, gradle):
    """What was imported: the game's version and commit, and this script's own version."""
    version = re.search(r'versionName\s*=\s*"([^"]+)"', gradle)
    dirty = " (with uncommitted changes)" if git(repo, "status", "--porcelain", "--", "app") else ""
    return "%s %s, commit %s%s, importer %d\n" % (repo.name, version.group(1) if version else "?", git(repo, "rev-parse", "--short", "HEAD"), dirty, Path(__file__).stat().st_mtime_ns)


def import_game(key, if_changed):
    repo = ROOT / "repos" / key
    src = repo / "app" / "src" / "main"
    dst = ROOT / "games" / key
    if not src.is_dir():
        sys.exit("repos/%s is empty: run  git submodule update --init" % key)
    gradle = (repo / "app" / "build.gradle.kts").read_text(encoding="utf-8")
    now = stamp(repo, gradle)
    source = dst / "SOURCE.txt"
    if if_changed and source.exists() and source.read_text(encoding="utf-8") == now and "uncommitted" not in now:
        return
    if dst.exists():
        shutil.rmtree(dst)
    main = dst / "src" / "main"
    prefix = key + "_"

    # code: resource names get the prefix, assets are read from the game's own folder
    for f in (src / "java").rglob("*.kt"):
        text = f.read_text(encoding="utf-8")
        text = R_REF.sub(lambda m: "R.%s.%s%s" % (m.group(1), prefix, m.group(2)), text)
        text = text.replace("assets.open(", 'assets.open("%s/" + ' % key)
        out = main / "java" / f.relative_to(src / "java")
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(text, encoding="utf-8")

    # resources
    for d in sorted((src / "res").iterdir()):
        if d.name in RES_DIRS:
            for f in d.iterdir():
                if f.name in SKIP:
                    continue
                out = main / "res" / d.name / (prefix + f.name)
                out.parent.mkdir(parents=True, exist_ok=True)
                if f.suffix == ".xml":
                    out.write_text(RES_REF.sub(lambda m: "@%s/%s%s" % (m.group(1), prefix, m.group(2)), f.read_text(encoding="utf-8")), encoding="utf-8")
                else:
                    shutil.copyfile(f, out)
        elif d.name.startswith("values"):
            for f in d.iterdir():
                text = f.read_text(encoding="utf-8")
                text = re.sub(r'(<(?:string|color)\s+name=")', r"\g<1>" + prefix, text)
                text = RES_REF.sub(lambda m: "@%s/%s%s" % (m.group(1), prefix, m.group(2)), text)
                out = main / "res" / d.name / (prefix + f.name)
                out.parent.mkdir(parents=True, exist_ok=True)
                out.write_text(text, encoding="utf-8")

    # assets
    if (src / "assets").is_dir():
        shutil.copytree(src / "assets", main / "assets" / key)

    # manifest: the same permissions and activity, opened by the hub instead of the launcher
    manifest = (src / "AndroidManifest.xml").read_text(encoding="utf-8")
    permissions = re.findall(r"[ \t]*<uses-permission[^>]*/>", manifest)
    theme = re.search(r'android:theme="([^"]+)"', manifest).group(1)
    activity = re.search(r"<activity\b([^>]*)>", manifest).group(1)
    attrs = dict(re.findall(r'(android:\w+)="([^"]*)"', activity))
    attrs["android:name"] = "com.zepinto.%s.MainActivity" % key
    attrs["android:exported"] = "false"
    attrs["android:theme"] = theme
    attrs["android:label"] = "@string/%sapp_name" % prefix
    lines = ['<?xml version="1.0" encoding="utf-8"?>', '<manifest xmlns:android="http://schemas.android.com/apk/res/android">']
    lines += [p.rstrip() for p in permissions]
    lines += ["    <application>", "        <activity"]
    lines += ['            %s="%s"' % kv for kv in attrs.items()]
    lines[-1] += " />"
    lines += ["    </application>", "</manifest>", ""]
    (main / "AndroidManifest.xml").write_text("\n".join(lines), encoding="utf-8")

    # build file: the game's own dependencies
    deps = [l.strip() for l in gradle.splitlines() if l.strip().startswith("implementation(")]
    (dst / "build.gradle.kts").write_text("""// Generated by tools/import_games.py from repos/%s: do not edit, change the game in its own repository.
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.zepinto.%s"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        // Screenshots are blocked by default so nobody can capture a card. -PallowScreenshots lifts that for test builds.
        buildConfigField("boolean", "SECURE_WINDOW", "${!project.hasProperty("allowScreenshots")}")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
%s
}
""" % (key, key, "\n".join("    " + d for d in deps)), encoding="utf-8")
    source.write_text(now, encoding="utf-8")
    print("imported %-9s %s" % (key, now.split(", importer")[0]))


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    for key in args or GAMES:
        if key not in GAMES:
            sys.exit("unknown game %s (known: %s)" % (key, ", ".join(GAMES)))
        import_game(key, "--if-changed" in sys.argv)


if __name__ == "__main__":
    main()
