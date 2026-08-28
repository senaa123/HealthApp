# 🌿 Health & Wellness Tracker

A modern, native Android application built in **Kotlin** designed to help users monitor daily physical activity, track hydration, log sleep quality, journal daily moods, and build healthy habits.

---

## 🚀 Features

* 📊 **Interactive Dashboard:** Get a quick daily summary of your wellness score, active habits, and overall health progress.
* 🏃 **Step & Activity Tracker:** Log daily steps and track exercise sessions including workout duration and calories burned.
* 💧 **Hydration Reminders:** Track daily fluid intake with smart background alarms and notifications to keep you hydrated.
* 😴 **Sleep & Recovery Log:** Monitor sleep duration and quality scores to maintain a healthy sleep routine.
* 🧠 **Mood Journal:** Record daily moods, emotions, and personal journal entries to reflect on mental well-being over time.
* ⚡ **Custom Habit Tracker:** Create custom daily routines, build streaks, and manage personal lifestyle goals.

---

## 🛠️ Tech Stack & Libraries

### **Core**
* **Language:** [Kotlin](https://kotlinlang.org/) (v2.0+)
* **Build System:** Gradle (Kotlin DSL `build.gradle.kts` + Version Catalogs)
* **SDK:** Min SDK 25 | Target SDK 36

### **Architecture & Jetpack**
* **Architecture:** MVVM (Model-View-ViewModel)
* **Android Jetpack:**
  * **Navigation Component:** Single Activity architecture with bottom navigation flow.
  * **ViewModel & LiveData:** Lifecycle-aware state management.
  * **Core KTX & Fragment KTX:** Idiomatic Kotlin extensions.

### **UI & Design**
* **Material Design 3:** Modern UI components (BottomNavigationView, MaterialCards, FABs).
* **ConstraintLayout & RecyclerView:** Complex layouts and dynamic lists.
* **Edge-to-Edge Support:** Fits modern immersive displays.

### **Data & Background Processing**
* **Gson:** JSON serialization for local habit and user data persistence.
* **SharedPreferences:** Lightweight persistent storage.
* **AlarmManager & BroadcastReceiver:** Exact scheduled background hydration alarms.
* **Android Notification Manager:** Local push notifications for health reminders.

---

## 📁 Project Structure

```text
app/src/main/java/com/example/health/
├── data/           # Local repositories & data sources
├── model/          # Data models (Habit, Mood, Sleep, Steps)
├── receiver/       # Broadcast Receivers (Hydration notifications)
├── ui/
│   ├── adapter/    # RecyclerView Adapters
│   ├── dialog/     # Custom dialogs for adding goals/habits
│   ├── fragment/   # Screen Fragments (Dashboard, Steps, Hydration, etc.)
│   └── viewmodel/  # ViewModels for UI state management
└── util/           # Helper classes & utilities
