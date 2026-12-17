<p align="center">
  <img src="assets/logo.png" width="220" alt="SilentShield logo">
</p>

<h1 align="center"><img src="assets/wordmark.svg" width="280" alt="SilentShield"></h1>
<p align="center"><strong>Version 0.0.9</strong></p>
<p align="center"><strong>Block calls from numbers outside your contacts.</strong></p>

<p align="center">
  <a href="https://github.com/fredjunior54/SilentShield/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/fredjunior54/SilentShield/ci.yml?branch=main&amp;style=for-the-badge&amp;label=CI" alt="CI status for main"></a>
  <a href="https://github.com/fredjunior54/SilentShield/releases"><img src="https://img.shields.io/badge/Download-GitHub_Releases-336699?style=for-the-badge&amp;logo=github" alt="Download from GitHub Releases"></a>
  <img src="https://img.shields.io/badge/Android-14%2B-3DDC84?style=for-the-badge&amp;logo=android&amp;logoColor=black" alt="Android 14 and later">
</p>

Maintained by **[Fred Junior](https://github.com/fredjunior54)**.

## 📞 How it works

SilentShield rejects eligible incoming calls from numbers not saved in your contacts. Calls from saved numbers and outgoing calls follow the phone's normal behavior. Android may not send calls with a hidden or unavailable caller ID to screening apps.

The app does not read your contacts, replace your dialer, or send caller information anywhere. Android manages the call log.

## 🚀 Quick start

1. Install the signed APK from **[GitHub Releases](https://github.com/fredjunior54/SilentShield/releases)** when available.
2. Open SilentShield and turn on **Block non-contacts**.
3. Approve SilentShield as your call screening app in the Android prompt. Turn the switch off at any time to allow calls again.

## 🛠️ Build and verify

Use **JDK 21 or newer** and the **Android SDK 37** platform. Set `ANDROID_HOME` to your Android SDK and run:

```bash
cd app
./gradlew testDebugUnitTest detektDesign lint spotlessCheck assembleDebug
```

The debug APK is at `app/app/build/outputs/apk/debug/app-debug.apk` relative to the repository root. Test actual call behavior on a compatible phone.

## 📦 Versioning and releases

Use `scripts/bump-version.sh` to test, bump, commit, and push a patch. Publishing is separate and reserved for Fred Junior; see [AGENTS.md](AGENTS.md).

Run `scripts/publish-release.sh` to publish the version at the tip of `origin/main`. It creates the version tag and uploads the signed APK to GitHub with progress output. It verifies the draft's APK checksum before publishing the release. If that version is already public, it exits without changing the release.

The manual publisher uses the shared Android signing directory at `~/ansible-Arch-Linux/android-signing` by default. Set `ANDROID_SIGNING_DIR` to use a different directory; the publisher resolves a literal `$HOME/` prefix. It expects one `.p12`, `.jks`, or `.keystore` file and reads `release-password` locally. It selects the private key if there is exactly one. The `SILENTSHIELD_KEYSTORE`, `KEYSTORE_PASSWORD`, and `KEY_ALIAS` variables override those defaults; `KEY_PASSWORD` defaults to the keystore password. Never commit signing files or passwords.

Set `SILENTSHIELD_ADB_WIFI_DEVICE` to an already paired Wi-Fi ADB serial to opt in to installation after publishing.
