# SnapBite — AI Food Tracker & Weight Journey App

A simple, friendly, native **Android (Kotlin + Jetpack Compose + Material 3)** app that scans meal photos with **Google Gemini**, calculates your **maintenance calories**, guides **weight loss, maintenance, or weight gain**, and keeps you motivated with **streaks, freeze protection, water tracking, and badges**.

## Key Features
- **Snap & Scan with Gemini AI** — Take a photo or pick from gallery, add an optional note (e.g., *"cooked in ghee"* or *"half bowl"*), and Gemini breaks down each item with grams, calories, protein, carbs, fat, fiber, and a personalized coaching tip.
- **Built-In Demo Scan Mode** — Test the full scanning, portion-scaling (`0.5×`–`2×`), item removal, and streak flow immediately with 6 sample meals (including Masala Dosa, Paneer Tikka, Dal Tadka, Chicken Rice Bowl, Avocado Toast, and Banana Peanut Smoothie) before adding an API key.
- **Thoughtful, Non-Tech Menu** — Clean 4-tab layout (**Home**, **Plan**, **Progress**, **Menu**) with a prominent center **Scan** camera button.
- **Full Weight Loss / Maintain / Gain Mechanics** —
  - Mifflin-St Jeor **Rest Burn (BMR)** and **Maintenance Calories (TDEE)**
  - Pace selection with automatic **safety calorie floors** (1,200 kcal female / 1,500 kcal male)
  - Estimated arrival date and weekly rate projection
  - **Smart Adaptive Check-In** that tracks your real weight trend and lets you push further or ease up
  - Macro presets (Balanced, High Protein, Lower Carb, High Energy)
- **Streaks & Motivation** — Daily flame streak, 7-day history strip, automatic **Streak Freeze** earned every 7 logged days, water glass tracker, quick activity burn logger, and 8 unlockable badges.
- **Privacy First** — All meals, weight logs, water, and exercises stay offline in SQLite on-device. Your Gemini API key is encrypted using the **Android Keystore** (`AES/GCM/NoPadding`) and sent only to Google's `generativelanguage.googleapis.com` endpoint.

## Setting Up Gemini AI Scanning
1. Open the app and tap **Menu** (bottom-right tab).
2. Create an API key at [aistudio.google.com](https://aistudio.google.com).
3. Paste your key into **Gemini API Key**, choose your model (`gemini-3.6-flash` default, or `gemini-3.8-flash` / `gemini-3.5-flash-lite`), tap **Save Key**, and tap **Test**.

## Build Commands
```bash
gradle testDebugUnitTest
gradle assembleDebug
```
Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`.
