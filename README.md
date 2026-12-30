<div align="center">
  <img alt="project's banner" src="https://raw.githubusercontent.com/N-Zik-Group/N-Zik/main/assets/design/ic_banner2.png" width="1080" />

  <h1>Better-Lyrics</h1>
  <p>
    Better-Lyrics is a library for parsing and managing TTML lyrics, including
    word-by-word synchronization support, used in the
    <a href="https://github.com/N-Zik-Group/N-Zik">N-Zik</a> project.
  </p>
  <p>
    <strong>Note:</strong> This project is a fork of the Better Lyrics implementation
    originally created by <a href="https://github.com/MetrolistGroup/Metrolist">MetroList</a>.
  </p>
</div>

<br>

<div align="center">
  
  <p align="center">
    <a href="build.gradle.kts"><img src="https://raw.githubusercontent.com/N-Zik-Group/N-Zik/main/assets/stats/badges/betterlyrics-min.svg" alt="Minimum Android version and API for this library" /></a>
    <a href="build.gradle.kts"><img src="https://raw.githubusercontent.com/N-Zik-Group/N-Zik/main/assets/stats/badges/betterlyrics-compile.svg" alt="Android SDK used to compile this library" /></a>
    <a href="build.gradle.kts"><img src="https://raw.githubusercontent.com/N-Zik-Group/N-Zik/main/assets/stats/badges/betterlyrics-max.svg" alt="Declared maximum Android API for this library" /></a>
    <a href="build.gradle.kts"><img src="https://raw.githubusercontent.com/N-Zik-Group/N-Zik/main/assets/stats/badges/betterlyrics-stack.svg" alt="Library development stack" /></a>
  </p>

  [![License: GPL v3](https://img.shields.io/github/license/N-Zik-Group/Better-Lyrics?style=flat&color=blue)](https://www.gnu.org/licenses/gpl-3.0)
  [![CodeFactor](https://img.shields.io/codefactor/grade/github/N-Zik-Group/Better-Lyrics?style=flat&label=CodeFactor)](https://www.codefactor.io/repository/github/n-zik-group/better-lyrics)
[![GitHub Code Quality](https://github.com/N-Zik-Group/Better-Lyrics/actions/workflows/github-code-quality/codeql/badge.svg)](https://github.com/N-Zik-Group/Better-Lyrics/actions/workflows/github-code-quality/codeql)
  
</div>

<div align="center">

## 📚 Wiki

[![Ask DeepWiki](https://img.shields.io/badge/Ask-DeepWiki-8d5cff?style=flat)](https://deepwiki.com/N-Zik-Group/Better-Lyrics)

<br>

## 🌍 Community

Join the N-Zik Discord:

<a href="https://discord.gg/bneHC7QRje">
  <img src="https://discord.com/api/guilds/1345079801324634193/widget.png?style=banner2" alt="Discord Server">
</a>

<br>

</div>

# 🎧 Features

- Parses TTML (Timed Text Markup Language) lyrics
- Built in Kotlin

# 📜 Integration

Update existing imports to use the `app.n_zik.android.betterlyrics` namespace.

N-Zik includes this library as `:betterlyrics`. When adding it to a different Android app, register the checkout in the host's `settings.gradle.kts`. Adjust the directory if your checkout lives elsewhere.

```kotlin
include(":betterlyrics")
project(":betterlyrics").projectDir = file("modules/betterlyrics")
```

In the app's `build.gradle.kts`, add the project dependency.

```kotlin
dependencies {
    implementation(project(":betterlyrics"))
}
```

The host build supplies plugin versions and the `libs` catalog. Compare its aliases with [the library catalog](gradle/libs.versions.toml) and [module build file](build.gradle.kts) before syncing. The module build file defines the Java target, compile SDK and minimum Android API.

## Verify the integration

Run the first command from the standalone library checkout or the second from the N-Zik root. On Windows, replace `./gradlew` with `gradlew.bat`.

```sh
# Standalone
./gradlew testDebugUnitTest

# N-Zik
./gradlew :betterlyrics:testDebugUnitTest
```

[TTMLParserTest.kt](src/test/kotlin/app/n_zik/android/betterlyrics/TTMLParserTest.kt) covers timestamp formats and word-level timing. Check that the test report includes `testWordLevelSync` and that it passes. In the host player, seek across a line boundary and confirm that the highlighted word follows the new position.

# 🤝 Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for setup, verification and pull requests.

# 👀 Status

[![N-Zik Roadmap](https://github.com/N-Zik-Group/Better-Lyrics/actions/workflows/mobile-roadmap.yml/badge.svg)](https://github.com/N-Zik-Group/Better-Lyrics/actions/workflows/mobile-roadmap.yml)

[![Roadmap Reconciliation](https://github.com/N-Zik-Group/Better-Lyrics/actions/workflows/roadmap-reconcile.yml/badge.svg)](https://github.com/N-Zik-Group/Better-Lyrics/actions/workflows/roadmap-reconcile.yml)

[N-Zik roadmap](https://github.com/orgs/N-Zik-Group/projects/1)

[![Refresh contributor grids](https://github.com/N-Zik-Group/Better-Lyrics/actions/workflows/readme-contributors.yml/badge.svg)](https://github.com/N-Zik-Group/Better-Lyrics/actions/workflows/readme-contributors.yml)

[![CodeQL](https://github.com/N-Zik-Group/Better-Lyrics/actions/workflows/codeql.yml/badge.svg)](https://github.com/N-Zik-Group/Better-Lyrics/actions/workflows/codeql.yml)  
[![Automatic Dependency Submission](https://github.com/N-Zik-Group/Better-Lyrics/actions/workflows/dependency-graph/auto-submission/badge.svg)](https://github.com/N-Zik-Group/Better-Lyrics/actions/workflows/dependency-graph/auto-submission)  

# 👥 Contributors

<!-- project-contributors:start -->
<p align="center">
<a href="https://github.com/NEVARLeVrai"><img src="https://avatars.githubusercontent.com/u/63956787?v=4" width="54" height="54" alt="NEVARLeVrai" title="NEVARLeVrai" /></a>
</p>
<!-- project-contributors:end -->

# 🎖️ Credits

See the [N-Zik credits](https://github.com/N-Zik-Group/N-Zik/blob/main/ComposeN-Zik/src/androidMain/res/raw/credits.md#android-extension-modules).

Made with ❤️ by the N-Zik Group community · Project license: GPLv3 - see [LICENSE](LICENSE)
