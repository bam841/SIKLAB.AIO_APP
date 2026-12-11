<div align="center">

<img src="assets/icon.svg" alt="SIKLAB.AIO Flame Mascot Logo" width="124" height="124" />

# SIKLAB.AIO

**A modern Android application built with Kotlin & Material 3 — featuring an interactive Canvas-rendered flame mascot, a low-glare ember-charcoal theme, and full Material You adaptive branding.**

<p>
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Platform: Android" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Language: Kotlin" />
  <img src="https://img.shields.io/badge/UI-Material%203-D96236?style=for-the-badge&logo=materialdesign&logoColor=white" alt="UI: Material 3" />
  <img src="https://img.shields.io/badge/Build-Gradle%20KTS-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Build: Gradle Kotlin DSL" />
  <img src="https://img.shields.io/badge/SDK-API%2037-242221?style=for-the-badge" alt="SDK: API 37" />
</p>

<p>
  <a href="#features">Features</a> •
  <a href="#interactive-flame-mascot">Mascot States</a> •
  <a href="#design-system">Design System</a> •
  <a href="#project-structure">Project Structure</a> •
  <a href="#getting-started">Getting Started</a> •
  <a href="#documentation">Documentation</a>
</p>

</div>

---

## Overview

**SIKLAB.AIO** (`com.example.siklabaio`) is an Android client designed around a warm, fire-inspired visual identity that balances strong contrast with comfortable, low-glare dark surfaces. Its centerpiece authentication screen pairs Material 3 outlined inputs with a custom, zero-dependency `FlameMascotView` that responds live to user focus, typing, password visibility toggles, and form validation.

---

## Features

- **Interactive Flame Mascot (`FlameMascotView`)** — Custom Android `View` rendered on `Canvas` with smooth `ValueAnimator` transitions, idle flicker, natural eye blinking, pupil tracking, and playful privacy gestures.
- **Material 3 Dark Login Experience** — Outlined `TextInputLayout` fields with `14dp` rounded corners, dynamic ember focus borders (`ColorStateList`), and a full-width elevated `MaterialButton`.
- **Deterministic Password Visibility Toggle** — Custom end-icon handler that switches `PasswordTransformationMethod`, preserves the cursor position, swaps vector eye icons, and synchronizes the mascot's peek animation.
- **Edge-to-Edge Window Insets** — Seamless full-bleed dark charcoal gradient behind transparent status and navigation bars via `enableEdgeToEdge()` and `WindowInsetsCompat`.
- **Complete Adaptive Brand Identity** — Includes Android adaptive launcher icons (foreground + ember-glow background), an Android 13+ Material You monochrome silhouette, an in-app vector badge, and a standalone `512×512` SVG asset.
- **Unit-Tested Mascot State Logic** — Pure state-resolution and pupil-tracking math verified with JUnit 4 unit tests.

---

## Interactive Flame Mascot

`FlameMascotView` transitions smoothly across six expressive states driven directly by form interactions in [`MainActivity.kt`](app/src/main/java/com/example/siklabaio/MainActivity.kt):

| State | Trigger | Visual Behavior |
| :--- | :--- | :--- |
| **`IDLE`** | Initial load / no input focused | Gentle ambient flame flicker with natural randomized eye blinks |
| **`TRACKING`** | Username field focused & typing | Pupils glide horizontally (`-1f..1f` across `0..24` chars) and glance toward the field |
| **`PASSWORD_HIDDEN`** | Password focused (masked) | Both flame-hands rise smoothly to cover closed eyes for privacy |
| **`PASSWORD_PEEK`** | Password focused + eye icon ON | Right hand lowers so the mascot peeks downward with one eye |
| **`SUCCESS`** | Valid `LOGIN` tap (username set, password ≥ 4 chars) | Happy curved `^ ^` eyes, cheerful smile, rosy cheeks, and upbeat vertical bounce |
| **`ERROR`** | Invalid `LOGIN` submission | Worried eyes, angled brows, wavy mouth, and damped horizontal shake |

---

## Design System

### Color Palette

