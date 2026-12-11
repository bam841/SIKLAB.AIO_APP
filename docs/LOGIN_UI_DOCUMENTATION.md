# SIKLAB.AIO Login Screen Documentation

This document explains **how the login screen UI was built step by step** and provides a **line-by-line explanation of every file involved**.

---

## 1. How This Happened (Design & Implementation Timeline)

The login screen evolved through five clear stages:

1. **Initial Layout (Baseline)**
   - `activity_main.xml` started with a plain `ConstraintLayout`, one `TextView` (`WELCOME TO SIKLAB.AIO!`), two basic `EditText` inputs (`usename: `, `Paassword: `), and a basic `Button` (`LOGIN`).
   - Only the `TextView` had real runtime constraints; the inputs and button relied on `tools:layout_editor_absoluteX` / `tools:layout_editor_absoluteY`, which only position elements in Android Studio's Design preview and collapse to the top-left corner at runtime.

2. **Adding a Gradient Background (`bg_gradient.xml`)**
   - Created `app/src/main/res/drawable/bg_gradient.xml` as an XML `<shape>` with a `<gradient>` and attached it to the root layout using `android:background="@drawable/bg_gradient"`.
   - The first gradient (`#FF512F` → `#DD2476`) was too bright for comfortable viewing.

3. **Adjusting to an Eye-Friendly Dark Palette**
   - After trying a soft warm light/dark gradient, the background was finalized to a **dark charcoal-grey to near-black gradient** (`#2C2A29` → `#1D1C1B` → `#121212`) with a subtle warm undertone so it avoids harsh glare.
   - Text and hint colors were switched to warm off-white (`#F5F2EE`) and muted grey (`#A8A39D`) for clear contrast on the dark background.

4. **Upgrading to Modern Material 3 Components**
   - Replaced plain `EditText` fields with **Material 3 Outlined `TextInputLayout` + `TextInputEditText`**:
     - Rounded `14dp` corners and elevated charcoal fill (`#242221`).
     - Dynamic border and floating-label highlight color (`#E06D3B`) when focused, powered by color selector files (`input_stroke_color.xml` and `input_hint_color.xml`).
     - Built-in **show/hide password toggle** (`app:endIconMode="password_toggle"`).
     - Fixed typos in hints (`Username` and `Password`) while keeping the original view IDs (`editTextText`, `editTextTextPassword`, `button`) so Kotlin code can reference them cleanly.
   - Replaced the default `Button` with a full-width rounded **`MaterialButton`** (`#D96236` muted ember accent, `14dp` radius, ripple feedback).

5. **Fixing Layout Constraints & Edge-to-Edge Padding**
   - Replaced `tools:layout_editor_absoluteX/Y` with a **vertical packed `ConstraintLayout` chain** so the entire form stays centered and responsive on any screen size.
   - Because `MainActivity.kt` calls `v.setPadding(...)` on `R.id.main` to handle edge-to-edge system bars, horizontal spacing (`28dp`) was placed as `android:layout_marginHorizontal="28dp"` on the inputs and button rather than padding on the root layout—preventing runtime insets from erasing the side margins.

---

## 2. How the Files Connect

```text
MainActivity.kt
  └── loads layout: R.layout.activity_main (app/src/main/res/layout/activity_main.xml)
        ├── android:background="@drawable/bg_gradient"
        │     └── app/src/main/res/drawable/bg_gradient.xml
        ├── app:boxStrokeColor="@color/input_stroke_color"
        │     └── app/src/main/res/color/input_stroke_color.xml
        └── app:hintTextColor="@color/input_hint_color"
              └── app/src/main/res/color/input_hint_color.xml
```

---

## 3. Line-by-Line Code Explanations

### 3.1 `app/src/main/res/drawable/bg_gradient.xml`

Defines the vertical dark grey-to-black gradient used as the screen background.

