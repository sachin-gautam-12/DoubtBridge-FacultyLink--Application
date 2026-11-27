# DoubtBridge — FacultyLink

<p align="center">
  <strong>An offline-first, role-based doubt-clearing app for students and faculty — built with Jetpack Compose.</strong>
</p>

> 🎓 **B.Tech academic project · INT226**

---

## 📱 App Screenshots

### Full app gallery (6 screens)

<p align="center">
  <img src="docs/portfolio6.png" alt="DoubtBridge 6-screen gallery" width="900">
</p>

### Individual screens

| Login | Dashboard | Chat with Professor |
| :---: | :---: | :---: |
| <img src="docs/login.png" alt="Login screen" width="230"> | <img src="docs/dashboard.png" alt="Student dashboard" width="230"> | <img src="docs/chat.png" alt="Chat screen" width="230"> |

| AI Chatbot | Sidebar Navigation | Profile |
| :---: | :---: | :---: |
| <img src="docs/ai_chatbot.png" alt="AI chatbot" width="230"> | <img src="docs/sidebar.png" alt="Navigation drawer" width="230"> | <img src="docs/profile.png" alt="Profile screen" width="230"> |

### Role-based dashboards

| Faculty (Teacher) | HOD | HOS (Admin) |
| :---: | :---: | :---: |
| <img src="docs/teacher.png" alt="Teacher dashboard" width="230"> | <img src="docs/hod.png" alt="HOD dashboard" width="230"> | <img src="docs/hos.png" alt="HOS dashboard" width="230"> |

<p align="center">
  <img src="docs/roles3.png" alt="Role dashboards gallery" width="900">
</p>

<!--
  Theme screenshots placeholder:
  Add docs/dark_mode.png and docs/light_mode.png, then uncomment below.

  | Dark Mode | Light Mode |
  | :---: | :---: |
  | <img src="docs/dark_mode.png" width="400"> | <img src="docs/light_mode.png" width="400"> |
-->

---

## ✨ Features

- **Role-based authentication** — Student, Faculty (Teacher), HOD and HOS, each with its own dashboard and session persisted across restarts.
- **Strict login validation** — Name, Role, Department, Email, Registration ID and Year; allowed domains `@lpu.com`, `@gmail.com`, `@outlook.in`.
- **Student dashboard** — user-details card, 2×2 action grid, AI assistant FAB.
- **Chat with professors** — WhatsApp-style interface with text, **image and PDF attachments** stored in app-private files.
- **Priority queue** — High / Medium / Low urgency badges; teachers reply, **Mark as Resolved** or Reopen.
- **AI Chatbot & AI Assist** — natural replies, greetings, academic answers (DBMS, OS, complexity), quick suggestion chips; fully offline simulation with coroutine `delay`.
- **My Documents CRUD** — students create, edit and delete university documents (teacher details, cabin, timings).
- **Faculty Details CRUD** — add, edit and delete faculty records with cabin and timing.
- **HOD console** — department analytics, teacher performance (resolved count + average response time), escalated queries, directories.
- **HOS admin console** — global overview, join requests (Approve / Reject), per-department resolution analytics, manage HODs and faculty.
- **Room database** — offline-first storage with `UserEntity`, `DoubtEntity`, `DocumentEntity`, Flow-based DAOs and a v1→v2 migration.
- **Settings** — dark/light theme toggle, notifications toggle, clear chat history, delete account.
- **Polished Material 3 UI** — gradient background, watermark logo, elevated cards, fade-in animations, keyboard-safe and 360dp-friendly layout.

---

## 🛠 Tech Stack

| Layer | Technology |
| :--- | :--- |
| Language | Kotlin |
| UI | Jetpack Compose · Material 3 |
| Architecture | MVVM · ViewModels · StateFlow / Flow |
| Database | Room (KSP, version 2, exported schemas) |
| Async | Kotlin Coroutines & Flow |
| Navigation | Navigation Compose |
| DI | Manual `AppContainer` + `ViewModelFactory` |
| Images | Coil |
| Persistence | SharedPreferences + app-private attachment files |
| Build | Gradle 9.4.1 · AGP 9.2.1 · Kotlin 2.2.10 · KSP |
| SDK | compileSdk / targetSdk 37 · minSdk 24 |

---

## 🚀 How to Run

### Prerequisites
- Android Studio (Ladybug or newer)
- JDK 21 (Android Studio's bundled JBR is fine)
- Android SDK platform **API 37** installed

### Clone and open

```bash
git clone https://github.com/sachin-gautam-12/DoubtBridge-FacultyLink--Application.git
cd DoubtBridge-FacultyLink--Application
```

1. Open the folder in **Android Studio** (`File → Open`).
2. Wait for **Gradle Sync** to finish.
3. Connect a device or start an emulator (API 24+).
4. Press **Run** (`Shift+F10`).

### Optional: build from terminal

```bash
./gradlew assembleDebug        # macOS / Linux
gradlew.bat assembleDebug     # Windows
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Login tips
- All fields are required; Year is a dropdown (1st–4th Year).
- Email must end with `@lpu.com`, `@gmail.com` or `@outlook.in`.
- Pick **Student**, **Faculty**, **HOD** or **HOS** to open the matching dashboard.

> ℹ️ AI replies are simulated locally — no API key or internet connection needed.

---

## 👤 Maintainer

[@sachin-gautam-12](https://github.com/sachin-gautam-12) · Built for **INT226 — B.Tech academic project**.
