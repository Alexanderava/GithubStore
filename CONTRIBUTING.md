# Contributing to GitHub Store

First off, thanks for taking the time to contribute! 🎉

The following is a set of guidelines for contributing to GitHub Store. These are mostly guidelines, not rules. Use your best judgment, and feel free to propose changes to this document in a pull request.

## 🌍 How Can I Contribute?

### Reporting Bugs

- Open a [new issue](https://github.com/Alexanderava/GithubStore/issues/new?template=bug_report.md)
- Use a clear and descriptive title
- Include steps to reproduce, expected behavior, and actual behavior
- Specify your OS, app version, and language settings

### Suggesting Enhancements

- Open a [new issue](https://github.com/Alexanderava/GithubStore/issues/new?template=feature_request.md)
- Describe the enhancement clearly
- Explain why this enhancement would be useful

### Translating / Adding New Languages

We currently support **20 locales** and welcome additions!

1. Check the existing locale files in `composeApp/src/commonMain/composeResources/values-{locale}/`
2. Copy an existing translation file (e.g., `values-en/strings.xml`) as a template
3. Translate all strings to the new language
4. Add the new language option in `Appearance.kt` (language selector UI)
5. Submit a pull request

### Pull Requests

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 🛠️ Development Setup

### Prerequisites

- **JDK**: 17+
- **Kotlin**: Multiplatform project
- **IDE**: IntelliJ IDEA / Android Studio with Kotlin Multiplatform plugin

### Build & Run

```bash
# Clone the repo
git clone https://github.com/Alexanderava/GithubStore.git
cd GithubStore

# Build the project
./gradlew build

# Run on desktop (macOS/Linux/Windows)
./gradlew run
```

### Project Structure

```
GithubStore/
├── composeApp/           # Main application module
├── core/
│   ├── data/             # Data layer (network, repository)
│   ├── domain/           # Domain layer (use cases)
│   └── presentation/     # Presentation layer (ViewModels, i18n)
├── feature/
│   ├── home/             # Home screen feature
│   ├── tweaks/           # Settings/appearance feature
│   └── ...
└── gradle/
```

## 📜 Code Style

- Follow [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html)
- Use meaningful variable and function names
- Add comments for complex logic
- Keep functions short and focused

## 📝 Commit Messages

- Use the present tense ("Add feature" not "Added feature")
- Use the imperative mood ("Move cursor to..." not "Moves cursor to...")
- Limit the first line to 72 characters or less

## 🤝 Code of Conduct

Be respectful, inclusive, and constructive. We're all here to build something great together.

---

Thank you for contributing! 💙
