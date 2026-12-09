# 📱 NFC Quick Tile

### A simple shortcut to your Android NFC settings.

Because sometimes a small inconvenience deserves a small app.

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack_Compose-4285F4?logo=jetpackcompose&logoColor=white)
![AI Assisted](https://img.shields.io/badge/Built_with-Google_AI_Studio-8E75B2)

---

## 💡 The idea

I use NFC quite often, but I don't like leaving it switched on all the time.

I wanted a simple toggle in Android's **Quick Settings** panel, just like Wi-Fi or Bluetooth.

When I couldn't find the solution I wanted, I decided to build one myself.

Enter **NFC Quick Tile**.

## ✨ What it does

- ⚡ Adds an NFC shortcut to Android Quick Settings.
- 🎛️ Opens the native Android NFC settings panel where supported.
- 🔄 Falls back to the full NFC settings screen when necessary.
- 🪶 Keeps things lightweight and focused.

> **A small technical detail:** Android restricts ordinary third-party apps from directly switching NFC on and off. This app opens the system controls, where you manage NFC yourself.

## 📲 How to use

1. Install and open the application.
2. Swipe down to open Android Quick Settings.
3. Tap the pencil icon to edit your tiles.
4. Find **NFC Quick Tile**.
5. Drag it into your active tiles.
6. Tap the tile to access NFC settings.

*The exact appearance and behaviour may vary depending on your Android version and device manufacturer.*

## 🛠️ Built with

| Technology | Purpose |
|---|---|
| Google AI Studio | AI-assisted development |
| Kotlin | Native Android development |
| Jetpack Compose | User interface |
| Android Quick Settings Tile API | System integration |

## 🧠 The development journey

This started with a simple everyday frustration.

Rather than looking for a complicated solution, I explored what Android allows third-party applications to do, understood the platform restrictions, and used AI to help build an alternative.

The interesting part wasn't generating code. It was turning a real problem into a working application.

## 🔒 Privacy

- No account required.
- No NFC tag scanning.
- No payment processing.
- No unnecessary network functionality.

The application is designed to provide access to Android's existing NFC controls.

## 🚧 Project status

Personal utility project. The source code is publicly available, but no prebuilt APK is currently published.

## 🤝 Contributions

Found a bug or have an idea for improvement?

Feel free to open an issue or suggest an improvement.

## 📄 License

No license has been assigned yet.

---

**Built to solve a small problem. Shared in case it solves yours too.**

⭐ If you find this project useful, consider starring the repository.
