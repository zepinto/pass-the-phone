pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "pass-the-phone"

// The games are git submodules in repos/. Before anything is built, each one is turned into a library module in
// games/<key>/ (not in git); a game that has not changed since the last build is left alone.
val imported = providers.exec {
    workingDir = rootDir
    commandLine("python3", "tools/import_games.py", "--if-changed")
}.standardOutput.asText.get()
if (imported.isNotBlank()) println(imported.trim())

include(":app")
// The TV page library (com.zepinto.tvscreen) that Kraken and Quizada use: a git submodule in repos/tvscreen.
include(":tvscreen")
project(":tvscreen").projectDir = file("repos/tvscreen/tvscreen")
include(":games:mrwhite")
include(":games:mimica")
include(":games:between")
include(":games:mutiny")
include(":games:kraken")
include(":games:trauteia")
include(":games:mafia")
include(":games:quizada")
include(":games:aponta")
include(":games:peta")
include(":games:testa")
include(":games:sussurra")
