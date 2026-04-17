# GitHub Store

<p align="center">
  <strong>A Kotlin Multiplatform app for discovering and managing GitHub repositories</strong>
</p>

<p align="center">
  <a href="https://github.com/Alexanderava/GithubStore/releases/latest">
    <img src="https://img.shields.io/github/v/release/Alexanderava/GithubStore?style=flat-square" alt="Release">
  </a>
  <a href="https://github.com/Alexanderava/GithubStore/issues">
    <img src="https://img.shields.io/github/issues/Alexanderava/GithubStore?style=flat-square" alt="Issues">
  </a>
  <a href="https://github.com/Alexanderava/GithubStore/pulls">
    <img src="https://img.shields.io/github/issues-pr/Alexanderava/GithubStore?style=flat-square" alt="Pull Requests">
  </a>
  <img src="https://img.shields.io/github/languages/top/Alexanderava/GithubStore?style=flat-square" alt="Language">
</p>

---

> **🏷️ Based on** [OpenHub-Store/GitHub-Store](https://github.com/OpenHub-Store/GitHub-Store) — This project is a fork with major enhancements including full runtime i18n and critical bug fixes.

---

## ✨ Features

- 🔍 **Discover Repositories** — Browse trending and popular GitHub repositories
- 🌍 **20 Languages** — Full runtime i18n support with instant language switching (no restart needed)
- 🎨 **Modern UI** — Built with Compose Multiplatform for a native look and feel
- 📱 **Cross-Platform** — Kotlin Multiplatform targeting macOS, Windows, Linux, and Android
- ⚡ **Fast & Lightweight** — Optimized network layer with proper timeout handling

## 🌐 Supported Languages

| | | | | |
|---|---|---|---|---|
| 🇺🇸 English | 🇨🇳 简体中文 | 🇹🇼 繁體中文 | 🇯🇵 日本語 | 🇰🇷 한국어 |
| 🇫🇷 Français | 🇪🇸 Español | 🇷🇺 Русский | 🇸🇦 العربية | 🇧🇩 বাংলা |
| 🇮🇳 हिन्दी | 🇮🇹 Italiano | 🇵🇱 Polski | 🇹🇷 Türkçe | |

## 📥 Download

Download the latest release from the [Releases page](https://github.com/Alexanderava/GithubStore/releases/latest).

| Platform | Format |
|----------|--------|
| macOS | `.dmg` |

## 🛠️ Tech Stack

- **Language**: [Kotlin](https://kotlinlang.org/) 2.3.10
- **UI Framework**: [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform) 1.10.1
- **Architecture**: Clean Architecture (Data / Domain / Presentation)
- **Networking**: [Ktor](https://ktor.io/) 3.4.0
- **DI**: [Koin](https://insert-koin.io/) 4.1.1
- **Persistence**: [Room](https://developer.android.com/jetpack/androidx/releases/room) 2.8.4 + [DataStore](https://developer.android.com/topic/libraries/architecture/datastore) 1.2.0
- **Navigation**: [Compose Navigation](https://developer.android.com/develop/ui/compose/navigation) 2.9.2
- **Image Loading**: [Landscapist](https://github.com/skydoves/landscapist) 2.9.5
- **Markdown Rendering**: [Markdown Renderer](https://github.com/mikepenz/multiplatform-markdown-renderer) 0.39.2
- **Serialization**: [kotlinx.serialization](https://github.com/Kotlin/kotlinx.serialization) 1.10.0
- **Coroutines**: [kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines) 1.10.2

## 🚀 Getting Started

### Prerequisites

- JDK 17+
- Android Studio / IntelliJ IDEA with Kotlin Multiplatform plugin

### Build & Run

```bash
# Clone the repository
git clone https://github.com/Alexanderava/GithubStore.git
cd GithubStore

# Build
./gradlew build

# Run on desktop
./gradlew run
```

## 🤝 Contributing

Contributions are welcome! Whether it's:

- 🐛 **Bug reports** — Found an issue? [Open a bug report](https://github.com/Alexanderava/GithubStore/issues/new?template=bug_report.md)
- 💡 **Feature requests** — Have an idea? [Suggest a feature](https://github.com/Alexanderava/GithubStore/issues/new?template=feature_request.md)
- 🌍 **Translations** — Want to add a new language? See [CONTRIBUTING.md](CONTRIBUTING.md)
- 🔧 **Code contributions** — Fork, branch, and submit a PR!

Please read [CONTRIBUTING.md](CONTRIBUTING.md) for detailed guidelines.

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

## 🙏 Acknowledgments

- **[OpenHub-Store/GitHub-Store](https://github.com/OpenHub-Store/GitHub-Store)** — The original project this fork is based on
- **[JetBrains Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform)** — Cross-platform UI framework
- **[Ktor](https://ktor.io/)** — Kotlin asynchronous HTTP framework
- **[Koin](https://insert-koin.io/)** — Practical dependency injection framework
- **[Room](https://developer.android.com/jetpack/androidx/releases/room)** — SQLite abstraction layer
- **[Landscapist](https://github.com/skydoves/landscapist)** — Compose image loading library
- **[multiplatform-markdown-renderer](https://github.com/mikepenz/multiplatform-markdown-renderer)** — Markdown rendering for Compose

---

<p align="center">
  Built with 💙 using <a href="https://github.com/JetBrains/compose-multiplatform">Compose Multiplatform</a>
</p>
