# LocalDrive

A fully offline, open-source Android code and text editor inspired by [Acode](https://github.com/Acode-Foundation/Acode), built natively with **Kotlin**, **Jetpack Compose**, and **Sora Editor**.

- **Package:** `com.flexiblesoftware.wscode`
- **Minimum SDK:** Android 12 (API 31)
- **Network Access:** None (100% offline — no `INTERNET` permission)

## Features
- Edit code files (Python, Java, Kotlin, C/C++, JavaScript, JSX, TypeScript, HTML, CSS, JSON, XML, SQL, Markdown, YAML, plain text)
- Real **Sora Editor** syntax highlighting with **Dark** and **Light** themes
- Multi-tab editing with unsaved change indicators and close prompts
- **Find & Replace** (case-sensitive, regex, whole word, Next/Prev, Replace, Replace All)
- Offline Prettier-like **Code Formatter** (background thread for large files)
- Real-time **Auto-Complete** & code suggestions (keywords + current buffer symbols)
- Built-in **ZIP Extraction** with Zip-Slip path traversal protection
- **Storage Access Framework (SAF)** folder/file access + optional **All Files Access** on Android 12+
- Room-persisted recent files (zero fake or demo data)

## Out of Scope
- No plugin system or plugin store
- No built-in terminal
- No Git integration
- No cloud/network features

## Screenshots
_Screenshots placeholder — add device captures here after installing the debug APK._

## Build (GitHub Actions)
Push to `main` or push a tag. `.github/workflows/build.yml` runs unit tests and `gradle assembleDebug`, then uploads the `LocalDrive-debug-apk` artifact (`dist/LocalDrive-debug.apk`).

## Local Build
```bash
gradle testDebugUnitTest assembleDebug
```

## License
Released under the [MIT License](LICENSE). See [ACKNOWLEDGEMENTS.md](ACKNOWLEDGEMENTS.md) for third-party credits.
