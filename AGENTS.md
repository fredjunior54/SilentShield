# SilentShield

SilentShield is an Android 14+ Kotlin app that rejects incoming calls Android identifies as eligible and not in the user's contacts. It is not a dialer. Keep screening local; do not request contact access, log phone numbers, or send contact or call data off the device. Keep Android in control of the call log and default phone behavior.

## Android development

- Use Jetpack Compose and Material 3. Read [DESIGN_RULES.md](DESIGN_RULES.md) before changing the UI.
- Keep screen and service state backed by the same local preferences. Blocking is off by default and requires the Android call screening role. When preferences cannot be read promptly, allow the call.
- Use JDK 21 or newer, Android SDK 37, and the checked-in Gradle wrapper. From `app/`, run `./gradlew testDebugUnitTest detektDesign lint spotlessCheck assembleDebug`.
- Verify screening on a real Android phone: denial and removal of the role, saved and unsaved incoming numbers, outgoing calls, and persistence with the UI closed. An emulator or APK build does not verify carrier behavior.

## Versioning — CRITICAL

End every iteration that changes project files with one patch bump. Do not bump a no-op iteration. Only Fred Junior may authorize a major or minor bump.

Run `scripts/bump-version.sh "fix: Describe the change" -- path/to/file` from `main`, listing only this iteration's files. It synchronizes Android `versionName`, Android `versionCode`, and the README, verifies the selected snapshot, commits once, and pushes `main`. It does not generate release artifacts, update `dist/`, create tags, publish to GitHub Releases, or install the APK. Do not run a separate commit or push for the iteration.

After each successful bump, commit, and push, build the debug APK from the bumped checkout with `cd app && ./gradlew :app:assembleDebug`. Install it separately with `adb -s <serial> install -r app/app/build/outputs/apk/debug/app-debug.apk` from the repository root, then verify the installed `versionName`. Use `SILENTSHIELD_ADB_WIFI_DEVICE` if configured; otherwise use the single authorized Wi-Fi ADB device matching Fred Junior's Galaxy S23 Ultra (`SM-S918B`). If the phone is unavailable or the target is ambiguous, report it instead of installing elsewhere. Never uninstall the app to work around a signature mismatch.

Only Fred Junior decides when to run `scripts/publish-release.sh`. It reads the latest pushed version from `origin/main` and exits without changing any release or artifact if that version is already public. Otherwise it builds from that exact commit, verifies the signed APK, refreshes `dist/`, tags the commit, and uploads the APK to a GitHub draft over HTTP/1.1 with progress output. It checks the remote APK checksum before publishing it as the latest release. Retries use the same verified APK. Never move a tag or overwrite a public release. Wi-Fi ADB installation is optional and happens only after publication is confirmed.

Keep only the current SilentShield APK in `dist/`. Retain previous verified builds under `.git/silentshield-releases/` without moving unrelated files. Never commit signing credentials or release artifacts.