| Line | Code | Explanation |
| :--- | :--- | :--- |
| 1 | `<?xml version="1.0" encoding="utf-8"?>` | Standard XML declaration specifying XML version 1.0 and UTF-8 character encoding. |
| 2 | `<shape xmlns:android="http://schemas.android.com/apk/res/android">` | Declares a drawable shape resource (defaults to a rectangle) and registers the `android:` XML namespace. |
| 3 | `    <gradient` | Opens the `<gradient>` element that fills the shape with a smooth color transition. |
| 4 | `        android:angle="270"` | Sets the gradient direction to 270 degrees (top to bottom). Angles must be multiples of 45. |
| 5 | `        android:startColor="#2C2A29"` | Top color: soft warm dark charcoal grey. |
| 6 | `        android:centerColor="#1D1C1B"` | Middle transition color: deeper charcoal grey for a smooth blend. |
| 7 | `        android:endColor="#121212"` | Bottom color: near-black (avoids pure `#000000` harshness on OLED screens). |
| 8 | `        android:type="linear" />` | Uses a straight-line gradient (as opposed to `radial` or `sweep`) and closes `<gradient>`. |
| 9 | `</shape>` | Closes the `<shape>` drawable definition. |

---

### 3.2 `app/src/main/res/color/input_stroke_color.xml`

A **ColorStateList** (`<selector>`) that automatically changes the outline border color of each text box depending on whether the user is interacting with it. Android evaluates `<item>` tags from top to bottom and picks the first matching state.

| Line | Code | Explanation |
| :--- | :--- | :--- |
| 1 | `<?xml version="1.0" encoding="utf-8"?>` | XML declaration with UTF-8 encoding. |
| 2 | `<selector xmlns:android="http://schemas.android.com/apk/res/android">` | Root element for a state-dependent color list. |
| 3 | `    <item android:color="#E06D3B" android:state_focused="true" />` | When the text box is focused (cursor active), draws the border in warm ember orange (`#E06D3B`). |
| 4 | `    <item android:color="#6E6966" android:state_hovered="true" />` | When a pointer hovers over the box, slightly brightens the grey border (`#6E6966`). |
| 5 | `    <item android:color="#45413F" />` | Default (unfocused) state: subtle dark grey border (`#45413F`). |
| 6 | `</selector>` | Closes the color selector. |

---

### 3.3 `app/src/main/res/color/input_hint_color.xml`

A **ColorStateList** that changes the floating label color (`Username` / `Password`) when a text box gains focus.

| Line | Code | Explanation |
| :--- | :--- | :--- |
| 1 | `<?xml version="1.0" encoding="utf-8"?>` | XML declaration with UTF-8 encoding. |
| 2 | `<selector xmlns:android="http://schemas.android.com/apk/res/android">` | Root element for a state-dependent color list. |
| 3 | `    <item android:color="#E06D3B" android:state_focused="true" />` | When the user taps into the field, the floating label turns warm ember (`#E06D3B`) to match the border. |
| 4 | `    <item android:color="#A8A39D" />` | Default unfocused state: soft warm grey (`#A8A39D`). |
| 5 | `</selector>` | Closes the color selector. |

---

### 3.4 `app/src/main/res/layout/activity_main.xml`

Defines the entire login screen UI hierarchy and responsive positioning.

#### Root Container (Lines 1–9)

| Line | Code | Explanation |
| :--- | :--- | :--- |
| 1 | `<?xml version="1.0" encoding="utf-8"?>` | Standard XML header. |
| 2 | `<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"` | Root layout container (`ConstraintLayout` positions children relative to each other and the screen edges) + standard `android:` namespace. |
| 3 | `    xmlns:app="http://schemas.android.com/apk/res-auto"` | Registers the `app:` namespace used by Jetpack (`ConstraintLayout`) and Material Components attributes. |
| 4 | `    xmlns:tools="http://schemas.android.com/tools"` | Registers the `tools:` namespace for Android Studio design-time metadata (ignored at runtime). |
| 5 | `    android:id="@+id/main"` | Assigns ID `main` so `MainActivity.kt` can attach system-bar inset padding to it. |
| 6 | `    android:layout_width="match_parent"` | Stretches the layout to fill the full screen width. |
| 7 | `    android:layout_height="match_parent"` | Stretches the layout to fill the full screen height. |
| 8 | `    android:background="@drawable/bg_gradient"` | Applies the dark grey-to-black gradient from `res/drawable/bg_gradient.xml` as the background. |
| 9 | `    tools:context=".MainActivity">` | Tells Android Studio this layout belongs to `MainActivity` for preview/tooling assistance. |

