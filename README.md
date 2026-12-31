# Font Creator Studio 🖋️

**Font Creator Studio** is an Android application for mobile font design, typography creation, and vector glyph editing. Created by **Sheikh Farid Sobuj**.

---

## 📌 Project Overview

The app embeds a complete web-based font creation suite (`FontCreatorMobile.html`) inside a high-performance Android WebView (`MainActivity.java`), bridged natively with JavaScript interfaces for saving font files and managing project assets.

---

## 📁 File & Storage Structure

All exported files and saved projects are stored automatically in the device's **Internal Storage**:

| Asset Type | Storage Directory Path | File Extension |
| :--- | :--- | :--- |
| **Exported Fonts** | `Internal storage / FCM /` | `.ttf`, `.otf` |
| **Project Files** | `Internal storage / FCM / Project /` | `.fcm` |

---

## ⚡ Key Features

* **Font Design & Glyph Editor:** Draw, modify, and preview custom font glyphs, metrics, and OpenType features.
* **Native Storage Bridge:** Save project states (`.fcm`) and export production fonts (`.ttf`, `.otf`) directly to device storage.
* **Toolbar & Action Popup Menu:**
  * 🔄 **Refresh:** Quick page reload.
  * 🧹 **Clear Cache & Reload:** Clear WebView cache and reload assets.
  * 💾 **Save Project (.fcm):** Save project into `Internal storage/FCM/Project/`.
  * 🔤 **Export Font (.ttf/.otf):** Export font file into `Internal storage/FCM/`.
  * ℹ️ **About Developer:** App info and developer attribution.
* **ProGuard & R8 Optimized:** Reduced APK size (~1–2 MB) with resource shrinking and dead code elimination.

---

## 🔒 Required Permissions

* `android.permission.INTERNET`: Required to fetch online dependencies (`opentype.js` and `FontAwesome` CDN).
* `android.permission.MANAGE_EXTERNAL_STORAGE`: Required to write directly to `Internal storage/FCM/` on Android 11+ (API 30+).
* `android.permission.READ_EXTERNAL_STORAGE` & `android.permission.WRITE_EXTERNAL_STORAGE`: Legacy storage compatibility.

---

## 🛠️ Project Architecture & Important Files

```
FontCreator/
├── app/
│   ├── build.gradle.kts                  # Gradle build script & R8 optimization configs
│   ├── proguard-rules.pro                # ProGuard / R8 Keep rules
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml       # App permissions & component declarations
│           ├── assets/
│           │   └── FontCreatorMobile.html # Core HTML5/JS Font Creator Engine
│           ├── java/com/green/fontcreator/
│           │   └── MainActivity.java     # WebView setup, PopupMenu & JS Interface
│           └── res/
│               ├── layout/activity_main.xml # Layout container with WebView & Toolbar
│               └── values/themes.xml     # AppCompat theme settings
└── gradle/libs.versions.toml              # Version catalog for dependencies
```

---

## 👨‍💻 Developer & Credits

* **Developer:** Sheikh Farid Sobuj
* **Code Owner:** Gobinda Majumder
* **CDN Libraries:** [opentype.js](https://github.com/opentypejs/opentype.js) & [FontAwesome](https://fontawesome.com)