| Token | Hex | Swatch | Role |
| :--- | :--- | :---: | :--- |
| **Background Gradient** | `#2C2A29` → `#1D1C1B` → `#121212` | ![#2C2A29](https://placehold.co/18x18/2C2A29/2C2A29.png) ![#1D1C1B](https://placehold.co/18x18/1D1C1B/1D1C1B.png) ![#121212](https://placehold.co/18x18/121212/121212.png) | Low-glare warm charcoal-to-near-black screen backdrop |
| **Input Surface** | `#242221` | ![#242221](https://placehold.co/18x18/242221/242221.png) | Elevated text field container fill |
| **Input Stroke (Idle / Hover)** | `#45413F` / `#6E6966` | ![#45413F](https://placehold.co/18x18/45413F/45413F.png) ![#6E6966](https://placehold.co/18x18/6E6966/6E6966.png) | Subtle unfocused & pointer-hover outlines |
| **Ember Focus Accent** | `#E06D3B` | ![#E06D3B](https://placehold.co/18x18/E06D3B/E06D3B.png) | Active field outline & floating label highlight |
| **Primary CTA** | `#D96236` | ![#D96236](https://placehold.co/18x18/D96236/D96236.png) | Muted terracotta-ember `LOGIN` button fill |
| **Primary Text** | `#F5F2EE` / `#FFF9F5` | ![#F5F2EE](https://placehold.co/18x18/F5F2EE/F5F2EE.png) | Warm off-white headings, input text, and button label |
| **Secondary Text & Icons** | `#A8A39D` | ![#A8A39D](https://placehold.co/18x18/A8A39D/A8A39D.png) | Subtitles, resting hints, and password visibility icon |

### Layout Tokens

- **Corner Radius:** `14dp` across inputs and primary button
- **Horizontal Form Margin:** `28dp` (applied on child controls to remain safe under dynamic edge-to-edge inset padding)
- **Primary Button Height:** `56dp` (exceeds Android's `48dp` touch-target guideline)
- **Mascot Viewport:** `136dp × 136dp` anchored at the head of a vertically packed `ConstraintLayout` chain

---

## Tech Stack

| Layer | Technology | Version |
| :--- | :--- | :--- |
| **Language** | Kotlin (JVM Target 11) | Bundled with AGP |
| **Android Gradle Plugin** | `com.android.application` | `9.5.3` |
| **UI Toolkit** | Android Views + Material Components (`Material 3`) | `1.14.0` |
| **Layout** | `androidx.constraintlayout` | `2.2.2` |
| **Core / Activity / AppCompat** | `core-ktx` / `activity-ktx` / `appcompat` | `1.19.1` / `1.13.0` / `1.8.0` |
| **Testing** | JUnit 4 · AndroidX JUnit · Espresso | `4.13.2` / `1.3.0` / `3.7.0` |

---

## Project Structure

```text
SIKLABAIO/
├── assets/
│   └── icon.svg                                      # Standalone 512×512 brand & favicon SVG
├── docs/
│   └── LOGIN_UI_DOCUMENTATION.md                     # Detailed design timeline & line-by-line guide
├── gradle/
│   └── libs.versions.toml                            # Centralized Gradle Version Catalog
└── app/
    ├── build.gradle.kts                              # App module config (compileSdk/minSdk/targetSdk 37)
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/example/siklabaio/
        │   │   ├── MainActivity.kt                   # Edge-to-edge setup, form validation & mascot wiring
        │   │   └── ui/
        │   │       └── FlameMascotView.kt            # Custom Canvas animated flame mascot view
        │   └── res/
        │       ├── color/
        │       │   ├── input_hint_color.xml          # Dynamic floating-label ColorStateList
        │       │   └── input_stroke_color.xml        # Dynamic focus/hover/idle border ColorStateList
        │       ├── drawable/
        │       │   ├── bg_gradient.xml               # Warm dark charcoal vertical gradient
        │       │   ├── ic_launcher_background.xml    # Adaptive icon dark ember backdrop
        │       │   ├── ic_launcher_foreground.xml    # Adaptive icon flame mascot foreground
        │       │   ├── ic_launcher_monochrome.xml    # Material You themed monochrome silhouette
        │       │   ├── ic_siklab_logo.xml            # 48dp in-app rounded-square badge vector
        │       │   ├── ic_visibility.xml             # Password visible toggle icon
        │       │   └── ic_visibility_off.xml         # Password hidden toggle icon
        │       ├── layout/
        │       │   └── activity_main.xml             # Responsive ConstraintLayout login screen
        │       └── mipmap-anydpi/
        │           ├── ic_launcher.xml               # Adaptive launcher icon definition
        │           └── ic_launcher_round.xml         # Adaptive round launcher icon definition
        └── test/
            └── java/com/example/siklabaio/
                └── FlameMascotStateTest.kt           # Unit tests for pupil tracking & focus states
```

---

## Getting Started

### Prerequisites

- **Android Studio** supporting AGP `9.5.3` and Android SDK **API 37**
- **JDK 11+** (configured in Android Studio or `JAVA_HOME`)

### Clone & Open

```bash
git clone https://github.com/bam841/SIKLAB.AIO_APP.git
cd SIKLAB.AIO_APP
```

Open the project folder in **Android Studio**, let Gradle sync, and run the `app` configuration on an emulator or device running API 37+.

### Build & Test from the CLI

```bash
# Assemble debug APK
./gradlew assembleDebug

# Run local JUnit unit tests (FlameMascotStateTest)
./gradlew testDebugUnitTest
```

---

## Documentation

- **[Login Screen UI Documentation](docs/LOGIN_UI_DOCUMENTATION.md)** — Complete design evolution, file dependency graph, line-by-line XML & Kotlin walkthrough, color palette breakdown, and `FlameMascotView` / icon architecture notes.

---

<div align="center">
  <sub>Built with Kotlin & Material 3 for <strong>SIKLAB.AIO</strong></sub>
</div>