#### Title TextView (Lines 11–25)

| Line | Code | Explanation |
| :--- | :--- | :--- |
| 11 | `    <TextView` | Displays the main welcome heading. |
| 12 | `        android:id="@+id/tvTitle"` | Unique ID (`tvTitle`) so other views can constrain themselves relative to this title. |
| 13 | `        android:layout_width="wrap_content"` | Width shrinks to fit the text content. |
| 14 | `        android:layout_height="wrap_content"` | Height shrinks to fit the text content. |
| 15 | `        android:letterSpacing="0.06"` | Adds subtle tracking between uppercase letters for a clean, modern header look. |
| 16 | `        android:text="WELCOME TO SIKLAB.AIO!"` | The heading text displayed on screen. |
| 17 | `        android:textColor="#F5F2EE"` | Warm off-white text color for high contrast without pure-white glare. |
| 18 | `        android:textSize="22sp"` | Text size in scale-independent pixels (`sp` respects user font-size accessibility settings). |
| 19 | `        android:textStyle="bold"` | Makes the heading bold to establish visual hierarchy. |
| 20 | `        app:layout_constraintBottom_toTopOf="@+id/tvSubtitle"` | Links the bottom of the title to the top of `tvSubtitle` (forms part of the vertical chain). |
| 21 | `        app:layout_constraintEnd_toEndOf="parent"` | Constrains the right edge to the parent's right edge (with `Start_toStartOf`, centers horizontally). |
| 22 | `        app:layout_constraintStart_toStartOf="parent"` | Constrains the left edge to the parent's left edge. |
| 23 | `        app:layout_constraintTop_toTopOf="parent"` | Constrains the top edge to the top of the screen (head of the vertical chain). |
| 24 | `        app:layout_constraintVertical_bias="0.38"` | Shifts the whole packed login block slightly above vertical center (38% from the top), leaving comfortable room when the keyboard appears. |
| 25 | `        app:layout_constraintVertical_chainStyle="packed" />` | Keeps all chained elements (`tvTitle`, `tvSubtitle`, `tilUsername`, `tilPassword`, `button`) tightly grouped together instead of spreading them across the whole screen. |

#### Subtitle TextView (Lines 27–39)

| Line | Code | Explanation |
| :--- | :--- | :--- |
| 27 | `    <TextView` | Displays a secondary prompt below the title. |
| 28 | `        android:id="@+id/tvSubtitle"` | Unique ID used by the vertical chain. |
| 29 | `        android:layout_width="wrap_content"` | Width fits the text. |
| 30 | `        android:layout_height="wrap_content"` | Height fits the text. |
| 31 | `        android:layout_marginTop="6dp"` | Small `6dp` breathing room below the main title. |
| 32 | `        android:layout_marginBottom="36dp"` | Larger `36dp` gap separating the header section from the input form. |
| 33 | `        android:text="Sign in to continue"` | Friendly subtitle text. |
| 34 | `        android:textColor="#A8A39D"` | Muted warm grey so it stays visually secondary to the bold title. |
| 35 | `        android:textSize="14sp"` | Standard body/caption font size. |
| 36 | `        app:layout_constraintBottom_toTopOf="@+id/tilUsername"` | Chains bottom to the top of the Username box. |
| 37 | `        app:layout_constraintEnd_toEndOf="parent"` | Horizontally centers the subtitle (right constraint). |
| 38 | `        app:layout_constraintStart_toStartOf="parent"` | Horizontally centers the subtitle (left constraint). |
| 39 | `        app:layout_constraintTop_toBottomOf="@+id/tvTitle" />` | Places subtitle directly below `tvTitle`. |

