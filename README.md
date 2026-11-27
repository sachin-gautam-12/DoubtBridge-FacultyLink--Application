<div align="center">

# 🌉 DoubtBridge — FacultyLink
### AI-Powered Student Doubt Resolution and Faculty Communication App

<p>
  <strong>An advanced, offline-first Android application designed to bridge the gap between students and faculty through structured doubt resolution, AI assistance, and role-based dashboards.</strong>
</p>

<p>
  <img src="https://img.shields.io/badge/Platform-Android-green.svg" alt="Platform">
  <img src="https://img.shields.io/badge/Language-Kotlin-blue.svg" alt="Language">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg" alt="UI">
  <img src="https://img.shields.io/badge/Architecture-MVVM-orange.svg" alt="Architecture">
  <img src="https://img.shields.io/badge/Database-Room%20DB-brightgreen.svg" alt="Database">
</p>

> 🎓 **B.Tech Academic Project** | Course: **INT226 – Advanced Android Application Development** | Lovely Professional University

</div>

---

## 📖 About the Project

**DoubtBridge** is a comprehensive native Android application built using **Kotlin and Jetpack Compose**. It provides a seamless, offline-first environment where students can ask academic doubts and faculty can respond efficiently. 

The system eliminates the need for unstructured messaging apps by providing a dedicated platform with **AI-powered smart assistance**, **priority queues** for faculty, and dedicated analytics dashboards for HODs and Admins (HOS). All data is stored locally using **Room Database**, ensuring 100% privacy and offline functionality.

---

## 📱 App Screenshots

### Full App Gallery (6 Screens)
<div align="center">
  <img src="docs/portfolio6.png" alt="DoubtBridge 6-screen gallery" width="900">
</div>

<br>

### Individual Screens
<div align="center">
  <table>
    <tr>
      <td align="center"><b>Login</b></td>
      <td align="center"><b>Dashboard</b></td>
      <td align="center"><b>Chat with Professor</b></td>
    </tr>
    <tr>
      <td align="center"><img src="docs/login.png" alt="Login screen" width="230"></td>
      <td align="center"><img src="docs/dashboard.png" alt="Student dashboard" width="230"></td>
      <td align="center"><img src="docs/chat.png" alt="Chat screen" width="230"></td>
    </tr>
    <tr>
      <td align="center"><b>AI Chatbot</b></td>
      <td align="center"><b>Sidebar Navigation</b></td>
      <td align="center"><b>Profile</b></td>
    </tr>
    <tr>
      <td align="center"><img src="docs/ai_chatbot.png" alt="AI chatbot" width="230"></td>
      <td align="center"><img src="docs/sidebar.png" alt="Navigation drawer" width="230"></td>
      <td align="center"><img src="docs/profile.png" alt="Profile screen" width="230"></td>
    </tr>
  </table>
</div>

<br>

### Role-Based Dashboards
<div align="center">
  <table>
    <tr>
      <td align="center"><b>Faculty (Teacher)</b></td>
      <td align="center"><b>HOD</b></td>
      <td align="center"><b>HOS (Admin)</b></td>
    </tr>
    <tr>
      <td align="center"><img src="docs/teacher.png" alt="Teacher dashboard" width="230"></td>
      <td align="center"><img src="docs/hod.png" alt="HOD dashboard" width="230"></td>
      <td align="center"><img src="docs/hos.png" alt="HOS dashboard" width="230"></td>
    </tr>
  </table>
</div>

<br>

<div align="center">
  <img src="docs/roles3.png" alt="Role dashboards gallery" width="900">
</div>

---

## ✨ Key Features

- **Role-based authentication** — Separate dashboards for Student, Faculty (Teacher), HOD, and HOS.
- **Strict Login Validation** — Validates Name, Role, Department, Email, Registration ID, and Year. Only allows `@lpu.com`, `@gmail.com`, `@outlook.in` domains.
- **Student Dashboard** — User-details card, 2×2 action grid, and an AI Assistant FAB.
- **Chat with Professors** — WhatsApp-style interface with text, Image, and PDF attachments.
- **Priority Queue** — Doubts are sorted by High / Medium / Low urgency for teachers. Includes "Mark as Resolved" and "Reopen" features.
- **AI Chatbot & AI Assist** — Natural conversational replies, academic answers (DBMS, OS, etc.), and smart draft replies for faculty. Fully simulated offline.
- **My Documents CRUD** — Students can create, edit, and delete university documents (cabin numbers, timings).
- **Faculty Details CRUD** — Students/Faculty can add, edit, and delete faculty records.
- **HOD Console** — Department analytics, teacher performance tracking, and escalated query management.
- **HOS Admin Console** — Global overview, join requests (Approve/Reject), and department management.
- **Room Database** — Offline-first storage with `UserEntity`, `DoubtEntity`, `DocumentEntity`, and Flow-based DAOs.
- **Settings** — Dark/Light theme toggle, clear chat history, and delete account.
- **Polished UI** — Material 3 design, gradient background, watermark logo, and smooth animations.

---

## 🛠 Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin |
| **UI** | Jetpack Compose · Material 3 |
| **Architecture** | MVVM · ViewModels · StateFlow / Flow |
| **Database** | Room (KSP, version 2, exported schemas) |
| **Async** | Kotlin Coroutines & Flow |
| **Navigation** | Navigation Compose |
| **DI** | Manual `AppContainer` + `ViewModelFactory` |
| **Images** | Coil |
| **Persistence** | SharedPreferences + app-private attachment files |
| **Build** | Gradle 9.4.1 · AGP 9.2.1 · Kotlin 2.2.10 · KSP |
| **SDK** | compileSdk / targetSdk 37 · minSdk 24 |

---

## 🚀 How to Run

### Prerequisites
- Android Studio (Ladybug or newer)
- JDK 21 (Android Studio's bundled JBR is fine)
- Android SDK platform **API 37** installed

### Clone and Open
```bash
git clone https://github.com/sachin-gautam-12/DoubtBridge-FacultyLink--Application.git
cd DoubtBridge-FacultyLink--Application
