# Privacy Policy — JARVIS Voice Assistant

**Last updated:** December 26, 2026

JARVIS Voice Assistant ("the App") is a client interface that connects solely to a user-configured, self-hosted backend server (Java Spring Boot + Ollama).

## 1. Data We Collect
- **We do not collect, store, sell, or share any personal data.**
- The App contains **no advertising SDKs**, **no analytics**, and **no third-party trackers**.

## 2. Microphone & Voice Data
- The App requests the `RECORD_AUDIO` permission **only when you actively tap the microphone button, Voice Mode, or enable the in-app Wake Word toggle**.
- Audio is processed using the device's built-in speech recognition engine while the app is open and in use.
- The App does **not** record audio silently in the background when closed or minimized.

## 3. Chat Messages & Storage
- Chat history and your configured Backend Server URL are stored **locally on your device** (`localStorage`).
- Messages you send are transmitted directly to the **Backend Server URL you configure** in **Settings → Server & Privacy**.

## 4. Security
- Release builds enforce **HTTPS** network communication (`cleartextTrafficPermitted="false"`).
- Users are responsible for securing their own self-hosted backend server.

## 5. Contact
For privacy questions, update this section with your developer email before submitting to Google Play Console.
