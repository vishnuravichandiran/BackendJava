# Android APK & Google Play Store Guide

Your React + Vite + JARVIS Voice app is wrapped with **Capacitor** in `ollama-voice-chat/frontend/android` and pre-configured for **Google Play compliance**.

## 1. What's Included for Google Play Compliance
- **Modern SDK levels**: `compileSdkVersion = 37`, `targetSdkVersion = 37`, `minSdkVersion = 26` (Android 8.0+), `EdgeToEdge` enabled
- **Minimal permissions** in `AndroidManifest.xml`: `INTERNET`, `ACCESS_NETWORK_STATE`, `RECORD_AUDIO`, `MODIFY_AUDIO_SETTINGS`
- **No hidden background microphone recording** (no `FOREGROUND_SERVICE_MICROPHONE` or spyware-flagged permissions)
- **Optional microphone feature** (`android:required="false"`) so devices without a mic can still install and type
- **HTTPS enforced in Release builds** (`src/main/res/xml/network_security_config.xml`)
- **Local LAN HTTP allowed in Debug builds only** (`src/debug/res/xml/network_security_config.xml`)
- **Runtime permission bridge** in `MainActivity.java` — only asks for mic access when the user taps the mic / Wake Word toggle
- **In-app Privacy Policy & Server URL settings** (`Sidebar → Server & Privacy`) + standalone [PRIVACY_POLICY.md](./PRIVACY_POLICY.md)
- **Code shrinking enabled** (`minifyEnabled true`, `shrinkResources true`) for release builds

## 2. Build the `.apk` & `.aab` Automatically (No Android Studio Needed!)
1. Push `e:\Backend` to a GitHub repository.
2. Open the **Actions** tab on GitHub → workflow **`Build Android APK & AAB`**.
3. Wait ~3 minutes and download:
   - **`jarvis-voice-debug-apk`** (`app-debug.apk`) — install directly on your Android phone for testing
   - **`jarvis-voice-release-aab`** (`app-release.aab`) — Android App Bundle required by Google Play Console

### Optional: Sign the Release `.aab` in GitHub Actions
Generate your upload keystore once (using JDK `keytool`):

```powershell
& "C:\Program Files\Java\jdk-25.0.4.1\bin\keytool.exe" -genkeypair -v -keystore release.keystore -alias jarvis-key -keyalg RSA -keysize 2048 -validity 10000
```

Add these 4 repository secrets in **GitHub → Settings → Secrets and variables → Actions**:
- `ANDROID_KEYSTORE_BASE64` — base64 string of `release.keystore`
- `ANDROID_KEYSTORE_PASSWORD` — keystore password
- `ANDROID_KEY_ALIAS` — `jarvis-key`
- `ANDROID_KEY_PASSWORD` — key password

## 3. Connect Your Android Phone to Your PC's Spring Boot + Ollama Server
- **Local Wi-Fi Testing (Debug APK):**
  1. Ensure Spring Boot (`0.0.0.0:8080`) and Ollama are running on your PC.
  2. Find your PC's Wi-Fi IP (`ipconfig` → IPv4 Address, e.g. `192.168.1.10`).
  3. Allow TCP port `8080` through Windows Firewall (Private network).
  4. On your phone, open the app → **Sidebar → Server & Privacy** → enter `http://192.168.1.10:8080` → **Test Connection → Save URL**.
- **Google Play Production (Release AAB):**
  - Expose your Spring Boot server over **HTTPS** (e.g., Cloudflare Tunnel, Caddy/Nginx reverse proxy, or a hosted server).
  - Release builds block plain `http://` as required by Google Play.

## 4. Google Play Console Checklist
- [ ] Upload **signed `app-release.aab`** (Play does not accept `.apk` for new listings)
- [ ] Host [PRIVACY_POLICY.md](./PRIVACY_POLICY.md) at a public HTTPS URL and paste it in **App Content → Privacy Policy**
- [ ] Complete **Data Safety** form: declare no personal data collected/sold by developer; disclose user-initiated audio processed on-device / messages sent to user-configured server
- [ ] Set **App Icon** & **Feature Graphic** (replace default Capacitor icons in `android/app/src/main/res/mipmap-*`)
- [ ] Update `applicationId` (`com.ollama.jarvisassistant`) if publishing publicly under your own domain
