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

Only Fred Junior decides when to run `scripts/publish-release.sh`. It reads the version at `HEAD` and exits without changes if that version is already public. Otherwise it builds from the selected commit on `origin/main`, verifies the signed APK, refreshes `dist/`, tags the commit, and checks the GitHub draft's APK checksum before publishing. Retries use the same verified APK. Never move a tag or overwrite a public release. Wi-Fi ADB installation is optional and happens only after publication is confirmed.

Keep only the current SilentShield APK in `dist/`. Retain previous verified builds under `.git/silentshield-releases/` without moving unrelated files. Never commit signing credentials or release artifacts.