#### Username Input Field (Lines 41–73)

| Line | Code | Explanation |
| :--- | :--- | :--- |
| 41 | `    <com.google.android.material.textfield.TextInputLayout` | Material 3 wrapper that adds the outlined box, rounded corners, and floating label animation. |
| 42 | `        android:id="@+id/tilUsername"` | ID for the outer input container (used for constraints and optional error messages like `tilUsername.error = ...`). |
| 43 | `        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"` | Applies Material 3's outlined text field style. |
| 44 | `        android:layout_width="0dp"` | In `ConstraintLayout`, `0dp` means `match_constraint`—stretches neatly between the left and right edges minus margins. |
| 45 | `        android:layout_height="wrap_content"` | Height adjusts automatically to fit the text input and floating label. |
| 46 | `        android:layout_marginHorizontal="28dp"` | Adds `28dp` left and right spacing from screen edges (safe from `MainActivity`'s inset padding). |
| 47 | `        android:hint="Username"` | Label shown inside the box when empty, and floated onto the top border when focused or filled. |
| 48 | `        android:textColorHint="#A8A39D"` | Color of the hint text when resting inside the empty box. |
| 49 | `        app:boxBackgroundColor="#242221"` | Subtle dark charcoal surface fill so the input stands out cleanly from the gradient background. |
| 50 | `        app:boxCornerRadiusBottomEnd="14dp"` | Rounds the bottom-right corner to `14dp`. |
| 51 | `        app:boxCornerRadiusBottomStart="14dp"` | Rounds the bottom-left corner to `14dp`. |
| 52 | `        app:boxCornerRadiusTopEnd="14dp"` | Rounds the top-right corner to `14dp`. |
| 53 | `        app:boxCornerRadiusTopStart="14dp"` | Rounds the top-left corner to `14dp`. |
| 54 | `        app:boxStrokeColor="@color/input_stroke_color"` | Links the border color to `res/color/input_stroke_color.xml` (grey idle, warm ember when focused). |
| 55 | `        app:boxStrokeWidth="1dp"` | Thin `1dp` outline when unfocused. |
| 56 | `        app:boxStrokeWidthFocused="2dp"` | Slightly thicker `2dp` outline when focused for clear active feedback. |
| 57 | `        app:hintTextColor="@color/input_hint_color"` | Links the floating label color to `res/color/input_hint_color.xml`. |
| 58 | `        app:layout_constraintBottom_toTopOf="@+id/tilPassword"` | Chains bottom to the Password box. |
| 59 | `        app:layout_constraintEnd_toEndOf="parent"` | Anchors right edge to parent (used with `layout_width="0dp"`). |
| 60 | `        app:layout_constraintStart_toStartOf="parent"` | Anchors left edge to parent. |
| 61 | `        app:layout_constraintTop_toBottomOf="@+id/tvSubtitle">` | Places Username box below the subtitle. |
| 63 | `        <com.google.android.material.textfield.TextInputEditText` | The actual editable text field inside the Material wrapper. |
| 64 | `            android:id="@+id/editTextText"` | Preserved original ID so Kotlin code (`findViewById(R.id.editTextText)`) works seamlessly. |
| 65 | `            android:layout_width="match_parent"` | Fills the full width of its `TextInputLayout` container. |
| 66 | `            android:layout_height="wrap_content"` | Fits the single-line text plus vertical padding. |
| 67 | `            android:inputType="text"` | Standard text keyboard for usernames. |
| 68 | `            android:maxLines="1"` | Prevents multiline line breaks in a username field. |
| 69 | `            android:paddingVertical="16dp"` | Generous top/bottom touch padding for a modern, comfortable tap target. |
| 70 | `            android:textColor="#F5F2EE"` | Warm off-white color for user-typed text. |
| 71 | `            android:textSize="15sp" />` | Clean, readable input font size. |
| 73 | `    </com.google.android.material.textfield.TextInputLayout>` | Closes the Username `TextInputLayout`. |

#### Password Input Field (Lines 75–110)

| Line | Code | Explanation |
| :--- | :--- | :--- |
| 75 | `    <com.google.android.material.textfield.TextInputLayout` | Material 3 outlined wrapper for the Password input. |
| 76 | `        android:id="@+id/tilPassword"` | Container ID for constraints and validation errors. |
| 77 | `        style="@style/Widget.Material3.TextInputLayout.OutlinedBox"` | Material 3 outlined style matching the Username field. |
| 78 | `        android:layout_width="0dp"` | Matches horizontal constraints (full width minus `28dp` margins). |
| 79 | `        android:layout_height="wrap_content"` | Fits content height. |
| 80 | `        android:layout_marginHorizontal="28dp"` | Matches the `28dp` side margins of the Username field. |
| 81 | `        android:layout_marginTop="16dp"` | Clean `16dp` vertical spacing below the Username box. |
| 82 | `        android:hint="Password"` | Floating label text (fixed from `"Paassword: "`). |
| 83 | `        android:textColorHint="#A8A39D"` | Resting hint color. |
| 84 | `        app:boxBackgroundColor="#242221"` | Matching charcoal surface fill. |
| 85–88 | `        app:boxCornerRadius...="14dp"` | Matching `14dp` rounded corners on all four corners. |
| 89 | `        app:boxStrokeColor="@color/input_stroke_color"` | Dynamic focus/idle border color selector. |
| 90 | `        app:boxStrokeWidth="1dp"` | Idle border width. |
| 91 | `        app:boxStrokeWidthFocused="2dp"` | Focused border width. |
| 92 | `        app:endIconMode="password_toggle"` | Automatically adds an interactive eye icon on the right to show/hide typed password characters. |
| 93 | `        app:endIconTint="#A8A39D"` | Tints the eye icon muted grey so it matches the dark theme. |
| 94 | `        app:hintTextColor="@color/input_hint_color"` | Dynamic floating label color selector. |
| 95 | `        app:layout_constraintBottom_toTopOf="@+id/button"` | Chains bottom to the Login button. |
| 96 | `        app:layout_constraintEnd_toEndOf="parent"` | Anchors right edge to parent. |
| 97 | `        app:layout_constraintStart_toStartOf="parent"` | Anchors left edge to parent. |
| 98 | `        app:layout_constraintTop_toBottomOf="@+id/tilUsername">` | Places Password box directly below the Username box. |
| 100 | `        <com.google.android.material.textfield.TextInputEditText` | Inner editable password text field. |
| 101 | `            android:id="@+id/editTextTextPassword"` | Preserved original ID for Kotlin code references. |
| 102 | `            android:layout_width="match_parent"` | Fills container width. |
| 103 | `            android:layout_height="wrap_content"` | Wraps input height. |
| 104 | `            android:inputType="textPassword"` | Masks characters as dots by default and disables keyboard autocomplete suggestions. |
| 105 | `            android:maxLines="1"` | Keeps password entry to a single line. |
| 106 | `            android:paddingVertical="16dp"` | Comfortable vertical padding matching Username. |
| 107 | `            android:textColor="#F5F2EE"` | Warm off-white typed text color. |
| 108 | `            android:textSize="15sp" />` | Matching input text size. |
| 110 | `    </com.google.android.material.textfield.TextInputLayout>` | Closes the Password `TextInputLayout`. |

#### Login Button & Closing Tag (Lines 112–132)

| Line | Code | Explanation |
| :--- | :--- | :--- |
| 112 | `    <com.google.android.material.button.MaterialButton` | Material 3 button with native rounded corners, elevation, and ripple support. |
| 113 | `        android:id="@+id/button"` | Preserved original button ID. |
| 114 | `        android:layout_width="0dp"` | Stretches horizontally to align cleanly with the Username and Password fields. |
| 115 | `        android:layout_height="56dp"` | Tall, easy-to-tap primary action button height (`56dp` exceeds Android's `48dp` accessibility minimum). |
| 116 | `        android:layout_marginHorizontal="28dp"` | Aligns button edges flush with the text boxes above it. |
| 117 | `        android:layout_marginTop="28dp"` | Adds `28dp` separation between the Password field and the primary action button. |
| 118 | `        android:letterSpacing="0.08"` | Slightly widens letter spacing on `"LOGIN"` for crisp button typography. |
| 119 | `        android:text="LOGIN"` | Button label text. |
| 120 | `        android:textColor="#FFF9F5"` | Soft warm white text for strong readability on the terracotta button. |
| 121 | `        android:textSize="15sp"` | Clear, balanced button text size. |
| 122 | `        android:textStyle="bold"` | Bold weight emphasizes the primary call to action. |
| 123 | `        app:backgroundTint="#D96236"` | Muted warm ember fill—fits SIKLAB.AIO's fire-incident reporting theme without being harsh neon. |
| 124 | `        app:cornerRadius="14dp"` | Matches the `14dp` corner radius of both input fields for visual consistency. |
| 125 | `        app:elevation="2dp"` | Subtle lift shadow. |
| 126 | `        app:layout_constraintBottom_toBottomOf="parent"` | Anchors the bottom of the vertical chain to the bottom of the screen. |
| 127 | `        app:layout_constraintEnd_toEndOf="parent"` | Anchors right edge to parent. |
| 128 | `        app:layout_constraintStart_toStartOf="parent"` | Anchors left edge to parent. |
| 129 | `        app:layout_constraintTop_toBottomOf="@+id/tilPassword"` | Places button directly below the Password field. |
| 130 | `        app:rippleColor="#33FFFFFF" />` | Translucent white (`20%` alpha) touch ripple when the user presses the button. |
| 132 | `</androidx.constraintlayout.widget.ConstraintLayout>` | Closes the root layout. |

---

### 3.5 `app/src/main/java/com/example/siklabaio/MainActivity.kt`

The entry-point Android Activity that inflates and displays `activity_main.xml`.

| Line | Code | Explanation |
| :--- | :--- | :--- |
| 1 | `package com.example.siklabaio` | Declares the Kotlin package matching the app's namespace in `app/build.gradle.kts`. |
| 3 | `import android.os.Bundle` | Imports `Bundle`, which carries saved instance state into `onCreate`. |
| 4 | `import androidx.activity.enableEdgeToEdge` | Imports Jetpack's helper to draw the app behind transparent status and navigation bars. |
| 5 | `import androidx.appcompat.app.AppCompatActivity` | Base Activity class providing Material/AppCompat support. |
| 6 | `import androidx.core.view.ViewCompat` | Compatibility helper for attaching window inset listeners. |
| 7 | `import androidx.core.view.WindowInsetsCompat` | Represents system UI bar areas (status bar, navigation bar, camera cutouts). |
| 9 | `class MainActivity : AppCompatActivity() {` | Defines `MainActivity` inheriting from `AppCompatActivity`. |
| 10 | `    override fun onCreate(savedInstanceState: Bundle?) {` | Lifecycle method invoked when the screen is created. |
| 11 | `        super.onCreate(savedInstanceState)` | Runs the parent class's required initialization. |
| 12 | `        enableEdgeToEdge()` | Allows the dark gradient background to extend smoothly behind the system status and navigation bars. |
| 13 | `        setContentView(R.layout.activity_main)` | Inflates `res/layout/activity_main.xml` as this Activity's UI. |
| 14 | `        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->` | Listens for system bar dimensions on the root `ConstraintLayout` (`R.id.main`). |
| 15 | `            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())` | Reads the pixel height/width of the top status bar and bottom navigation bar. |
| 16 | `            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)` | Applies padding equal to the system bars so content never overlaps the clock or gesture bar. *(This is why horizontal margins were placed on the child views instead of `R.id.main`.)* |
| 17 | `            insets` | Returns the insets to complete the callback. |
| 18 | `        }` | Closes the window insets listener lambda. |
| 19 | `    }` | Closes `onCreate`. |
| 20 | `}` | Closes `MainActivity`. |

---

## 4. Color Palette Summary

| Hex Code | Role | Purpose |
| :--- | :--- | :--- |
| `#2C2A29` → `#1D1C1B` → `#121212` | Background gradient | Low-glare warm dark grey transitioning into near-black. |
| `#242221` | Input box fill | Subtle surface elevation separating inputs from the background. |
| `#45413F` / `#6E6966` | Input border (idle / hover) | Soft neutral outline that stays unobtrusive until focused. |
| `#E06D3B` | Input focus border & label | Warm ember highlight showing which field is active. |
| `#D96236` | Login button fill | Muted terracotta/ember primary action color suited to SIKLAB.AIO. |
| `#F5F2EE` / `#FFF9F5` | Primary text | Warm off-white text for easy reading without harsh contrast. |
| `#A8A39D` | Secondary text, hints, eye icon | Muted warm grey for clear visual hierarchy. |

---

## 5. Interactive Flame Mascot & Matching App Icon

### 5.1 `FlameMascotView` (`app/src/main/java/com/example/siklabaio/ui/FlameMascotView.kt`)

A reusable, zero-dependency custom Android `View` rendered on `Canvas` with smooth `ValueAnimator` transitions and placed above the login title (`R.id.flameMascot` in `activity_main.xml`):

| State | Trigger | Visual Behavior |
| :--- | :--- | :--- |
| `IDLE` | Initial screen / no field focused | Continuous gentle flame flicker + natural random eye blinking. |
| `TRACKING` | Username field focused & typing | Pupils glide horizontally (`-1f..1f` across `0..24` characters) and look slightly downward toward the box. |
| `PASSWORD_HIDDEN` | Password field focused (masked) | Both little flame-hands smoothly rise to cover the eyes, with eyes gently closed behind them. |
| `PASSWORD_PEEK` | Password field focused + eye toggle ON | Right hand lowers so the mascot peeks downward with one eye while the left eye stays covered. |
| `SUCCESS` | Valid `LOGIN` tap (non-empty username, password ≥ 4 chars) | Happy curved `^ ^` eyes, cheerful open smile, rosy cheeks, and an upbeat vertical bounce. |
| `ERROR` | Invalid `LOGIN` tap | Shocked/worried eyes with angled eyebrows, wavy mouth, and a horizontal damped shake. |

### 5.2 Password Visibility Icons & Wiring
- `app/src/main/res/drawable/ic_visibility.xml` and `ic_visibility_off.xml` power `tilPassword`'s `app:endIconMode="custom"` toggle so `MainActivity.kt` deterministically switches `PasswordTransformationMethod`, preserves cursor position, swaps icons, and calls `flameMascot.setPasswordVisible(...)`.

### 5.3 Matching Launcher Icons & Brand SVG
- **Adaptive Launcher Icon** (`mipmap-anydpi/ic_launcher.xml` & `ic_launcher_round.xml`):
  - `res/drawable/ic_launcher_background.xml`: dark charcoal-ember gradient with soft radial center glow.
  - `res/drawable/ic_launcher_foreground.xml`: simplified, high-contrast flame mascot safely centered inside Android's `66dp` adaptive icon safe zone.
  - `res/drawable/ic_launcher_monochrome.xml`: single-color silhouette with cutout eyes for Android 13+ Material You themed icons.
- **In-App Logo**: `res/drawable/ic_siklab_logo.xml` (`48dp × 48dp` rounded-square badge vector).
- **Standalone Brand/Favicon SVG**: `assets/icon.svg` (`512×512` viewBox, bold centered silhouette in a rounded-square badge readable from `16×16` to `512×512`).

